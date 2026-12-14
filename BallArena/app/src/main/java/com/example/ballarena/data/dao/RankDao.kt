package com.example.ballarena.data.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import com.example.ballarena.data.entity.RankEntryEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface RankDao {

    @Insert
    suspend fun insert(entry: RankEntryEntity)

    @Query("SELECT * FROM rank_entries ORDER BY mass DESC LIMIT 8")
    fun observeTop(): Flow<List<RankEntryEntity>>

    @Query("DELETE FROM rank_entries")
    suspend fun clear()
}
