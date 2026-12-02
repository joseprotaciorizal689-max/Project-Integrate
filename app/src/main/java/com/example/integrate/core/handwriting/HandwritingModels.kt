package com.example.integrate.core.handwriting

import org.json.JSONArray
import org.json.JSONObject

data class StrokePoint(
    val x: Float,
    val y: Float,
    val pressure: Float = 1f,
    val timeMs: Long = 0L
)

data class StrokeBox(
    val left: Float,
    val top: Float,
    val right: Float,
    val bottom: Float
) {
    val width: Float get() = (right - left).coerceAtLeast(1f)
    val height: Float get() = (bottom - top).coerceAtLeast(1f)
    val centerX: Float get() = (left + right) / 2f
    val centerY: Float get() = (top + bottom) / 2f
}

data class MathStroke(
    val id: Int,
    val points: List<StrokePoint>,
    val strokeWidth: Float = 6f
) {
    fun boundingBox(): StrokeBox {
        if (points.isEmpty()) return StrokeBox(0f, 0f, 0f, 0f)
        var minX = Float.MAX_VALUE
        var minY = Float.MAX_VALUE
        var maxX = -Float.MAX_VALUE
        var maxY = -Float.MAX_VALUE
        for (p in points) {
            if (p.x < minX) minX = p.x
            if (p.y < minY) minY = p.y
            if (p.x > maxX) maxX = p.x
            if (p.y > maxY) maxY = p.y
        }
        return StrokeBox(minX, minY, maxX, maxY)
    }
}

data class RecognizedSymbol(
    val symbol: String,
    val latexToken: String,
    val confidence: Float,
    val boundingBox: StrokeBox,
    val strokeIds: List<Int>
)

data class HandwritingRecognitionResult(
    val rawExpression: String,
    val latex: String,
    val confidence: Float,
    val symbols: List<RecognizedSymbol>,
    val isAmbiguous: Boolean,
    val methodLabel: String
)

enum class AnnotationStatus { CORRECT, WARNING, ERROR }

data class SpatialAnnotation(
    val boundingBox: StrokeBox,
    val status: AnnotationStatus,
    val message: String
)

object StrokeSerializer {
    fun toJson(strokes: List<MathStroke>): String {
        val arr = JSONArray()
        for (s in strokes) {
            val obj = JSONObject()
            obj.put("id", s.id)
            obj.put("w", s.strokeWidth.toDouble())
            val pts = JSONArray()
            for (p in s.points) {
                pts.put(JSONArray().put(p.x.toDouble()).put(p.y.toDouble()).put(p.pressure.toDouble()))
            }
            obj.put("pts", pts)
            arr.put(obj)
        }
        return arr.toString()
    }

    fun fromJson(raw: String?): List<MathStroke> {
        if (raw.isNullOrBlank()) return emptyList()
        return try {
            val arr = JSONArray(raw)
            buildList {
                for (i in 0 until arr.length()) {
                    val obj = arr.getJSONObject(i)
                    val id = obj.getInt("id")
                    val w = obj.optDouble("w", 6.0).toFloat()
                    val ptsArr = obj.getJSONArray("pts")
                    val pts = buildList {
                        for (j in 0 until ptsArr.length()) {
                            val pt = ptsArr.getJSONArray(j)
                            add(
                                StrokePoint(
                                    x = pt.getDouble(0).toFloat(),
                                    y = pt.getDouble(1).toFloat(),
                                    pressure = if (pt.length() > 2) pt.getDouble(2).toFloat() else 1f
                                )
                            )
                        }
                    }
                    add(MathStroke(id, pts, w))
                }
            }
        } catch (_: Exception) {
            emptyList()
        }
    }
}
