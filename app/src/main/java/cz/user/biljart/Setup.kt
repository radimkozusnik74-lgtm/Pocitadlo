package cz.user.biljart

data class SetupSettings(
    val discipline: String,
    val teamCount: Int,
    val playersPerTeam: Int,
    val teamNames: List<String>,
    val teamTargets: List<Int>,
    val playerTargets: List<Int>,
    val playersByTeam: List<List<String>>,
    val inningsLimit: Int?,
    val overshootPolicy: OvershootPolicy
)
