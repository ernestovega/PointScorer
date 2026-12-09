package com.etologic.pointscorer.data

import android.content.Context
import androidx.room.Room

// Android uses the framework SQLite (no bundled driver), which also runs under Robolectric.
fun databaseBuilder(context: Context) =
    Room.databaseBuilder<AppDatabase>(
        context = context.applicationContext,
        name = context.applicationContext.getDatabasePath(AppDatabase.FILE_NAME).absolutePath,
    )
