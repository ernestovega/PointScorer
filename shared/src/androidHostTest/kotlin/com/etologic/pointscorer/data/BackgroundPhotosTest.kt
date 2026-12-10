package com.etologic.pointscorer.data

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.etologic.pointscorer.data.GamesRepository.NewPlayer
import com.google.common.truth.Truth.assertThat
import io.github.vinceglb.filekit.FileKit
import io.github.vinceglb.filekit.PlatformFile
import io.github.vinceglb.filekit.manualFileKitCoreInitialization
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import java.io.File

@RunWith(RobolectricTestRunner::class)
class BackgroundPhotosTest {

    private lateinit var context: Context
    private lateinit var repository: GamesRepository
    private lateinit var photos: BackgroundPhotos

    @Before
    fun setUp() {
        context = ApplicationProvider.getApplicationContext()
        FileKit.manualFileKitCoreInitialization(context)
        repository = GamesRepository(FakeGamesDao())
        photos = BackgroundPhotos(repository)
    }

    private fun picked(name: String, content: String): PlatformFile =
        PlatformFile(File(context.cacheDir, name).apply { writeText(content) })

    private fun stored() = File(context.filesDir, "backgrounds").list().orEmpty().toSet()

    @Test
    fun importingCopiesThePictureIntoTheApp() = runBlocking {
        val background = photos.import(picked("beach.png", "picture"))

        val fileName = PlayerBackground.photoFileName(background)!!
        assertThat(fileName).endsWith(".png")
        val copy = File(BackgroundPhotos.pathOf(fileName))
        assertThat(copy.parentFile).isEqualTo(File(context.filesDir, "backgrounds"))
        assertThat(copy.readText()).isEqualTo("picture")
    }

    @Test
    fun aPictureWithoutExtensionIsStoredAsJpg() = runBlocking {
        val background = photos.import(picked("picture", "x"))
        assertThat(PlayerBackground.photoFileName(background)).endsWith(".jpg")
    }

    @Test
    fun everyImportIsANewFile() = runBlocking {
        val first = photos.import(picked("a.jpg", "1"))
        val second = photos.import(picked("a.jpg", "2"))
        assertThat(first).isNotEqualTo(second)
    }

    @Test
    fun cleaningUpDeletesOnlyThePicturesNobodyUses() = runBlocking {
        val used = photos.import(picked("used.jpg", "1"))
        val unused = photos.import(picked("unused.jpg", "2"))
        val gameId = repository.createGame("Friday", 100, listOf(NewPlayer("Ana", 0xFFFFFFFF)))
        val ana = repository.observeGameOnce(gameId).players.single()
        repository.updatePlayer(ana.copy(background = used))

        photos.deleteUnused()

        assertThat(stored()).containsExactly(PlayerBackground.photoFileName(used))
        assertThat(stored()).doesNotContain(PlayerBackground.photoFileName(unused))
    }

    @Test
    fun cleaningUpWithoutAnyPictureYetDoesNothing() = runBlocking {
        File(context.filesDir, "backgrounds").deleteRecursively()
        photos.deleteUnused()
        assertThat(stored()).isEmpty()
    }

    private suspend fun GamesRepository.observeGameOnce(id: Long) =
        observeGame(id).first { it != null }!!
}
