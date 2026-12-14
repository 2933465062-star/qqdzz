package com.example.ballarena.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

/** 本地昵称，单例表，固定 id = 0。 */
@Entity(tableName = "profile")
data class ProfileEntity(
    @PrimaryKey val id: Int = 0,
    val name: String
)
