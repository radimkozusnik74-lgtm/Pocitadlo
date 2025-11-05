package cz.user.biljart

import android.content.Context
import android.content.Intent
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.time.Duration
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import kotlin.math.max

class MatchViewModel : ViewModel() {
    var state = androidx.compose.runtime.mutableStateOf(MatchState())
        private set

    private var timerJob: Job? = null

    fun startTurnTimer() {
        if (state.value.turnStart != null) return
        state.value = state.value.copy(turnStart = LocalDateTime.now())
        timerJob?.cancel()
        timerJob = viewModelScope.launch {
            while (true) {
                delay(1000)
                val s = state.value
                s.turnStart?.let { start ->
                    val elapsed = Duration.between(start, LocalDateTime.now()).seconds
                    state.value = s.copy(turnSeconds = elapsed)
                }
            }
        }
    }

    fun stopTurnTimer() {
        timerJob?.cancel()
        state.value = state.value.copy(turnStart = null, turnSeconds = 0L)
    }

    fun addPoints(delta: Int) {
        if (state.value.isFinished) return
        startTurnTimer()
        val s = state.value
        val pid = s.activePlayerId
        val players = s.players.toMutableList()
        val i = players.indexOfFirst { it.id == pid }
        val p = players[i]

        var newPoints = p.points + delta
        val target = p.target
        val policy = s.overshootPolicy
        if (newPoints >= target) {
            when (policy) {
                OvershootPolicy.CAP_AT_TARGET -> newPoints = target
                OvershootPolicy.SUBTRACT_EXCESS -> newPoints = target - (newPoints - target)
                OvershootPolicy.ALLOW -> { }
            }
        }
        if (newPoints < 0) newPoints = 0

        val newRun = if (delta > 0) s.currentRun + delta else 0
        players[i] = p.copy(points = newPoints, highestRun = kotlin.math.max(p.highestRun, newRun))
        state.value = s.copy(players = players, currentRun = newRun)
        checkWin()
    }

    fun endInning() {
        val s = state.value
        val pid = s.activePlayerId
        val inning = Inning(
            number = (s.innings.lastOrNull()?.number ?: 0) + 1,
            scorerPlayerId = if (s.currentRun > 0) pid else null,
            pointsByPlayer = mapOf(pid to s.currentRun)
        )
        val players = s.players.map { it.copy(innings = it.innings + 1) }
        state.value = s.copy(
            innings = s.innings + inning,
            players = players,
            currentRun = 0,
            activePlayerId = nextBatter(),
        )
        stopTurnTimer()
        checkWin()
    }

    private fun nextBatter(): String {
        val s = state.value
        val order = s.battingOrder
        val idx = order.indexOf(s.activePlayerId)
        return order[(idx + 1) % order.size]
    }

    private fun teamTotal(teamId: String): Int = state.value.players.filter { it.teamId == teamId }.sumOf { it.points }

    private fun checkWin() {
        val s = state.value
        val teamReached = s.teams.firstOrNull { teamTotal(it.id) >= it.target }
        val inningsLimitReached = s.inningsLimit?.let { s.innings.size >= it } ?: false
        if (teamReached != null || inningsLimitReached) {
            state.value = s.copy(isFinished = true)
            stopTurnTimer()
        }
    }

    fun undo() {
        val s = state.value
        if (s.currentRun > 0) {
            val pid = s.activePlayerId
            val players = s.players.toMutableList()
            val i = players.indexOfFirst { it.id == pid }
            val p = players[i]
            players[i] = p.copy(points = (p.points - 1).coerceAtLeast(0))
            state.value = s.copy(players = players, currentRun = (s.currentRun - 1).coerceAtLeast(0))
            return
        }
        val last = s.innings.lastOrNull() ?: return
        val prev = s.innings.dropLast(1)
        val players = s.players.toMutableList()
        last.pointsByPlayer.forEach { (pid, pts) ->
            val i = players.indexOfFirst { it.id == pid }
            players[i] = players[i].copy(points = (players[i].points - pts).coerceAtLeast(0), innings = (players[i].innings - 1).coerceAtLeast(0))
        }
        state.value = s.copy(innings = prev, players = players, activePlayerId = last.scorerPlayerId ?: s.activePlayerId, isFinished = false)
    }

    fun resetKeepRoster() {
        val s = state.value
        state.value = s.copy(
            innings = emptyList(),
            players = s.players.map { it.copy(points = 0, highestRun = 0, innings = 0) },
            currentRun = 0,
            isFinished = false,
            activePlayerId = s.battingOrder.first()
        )
        stopTurnTimer()
    }

    fun applySettings(settings: SetupSettings) {
        val teams = (0 until settings.teamCount).map { i -> Team(id = "T${i+1}", name = settings.teamNames[i], target = settings.teamTargets[i]) }
        val players = mutableListOf<Player>()
        var pid = 1
        settings.playersByTeam.forEachIndexed { ti, names ->
            names.forEach { nm ->
                players += Player(id = "P${pid}", name = nm.ifBlank { "Hráč $pid" }, teamId = teams[ti].id, target = settings.playerTargets[ti])
                pid++
            }
        }
        val order = players.map { it.id }
        state.value = MatchState(
            discipline = settings.discipline,
            overshootPolicy = settings.overshootPolicy,
            teams = teams,
            players = players,
            battingOrder = order,
            activePlayerId = order.first(),
            inningsLimit = settings.inningsLimit
        )
        stopTurnTimer()
    }

    fun shareCsv(context: Context) {
        val s = state.value
        val sb = StringBuilder()
        val ts = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm"))
        fun teamTotal(teamId: String) = s.players.filter { it.teamId == teamId }.sumOf { it.points }

        sb.append("BiljartScorekeeper;" + ts + "\n")
        sb.append("Disciplína;${s.discipline}\n")
        sb.append("Přesáhnutí;${s.overshootPolicy}\n")
        sb.append("Tým;Body;Cíl\n")
        s.teams.forEach { t -> sb.append("${t.name};${teamTotal(t.id)};${t.target}\n") }
        sb.append("\nHráč;Tým;Body;Cíl;Innings;HS\n")
        s.players.forEach { p ->
            val teamName = s.teams.first { it.id == p.teamId }.name
            sb.append("${p.name};${teamName};${p.points};${p.target};${p.innings};${p.highestRun}\n")
        }
        sb.append("\nInning;Scorer;Body\n")
        s.innings.forEach { i ->
            val nm = i.scorerPlayerId?.let { pid -> s.players.first { it.id == pid }.name } ?: "—"
            val pts = i.pointsByPlayer.values.firstOrNull() ?: 0
            sb.append("${i.number};${nm};${pts}\n")
        }
        val sendIntent = Intent(Intent.ACTION_SEND).apply {
            type = "text/csv"
            putExtra(Intent.EXTRA_SUBJECT, "Biljart výsledky")
            putExtra(Intent.EXTRA_TEXT, sb.toString())
        }
        context.startActivity(android.content.Intent.createChooser(sendIntent, "Sdílet CSV"))
    }
}
