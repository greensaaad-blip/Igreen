package app.igreen.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface ProgressDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE) suspend fun putPlacement(r: PlacementRow)
    @Query("SELECT * FROM placement WHERE id = 0") fun placement(): Flow<PlacementRow?>

    @Insert(onConflict = OnConflictStrategy.IGNORE) suspend fun putDone(r: ItemDoneRow)
    @Query("SELECT itemId FROM item_done WHERE levelId = :levelId") fun done(levelId: String): Flow<List<String>>

    @Query("SELECT failed FROM attempt WHERE turnKey = :key") suspend fun failed(key: String): Int?
    @Insert(onConflict = OnConflictStrategy.REPLACE) suspend fun putAttempt(r: AttemptRow)
    @Query("DELETE FROM attempt WHERE turnKey = :key") suspend fun clearAttempt(key: String)

    @Query("SELECT * FROM level WHERE number = :n") suspend fun level(n: Int): LevelRow?
    @Insert(onConflict = OnConflictStrategy.REPLACE) suspend fun putLevel(r: LevelRow)
    @Query("SELECT * FROM level ORDER BY number") fun levels(): Flow<List<LevelRow>>

    @Insert(onConflict = OnConflictStrategy.REPLACE) suspend fun putCard(r: CardRow)
    @Query("SELECT * FROM card WHERE dueEpochDay <= :today ORDER BY dueEpochDay") suspend fun due(today: Long): List<CardRow>
    @Query("SELECT * FROM card WHERE itemId = :id") suspend fun card(id: String): CardRow?
}
