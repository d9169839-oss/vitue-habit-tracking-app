package com.kryphralabs.virtue.habittracker

import android.view.Gravity
import android.view.ViewGroup.LayoutParams.MATCH_PARENT
import android.widget.FrameLayout
import android.widget.ImageView
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.Composable
import androidx.core.content.ContextCompat
import androidx.core.view.doOnPreDraw
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeoutOrNull

private const val LOGO_SIZE_DP = 288
private const val FADE_MILLIS = 150L

/**
 * Android shows an empty screen instead of the logo when an app opens from a notification, and does
 * not let the app change that. So the logo is drawn here, as a plain view that appears long before
 * the real screen can, and stays on top until [isReady] or [limitMillis].
 */
internal fun ComponentActivity.setContentBehindLogo(
    isReady: Flow<Boolean>,
    limitMillis: Long,
    content: @Composable () -> Unit
) {
    val size = (LOGO_SIZE_DP * resources.displayMetrics.density).toInt()
    val logo = FrameLayout(this).apply {
        setBackgroundColor(ContextCompat.getColor(context, R.color.splash_background))
        addView(
            ImageView(context).apply { setImageResource(R.drawable.ic_splash_logo) },
            FrameLayout.LayoutParams(size, size, Gravity.CENTER)
        )
    }
    val fullScreen = FrameLayout.LayoutParams(MATCH_PARENT, MATCH_PARENT)
    setContentView(logo, fullScreen)
    logo.doOnPreDraw {
        // Building the real screen starts once the logo is on its way to the display.
        logo.post {
            if (isDestroyed) return@post
            (logo.parent as? FrameLayout)?.removeView(logo)
            setContent(content = content)
            addContentView(logo, fullScreen)
            lifecycleScope.launch {
                withTimeoutOrNull(limitMillis) { isReady.first { it } }
                logo.animate().alpha(0f).setDuration(FADE_MILLIS).withEndAction {
                    (logo.parent as? FrameLayout)?.removeView(logo)
                }
            }
        }
    }
}
