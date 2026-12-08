package app.igreen.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "placement")
data class PlacementRow(@PrimaryKey val id: Int = 0, val tier: String, val skipBasics: Boolean)

@Entity(tableName = "item_done", primaryKeys = ["levelId", "itemId"])
data class ItemDoneRow(val levelId: String, val itemId: String)

@Entity(tableName = "attempt")
data class AttemptRow(@PrimaryKey val turnKey: String, val failed: Int)

@Entity(tableName = "level")
data class LevelRow(@PrimaryKey val number: Int, val longPassed: Boolean, val manual: Boolean)

@Entity(tableName = "card")
data class CardRow(
    @PrimaryKey val itemId: String,
    val ease: Double,
    val intervalDays: Int,
    val reps: Int,
    val dueEpochDay: Long,
)
