
package com.example.watertracker.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material.icons.filled.Undo
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.watertracker.ui.components.*
import com.example.watertracker.viewmodel.WaterViewModel
import androidx.compose.foundation.Image
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import com.example.watertracker.R

@Composable
fun TodayScreen(
    viewModel: WaterViewModel
) {
    val todayEntries by viewModel.todayEntries.collectAsState()
    val dailyGoal by viewModel.dailyGoal.collectAsState()
    val glassSizes by viewModel.glassSizes.collectAsState()

    val consumed = todayEntries.sumOf { it.amount }

    val progress = (consumed.toFloat() / dailyGoal)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        ScreenTitle(
            title = "Dzisiaj",
            subtitle = "Zadbaj o odpowiednie nawodnienie"
        )

        WaterCard {
            Text(
                "Twoje dzisiejsze spożycie",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onBackground
            )

            Spacer(Modifier.height(24.dp))

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(190.dp),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(
                    progress = { progress.coerceIn(0f, 1f) },
                    modifier = Modifier.size(165.dp),
                    strokeWidth = 13.dp,
                    color = MaterialTheme.colorScheme.primary,
                    trackColor = MaterialTheme.colorScheme.surfaceVariant
                )

                Column(
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(
                        Icons.Default.WaterDrop,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(28.dp)
                    )

                    Text(
                        "$consumed ml",
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.onBackground
                    )

                    Text(
                        "z $dailyGoal ml",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Text(
                "Pozostało ${maxOf(dailyGoal - consumed, 0)} ml do celu",
                modifier = Modifier.align(Alignment.CenterHorizontally),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                style = MaterialTheme.typography.bodyMedium
            )
        }

        Column(
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                "Dodaj wodę",
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onBackground
            )

            data class GlassOption(
                val iconRes: Int,
                val iconHeight: androidx.compose.ui.unit.Dp,
                val description: String,
                val amount: Int
            )

            val glasses = listOf(
                GlassOption(R.drawable.szklanka_mala, 44.dp, "Mała szklanka", glassSizes.small),
                GlassOption(R.drawable.szklanka_srednia, 58.dp, "Średnia szklanka", glassSizes.medium),
                GlassOption(R.drawable.szklanka_duza, 74.dp, "Duża szklanka", glassSizes.large)
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                glasses.forEach { glass ->
                    FilledTonalButton(
                        onClick = { viewModel.addWater(glass.amount) },
                        modifier = Modifier
                            .weight(1f)
                            .height(130.dp)
                            .semantics { contentDescription = "${glass.description}, ${glass.amount} ml" },
                        shape = RoundedCornerShape(14.dp),
                        contentPadding = PaddingValues(8.dp)
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Image(
                                painter = painterResource(glass.iconRes),
                                contentDescription = null,
                                modifier = Modifier.height(glass.iconHeight)
                            )

                            Spacer(Modifier.height(4.dp))

                            Text(
                                text = "${glass.amount} ml",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSecondaryContainer
                            )
                        }
                    }
                }
            }

            OutlinedButton(
                onClick = {
                    viewModel.undoLastEntry()
                },
                enabled = todayEntries.isNotEmpty(),
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp)
            ) {
                Icon(
                    Icons.Default.Undo,
                    contentDescription = null
                )

                Spacer(Modifier.width(8.dp))

                Text("Cofnij ostatni wpis")
            }
        }

        WaterCard {
            Text(
                "Dzisiejsze podsumowanie",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onBackground
            )

            Spacer(Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    "Realizacja celu",
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Text(
                    "${(progress * 100).toInt()}%",
                    color = MaterialTheme.colorScheme.primary,
                    style = MaterialTheme.typography.titleMedium
                )
            }

            Spacer(Modifier.height(8.dp))

            LinearProgressIndicator(
                progress = { progress.coerceIn(0f, 1f) },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(8.dp),
                color = MaterialTheme.colorScheme.primary,
                trackColor = MaterialTheme.colorScheme.surfaceVariant
            )
        }
    }
}
