package cz.user.biljart

import java.time.LocalDateTime

data class Player(
    val id: String,
    val name: String,
    val teamId: String,
    val target: Int = 30,
    val points: Int = 0,
    val highestRun: Int = 0,
    val innings: Int = 0
)

data class Team(
    val id: String,
    val name: String,
    val target: Int = 30
)

data class Inning(
    val number: Int,
    val scorerPlayerId: String?,
    val pointsByPlayer: Map<String, Int>
)

data class MatchState(
    val discipline: String = "3B",
    val overshootPolicy: OvershootPolicy = OvershootPolicy.CAP_AT_TARGET,
    val teams: List<Team> = listOf(
        Team(id = "T1", name = "Tým A", target = 30),
        Team(id = "T2", name = "Tým B", target = 30)
    ),
    val players: List<Player> = listOf(
        Player(id = "P1", name = "Hráč 1", teamId = "T1", target = 30),
        Player(id = "P2", name = "Hráč 2", teamId = "T2", target = 30)
    ),
    val battingOrder: List<String> = listOf("P1", "P2"),
    val activePlayerId: String = "P1",
    val innings: List<Inning> = emptyList(),
    val currentRun: Int = 0,
    val turnStart: LocalDateTime? = null,
    val turnSeconds: Long = 0L,
    val inningsLimit: Int? = null,
    val isFinished: Boolean = false
)

enum class OvershootPolicy { CAP_AT_TARGET, SUBTRACT_EXCESS, ALLOW }
