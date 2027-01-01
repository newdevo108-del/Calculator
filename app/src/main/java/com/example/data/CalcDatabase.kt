package com.example.data

import android.content.Context
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "calculation_history")
data class CalcHistoryEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val expression: String,
    val result: String,
    val rawResult: Double,
    val timestamp: Long = System.currentTimeMillis(),
)

@Dao
interface CalcHistoryDao {
    @Query("SELECT * FROM calculation_history ORDER BY timestamp DESC LIMIT 200")
    fun getAllHistory(): Flow<List<CalcHistoryEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(item: CalcHistoryEntity)

    @Query("DELETE FROM calculation_history WHERE id = :id")
    suspend fun deleteById(id: Long)

    @Query("DELETE FROM calculation_history")
    suspend fun clearAll()
}

@Database(entities = [CalcHistoryEntity::class], version = 1, exportSchema = false)
abstract class CalcDatabase : RoomDatabase() {
    abstract fun calcHistoryDao(): CalcHistoryDao

    companion object {
        @Volatile
        private var INSTANCE: CalcDatabase? = null

        fun getInstance(context: Context): CalcDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    CalcDatabase::class.java,
                    "calcflow_database",
                ).build().also { INSTANCE = it }
            }
        }
    }
}

class CalcHistoryRepository(private val dao: CalcHistoryDao) {
    val history: Flow<List<CalcHistoryEntity>> = dao.getAllHistory()

    suspend fun save(expression: String, result: String, rawResult: Double) {
        dao.insert(
            CalcHistoryEntity(
                expression = expression,
                result = result,
                rawResult = rawResult,
                timestamp = System.currentTimeMillis(),
            ),
        )
    }

    suspend fun deleteById(id: Long) = dao.deleteById(id)

    suspend fun clearAll() = dao.clearAll()
}
