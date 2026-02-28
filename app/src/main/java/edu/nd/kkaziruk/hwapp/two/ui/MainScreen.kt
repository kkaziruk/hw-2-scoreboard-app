package edu.nd.kkaziruk.hwapp.two.ui

import android.app.DatePickerDialog
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import edu.nd.kkaziruk.hwapp.two.db.GameEntity
import edu.nd.kkaziruk.hwapp.two.model.Gender
import edu.nd.kkaziruk.hwapp.two.model.GameStatus
import java.time.LocalDate

@kotlin.OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainScreen(vm: MainViewModel) {
    val state = vm.uiState.collectAsState().value
    val ctx = LocalContext.current
    var showPicker by remember { mutableStateOf(false) }

    if (showPicker) {
        val (y, m, d) = state.selectedDate.split("-").map { it.toInt() }
        DatePickerDialog(
            ctx,
            { _, year, month, dayOfMonth ->
                vm.setDate(LocalDate.of(year, month + 1, dayOfMonth).toString())
                showPicker = false
            },
            y,
            m - 1,
            d
        ).apply {
            setOnDismissListener { showPicker = false }
        }.show()
    }

    Scaffold(
        topBar = { TopAppBar(title = { Text("NCAA Scores") }) }
    ) { inner ->
        Column(
            modifier = Modifier
                .padding(inner)
                .fillMaxSize()
                .padding(12.dp)
        ) {
            ControlsRow(
                selectedDate = state.selectedDate,
                gender = state.gender,
                onPickDateClick = { showPicker = true },
                onGenderChange = vm::setGender,
                onRefresh = vm::refresh
            )

            state.offlineMessage?.let {
                Spacer(Modifier.height(8.dp))
                AssistChip(onClick = {}, label = { Text(it) })
            }

            Spacer(Modifier.height(12.dp))

            if (state.isLoading) {
                CircularProgressIndicator()
                Spacer(Modifier.height(12.dp))
            }

            GameList(games = state.games)
        }
    }
}

@Composable
private fun ControlsRow(
    selectedDate: String,
    gender: Gender,
    onPickDateClick: () -> Unit,
    onGenderChange: (Gender) -> Unit,
    onRefresh: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        // left side group
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedButton(onClick = onPickDateClick) { Text(selectedDate) }

            FilterChip(
                selected = gender == Gender.MEN,
                onClick = { onGenderChange(Gender.MEN) },
                label = { Text("Men") }
            )
            FilterChip(
                selected = gender == Gender.WOMEN,
                onClick = { onGenderChange(Gender.WOMEN) },
                label = { Text("Women") }
            )
        }

        // right side
        OutlinedButton(onClick = onRefresh) { Text("Refresh") }
    }
}

@Composable
private fun GameList(games: List<GameEntity>) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        items(games, key = { it.gameId }) { g -> GameCard(g) }
    }
}

@Composable
private fun GameCard(g: GameEntity) {
    val status = runCatching { GameStatus.valueOf(g.status) }.getOrDefault(GameStatus.UPCOMING)

    Card {
        Column(Modifier.padding(12.dp)) {
            Text("${g.awayTeam} @ ${g.homeTeam}", style = MaterialTheme.typography.titleMedium)
            Spacer(Modifier.height(6.dp))

            when (status) {
                GameStatus.UPCOMING -> Text("Start: ${g.startTime ?: "TBD"}")
                GameStatus.IN_PROGRESS -> {
                    val score = "${g.awayScore ?: 0} - ${g.homeScore ?: 0}"
                    Text("Live: $score")
                    Text("${g.currentPeriod.orEmpty()} ${g.contestClock.orEmpty()}".trim())
                }
                GameStatus.FINAL -> {
                    val score = "${g.awayScore ?: 0} - ${g.homeScore ?: 0}"
                    Text("Final: $score")
                    g.winner?.let { Text("Winner: $it") }
                }
            }
        }
    }
}