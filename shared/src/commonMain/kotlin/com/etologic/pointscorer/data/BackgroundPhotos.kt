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
import io.github.vinceglb.filekit.name
import io.github.vinceglb.filekit.path
import kotlinx.coroutines.CancellationException
import kotlin.uuid.ExperimentalUuidApi
import kotlin.uuid.Uuid

/**
 * Pictures chosen as player backgrounds. The picker only lends us the file, so each one is
 * copied into the app's own storage; copies no player uses any more are deleted.
 */
class BackgroundPhotos(private val repository: GamesRepository) {

    private val directory: PlatformFile get() = Companion.directory

    /** Copies [picked] into the app and returns the background value for it. */
    @OptIn(ExperimentalUuidApi::class)
    suspend fun import(picked: PlatformFile): String {
        directory.createDirectories()
        val extension = picked.extension.ifBlank { "jpg" }
        val copy = directory / "${Uuid.random()}.$extension"
        picked.copyTo(copy)
        return PlayerBackground.photo(copy.name)
    }

    /** Deletes the copies that no player in any game uses. */
    suspend fun deleteUnused() {
        val used = repository.usedBackgrounds().mapNotNull(PlayerBackground::photoFileName).toSet()
        try {
            directory.list().filter { it.name !in used }.forEach { it.delete() }
        } catch (e: CancellationException) {
            throw e
        } catch (_: Exception) {
            // Cleaning up is best effort: the folder may not exist yet.
        }
    }

    companion object {
        private const val DIRECTORY = "backgrounds"
        private val directory: PlatformFile get() = FileKit.filesDir / DIRECTORY

        /** Full path of a picture stored by [import], from its file name. */
        fun pathOf(fileName: String): String = (directory / fileName).path
    }
}
