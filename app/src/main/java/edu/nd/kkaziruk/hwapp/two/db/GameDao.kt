package edu.nd.kkaziruk.hwapp.two.db

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface GameDao {

    @Query("""
        SELECT * FROM games
        WHERE dateKey = :dateKey AND gender = :gender
        ORDER BY startTimeEpoch ASC, startTime ASC, gameId ASC
    """)
    fun observeGames(dateKey: String, gender: String): Flow<List<GameEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAll(games: List<GameEntity>)

    @Query("DELETE FROM games WHERE dateKey = :dateKey AND gender = :gender")
    suspend fun deleteForDateGender(dateKey: String, gender: String)
}