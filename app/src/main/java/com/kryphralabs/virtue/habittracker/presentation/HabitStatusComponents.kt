package com.kryphralabs.virtue.habittracker.presentation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.DirectionsRun
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.filled.FaceRetouchingNatural
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.SelfImprovement
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import com.kryphralabs.virtue.habittracker.presentation.theme.VirtueLuxury

/**
 * Shared semantic icon + quiet-luxury mineral/metallic accent mapping for habit titles.
 * Automatically adapts between Evergreen Sanctuary (Dark) and Sunlit Alabaster (Light).
 */
@Composable
@ReadOnlyComposable
fun habitVisualForTitle(title: String): Pair<ImageVector, Color> = when {
    title.contains("skin", true) || title.contains("groom", true) || title.contains("spf", true) || title.contains("face", true) ->
        Icons.Filled.FaceRetouchingNatural to VirtueLuxury.SandAccent
    title.contains("workout", true) || title.contains("exercise", true) || title.contains("gym", true) || title.contains("lift", true) ->
        Icons.Filled.FitnessCenter to VirtueLuxury.Hearth
    title.contains("read", true) || title.contains("book", true) || title.contains("study", true) || title.contains("journal", true) ->
        Icons.AutoMirrored.Filled.MenuBook to VirtueLuxury.HearthGlow
    title.contains("water", true) || title.contains("drink", true) || title.contains("hydrat", true) ->
        Icons.Filled.WaterDrop to VirtueLuxury.SlateAccent
    title.contains("meditat", true) || title.contains("mind", true) || title.contains("yoga", true) || title.contains("sleep", true) ->
        Icons.Filled.SelfImprovement to VirtueLuxury.BotanicalSage
    title.contains("code", true) || title.contains("kotlin", true) || title.contains("dev", true) || title.contains("focus", true) ->
        Icons.Filled.Code to VirtueLuxury.SandAccent
    title.contains("walk", true) || title.contains("run", true) || title.contains("step", true) ->
        Icons.AutoMirrored.Filled.DirectionsRun to VirtueLuxury.SageRunAccent
    else ->
        Icons.Filled.Star to VirtueLuxury.Hearth
}
