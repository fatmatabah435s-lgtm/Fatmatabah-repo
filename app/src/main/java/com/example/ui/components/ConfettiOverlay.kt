package com.example.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.rotate
import com.example.ui.theme.CelebrationCoral
import com.example.ui.theme.CelebrationEmerald
import com.example.ui.theme.CelebrationGold
import com.example.ui.theme.CelebrationSky
import com.example.ui.theme.CelebrationViolet
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

private data class ConfettiParticle(
  val startXFraction: Float,
  val startYFraction: Float,
  val velocityX: Float,
  val velocityY: Float,
  val sizeDp: Float,
  val rotationSpeed: Float,
  val initialRotation: Float,
  val color: Color,
  val isCircle: Boolean,
  val swayFrequency: Float,
  val swayAmplitude: Float,
)

private val confettiColors =
  listOf(
    CelebrationGold,
    CelebrationEmerald,
    CelebrationCoral,
    CelebrationSky,
    CelebrationViolet,
  )

@Composable
fun ConfettiOverlay(triggerId: Long, modifier: Modifier = Modifier) {
  var activeTrigger by remember { mutableStateOf(0L) }
  val progress = remember { Animatable(0f) }

  val particles =
    remember(triggerId) {
      if (triggerId <= 0L) {
        emptyList()
      } else {
        val random = Random(triggerId)
        List(44) { index ->
          val angle = -Math.PI / 2.0 + (random.nextDouble(-0.95, 0.95))
          val speed = random.nextFloat() * 0.55f + 0.35f
          ConfettiParticle(
            startXFraction = 0.25f + random.nextFloat() * 0.50f,
            startYFraction = 0.24f + random.nextFloat() * 0.10f,
            velocityX = (cos(angle) * speed * 1.4).toFloat(),
            velocityY = (sin(angle) * speed * 1.1).toFloat(),
            sizeDp = 6f + random.nextFloat() * 6f,
            rotationSpeed = (random.nextFloat() - 0.5f) * 540f,
            initialRotation = random.nextFloat() * 360f,
            color = confettiColors[index % confettiColors.size],
            isCircle = index % 3 == 0,
            swayFrequency = 3f + random.nextFloat() * 4f,
            swayAmplitude = 14f + random.nextFloat() * 20f,
          )
        }
      }
    }

  LaunchedEffect(triggerId) {
    if (triggerId > 0L) {
      activeTrigger = triggerId
      progress.snapTo(0f)
      progress.animateTo(
        targetValue = 1f,
        animationSpec = tween(durationMillis = 2200, easing = LinearEasing),
      )
      activeTrigger = 0L
    }
  }

  if (activeTrigger > 0L && particles.isNotEmpty()) {
    val t = progress.value
    val alpha = if (t < 0.72f) 1f else (1f - (t - 0.72f) / 0.28f).coerceIn(0f, 1f)

    Canvas(modifier = modifier.fillMaxSize()) {
      val width = size.width
      val height = size.height
      val gravity = height * 1.15f

      particles.forEach { particle ->
        val px =
          particle.startXFraction * width +
            particle.velocityX * width * t +
            sin(t * particle.swayFrequency * Math.PI.toFloat()) * particle.swayAmplitude
        val py =
          particle.startYFraction * height +
            particle.velocityY * height * t +
            0.5f * gravity * t * t

        if (py <= height + 40f) {
          val particleSizePx = particle.sizeDp * density
          val drawColor = particle.color.copy(alpha = alpha)
          if (particle.isCircle) {
            drawCircle(
              color = drawColor,
              radius = particleSizePx * 0.45f,
              center = Offset(px, py),
            )
          } else {
            val angle = particle.initialRotation + particle.rotationSpeed * t
            rotate(degrees = angle, pivot = Offset(px, py)) {
              drawRect(
                color = drawColor,
                topLeft = Offset(px - particleSizePx * 0.5f, py - particleSizePx * 0.3f),
                size = Size(particleSizePx, particleSizePx * 0.6f),
              )
            }
          }
        }
      }
    }
  }
}
