package app.igreen.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [PlacementRow::class, ItemDoneRow::class, AttemptRow::class, LevelRow::class, CardRow::class],
    version = 1,
    exportSchema = false,
)
abstract class IgreenDb : RoomDatabase() {
    abstract fun progress(): ProgressDao

    companion object {
        @Volatile private var instance: IgreenDb? = null
        fun get(context: Context): IgreenDb = instance ?: synchronized(this) {
            instance ?: Room.databaseBuilder(context.applicationContext, IgreenDb::class.java, "igreen.db")
                .build().also { instance = it }
        }
    }
}
