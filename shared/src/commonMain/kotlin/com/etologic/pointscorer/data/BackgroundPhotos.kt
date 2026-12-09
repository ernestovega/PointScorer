package com.etologic.pointscorer.data

import io.github.vinceglb.filekit.FileKit
import io.github.vinceglb.filekit.PlatformFile
import io.github.vinceglb.filekit.copyTo
import io.github.vinceglb.filekit.createDirectories
import io.github.vinceglb.filekit.delete
import io.github.vinceglb.filekit.div
import io.github.vinceglb.filekit.extension
import io.github.vinceglb.filekit.filesDir
import io.github.vinceglb.filekit.list
import io.github.vinceglb.filekit.path
import kotlin.uuid.ExperimentalUuidApi
import kotlin.uuid.Uuid

/**
 * Pictures chosen as player backgrounds. The picker only lends us the file, so each one is
 * copied into the app's own storage; copies no player uses any more are deleted.
 */
class BackgroundPhotos(private val repository: GamesRepository) {

    private val directory: PlatformFile get() = FileKit.filesDir / DIRECTORY

    /** Copies [picked] into the app and returns the background value for it. */
    @OptIn(ExperimentalUuidApi::class)
    suspend fun import(picked: PlatformFile): String {
        directory.createDirectories()
        val extension = picked.extension.ifBlank { "jpg" }
        val copy = directory / "${Uuid.random()}.$extension"
        picked.copyTo(copy)
        return PlayerBackground.photo(copy.path)
    }

    /** Deletes the copies that no player in any game uses. */
    suspend fun deleteUnused() {
        val used = repository.usedBackgrounds().mapNotNull(PlayerBackground::photoPath).toSet()
        runCatching {
            directory.list().filter { it.path !in used }.forEach { it.delete() }
        }
    }

    companion object {
        private const val DIRECTORY = "backgrounds"
    }
}
