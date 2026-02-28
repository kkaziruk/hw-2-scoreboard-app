package edu.nd.kkaziruk.hwapp.two.repo

import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.util.Log
import edu.nd.kkaziruk.hwapp.two.db.DatabaseProvider
import edu.nd.kkaziruk.hwapp.two.db.GameEntity
import edu.nd.kkaziruk.hwapp.two.model.Gender
import edu.nd.kkaziruk.hwapp.two.model.GameStatus
import edu.nd.kkaziruk.hwapp.two.network.NcaaScoreboardService
import kotlinx.coroutines.flow.Flow

data class RefreshResult(
    val success: Boolean,
    val offline: Boolean,
    val message: String?
)

class ScoresRepository(context: Context) {

    private val appContext = context.applicationContext
    private val dao = DatabaseProvider.get(appContext).gameDao()
    private val service = NcaaScoreboardService()

    fun observeGames(dateKey: String, gender: Gender): Flow<List<GameEntity>> {
        return dao.observeGames(dateKey, gender.name)
    }

    suspend fun refresh(dateKey: String, gender: Gender): RefreshResult {

        if (!isOnline(appContext)) {
            Log.v("Scores", "Device appears offline")
            return RefreshResult(false, true, "Offline mode — showing saved scores")
        }

        val (yyyy, mm, dd) = dateKey.split("-")
        val url =
            "https://ncaa-api.henrygd.me/scoreboard/basketball-${gender.apiSlug}/d1/$yyyy/$mm/$dd"

        Log.v("Scores", "Calling API: $url")

        return try {
            val parsed = service.fetchGames(url)

            Log.v("Scores", "Fetched ${parsed.size} games")

            val entities = parsed.map { pg ->
                GameEntity(
                    gameId = pg.gameId,
                    dateKey = dateKey,
                    gender = gender.name,
                    awayTeam = pg.awayTeam,
                    homeTeam = pg.homeTeam,
                    status = mapStatus(pg.gameState).name,
                    awayScore = pg.awayScore,
                    homeScore = pg.homeScore,
                    startTime = pg.startTime,
                    startTimeEpoch = pg.startTimeEpoch,
                    currentPeriod = pg.currentPeriod,
                    contestClock = pg.contestClock,
                    winner = pg.winner
                )
            }

            dao.deleteForDateGender(dateKey, gender.name)
            dao.upsertAll(entities)

            Log.v("Scores", "Inserted ${entities.size} rows into DB")

            RefreshResult(true, false, null)

        } catch (e: Exception) {

            Log.e("Scores", "Refresh failed", e)

            RefreshResult(false, true, "Could not refresh — showing saved scores")
        }
    }

    private fun mapStatus(gameState: String): GameStatus =
        when (gameState.lowercase()) {
            "final" -> GameStatus.FINAL
            "live", "inprogress", "in_progress", "in-progress" -> GameStatus.IN_PROGRESS
            else -> GameStatus.UPCOMING
        }

    private fun isOnline(context: Context): Boolean {
        val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
        val network = cm.activeNetwork ?: return false
        val caps = cm.getNetworkCapabilities(network) ?: return false
        return caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET) &&
                caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED)
    }
}