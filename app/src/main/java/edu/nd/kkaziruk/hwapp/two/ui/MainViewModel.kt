package edu.nd.kkaziruk.hwapp.two.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import edu.nd.kkaziruk.hwapp.two.db.GameEntity
import edu.nd.kkaziruk.hwapp.two.model.Gender
import edu.nd.kkaziruk.hwapp.two.repo.ScoresRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.LocalDate

data class MainUiState(
    val selectedDate: String,      // "YYYY-MM-DD"
    val gender: Gender,
    val isLoading: Boolean,
    val offlineMessage: String?,
    val games: List<GameEntity>
)

class MainViewModel(app: Application) : AndroidViewModel(app) {

    private val repo = ScoresRepository(app)

    private val selectedDate = MutableStateFlow(LocalDate.now().toString())
    private val gender = MutableStateFlow(Gender.MEN)

    private val isLoading = MutableStateFlow(false)
    private val offlineMessage = MutableStateFlow<String?>(null)

    private val gamesFlow: Flow<List<GameEntity>> =
        combine(selectedDate, gender) { d, g -> d to g }
            .flatMapLatest { (d, g) -> repo.observeGames(d, g) }

    val uiState: StateFlow<MainUiState> =
        combine(selectedDate, gender, isLoading, offlineMessage, gamesFlow) { d, g, loading, msg, games ->
            MainUiState(
                selectedDate = d,
                gender = g,
                isLoading = loading,
                offlineMessage = msg,
                games = games
            )
        }.stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(5_000),
            MainUiState(
                selectedDate = LocalDate.now().toString(),
                gender = Gender.MEN,
                isLoading = true,
                offlineMessage = null,
                games = emptyList()
            )
        )

    init {
        refresh() // initial load
    }

    fun setGender(newGender: Gender) {
        gender.value = newGender
        refresh()
    }

    fun setDate(newDateIso: String) {
        selectedDate.value = newDateIso
        refresh()
    }

    fun refresh() {
        viewModelScope.launch {
            isLoading.value = true
            val result = repo.refresh(selectedDate.value, gender.value)
            offlineMessage.value = result.message
            isLoading.value = false
        }
    }
}