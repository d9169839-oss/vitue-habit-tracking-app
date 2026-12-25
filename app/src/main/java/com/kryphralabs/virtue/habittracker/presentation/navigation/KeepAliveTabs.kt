package com.kryphralabs.virtue.habittracker.presentation.navigation

import androidx.compose.ui.platform.LocalContext
import android.content.res.Configuration
import android.content.Context
import android.content.ComponentCallbacks2
import android.app.ActivityManager
import android.os.Looper
import android.os.MessageQueue
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.layout
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.LifecycleRegistry
import androidx.lifecycle.compose.LocalLifecycleOwner
import kotlin.coroutines.resume
import kotlinx.coroutines.delay
import kotlinx.coroutines.suspendCancellableCoroutine

private const val PRELOAD_START_MILLIS = 900L
private const val PRELOAD_GAP_MILLIS = 250L
private const val FADE_MILLIS = 160

/**
 * Shows one tab at a time and keeps the others composed, so going back to a tab only has to draw it
 * instead of building the whole screen again. Hidden tabs are paused: their lifecycle stays below
 * STARTED, which stops their data collection and their back handlers.
 *
 * @param canPreload once true, the remaining tabs are built one by one while the app is idle, so
 * the first visit is quick too.
 * @param resetKey when this changes, hidden tabs are dropped together with whatever they had open.
 */
@Composable
fun <T : Any> KeepAliveTabs(
    selected: T,
    tabs: List<T>,
    canPreload: Boolean,
    resetKey: Any?,
    modifier: Modifier = Modifier,
    content: @Composable (tab: T, isShown: Boolean) -> Unit
) {
    val currentSelected by rememberUpdatedState(selected)
    val composed = remember { mutableStateListOf(selected) }
    var lastShown by remember { mutableStateOf(selected) }
    // A tab that is already built shows in the same frame as the tap.
    val shown = if (selected in composed) selected else lastShown
    SideEffect { lastShown = shown }

    LaunchedEffect(selected) {
        if (selected !in composed) {
            // Let the navigation bar highlight the new tab before the work of building it starts.
            withFrameNanos { }
            composed += selected
        }
    }
    LaunchedEffect(resetKey) {
        // The caller may switch tabs for the same reason, so look at the selection one frame later.
        withFrameNanos { }
        composed.removeAll { it != currentSelected }
    }
    // When the phone runs short of memory in the background, only the tab on screen is kept. The
    // others are built again when they are opened.
    val context = LocalContext.current
    DisposableEffect(context) {
        val callbacks = object : ComponentCallbacks2 {
            override fun onTrimMemory(level: Int) {
                if (level >= ComponentCallbacks2.TRIM_MEMORY_BACKGROUND) composed.removeAll { it != currentSelected }
            }
            override fun onConfigurationChanged(newConfig: Configuration) = Unit
            @Deprecated("Replaced by onTrimMemory")
            override fun onLowMemory() { composed.removeAll { it != currentSelected } }
        }
        context.registerComponentCallbacks(callbacks)
        onDispose { context.unregisterComponentCallbacks(callbacks) }
    }
    LaunchedEffect(canPreload, resetKey) {
        if (!canPreload || context.isLowOnMemory()) return@LaunchedEffect
        delay(PRELOAD_START_MILLIS)
        tabs.forEach { tab ->
            if (tab !in composed) {
                awaitMainThreadIdle()
                if (tab !in composed) composed += tab
                delay(PRELOAD_GAP_MILLIS)
            }
        }
    }

    Box(modifier) {
        tabs.forEach { tab ->
            if (tab in composed) {
                key(tab) { TabSlot(isShown = tab == shown) { content(tab, tab == shown) } }
            }
        }
    }
}

@Composable
private fun TabSlot(isShown: Boolean, content: @Composable () -> Unit) {
    val alpha by animateFloatAsState(
        targetValue = if (isShown) 1f else 0f,
        animationSpec = if (isShown) tween(FADE_MILLIS) else snap(),
        label = "tabFade"
    )
    Box(
        Modifier
            .fillMaxSize()
            .layout { measurable, constraints ->
                val placeable = measurable.measure(constraints)
                // A hidden tab is measured, so its lists are ready, but not placed: it is not drawn,
                // cannot be touched and is skipped by TalkBack.
                layout(placeable.width, placeable.height) {
                    if (isShown) placeable.placeWithLayer(0, 0) { this.alpha = alpha }
                }
            }
    ) {
        CompositionLocalProvider(LocalLifecycleOwner provides rememberTabLifecycleOwner(isShown), content = content)
    }
}

/** Follows the surrounding lifecycle while the tab is shown, and stops at CREATED while it is hidden. */
@Composable
private fun rememberTabLifecycleOwner(isShown: Boolean): LifecycleOwner {
    val parent = LocalLifecycleOwner.current.lifecycle
    val owner = remember(parent) { TabLifecycleOwner() }
    DisposableEffect(owner, isShown) {
        val limit = if (isShown) Lifecycle.State.RESUMED else Lifecycle.State.CREATED
        fun sync() { owner.registry.currentState = minOf(parent.currentState, limit) }
        val observer = LifecycleEventObserver { _, _ -> sync() }
        parent.addObserver(observer)
        sync()
        onDispose { parent.removeObserver(observer) }
    }
    return owner
}

private class TabLifecycleOwner : LifecycleOwner {
    val registry = LifecycleRegistry(this)
    override val lifecycle: Lifecycle get() = registry
}

/** Phones sold with little memory open each tab when it is needed instead of ahead of time. */
private fun Context.isLowOnMemory(): Boolean =
    getSystemService(ActivityManager::class.java)?.isLowRamDevice == true

private suspend fun awaitMainThreadIdle() = suspendCancellableCoroutine { continuation ->
    val queue = Looper.myQueue()
    val handler = MessageQueue.IdleHandler {
        if (continuation.isActive) continuation.resume(Unit)
        false
    }
    queue.addIdleHandler(handler)
    continuation.invokeOnCancellation { queue.removeIdleHandler(handler) }
}
