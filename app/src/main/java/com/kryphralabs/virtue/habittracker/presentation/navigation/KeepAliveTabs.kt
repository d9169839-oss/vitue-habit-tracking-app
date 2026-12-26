package com.kryphralabs.virtue.habittracker.presentation.navigation

import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.layout.SubcomposeLayoutState
import androidx.compose.ui.layout.SubcomposeLayout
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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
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

private const val PRELOAD_START_MILLIS = 300L
private const val FADE_MILLIS = 160

/** How much of a frame may go into building a tab: little while it is a guess, more once it is wanted. */
private const val PRELOAD_SLICE_NANOS = 5_000_000L
private const val WANTED_SLICE_NANOS = 40_000_000L

/**
 * Shows one tab at a time and keeps the others composed, so going back to a tab only has to draw it
 * instead of building the whole screen again. Hidden tabs are paused: their lifecycle stays below
 * STARTED, which stops their data collection and their back handlers.
 *
 * Tabs that are not built yet are built in small slices between frames, so the app keeps answering
 * taps. A tap on a tab leaves the old one at once and moves the new one to the front of the queue.
 *
 * @param canPreload once true, the remaining tabs are built ahead of time.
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
    val currentContent by rememberUpdatedState(content)
    val composed = remember { mutableStateListOf(selected) }
    val layoutState = remember { SubcomposeLayoutState() }
    // The same lambda every time, so a tab built ahead of time is used as it is.
    val slots = remember(tabs) {
        tabs.associateWith<T, @Composable () -> Unit> { tab ->
            { TabSlot(isShown = tab == currentSelected) { currentContent(tab, tab == currentSelected) } }
        }
    }
    val builder = remember { TabBuilder<T>(layoutState) }
    DisposableEffect(builder) { onDispose { builder.cancel() } }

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
    LaunchedEffect(selected, canPreload, resetKey) {
        suspend fun build(tab: T) {
            if (tab in composed) return
            builder.build(tab, slots.getValue(tab)) { tab == currentSelected }
            composed += tab
        }
        withFrameNanos { }
        build(selected)
        if (!canPreload || context.isLowOnMemory()) return@LaunchedEffect
        delay(PRELOAD_START_MILLIS)
        tabs.forEach { build(it) }
    }

    SubcomposeLayout(layoutState, modifier) { constraints ->
        builder.constraints = constraints
        // A tab that is still being built is left alone: composing it here would do all of it at once.
        val placeables = composed.flatMap { tab -> subcompose(tab, slots.getValue(tab)).map { it.measure(constraints) } }
        layout(constraints.maxWidth, constraints.maxHeight) { placeables.forEach { it.place(0, 0) } }
    }
}

/** Builds one tab at a time. Work on a tab continues where it stopped if that tab is asked for again. */
private class TabBuilder<T : Any>(private val layoutState: SubcomposeLayoutState) {
    var constraints: Constraints? = null
    private var tab: T? = null
    private var pending: SubcomposeLayoutState.PausedPrecomposition? = null

    suspend fun build(tab: T, content: @Composable () -> Unit, isWanted: () -> Boolean) {
        if (this.tab != tab) cancel()
        val work = pending ?: layoutState.createPausedPrecomposition(tab, content).also {
            pending = it
            this.tab = tab
        }
        while (!work.isComplete) {
            if (!isWanted()) awaitMainThreadIdle()
            val deadline = System.nanoTime() + if (isWanted()) WANTED_SLICE_NANOS else PRELOAD_SLICE_NANOS
            work.resume { System.nanoTime() > deadline }
            withFrameNanos { }
        }
        val handle = work.apply()
        pending = null
        this.tab = null
        if (!isWanted()) awaitMainThreadIdle()
        constraints?.let { size -> repeat(handle.placeablesCount) { handle.premeasure(it, size) } }
    }

    fun cancel() {
        pending?.cancel()
        pending = null
        tab = null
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
