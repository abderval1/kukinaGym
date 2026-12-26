package com.example.util

import android.graphics.Canvas
import android.graphics.DashPathEffect
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.Typeface
import android.location.Location
import com.example.data.OutdoorSession
import com.example.data.TrackPoint
import kotlin.math.cos
import kotlin.math.max
import kotlin.math.sin

object Track3DProjector {
    data class NormalizedPoint(
        val x: Float,      // [-1..1]
        val y: Float,      // [-1..1]
        val z: Float       // [0..1] normalized altitude
    )

    data class Projected2D(
        val px: Float,
        val py: Float,
        val depth: Float,
        val groundPx: Float,
        val groundPy: Float
    )

    fun haversineMeters(a: TrackPoint, b: TrackPoint): Float {
        val out = FloatArray(1)
        Location.distanceBetween(a.lat, a.lng, b.lat, b.lng, out)
        return out[0]
    }

    fun normalize(points: List<TrackPoint>): List<NormalizedPoint> {
        if (points.isEmpty()) return emptyList()
        if (points.size == 1) return listOf(NormalizedPoint(0f, 0f, 0.25f))

        val meanLatRad = Math.toRadians(points.map { it.lat }.average())
        val cosLat = cos(meanLatRad).coerceAtLeast(0.2)

        val xs = points.map { it.lng * cosLat }
        val ys = points.map { -it.lat } // north up -> negative Y in screen space
        val zs = points.map { it.altitudeM }

        val minX = xs.minOrNull() ?: 0.0
        val maxX = xs.maxOrNull() ?: 0.0
        val minY = ys.minOrNull() ?: 0.0
        val maxY = ys.maxOrNull() ?: 0.0
        val minZ = zs.minOrNull() ?: 0.0
        val maxZ = zs.maxOrNull() ?: 0.0

        val span = max(maxX - minX, maxY - minY).coerceAtLeast(1e-5)
        val cx = (minX + maxX) / 2.0
        val cy = (minY + maxY) / 2.0
        val zSpan = (maxZ - minZ).coerceAtLeast(1.0)

        return points.indices.map { i ->
            val nx = (((xs[i] - cx) / span) * 1.65).toFloat()
            val ny = (((ys[i] - cy) / span) * 1.65).toFloat()
            val nz = (0.12 + ((zs[i] - minZ) / zSpan) * 0.45).toFloat()
            NormalizedPoint(nx, ny, nz)
        }
    }

    fun project(
        p: NormalizedPoint,
        centerX: Float,
        centerY: Float,
        scale: Float,
        yawRad: Float,
        pitchRad: Float
    ): Projected2D {
        val cosY = cos(yawRad)
        val sinY = sin(yawRad)
        val cosP = cos(pitchRad)
        val sinP = sin(pitchRad)

        // Rotate around Z (yaw)
        val rx = p.x * cosY - p.y * sinY
        val ry = p.x * sinY + p.y * cosY

        // Tilt around X (pitch) for elevated path
        val camDist = 3.2f
        val yTilted = ry * cosP - p.z * sinP
        val zTilted = ry * sinP + p.z * cosP
        val persp = camDist / (camDist + zTilted + 0.6f)

        // Floor projection (z = 0) for 3D drop shadow
        val yGroundTilted = ry * cosP
        val zGroundTilted = ry * sinP
        val perspGround = camDist / (camDist + zGroundTilted + 0.6f)

        return Projected2D(
            px = centerX + rx * scale * persp,
            py = centerY + yTilted * scale * persp,
            depth = zTilted,
            groundPx = centerX + rx * scale * perspGround,
            groundPy = centerY + yGroundTilted * scale * perspGround
        )
    }

    fun draw3DTrackOnAndroidCanvas(
        canvas: Canvas,
        width: Float,
        height: Float,
        session: OutdoorSession,
        progress: Float,
        yawRad: Float,
        pitchRad: Float,
        accentColor: Int,
        includeHud: Boolean
    ) {
        // Atmospheric 3D dark map background
        val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = LinearGradient(
                0f, 0f, width, height,
                intArrayOf(0xFF0A0F18.toInt(), 0xFF101928.toInt(), 0xFF0D1420.toInt()),
                null,
                Shader.TileMode.CLAMP
            )
        }
        canvas.drawRect(0f, 0f, width, height, bgPaint)

        // Subtle radial glow under terrain
        val glowPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = (accentColor and 0x00FFFFFF) or 0x22000000
        }
        canvas.drawCircle(width * 0.5f, height * 0.48f, width * 0.44f, glowPaint)

        val centerX = width * 0.5f
        val centerY = if (includeHud) height * 0.49f else height * 0.52f
        val scale = minOf(width, height) * 0.40f

        // 3D Isometric Terrain Base Tile & Elevation Grid
        val tileCorners = listOf(
            NormalizedPoint(-1.15f, -1.15f, 0f),
            NormalizedPoint(1.15f, -1.15f, 0f),
            NormalizedPoint(1.15f, 1.15f, 0f),
            NormalizedPoint(-1.15f, 1.15f, 0f)
        ).map { project(it, centerX, centerY, scale, yawRad, pitchRad) }

        val tilePath = Path().apply {
            moveTo(tileCorners[0].groundPx, tileCorners[0].groundPy)
            lineTo(tileCorners[1].groundPx, tileCorners[1].groundPy)
            lineTo(tileCorners[2].groundPx, tileCorners[2].groundPy)
            lineTo(tileCorners[3].groundPx, tileCorners[3].groundPy)
            close()
        }
        val tileFill = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = 0xFF152132.toInt()
            style = Paint.Style.FILL
        }
        canvas.drawPath(tilePath, tileFill)

        val tileBorder = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = 0x44FFFFFF
            style = Paint.Style.STROKE
            strokeWidth = 2.2f
        }
        canvas.drawPath(tilePath, tileBorder)

        // Grid lines + topographic contour rings on the 3D plane
        val gridPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = 0x2293C5FD
            style = Paint.Style.STROKE
            strokeWidth = 1.4f
        }
        for (i in -4..4) {
            val v = i * 0.25f
            val a1 = project(NormalizedPoint(-1.15f, v, 0f), centerX, centerY, scale, yawRad, pitchRad)
            val b1 = project(NormalizedPoint(1.15f, v, 0f), centerX, centerY, scale, yawRad, pitchRad)
            canvas.drawLine(a1.groundPx, a1.groundPy, b1.groundPx, b1.groundPy, gridPaint)

            val a2 = project(NormalizedPoint(v, -1.15f, 0f), centerX, centerY, scale, yawRad, pitchRad)
            val b2 = project(NormalizedPoint(v, 1.15f, 0f), centerX, centerY, scale, yawRad, pitchRad)
            canvas.drawLine(a2.groundPx, a2.groundPy, b2.groundPx, b2.groundPy, gridPaint)
        }

        // Route points
        val normalized = normalize(session.points)
        if (normalized.isNotEmpty()) {
            val projected = normalized.map { project(it, centerX, centerY, scale, yawRad, pitchRad) }

            // Ghost future route on terrain floor
            val ghostPath = Path()
            projected.forEachIndexed { idx, pt ->
                if (idx == 0) ghostPath.moveTo(pt.groundPx, pt.groundPy)
                else ghostPath.lineTo(pt.groundPx, pt.groundPy)
            }
            val ghostPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = 0x33FFFFFF
                style = Paint.Style.STROKE
                strokeWidth = 4f
                pathEffect = DashPathEffect(floatArrayOf(10f, 8f), 0f)
                strokeCap = Paint.Cap.ROUND
            }
            canvas.drawPath(ghostPath, ghostPaint)

            val exactIdx = (progress.coerceIn(0f, 1f) * (projected.size - 1).coerceAtLeast(1))
            val lastWhole = exactIdx.toInt().coerceIn(0, projected.size - 1)
            val frac = exactIdx - lastWhole

            val activeElevated = Path()
            val activeShadow = Path()
            for (i in 0..lastWhole) {
                val p = projected[i]
                if (i == 0) {
                    activeElevated.moveTo(p.px, p.py)
                    activeShadow.moveTo(p.groundPx, p.groundPy)
                } else {
                    activeElevated.lineTo(p.px, p.py)
                    activeShadow.lineTo(p.groundPx, p.groundPy)
                }
            }
            var tipPx = projected[lastWhole].px
            var tipPy = projected[lastWhole].py
            var tipGpx = projected[lastWhole].groundPx
            var tipGpy = projected[lastWhole].groundPy
            if (lastWhole < projected.size - 1 && frac > 0f) {
                val next = projected[lastWhole + 1]
                tipPx = projected[lastWhole].px + (next.px - projected[lastWhole].px) * frac
                tipPy = projected[lastWhole].py + (next.py - projected[lastWhole].py) * frac
                tipGpx = projected[lastWhole].groundPx + (next.groundPx - projected[lastWhole].groundPx) * frac
                tipGpy = projected[lastWhole].groundPy + (next.groundPy - projected[lastWhole].groundPy) * frac
                activeElevated.lineTo(tipPx, tipPy)
                activeShadow.lineTo(tipGpx, tipGpy)
            }

            // Ground shadow
            val shadowPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = 0x55000000
                style = Paint.Style.STROKE
                strokeWidth = 10f
                strokeCap = Paint.Cap.ROUND
                strokeJoin = Paint.Join.ROUND
            }
            canvas.drawPath(activeShadow, shadowPaint)

            // Vertical elevation pillars along route
            val pillarPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = (accentColor and 0x00FFFFFF) or 0x44000000
                strokeWidth = 2f
            }
            val step = max(1, projected.size / 14)
            for (i in 0..lastWhole step step) {
                val pt = projected[i]
                canvas.drawLine(pt.groundPx, pt.groundPy, pt.px, pt.py, pillarPaint)
            }

            // Outer glow route ribbon
            val outerGlowPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = (accentColor and 0x00FFFFFF) or 0x55000000
                style = Paint.Style.STROKE
                strokeWidth = 16f
                strokeCap = Paint.Cap.ROUND
                strokeJoin = Paint.Join.ROUND
            }
            canvas.drawPath(activeElevated, outerGlowPaint)

            // Crisp core 3D route
            val routePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = accentColor
                style = Paint.Style.STROKE
                strokeWidth = 7f
                strokeCap = Paint.Cap.ROUND
                strokeJoin = Paint.Join.ROUND
            }
            canvas.drawPath(activeElevated, routePaint)

            // Start Pin
            val startPt = projected.first()
            canvas.drawCircle(startPt.px, startPt.py, 9f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xFF10B981.toInt() })
            canvas.drawCircle(startPt.px, startPt.py, 4.5f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xFFFFFFFF.toInt() })

            // Moving Athlete 3D Beacon
            canvas.drawLine(tipGpx, tipGpy, tipPx, tipPy, Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = 0xAAFFFFFF.toInt()
                strokeWidth = 3f
            })
            canvas.drawCircle(tipPx, tipPy, 18f, Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = (accentColor and 0x00FFFFFF) or 0x44000000
            })
            canvas.drawCircle(tipPx, tipPy, 10f, Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = 0xFFFFFFFF.toInt()
            })
            canvas.drawCircle(tipPx, tipPy, 6f, Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = accentColor
            })
        }

        if (includeHud) {
            drawVideoHudOverlay(canvas, width, height, session, progress, accentColor)
        }
    }

    private fun drawVideoHudOverlay(
        canvas: Canvas,
        width: Float,
        height: Float,
        session: OutdoorSession,
        progress: Float,
        accentColor: Int
    ) {
        val pad = width * 0.06f
        // Top Activity Pill
        val pillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = accentColor }
        canvas.drawRoundRect(RectF(pad, pad, pad + width * 0.42f, pad + 56f), 28f, 28f, pillPaint)
        val badgeText = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = 0xFFFFFFFF.toInt()
            textSize = 26f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            textAlign = Paint.Align.CENTER
        }
        canvas.drawText(session.activityType.labelPt.uppercase(), pad + width * 0.21f, pad + 37f, badgeText)

        val datePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = 0xCCFFFFFF.toInt()
            textSize = 26f
            textAlign = Paint.Align.RIGHT
        }
        canvas.drawText("${session.dateLabel} • 3D TRACK", width - pad, pad + 37f, datePaint)

        // Title
        val titlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = 0xFFFFFFFF.toInt()
            textSize = 44f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        canvas.drawText(session.title.take(28), pad, pad + 115f, titlePaint)

        // Bottom Telemetry Glass Card
        val cardTop = height - 290f
        val cardBottom = height - 88f
        val cardPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xDD152030.toInt() }
        canvas.drawRoundRect(RectF(pad, cardTop, width - pad, cardBottom), 28f, 28f, cardPaint)
        val cardBorder = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = 0x33FFFFFF
            style = Paint.Style.STROKE
            strokeWidth = 2f
        }
        canvas.drawRoundRect(RectF(pad, cardTop, width - pad, cardBottom), 28f, 28f, cardBorder)

        val curKm = session.distanceKm * progress.coerceIn(0f, 1f)
        val curSec = (session.durationSeconds * progress.coerceIn(0f, 1f)).toInt()
        val curTime = String.format("%02d:%02d", curSec / 60, curSec % 60)

        val labelPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = 0xAA94A3B8.toInt()
            textSize = 21f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        val valPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = 0xFFFFFFFF.toInt()
            textSize = 42f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        val accentValPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = accentColor
            textSize = 46f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }

        val col1 = pad + 28f
        val col2 = width * 0.40f
        val col3 = width * 0.70f

        canvas.drawText("DISTÂNCIA", col1, cardTop + 48f, labelPaint)
        canvas.drawText(String.format("%.2f km", curKm), col1, cardTop + 98f, accentValPaint)

        canvas.drawText("RITMO", col2, cardTop + 48f, labelPaint)
        canvas.drawText(session.formattedPace(), col2, cardTop + 98f, valPaint)

        canvas.drawText("TEMPO", col3, cardTop + 48f, labelPaint)
        canvas.drawText(curTime, col3, cardTop + 98f, valPaint)

        canvas.drawText("ELEVAÇÃO: +${session.elevationGainM.toInt()} m   •   ${session.calories} kcal", col1, cardTop + 158f, Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = 0xCCE2E8F0.toInt()
            textSize = 25f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        })

        // Brand footer
        canvas.drawText("Kukina Gym • Percurso 3D", pad, height - 34f, Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = 0xAAFFFFFF.toInt()
            textSize = 26f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        })
    }
}
