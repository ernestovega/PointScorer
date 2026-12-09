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

object PlayerBackground {
    const val DEFAULT = "shield"
}
