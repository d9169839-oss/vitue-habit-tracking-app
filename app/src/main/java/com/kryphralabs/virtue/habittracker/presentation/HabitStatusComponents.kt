package com.kryphralabs.virtue.habittracker.presentation

import androidx.compose.material.icons.outlined.Spa
import androidx.compose.material.icons.outlined.Restaurant
import androidx.compose.material.icons.outlined.Call
import androidx.compose.material.icons.outlined.CleaningServices
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Bedtime
import androidx.compose.material.icons.outlined.CenterFocusStrong
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.WbSunny
import androidx.compose.material.icons.automirrored.filled.DirectionsRun
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.FaceRetouchingNatural
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.SelfImprovement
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
    title.contains("daylight", true) || title.contains("sunlight", true) || title.contains("outside", true) ->
        Icons.Outlined.WbSunny to VirtueLuxury.SandAccent
    title.contains("lights", true) || title.contains("phone", true) || title.contains("screen", true) || title.contains("bed", true) ->
        Icons.Outlined.Bedtime to VirtueLuxury.SlateAccent
    title.contains("squat", true) || title.contains("push-up", true) || title.contains("push up", true) ->
        Icons.Filled.FitnessCenter to VirtueLuxury.Hearth
    title.contains("breath", true) || title.contains("stretch", true) ->
        Icons.Filled.SelfImprovement to VirtueLuxury.BotanicalSage
    title.contains("write", true) || title.contains("one line", true) || title.contains("task", true) ->
        Icons.Outlined.Edit to VirtueLuxury.SandAccent
    title.contains("moisturis", true) || title.contains("moisturiz", true) || title.contains("skin", true) || title.contains("groom", true) || title.contains("spf", true) || title.contains("face", true) ->
        Icons.Filled.FaceRetouchingNatural to VirtueLuxury.SandAccent
    title.contains("workout", true) || title.contains("exercise", true) || title.contains("gym", true) || title.contains("lift", true) ->
        Icons.Filled.FitnessCenter to VirtueLuxury.Hearth
    title.contains("read", true) || title.contains("book", true) || title.contains("study", true) || title.contains("journal", true) ->
        Icons.AutoMirrored.Filled.MenuBook to VirtueLuxury.HearthGlow
    title.contains("water", true) || title.contains("drink", true) || title.contains("hydrat", true) ->
        Icons.Filled.WaterDrop to VirtueLuxury.SlateAccent
    title.contains("meditat", true) || title.contains("mind", true) || title.contains("yoga", true) || title.contains("sleep", true) ->
        Icons.Filled.SelfImprovement to VirtueLuxury.BotanicalSage
    title.contains("focus", true) || title.contains("notifications", true) || title.contains("study", true) || title.contains("code", true) ->
        Icons.Outlined.CenterFocusStrong to VirtueLuxury.SandAccent
    title.contains("walk", true) || title.contains("run", true) || title.contains("step", true) ->
        Icons.AutoMirrored.Filled.DirectionsRun to VirtueLuxury.SageRunAccent
    title.contains("tidy", true) || title.contains("clean", true) || title.contains("desk", true) || title.contains("clothes", true) ->
        Icons.Outlined.CleaningServices to VirtueLuxury.SandAccent
    title.contains("call", true) || title.contains("friend", true) || title.contains("family", true) ->
        Icons.Outlined.Call to VirtueLuxury.SlateAccent
    title.contains("eat", true) || title.contains("meal", true) || title.contains("protein", true) || title.contains("fruit", true) ->
        Icons.Outlined.Restaurant to VirtueLuxury.SandAccent
    else ->
        Icons.Outlined.Spa to VirtueLuxury.Hearth
}
