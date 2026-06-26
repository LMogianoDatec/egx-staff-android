package com.datec.egx.staff.feature.scanner.presentation.screen.components

import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

@Composable
fun QRTargetFrameView(
    frameSize: Dp = 260.dp,
    cornerRadius: Dp = 20.dp,
) {
    val infiniteTransition = rememberInfiniteTransition(label = "laser")
    val laserProgress by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(1100, easing = CubicBezierEasing(0.42f, 0f, 0.58f, 1f)),
            repeatMode = RepeatMode.Reverse
        ),
        label = "laserProgress"
    )

    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Canvas(Modifier.fillMaxSize()) {
            val framePx = frameSize.toPx()
            val cx = size.width / 2f
            val cy = size.height / 2f
            val frameLeft = cx - framePx / 2f
            val frameTop = cy - framePx / 2f
            val frameRect = Rect(frameLeft, frameTop, frameLeft + framePx, frameTop + framePx)
            val r = cornerRadius.toPx()

            // Dim overlay with rounded cutout
            val path = Path().apply {
                fillType = PathFillType.EvenOdd
                addRect(Rect(Offset.Zero, size))
                addRoundRect(RoundRect(frameRect, CornerRadius(r)))
            }
            drawPath(path, Color.Black.copy(alpha = 0.5f))

            // Laser — clipped to rounded frame, replicating Swift behavior
            val laserMargin = 24.dp.toPx()
            val laserPadding = 20.dp.toPx()
            val laserHeight = 2.dp.toPx()
            val laserY = frameTop + laserMargin + (framePx - laserMargin * 2) * laserProgress
            val laserLeft = frameLeft + laserPadding
            val laserWidth = framePx - laserPadding * 2

            clipPath(Path().apply { addRoundRect(RoundRect(frameRect, CornerRadius(r))) }) {
                drawRect(
                    brush = Brush.horizontalGradient(
                        colors = listOf(Color.Transparent, Color.White.copy(alpha = 0.9f), Color.Transparent),
                        startX = laserLeft,
                        endX = laserLeft + laserWidth
                    ),
                    topLeft = Offset(laserLeft, laserY - laserHeight / 2f),
                    size = Size(laserWidth, laserHeight)
                )
            }
        }

        // Frame outline + corner brackets
        Canvas(Modifier.size(frameSize)) {
            val arm = size.width * 0.20f
            val r = cornerRadius.toPx()
            val w = size.width
            val h = size.height

            // Subtle full-frame outline
            drawRoundRect(
                color = Color.White.copy(alpha = 0.25f),
                size = Size(w, h),
                cornerRadius = CornerRadius(r),
                style = Stroke(1.dp.toPx())
            )

            // Corner brackets
            val bracketStroke = Stroke(3.5.dp.toPx(), cap = StrokeCap.Round)
            val white = Color.White

            val tl = Path().apply {
                moveTo(arm, 0f)
                lineTo(r, 0f)
                arcTo(Rect(0f, 0f, r * 2, r * 2), 270f, -90f, false)
                lineTo(0f, arm)
            }
            drawPath(tl, white, style = bracketStroke)

            val tr = Path().apply {
                moveTo(w - arm, 0f)
                lineTo(w - r, 0f)
                arcTo(Rect(w - r * 2, 0f, w, r * 2), 270f, 90f, false)
                lineTo(w, arm)
            }
            drawPath(tr, white, style = bracketStroke)

            val bl = Path().apply {
                moveTo(0f, h - arm)
                lineTo(0f, h - r)
                arcTo(Rect(0f, h - r * 2, r * 2, h), 180f, -90f, false)
                lineTo(arm, h)
            }
            drawPath(bl, white, style = bracketStroke)

            val br = Path().apply {
                moveTo(w, h - arm)
                lineTo(w, h - r)
                arcTo(Rect(w - r * 2, h - r * 2, w, h), 0f, 90f, false)
                lineTo(w - arm, h)
            }
            drawPath(br, white, style = bracketStroke)
        }
    }
}
