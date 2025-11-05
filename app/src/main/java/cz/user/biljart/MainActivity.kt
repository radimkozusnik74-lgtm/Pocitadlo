package cz.user.biljart

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

class MainActivity : ComponentActivity() {
    private val vm: MatchViewModel by viewModels()
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { MaterialTheme { App(vm) } }
    }
}

@Composable
fun App(vm: MatchViewModel) {
    val s by vm.state
    val ctx = LocalContext.current
    var showSettings by remember { mutableStateOf(true) }

    if (showSettings) {
        SettingsSheet(
            onApply = { vm.applySettings(it); showSettings = false }
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("Biljart – ${s.discipline}", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)

        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            s.teams.forEach { team ->
                val total = s.players.filter { it.teamId == team.id }.sumOf { it.points }
                ElevatedCard(modifier = Modifier.weight(1f)) {
                    Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(team.name, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                        Text("Body: $total / ${team.target}")
                    }
                }
            }
        }

        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            s.players.forEach { p -> PlayerCard(p, s) }
        }

        TurnTimer(turnSeconds = s.turnSeconds, running = s.turnStart != null)

        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(onClick = { vm.addPoints(1) }, enabled = !s.isFinished, modifier = Modifier.weight(1f)) { Text("+1 bod") }
            Button(onClick = { vm.addPoints(5) }, enabled = !s.isFinished, modifier = Modifier.weight(1f)) { Text("+5") }
            Button(onClick = { vm.endInning() }, enabled = !s.isFinished, modifier = Modifier.weight(1f)) { Text("Konec náběhu") }
        }

        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedButton(onClick = { vm.addPoints(-1) }, modifier = Modifier.weight(1f)) { Text("-1 (upsat)") }
            OutlinedButton(onClick = { vm.undo() }, modifier = Modifier.weight(1f)) { Text("Zpět") }
            OutlinedButton(onClick = { vm.resetKeepRoster() }, modifier = Modifier.weight(1f)) { Text("Reset partie") }
        }

        OutlinedButton(onClick = { vm.shareCsv(ctx) }, modifier = Modifier.fillMaxWidth()) { Text("Sdílet CSV") }

        InningTable(s)

        if (s.isFinished) {
            AssistiveChip(onClick = {}, label = { Text("Konec partie – dosažen cíl týmu") })
        }
    }
}

@Composable
fun PlayerCard(p: Player, s: MatchState) {
    val gd = if (p.innings > 0) p.points.toDouble() / p.innings else 0.0
    val isActive = s.activePlayerId == p.id
    ElevatedCard(modifier = Modifier.fillMaxWidth()) {
        Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(p.name + " (" + s.teams.first { it.id == p.teamId }.name + ")", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
            Text("Body: ${p.points} / ${p.target}")
            Text("HS: ${p.highestRun}  •  GD: ${String.format("%.2f", gd)}")
            if (isActive) AssistiveChip(onClick = {}, label = { Text("Na tahu") })
        }
    }
}

@Composable
fun TurnTimer(turnSeconds: Long, running: Boolean) {
    val mm = turnSeconds / 60
    val ss = turnSeconds % 60
    val text = String.format("%02d:%02d", mm, ss)
    FilledTonalButton(onClick = {}, enabled = false, modifier = Modifier.fillMaxWidth()) {
        Text(if (running) "Čas tahu: $text" else "Čas tahu: 00:00")
    }
}

@Composable
fun InningTable(s: MatchState) {
    ElevatedCard(modifier = Modifier.fillMaxWidth()) {
        Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("Náběhy", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("#"); Text("Střelec"); Text("Body")
            }
            s.innings.forEach { i ->
                val name = i.scorerPlayerId?.let { pid -> s.players.first { it.id == pid }.name } ?: "—"
                val pts = i.pointsByPlayer.values.firstOrNull() ?: 0
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text(i.number.toString()); Text(name); Text(pts.toString())
                }
            }
        }
    }
}
