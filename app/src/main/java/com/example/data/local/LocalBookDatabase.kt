package com.example.data.local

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

@Entity(tableName = "downloaded_books")
data class DownloadedBookEntity(
    @PrimaryKey val bookId: String,
    val title: String,
    val subject: String,
    val educationLevel: String,
    val grade: Int,
    val description: String,
    val contentBody: String,
    val chapterCount: Int,
    val fileSizeKb: Int,
    val accentColorHex: String,
    val downloadedAtMillis: Long = System.currentTimeMillis(),
)

@Dao
interface DownloadedBookDao {
    @Query("SELECT * FROM downloaded_books ORDER BY downloadedAtMillis DESC")
    fun observeAll(): Flow<List<DownloadedBookEntity>>

    @Query("SELECT * FROM downloaded_books WHERE bookId = :bookId LIMIT 1")
    suspend fun getById(bookId: String): DownloadedBookEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(book: DownloadedBookEntity)

    @Query("DELETE FROM downloaded_books WHERE bookId = :bookId")
    suspend fun deleteById(bookId: String)
}

@Database(entities = [DownloadedBookEntity::class], version = 1, exportSchema = false)
abstract class LocalBookDatabase : RoomDatabase() {
    abstract fun downloadedBookDao(): DownloadedBookDao

    companion object {
        @Volatile
        private var INSTANCE: LocalBookDatabase? = null

        fun getInstance(context: Context): LocalBookDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    LocalBookDatabase::class.java,
                    "tsehay_gibat_offline_books.db"
                ).build().also { INSTANCE = it }
            }
        }
    }
}
