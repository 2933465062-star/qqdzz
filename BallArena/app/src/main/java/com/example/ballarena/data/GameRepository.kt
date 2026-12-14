package com.example.ballarena.data

import android.content.Context
import com.example.ballarena.data.dao.ProfileDao
import com.example.ballarena.data.dao.RankDao
import com.example.ballarena.data.entity.ProfileEntity
import com.example.ballarena.data.entity.RankEntryEntity
import kotlinx.coroutines.flow.Flow

/**
 * 本地数据仓库：昵称与历史排行走 Room；联机数据预留由 net 层接入。
 */
class GameRepository(
    private val profileDao: ProfileDao,
    private val rankDao: RankDao
) {
    val nameFlow: Flow<String?> = profileDao.observeName()
    val rankFlow: Flow<List<RankEntryEntity>> = rankDao.observeTop()

    suspend fun saveName(name: String) {
        profileDao.upsert(ProfileEntity(id = 0, name = name))
    }

    suspend fun saveRank(name: String, mass: Int) {
        if (mass <= 0) return
        rankDao.insert(RankEntryEntity(name = name, mass = mass, timestamp = System.currentTimeMillis()))
    }

    suspend fun clearRank() = rankDao.clear()

    companion object {
        fun create(context: Context): GameRepository {
            val db = AppDatabase.getInstance(context)
            return GameRepository(db.profileDao(), db.rankDao())
        }
    }
}
