package com.example.lingoFlix.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.lingoFlix.model.AppConfig
import com.example.lingoFlix.model.DynamicSkill
import com.example.lingoFlix.model.FavoriteClip
import com.example.lingoFlix.model.RecommendedMedia
import com.example.lingoFlix.model.VideoMetadata
import com.example.lingoFlix.model.VocabularyWord

@Database(
    entities = [
        VideoMetadata::class,
        FavoriteClip::class,
        VocabularyWord::class,
        DynamicSkill::class,
        AppConfig::class,
        RecommendedMedia::class
    ],
    version = 2,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun videoMetadataDao(): VideoMetadataDao
    abstract fun favoriteClipDao(): FavoriteClipDao
    abstract fun vocabularyDao(): VocabularyDao
    abstract fun skillDao(): SkillDao
    abstract fun configDao(): ConfigDao
    abstract fun recommendedMediaDao(): RecommendedMediaDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "lingoflix_database"
                ).fallbackToDestructiveMigration().build()
                INSTANCE = instance
                instance
            }
        }
    }
}
