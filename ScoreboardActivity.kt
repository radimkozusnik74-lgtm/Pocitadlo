package cz.user.biljart

import android.app.Presentation
import android.content.Context
import android.os.Bundle
import android.view.Display
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

class ScoreboardActivity : ComponentActivity() {
    private val vm: MatchViewModel by viewModels()
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { MaterialTheme { Scoreboard(vm) } }
    }
}

@Composable
fun Scoreboard(vm: MatchViewModel) {
    val s by vm.state
    Column(Modifier.fillMaxSize().padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(24.dp)) {
        Text("Scoreboard", style = MaterialTheme.typography.headlineLarge, fontWeight = FontWeight.Bold)
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
            s.teams.forEach { t ->
                val total = s.players.filter { it.teamId == t.id }.sumOf { it.points }
                ElevatedCard(Modifier.weight(1f)) {
                    Column(Modifier.padding(16.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(t.name, style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
                        Text("$total / ${t.target}", style = MaterialTheme.typography.displaySmall)
                    }
                }
            }
        }
    }
}

class ScoreboardPresentation(ctx: Context, display: Display) : Presentation(ctx, display) {
    private val vm: MatchViewModel by lazy { MatchViewModel() }
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(androidx.compose.ui.platform.ComposeView(context).apply {
            setContent { MaterialTheme { Scoreboard(vm) } }
        })
    }
}
