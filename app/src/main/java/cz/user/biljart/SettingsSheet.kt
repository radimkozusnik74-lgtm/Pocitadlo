package cz.user.biljart

import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.foundation.layout.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsSheet(onApply: (SetupSettings) -> Unit) {
    var discipline by remember { mutableStateOf("4-koule (hospodský)") }
    var teamCount by remember { mutableStateOf(2) }
    var playersPerTeam by remember { mutableStateOf(2) }

    val teamNames = remember { mutableStateListOf("Tým A", "Tým B") }
    val teamTargets = remember { mutableStateListOf(100, 100) }
    val playerTargets = remember { mutableStateListOf(100, 100) }
    val playersByTeam = remember { mutableStateListOf(
        mutableStateListOf("Hráč 1", "Hráč 2"),
        mutableStateListOf("Hráč 3", "Hráč 4")
    ) }

    var inningsLimitText by remember { mutableStateOf("") }
    var overshootPolicyIndex by remember { mutableStateOf(1) }

    AlertDialog(
        onDismissRequest = { },
        confirmButton = {
            TextButton(onClick = {
                val settings = SetupSettings(
                    discipline = discipline,
                    teamCount = teamCount,
                    playersPerTeam = playersPerTeam,
                    teamNames = teamNames.take(teamCount),
                    teamTargets = teamTargets.take(teamCount),
                    playerTargets = playerTargets.take(teamCount),
                    playersByTeam = playersByTeam.take(teamCount).map { it.take(playersPerTeam) },
                    inningsLimit = inningsLimitText.toIntOrNull(),
                    overshootPolicy = listOf(OvershootPolicy.CAP_AT_TARGET, OvershootPolicy.SUBTRACT_EXCESS, OvershootPolicy.ALLOW)[overshootPolicyIndex]
                )
                onApply(settings)
            }) { Text("Použít") }
        },
        title = { Text("Nastavení partie") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(value = discipline, onValueChange = { discipline = it }, label = { Text("Disciplína (Volná/1B/3B/4-koule)") })
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = teamCount.toString(), onValueChange = { teamCount = it.toIntOrNull()?.coerceIn(2, 2) ?: 2 }, label = { Text("Počet týmů") }, modifier = Modifier.weight(1f))
                    OutlinedTextField(value = playersPerTeam.toString(), onValueChange = { playersPerTeam = it.toIntOrNull()?.coerceIn(1, 3) ?: 2 }, label = { Text("Hráčů v týmu (1–3)") }, modifier = Modifier.weight(1f))
                }
                repeat(teamCount) { ti ->
                    Text("Nastavení – " + (if (ti==0) "Tým A" else "Tým B"))
                    OutlinedTextField(value = teamNames.getOrNull(ti) ?: "Tým ${ti+1}", onValueChange = { v ->
                        while (teamNames.size <= ti) teamNames += "Tým ${teamNames.size+1}"
                        teamNames[ti] = v
                    }, label = { Text("Název týmu") })
                    OutlinedTextField(value = teamTargets.getOrNull(ti)?.toString() ?: "100", onValueChange = { v ->
                        while (teamTargets.size <= ti) teamTargets += 100
                        teamTargets[ti] = v.toIntOrNull() ?: 100
                    }, label = { Text("Cíl týmu") })
                    OutlinedTextField(value = playerTargets.getOrNull(ti)?.toString() ?: "100", onValueChange = { v ->
                        while (playerTargets.size <= ti) playerTargets += 100
                        playerTargets[ti] = v.toIntOrNull() ?: 100
                    }, label = { Text("Cíl hráčů v týmu") })
                    repeat(playersPerTeam) { pi ->
                        val label = "Hráč ${pi+1} (tým ${ti+1})"
                        val current = playersByTeam.getOrNull(ti)?.getOrNull(pi) ?: label
                        OutlinedTextField(value = current, onValueChange = { v ->
                            while (playersByTeam.size <= ti) playersByTeam += mutableStateListOf()
                            val lst = playersByTeam[ti]
                            while (lst.size <= pi) lst += ""
                            lst[pi] = v
                        }, label = { Text(label) })
                    }
                }
                OutlinedTextField(value = inningsLimitText, onValueChange = { inningsLimitText = it }, label = { Text("Limit náběhů (volitelné)") })
                Text("Přesáhnutí cíle:")
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(selected = overshootPolicyIndex == 0, onClick = { overshootPolicyIndex = 0 }, label = { Text("Zastavit na cíli") })
                    FilterChip(selected = overshootPolicyIndex == 1, onClick = { overshootPolicyIndex = 1 }, label = { Text("Upsat přebytek") })
                    FilterChip(selected = overshootPolicyIndex == 2, onClick = { overshootPolicyIndex = 2 }, label = { Text("Povolit přesah") })
                }
            }
        }
    )
}
