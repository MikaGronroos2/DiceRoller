package com.example.myapplication

import android.media.MediaPlayer
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.ExperimentalAnimationApi
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.with
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Button
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.example.myapplication.ui.theme.GreatestDiceRollerTheme
import android.content.res.Configuration
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Checkbox
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.TextField
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            GreatestDiceRollerTheme {
                DiceRollerApp()
            }
        }
    }
}

@Composable
fun DiceRollerApp() {
    Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
        DiceWithButtonAndImage(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DiceWithButtonAndImage(modifier: Modifier = Modifier) {

    // 1.Die Options
    val dieOptions = listOf(4, 6, 8, 10, 12, 20, 100)

    // 2.States
    val previousRoll = remember { mutableIntStateOf(0) }
    val rollHistory = remember { mutableStateListOf<Int>() } // History of totals
    val lastRollDetails = remember { mutableStateListOf<Int>() } // Individual dice from the last roll
    var expandedSides by remember { mutableStateOf(false) }
    var audioCheck by remember { mutableStateOf(true)}
    var selectedDie by remember { mutableIntStateOf(dieOptions[0]) }
    var selectedAmount by remember { mutableIntStateOf(1) }

    // 3. Sound Players
    val context = LocalContext.current
    val isInPreview = LocalInspectionMode.current
    val failPlayer = remember { if (!isInPreview) MediaPlayer.create(context, R.raw.lose_sound) else null }
    val successPlayer = remember { if (!isInPreview) MediaPlayer.create(context, R.raw.win_sound) else null }

    DisposableEffect(Unit) {
        onDispose {
            failPlayer?.release()
            successPlayer?.release()
        }
    }

    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {

        Text("Yé old")
        Text("Greatest")
        Text("Roller")

        Spacer(modifier = Modifier.height(8.dp))

        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(16.dp)
        ) {
            Box(modifier = Modifier.weight(1f)) {
                ExposedDropdownMenuBox(
                    expanded = expandedSides,
                    onExpandedChange = { expandedSides = !expandedSides },
                ) {
                    TextField(
                        modifier = Modifier.menuAnchor(),
                        readOnly = true,
                        value = "$selectedDie-sided",
                        onValueChange = {},
                        label = { Text("Die Type", style = MaterialTheme.typography.labelMedium) },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expandedSides) },
                        shape = RoundedCornerShape(16.dp),
                        colors = ExposedDropdownMenuDefaults.textFieldColors(
                            focusedIndicatorColor = Color.Transparent,
                            unfocusedIndicatorColor = Color.Transparent,
                            disabledIndicatorColor = Color.Transparent
                        )
                    )
                    ExposedDropdownMenu(
                        expanded = expandedSides,
                        onDismissRequest = { expandedSides = false },
                    ) {
                        dieOptions.forEach { selectionOption ->
                            DropdownMenuItem(
                                text = { Text("$selectionOption-sided") },
                                onClick = {
                                    selectedDie = selectionOption
                                    expandedSides = false
                                },
                            )
                        }
                    }
                }
            }

            // Textfield for the amount of dice
            Box(modifier = Modifier.weight(1f)) {
                TextField(
                    value = if (selectedAmount == 0) "" else selectedAmount.toString(),
                    onValueChange = {
                        val number = it.toIntOrNull() ?: 0
                        selectedAmount = number
                    },
                    label = { Text("Number of Dice", style = MaterialTheme.typography.labelMedium) },
                    shape = RoundedCornerShape(16.dp),
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    colors = ExposedDropdownMenuDefaults.textFieldColors(
                        focusedIndicatorColor = Color.Transparent,
                        unfocusedIndicatorColor = Color.Transparent,
                        disabledIndicatorColor = Color.Transparent
                    ),
                )
            }
        }

        Row {
            Text("Rolling $selectedAmount d$selectedDie", style = MaterialTheme.typography.bodyLarge)
        }

        Row(verticalAlignment = Alignment.CenterVertically) {
            Checkbox(checked = audioCheck,  { audioCheck = it })
            Text("Enable Audio?", style = MaterialTheme.typography.bodyLarge)
        }

        Spacer(modifier = Modifier.height(16.dp))

        Row(verticalAlignment = Alignment.CenterVertically) {
            val rollInteractionSource = remember { MutableInteractionSource() }
            val isRollPressed by rollInteractionSource.collectIsPressedAsState()
            val rollScale by animateFloatAsState(if (isRollPressed) 0.9f else 1f, label = "rollScale")

            Button(
                onClick = {

                    failPlayer?.let { if (it.isPlaying) { it.pause(); it.seekTo(0) } }
                    successPlayer?.let { if (it.isPlaying) { it.pause(); it.seekTo(0) } }

                    val individualRolls = rollTheDices(selectedAmount, selectedDie)
                    val total = individualRolls.sum()

                    if (total == selectedAmount && audioCheck) {
                        failPlayer?.start()
                    } else if (total == selectedAmount * selectedDie && audioCheck) {
                        successPlayer?.start()
                    }

                    lastRollDetails.clear()
                    lastRollDetails.addAll(individualRolls)

                    // Stagger the results
                    if (previousRoll.value != 0) {
                        rollHistory.add(0, previousRoll.value)
                    }
                    previousRoll.value = total

                },
                modifier = Modifier.scale(rollScale),
                interactionSource = rollInteractionSource
            ) {
                Text(text = "Roll")
            }
            Spacer(modifier = Modifier.size(8.dp))

            val clearInteractionSource = remember { MutableInteractionSource() }
            val isClearPressed by clearInteractionSource.collectIsPressedAsState()
            val clearScale by animateFloatAsState(if (isClearPressed) 0.9f else 1f, label = "clearScale")

            Button(
                onClick = {
                    rollHistory.clear()
                    lastRollDetails.clear()
                },
                modifier = Modifier.scale(clearScale),
                interactionSource = clearInteractionSource
            ) {
                Text(text = "Clear")
            }
        }
        Spacer(modifier = Modifier.height(12.dp))
        RollResults(rollHistory = rollHistory, lastRoll = lastRollDetails)
    }
}

@OptIn(ExperimentalAnimationApi::class, ExperimentalFoundationApi::class)
@Composable
fun RollResults(rollHistory: List<Int>, lastRoll: List<Int>) {

    // Display individual dice from the last roll
    if (lastRoll.isNotEmpty()) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {

            Text("You rolled:", style = MaterialTheme.typography.titleMedium)
            Text("${lastRoll.sum()}", style = MaterialTheme.typography.titleLarge)

            Spacer(modifier = Modifier.height(12.dp))

            Text("Current Roll Details:", style = MaterialTheme.typography.titleMedium)
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.padding(vertical = 8.dp, horizontal = 8.dp)
            ) {
                itemsIndexed(lastRoll) { index, roll ->
                    Box(
                        modifier = Modifier
                            .animateItemPlacement()
                            .size(32.dp)
                            .background(
                                MaterialTheme.colorScheme.secondaryContainer,
                                shape = RoundedCornerShape(4.dp)
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        AnimatedContent(
                            targetState = roll,
                            transitionSpec = {
                                slideInVertically { height -> height } with
                                        slideOutVertically { height -> -height }
                            },
                            label = "dieRollAnimation"
                        ) { targetRoll ->
                            Text(
                                text = targetRoll.toString(),
                                color = MaterialTheme.colorScheme.onSecondaryContainer,
                                fontSize = 14.sp
                            )
                        }
                    }
                }
            }
        }
    }

    Spacer(modifier = Modifier.height(16.dp))

    // Display history of roll totals
    Text("Roll History", style = MaterialTheme.typography.titleMedium)
    LazyColumn(
        modifier = Modifier.height(100.dp)
    ) {
        items(rollHistory) { result ->
            Text(
                text = "Rolled a total of $result",
                style = MaterialTheme.typography.bodyLarge,
                modifier = Modifier
                    .animateItemPlacement()
                    .padding(4.dp)
            )
        }
    }
}

// Returns a list of individual die rolls
fun rollTheDices(numberOfDice: Int, sides: Int): List<Int> {
    val rolls = mutableListOf<Int>()
    for (i in 1..numberOfDice) {
        rolls.add((1..sides).random())
    }
    return rolls
}

@Preview(showBackground = true, uiMode = Configuration.UI_MODE_NIGHT_YES, name = "Dark Mode")
@Composable
fun DiceRollerAppPreviewDark() {
    GreatestDiceRollerTheme {
        DiceRollerApp()
    }
}
