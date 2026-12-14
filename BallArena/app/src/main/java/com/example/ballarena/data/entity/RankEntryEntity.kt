package com.example.ballarena.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

/** 历史体重排行记录，本地持久化。 */
@Entity(tableName = "rank_entries")
data class RankEntryEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val mass: Int,
    val timestamp: Long
)
