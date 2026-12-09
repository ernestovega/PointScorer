package com.etologic.pointscorer.data

import androidx.room.Embedded
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import androidx.room.Relation

@Entity(tableName = "games")
data class GameEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val initialPoints: Int,
    val createdAt: Long,
    val updatedAt: Long,
    val alwaysShowQuickButtons: Boolean = false,
)

@Entity(
    tableName = "players",
    foreignKeys = [
        ForeignKey(
            entity = GameEntity::class,
            parentColumns = ["id"],
            childColumns = ["gameId"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
    indices = [Index("gameId")],
)
data class PlayerEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val gameId: Long,
    /** Order of the player in the game, from 0. */
    val position: Int,
    val name: String,
    /** ARGB colour of the name and points. */
    val color: Long,
    val points: Int,
    /** Key of a built-in background (see [PlayerBackground]) or the path of a picture the user chose. */
    val background: String = PlayerBackground.DEFAULT,
)

data class GameWithPlayers(
    @Embedded val game: GameEntity,
    @Relation(parentColumn = "id", entityColumn = "gameId")
    val players: List<PlayerEntity>,
) {
    val sortedPlayers: List<PlayerEntity> get() = players.sortedBy { it.position }
}

/**
 * What is drawn behind a player's points. Stored as a string in [PlayerEntity.background]:
 * one of the built-in keys, or [PHOTO_PREFIX] followed by the file name of a picture the user chose
 * (a copy kept in the app's own storage). Only the name is stored: on iOS the app's folder path
 * changes when the app is updated, so a full path would break.
 */
object PlayerBackground {
    const val DEFAULT = "shield"
    const val NONE = "none"
    const val PHOTO_PREFIX = "photo:"

    /** Built-in shields: the metal one, and the same one tinted. Key to tint (ARGB, 0 = no tint). */
    val SHIELDS: Map<String, Long> = linkedMapOf(
        DEFAULT to 0L,
        "shield_gold" to 0xFFFFC107,
        "shield_bronze" to 0xFFCD7F32,
        "shield_red" to 0xFFE53935,
        "shield_blue" to 0xFF1E88E5,
        "shield_green" to 0xFF43A047,
        "shield_purple" to 0xFF8E24AA,
    )

    val BUILT_IN: List<String> = SHIELDS.keys.toList() + NONE

    fun photo(fileName: String) = PHOTO_PREFIX + fileName

    fun photoFileName(background: String): String? = background.removePrefix(PHOTO_PREFIX).takeIf { background.startsWith(PHOTO_PREFIX) }
}
