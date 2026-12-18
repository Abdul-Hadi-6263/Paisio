package com.paisatrack.app.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.paisatrack.app.R
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

private val PaisioCream = Color(0xFFFAF6EE)
private val PaisioGold = Color(0xFFEAB308)
private val SmoothOut = CubicBezierEasing(0.16f, 1f, 0.3f, 1f)

/**
 * Reusable exact approved Paisio Wallet-P logo mark.
 */
@Composable
fun PaisioWalletMark(modifier: Modifier = Modifier) {
    Image(
        painter = painterResource(id = R.drawable.paisio_wallet),
        contentDescription = "Paisio logo",
        contentScale = ContentScale.Fit,
        modifier = modifier
    )
}

/**
 * High-quality, slow, choreographed loading screen using the exact approved
 * Paisio logo artwork split into 4 pixel-identical layers:
 * 1) Exact Wallet-P mark settles in smoothly
 * 2) Exact "Paisıo" wordmark rolls out horizontally from behind the wallet
 * 3) Exact gold coin drops gracefully onto the second "i" with a damped bounce and ripple
 * 4) Exact blue dot pops in flush with the baseline after "o"
 */
@Composable
fun PaisioSplashScreen(onFinished: () -> Unit) {
    val logoAlpha = remember { Animatable(0f) }
    val logoScale = remember { Animatable(0.86f) }
    val revealProgress = remember { Animatable(0f) }
    val coinProgress = remember { Animatable(0f) }
    val rippleProgress = remember { Animatable(0f) }
    val dotScale = remember { Animatable(0f) }
    val screenAlpha = remember { Animatable(1f) }

    LaunchedEffect(Unit) {
        // Phase 1: Calm wallet settle-in (0.72s)
        launch { logoAlpha.animateTo(1f, tween(560, easing = SmoothOut)) }
        launch { logoScale.animateTo(1f, tween(720, easing = SmoothOut)) }

        // Phase 2: Smooth wordmark roll-out (0.98s)
        delay(420)
        revealProgress.animateTo(1f, tween(980, easing = SmoothOut))

        // Phase 3: Slow graceful coin drop with damped bounce (0.95s)
        delay(120)
        coinProgress.animateTo(1f, tween(950, easing = FastOutSlowInEasing))
        launch { rippleProgress.animateTo(1f, tween(620, easing = SmoothOut)) }

        // Phase 4: Blue dot pop (0.45s)
        delay(80)
        dotScale.animateTo(1f, tween(450, easing = SmoothOut))

        // Hold final lockup calmly, then fade smoothly into the app
        delay(950)
        screenAlpha.animateTo(0f, tween(420, easing = FastOutSlowInEasing))
        onFinished()
    }

    // Exact pixel reference frame from paisio_wallet_p_wordmark_final (900 x 289)
    val refW = 900f
    val refH = 289f

    Box(
        modifier = Modifier
            .fillMaxSize()
            .alpha(screenAlpha.value)
            .background(PaisioCream),
        contentAlignment = Alignment.Center
    ) {
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 28.dp)
                .aspectRatio(refW / refH)
        ) {
            val wPx = constraints.maxWidth.toFloat()
            val hPx = constraints.maxHeight.toFloat()
            val sx = maxWidth / refW
            val sy = maxHeight / refH

            // 1. Wallet-P layer (x=2, y=2, w=236, h=285)
            Image(
                painter = painterResource(id = R.drawable.paisio_wallet),
                contentDescription = "Paisio Wallet",
                contentScale = ContentScale.Fit,
                modifier = Modifier
                    .offset(x = sx * 2f, y = sy * 2f)
                    .width(sx * 236f)
                    .height(sy * 285f)
                    .scale(logoScale.value)
                    .alpha(logoAlpha.value)
            )

            // 2. Dotless "Paisıo" wordmark (x=294, y=64, w=556, h=166) with smooth left-to-right clip reveal
            val slideX = (-24f * (1f - revealProgress.value) * (wPx / refW)).roundToInt()
            Box(
                modifier = Modifier
                    .offset(x = sx * 294f, y = sy * 64f)
                    .width(sx * 556f)
                    .height(sy * 166f)
                    .drawWithContent {
                        clipRect(right = size.width * revealProgress.value) {
                            this@drawWithContent.drawContent()
                        }
                    }
            ) {
                Image(
                    painter = painterResource(id = R.drawable.paisio_wordmark_dotless),
                    contentDescription = "Paisio",
                    contentScale = ContentScale.Fit,
                    modifier = Modifier
                        .fillMaxSize()
                        .offset { IntOffset(slideX, 0) }
                        .alpha((revealProgress.value * 3f).coerceIn(0f, 1f))
                )
            }

            // 3. Landing ripple ring under the exact coin center
            if (rippleProgress.value > 0f && rippleProgress.value < 1f) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val cx = ((674f + 30f) / refW) * wPx
                    val cy = ((52f + 29f) / refH) * hPx
                    val rr = (22f + 40f * rippleProgress.value) * (wPx / refW)
                    drawCircle(
                        color = PaisioGold.copy(alpha = (1f - rippleProgress.value) * 0.48f),
                        radius = rr,
                        center = Offset(cx, cy),
                        style = Stroke(width = 4f * (wPx / refW))
                    )
                }
            }

            // 4. Exact Gold Coin (x=674, y=52, w=60, h=58) dropping with damped micro-bounce
            if (coinProgress.value > 0f) {
                val t = coinProgress.value
                val bouncePx = when {
                    t < 0.62f -> {
                        val u = t / 0.62f
                        -125f * (1f - u * u)
                    }
                    t < 0.80f -> {
                        val u = (t - 0.62f) / 0.18f
                        -22f * (4f * u * (1f - u))
                    }
                    t < 0.92f -> {
                        val u = (t - 0.80f) / 0.12f
                        -6f * (4f * u * (1f - u))
                    }
                    else -> 0f
                }
                val coinAlpha = (t * 4.5f).coerceIn(0f, 1f)
                Image(
                    painter = painterResource(id = R.drawable.paisio_coin),
                    contentDescription = null,
                    contentScale = ContentScale.Fit,
                    modifier = Modifier
                        .offset(x = sx * 674f, y = sy * 52f)
                        .offset { IntOffset(0, (bouncePx * (hPx / refH)).roundToInt()) }
                        .width(sx * 60f)
                        .height(sy * 58f)
                        .alpha(coinAlpha)
                )
            }

            // 5. Exact Blue Period Dot (x=849, y=182, w=48, h=48)
            Image(
                painter = painterResource(id = R.drawable.paisio_blue_dot),
                contentDescription = null,
                contentScale = ContentScale.Fit,
                modifier = Modifier
                    .offset(x = sx * 849f, y = sy * 182f)
                    .width(sx * 48f)
                    .height(sy * 48f)
                    .scale(dotScale.value)
            )
        }
    }
}
