plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.roborazzi)
    alias(libs.plugins.kover)
}

android {
    namespace = "com.etologic.pointscorer"
    // Compose Multiplatform 1.13 (AndroidX Compose 1.13) needs compileSdk 37.1 and minSdk 24.
    compileSdk { version = release(37) { minorApiLevel = 1 } }

    buildFeatures {
        compose = true
    }

    defaultConfig {
        applicationId = "com.etologic.pointscorer"
        minSdk = 24
        targetSdk = 36
        // The release workflow passes these from the git tag (v2.2.0 -> versionName 2.2.0, versionCode 20200).
        versionCode = providers.gradleProperty("versionCode").orNull?.toInt() ?: 9
        versionName = providers.gradleProperty("versionName").orNull ?: "2.1.0"
        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
        // Every instrumented test runs in its own process with wiped app data (see testOptions).
        testInstrumentationRunnerArguments["clearPackageData"] = "true"
    }

    // Release signing comes from the environment (GitHub secrets in CI) or ~/.gradle/gradle.properties
    // locally. Without it the release build is left unsigned, which is enough for lint and CI builds.
    fun secret(name: String): String? =
        providers.environmentVariable(name).orNull ?: providers.gradleProperty(name).orNull
    val releaseKeystore = secret("RELEASE_KEYSTORE_PATH")

    signingConfigs {
        if (releaseKeystore != null) {
            create("release") {
                storeFile = file(releaseKeystore)
                storePassword = secret("RELEASE_KEYSTORE_PASSWORD")
                keyAlias = secret("RELEASE_KEY_ALIAS")
                keyPassword = secret("RELEASE_KEY_PASSWORD")
            }
        }
    }

    buildTypes {
        debug {
            isDebuggable = true
            // ./gradlew createDebugUnitTestCoverageReport / createDebugAndroidTestCoverageReport
            enableUnitTestCoverage = true
            enableAndroidTestCoverage = true
            isShrinkResources = false
            isMinifyEnabled = false
        }
        release {
            isDebuggable = false
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
            signingConfigs.findByName("release")?.let { signingConfig = it }
        }
    }

    testOptions {
        execution = "ANDROIDX_TEST_ORCHESTRATOR"
        animationsDisabled = true
        unitTests {
            // Robolectric needs the merged resources to inflate the real layouts
            isIncludeAndroidResources = true
            all { it.maxHeapSize = "2g" }
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
}

kotlin {
    jvmToolchain(17)
}

// Screenshot tests (Roborazzi + Robolectric, run on the JVM):
//   ./gradlew recordRoborazziDebug   -> writes the reference images
//   ./gradlew verifyRoborazziDebug   -> fails if the UI changed
//   ./gradlew compareRoborazziDebug  -> writes *_compare.png diffs
// Robolectric needs Java 21 to emulate API 35+ (the app targets 36), so tests run on a 21 JVM.
tasks.withType<Test>().configureEach {
    javaLauncher = javaToolchains.launcherFor {
        languageVersion = JavaLanguageVersion.of(21)
    }
}

roborazzi {
    outputDir.set(file("src/test/screenshots"))
}

dependencies {
    // The app's coverage report also counts the shared module.
    kover(project(":shared"))

    implementation(project(":shared"))
    implementation(libs.filekit.dialogs.compose)

    implementation(libs.kotlinx.coroutines.android)
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.lifecycle.viewmodel.ktx)
    implementation(libs.compose.runtime)
    implementation(libs.compose.ui)
    implementation(libs.compose.material3)

    implementation(platform(libs.koin.bom))
    implementation(libs.koin.android)

    // Unit, Robolectric and screenshot tests (src/test)
    testImplementation(libs.junit)
    testImplementation(libs.truth)
    testImplementation(libs.kotlinx.coroutines.test)
    testImplementation(libs.robolectric)
    testImplementation(libs.androidx.test.core.ktx)
    testImplementation(libs.androidx.test.ext.junit.ktx)
    testImplementation(libs.compose.ui.test.junit4)
    testImplementation(libs.roborazzi)
    testImplementation(libs.roborazzi.compose)
    testImplementation(libs.roborazzi.junit.rule)
    testImplementation(platform(libs.koin.bom))
    testImplementation(libs.koin.test)
    debugImplementation(libs.compose.ui.test.manifest)

    // Instrumented UI tests (src/androidTest)
    androidTestImplementation(libs.androidx.test.core.ktx)
    androidTestImplementation(libs.androidx.test.runner)
    androidTestImplementation(libs.androidx.test.rules)
    androidTestImplementation(libs.androidx.test.ext.junit.ktx)
    androidTestImplementation(libs.compose.ui.test.junit4)
    androidTestImplementation(libs.truth)
    androidTestUtil(libs.androidx.test.orchestrator)
}

// Line coverage of the JVM tests of the app and :shared: ./gradlew koverHtmlReport koverXmlReport
// -> app/build/reports/kover/html/index.html and app/build/reports/kover/report.xml
kover {
    reports {
        filters {
            excludes {
                // Generated code: Room DAOs and database, Compose resource accessors, BuildConfig.
                classes("*_Impl", "*_Impl\$*", "*.AppDatabaseConstructor", "*.ComposableSingletons*", "*.BuildConfig")
                packages("com.etologic.pointscorer.resources")
            }
        }
    }
}
