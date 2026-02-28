package edu.nd.kkaziruk.hwapp.two.db

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "games")
data class GameEntity(
    @PrimaryKey val gameId: String,

    // filter keys
    val dateKey: String, // "YYYY-MM-DD"
    val gender: String,  // "MEN" / "WOMEN"

    // teams
    val awayTeam: String,
    val homeTeam: String,

    // state
    val status: String, // "UPCOMING" / "IN_PROGRESS" / "FINAL"

    // scores (nullable if upcoming)
    val awayScore: Int?,
    val homeScore: Int?,

    // time info
    val startTime: String?,      // e.g. "6:00 PM ET"
    val startTimeEpoch: Long?,   // nullable
    val currentPeriod: String?,  // e.g. "FINAL", "2nd", "3rd", etc.
    val contestClock: String?,   // e.g. "13:47"

    // winner (only meaningful if final)
    val winner: String?          // "Home Team" / "Away Team" / null
)