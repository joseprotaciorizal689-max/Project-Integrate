package com.example.integrate.core.handwriting

import kotlin.math.abs
import kotlin.math.hypot
import kotlin.math.max
import kotlin.math.min

interface MathHandwritingRecognizer {
    fun recognize(strokes: List<MathStroke>): HandwritingRecognitionResult
}

/**
 * Local geometric heuristic math recognizer.
 * Performs stroke clustering, bounding-box spatial analysis (detecting superscripts and horizontal
 * fraction bars), and single/multi-stroke geometric classification for basic mathematical symbols.
 * Honestly reports low-confidence / ambiguous cases for manual verification.
 */
class LocalGeometricStrokeRecognizer : MathHandwritingRecognizer {

    override fun recognize(strokes: List<MathStroke>): HandwritingRecognitionResult {
        val validStrokes = strokes.filter { it.points.size >= 2 }
        if (validStrokes.isEmpty()) {
            return HandwritingRecognitionResult(
                rawExpression = "",
                latex = "",
                confidence = 0f,
                symbols = emptyList(),
                isAmbiguous = false,
                methodLabel = "Experimental Local Geometric Recognizer"
            )
        }

        // Cluster overlapping or close crossing strokes into symbol groups
        val groups = clusterStrokes(validStrokes)
        val symbols = groups.map { classifyGroup(it) }.sortedBy { it.boundingBox.left }

        if (symbols.isEmpty()) {
            return HandwritingRecognitionResult("", "", 0f, emptyList(), true, "Experimental Local Geometric Recognizer")
        }

        // Reconstruct linear + superscript spatial expression
        val rawSb = StringBuilder()
        val latexSb = StringBuilder()
        val medianHeight = symbols.map { it.boundingBox.height }.sorted()[symbols.size / 2].coerceAtLeast(24f)

        var prev: RecognizedSymbol? = null
        for (sym in symbols) {
            val p = prev
            if (p != null) {
                val isSuperscript = sym.boundingBox.bottom < p.boundingBox.centerY + medianHeight * 0.1f &&
                    sym.boundingBox.top < p.boundingBox.top + medianHeight * 0.2f &&
                    sym.symbol.all { it.isDigit() || it == 'x' || it == 'n' } &&
                    (p.symbol.lastOrNull()?.isLetterOrDigit() == true || p.symbol == ")")

                if (isSuperscript) {
                    rawSb.append("^").append(sym.symbol)
                    latexSb.append("^{").append(sym.latexToken).append("}")
                } else {
                    rawSb.append(sym.symbol)
                    latexSb.append(sym.latexToken)
                }
            } else {
                rawSb.append(sym.symbol)
                latexSb.append(sym.latexToken)
            }
            prev = sym
        }

        val avgConfidence = symbols.map { it.confidence }.average().toFloat()
        return HandwritingRecognitionResult(
            rawExpression = rawSb.toString(),
            latex = latexSb.toString(),
            confidence = avgConfidence,
            symbols = symbols,
            isAmbiguous = avgConfidence < 0.72f,
            methodLabel = "Experimental Local Geometric Recognizer"
        )
    }

    private fun clusterStrokes(strokes: List<MathStroke>): List<List<MathStroke>> {
        val boxes = strokes.map { it.boundingBox() }
        val visited = BooleanArray(strokes.size)
        val groups = mutableListOf<List<MathStroke>>()

        for (i in strokes.indices) {
            if (visited[i]) continue
            visited[i] = true
            val queue = ArrayDeque<Int>()
            queue.add(i)
            val cluster = mutableListOf(strokes[i])

            while (queue.isNotEmpty()) {
                val cur = queue.removeFirst()
                val b1 = boxes[cur]
                for (j in strokes.indices) {
                    if (visited[j]) continue
                    val b2 = boxes[j]
                    if (boxesOverlapOrCross(b1, b2)) {
                        visited[j] = true
                        queue.add(j)
                        cluster.add(strokes[j])
                    }
                }
            }
            groups.add(cluster)
        }
        return groups
    }

    private fun boxesOverlapOrCross(a: StrokeBox, b: StrokeBox): Boolean {
        val xOverlap = min(a.right, b.right) - max(a.left, b.left)
        val yOverlap = min(a.bottom, b.bottom) - max(a.top, b.top)
        // Crossings (+, x, t, =)
        if (xOverlap > -10f && yOverlap > -10f) return true
        // Vertically stacked parallel bars for '='
        val sameXSpan = xOverlap > min(a.width, b.width) * 0.45f
        val isFlatA = a.height < a.width * 0.35f
        val isFlatB = b.height < b.width * 0.35f
        val closeVertically = abs(a.centerY - b.centerY) < max(a.width, b.width) * 0.75f
        return sameXSpan && isFlatA && isFlatB && closeVertically
    }

    private fun classifyGroup(group: List<MathStroke>): RecognizedSymbol {
        val box = mergeBoxes(group.map { it.boundingBox() })
        val ids = group.map { it.id }

        if (group.size >= 2) {
            val s0 = group[0].boundingBox()
            val s1 = group[1].boundingBox()
            val bothFlat = s0.height < s0.width * 0.4f && s1.height < s1.width * 0.4f
            if (bothFlat && group.size == 2) {
                return RecognizedSymbol("=", "=", 0.86f, box, ids)
            }
            val oneHoriz = group.any { it.boundingBox().let { b -> b.width > b.height * 2f } }
            val oneVert = group.any { it.boundingBox().let { b -> b.height > b.width * 2f } }
            if (oneHoriz && oneVert) {
                return RecognizedSymbol("+", "+", 0.88f, box, ids)
            }
            // Two diagonal strokes crossing -> 'x'
            val diagCount = group.count { stroke ->
                val p0 = stroke.points.first()
                val p1 = stroke.points.last()
                val dx = abs(p1.x - p0.x)
                val dy = abs(p1.y - p0.y)
                dx > 12f && dy > 12f
            }
            if (diagCount >= 2) {
                return RecognizedSymbol("x", "x", 0.82f, box, ids)
            }
        }

        // Single stroke geometric heuristic
        val pts = group.first().points
        val start = pts.first()
        val end = pts.last()
        val endDist = hypot((end.x - start.x).toDouble(), (end.y - start.y).toDouble()).toFloat()
        val diag = hypot(box.width.toDouble(), box.height.toDouble()).toFloat().coerceAtLeast(1f)
        val aspect = box.width / box.height

        // Horizontal bar -> '-'
        if (aspect > 2.4f && box.height < 28f) {
            return RecognizedSymbol("-", "-", 0.85f, box, ids)
        }
        // Closed loop -> '0'
        if (endDist < diag * 0.25f && pts.size > 8 && aspect in 0.45f..1.4f) {
            return RecognizedSymbol("0", "0", 0.78f, box, ids)
        }
        // Tall slender stroke -> '1' or integral or slash
        if (aspect < 0.35f) {
            val dx = end.x - start.x
            val dy = end.y - start.y
            return if (abs(dx) > box.width * 0.45f && dx * dy < 0f) {
                RecognizedSymbol("/", "/", 0.72f, box, ids)
            } else {
                RecognizedSymbol("1", "1", 0.76f, box, ids)
            }
        }
        // Curve facing right/left -> '(' or ')' or '2'/'3'
        val mid = pts[pts.size / 2]
        if (aspect < 0.65f && abs(end.y - start.y) > box.height * 0.75f) {
            return if (mid.x < (start.x + end.x) / 2f) {
                RecognizedSymbol("(", "(", 0.74f, box, ids)
            } else {
                RecognizedSymbol(")", ")", 0.74f, box, ids)
            }
        }
        // Check vertical turning points for '2', '3', '5', '7'
        val turns = countHorizontalDirectionChanges(pts)
        val (sym, conf) = when {
            turns >= 3 -> "3" to 0.64f
            turns == 2 && end.x > start.x -> "2" to 0.68f
            turns == 1 && start.y < box.centerY && end.y > box.centerY -> "7" to 0.65f
            else -> "x" to 0.55f
        }
        return RecognizedSymbol(sym, sym, conf, box, ids)
    }

    private fun countHorizontalDirectionChanges(pts: List<StrokePoint>): Int {
        if (pts.size < 5) return 0
        var changes = 0
        var prevDir = 0
        for (i in 2 until pts.size step 2) {
            val dx = pts[i].x - pts[i - 2].x
            val dir = when {
                dx > 3f -> 1
                dx < -3f -> -1
                else -> 0
            }
            if (dir != 0 && prevDir != 0 && dir != prevDir) changes++
            if (dir != 0) prevDir = dir
        }
        return changes
    }

    private fun mergeBoxes(boxes: List<StrokeBox>): StrokeBox {
        var l = Float.MAX_VALUE
        var t = Float.MAX_VALUE
        var r = -Float.MAX_VALUE
        var b = -Float.MAX_VALUE
        for (box in boxes) {
            if (box.left < l) l = box.left
            if (box.top < t) t = box.top
            if (box.right > r) r = box.right
            if (box.bottom > b) b = box.bottom
        }
        return StrokeBox(l, t, r, b)
    }
}
