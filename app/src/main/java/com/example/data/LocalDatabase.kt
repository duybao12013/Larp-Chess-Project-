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

@Entity(tableName = "local_games")
data class LocalGameEntity(
    @PrimaryKey val id: String,
    val mode: String,
    val whiteName: String,
    val blackName: String,
    val result: String,
    val timeControl: String,
    val movesSan: String,
    val finalFen: String,
    val accuracyWhite: Int,
    val accuracyBlack: Int,
    val brilliantCount: Int,
    val blunderCount: Int,
    val createdAtMillis: Long
)

@Dao
interface LocalGameDao {
    @Query("SELECT * FROM local_games ORDER BY createdAtMillis DESC LIMIT 50")
    fun observeRecent(): Flow<List<LocalGameEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(game: LocalGameEntity)

    @Query("DELETE FROM local_games WHERE id = :id")
    suspend fun deleteById(id: String)
}

@Database(entities = [LocalGameEntity::class], version = 1, exportSchema = false)
abstract class LocalChessDatabase : RoomDatabase() {
    abstract fun gameDao(): LocalGameDao

    companion object {
        @Volatile
        private var INSTANCE: LocalChessDatabase? = null

        fun get(context: Context): LocalChessDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    LocalChessDatabase::class.java,
                    "larpchess_local.db"
                ).fallbackToDestructiveMigration(dropAllTables = true)
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}
