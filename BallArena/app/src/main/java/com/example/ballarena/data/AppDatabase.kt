package com.example.ballarena.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.ballarena.data.dao.ProfileDao
import com.example.ballarena.data.dao.RankDao
import com.example.ballarena.data.entity.ProfileEntity
import com.example.ballarena.data.entity.RankEntryEntity

@Database(entities = [ProfileEntity::class, RankEntryEntity::class], version = 1)
abstract class AppDatabase : RoomDatabase() {

    abstract fun profileDao(): ProfileDao
    abstract fun rankDao(): RankDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getInstance(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "ball_arena.db"
                ).build().also { INSTANCE = it }
            }
        }
    }
}
