package edu.nd.kkaziruk.hwapp.two.network

import android.util.Log
import com.google.gson.JsonParser
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import java.io.IOException

data class ParsedGame(
    val gameId: String,
    val gameState: String,
    val awayTeam: String,
    val homeTeam: String,
    val awayScore: Int?,
    val homeScore: Int?,
    val startTime: String?,
    val startTimeEpoch: Long?,
    val currentPeriod: String?,
    val contestClock: String?,
    val winner: String?
)

class NcaaScoreboardService {

    private val client = OkHttpClient()

    suspend fun fetchGames(url: String): List<ParsedGame> = withContext(Dispatchers.IO) {
        val request = Request.Builder().url(url).build()

        val response = client.newCall(request).execute()
        if (!response.isSuccessful) throw IOException("Unexpected code $response")

        val bodyString = response.body?.string()
            ?: throw IOException("Empty response body")

        Log.v("Scores", "Response body starts: ${bodyString.take(120)}")

        val root = JsonParser.parseString(bodyString).asJsonObject
        val gamesJson = root.getAsJsonArray("games") ?: return@withContext emptyList()

        return@withContext gamesJson.mapNotNull { wrapperEl ->
            try {
                val game = wrapperEl.asJsonObject.getAsJsonObject("game")

                val gameId = game.get("gameID")?.asString ?: return@mapNotNull null
                val gameState = game.get("gameState")?.asString ?: "unknown"

                val away = game.getAsJsonObject("away")
                val home = game.getAsJsonObject("home")

                val awayTeam = away.getAsJsonObject("names")?.get("short")?.asString ?: "Away"
                val homeTeam = home.getAsJsonObject("names")?.get("short")?.asString ?: "Home"

                val awayScore = away.get("score")?.asString?.toIntOrNull()
                val homeScore = home.get("score")?.asString?.toIntOrNull()

                val startTime = game.get("startTime")?.asString
                val startTimeEpoch = game.get("startTimeEpoch")?.asString?.toLongOrNull()

                val currentPeriod = game.get("currentPeriod")?.asString
                val contestClock = game.get("contestClock")?.asString

                val awayWinner = away.get("winner")?.asBoolean ?: false
                val homeWinner = home.get("winner")?.asBoolean ?: false
                val winner = when {
                    awayWinner -> awayTeam
                    homeWinner -> homeTeam
                    else -> null
                }

                ParsedGame(
                    gameId = gameId,
                    gameState = gameState,
                    awayTeam = awayTeam,
                    homeTeam = homeTeam,
                    awayScore = awayScore,
                    homeScore = homeScore,
                    startTime = startTime,
                    startTimeEpoch = startTimeEpoch,
                    currentPeriod = currentPeriod,
                    contestClock = contestClock,
                    winner = winner
                )
            } catch (e: Exception) {
                Log.e("Scores", "Failed parsing one game element", e)
                null
            }
        }
    }
}