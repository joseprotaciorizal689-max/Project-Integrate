package com.example.integrate.core.latex

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.NewsreaderSerifFamily

@Composable
fun MathDisplayCard(
    latex: String,
    modifier: Modifier = Modifier,
    label: String? = null,
    fontSize: TextUnit = 20.sp,
    accentColor: Color = MaterialTheme.colorScheme.primary
) {
    val context = LocalContext.current
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .semantics { contentDescription = "Mathematical formula: $latex" },
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
        tonalElevation = 1.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .border(
                    width = 1.dp,
                    color = MaterialTheme.colorScheme.outlineVariant,
                    shape = RoundedCornerShape(14.dp)
                )
                .padding(horizontal = 14.dp, vertical = 12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (!label.isNullOrBlank()) {
                    Text(
                        text = label,
                        style = MaterialTheme.typography.labelSmall,
                        color = accentColor,
                        fontWeight = FontWeight.SemiBold
                    )
                } else {
                    Spacer(modifier = Modifier.width(1.dp))
                }
                Row(
                    modifier = Modifier
                        .clickable {
                            copyLatexToClipboard(context, latex)
                        }
                        .padding(horizontal = 6.dp, vertical = 2.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.ContentCopy,
                        contentDescription = "Copy LaTeX expression",
                        modifier = Modifier.height(14.dp).width(14.dp),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = "TeX",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            Spacer(modifier = Modifier.height(6.dp))
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                contentAlignment = Alignment.CenterStart
            ) {
                MathFormula(
                    latex = latex,
                    fontSize = fontSize,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
        }
    }
}

@Composable
fun MathFormula(
    latex: String,
    modifier: Modifier = Modifier,
    fontSize: TextUnit = 18.sp,
    color: Color = MaterialTheme.colorScheme.onSurface
) {
    val ast = remember(latex) { LatexParser.parse(latex) }
    Row(
        modifier = modifier
            .semantics { contentDescription = "Formula: $latex" },
        verticalAlignment = Alignment.CenterVertically
    ) {
        RenderLatexNode(node = ast, fontSize = fontSize, color = color)
    }
}

/**
 * Renders prose containing mixed plain text, inline $...$ formulas, and display $$...$$ blocks.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun MathRichText(
    text: String,
    modifier: Modifier = Modifier,
    bodyFontSize: TextUnit = 15.sp,
    color: Color = MaterialTheme.colorScheme.onSurface
) {
    val segments = remember(text) { splitMathSegments(text) }
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(8.dp)) {
        segments.forEach { segment ->
            when (segment) {
                is RichSegment.DisplayMath -> {
                    MathDisplayCard(
                        latex = segment.latex,
                        fontSize = (bodyFontSize.value + 3).sp
                    )
                }
                is RichSegment.InlineParagraph -> {
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(2.dp),
                        verticalArrangement = Arrangement.Center
                    ) {
                        segment.parts.forEach { part ->
                            when (part) {
                                is InlinePart.Plain -> {
                                    part.text.split(" ").filter { it.isNotEmpty() }.forEachIndexed { idx, word ->
                                        Text(
                                            text = if (idx == 0 && part.text.startsWith(" ")) " $word " else "$word ",
                                            style = MaterialTheme.typography.bodyLarge.copy(
                                                fontSize = bodyFontSize,
                                                lineHeight = (bodyFontSize.value * 1.45f).sp
                                            ),
                                            color = color
                                        )
                                    }
                                }
                                is InlinePart.InlineMath -> {
                                    val ast = remember(part.latex) { LatexParser.parse(part.latex) }
                                    Box(
                                        modifier = Modifier
                                            .background(
                                                MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.25f),
                                                RoundedCornerShape(6.dp)
                                            )
                                            .padding(horizontal = 5.dp, vertical = 1.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        RenderLatexNode(
                                            node = ast,
                                            fontSize = (bodyFontSize.value + 1f).sp,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun RenderLatexNode(
    node: LatexNode,
    fontSize: TextUnit,
    color: Color
) {
    when (node) {
        is LatexNode.Sequence -> {
            Row(verticalAlignment = Alignment.CenterVertically) {
                node.nodes.forEach { child ->
                    RenderLatexNode(child, fontSize, color)
                }
            }
        }
        is LatexNode.Text -> {
            Text(
                text = node.value,
                fontFamily = NewsreaderSerifFamily,
                fontSize = fontSize,
                fontStyle = if (node.italic) FontStyle.Italic else FontStyle.Normal,
                fontWeight = if (node.bold) FontWeight.Bold else FontWeight.Medium,
                color = color,
                softWrap = false
            )
        }
        is LatexNode.Fraction -> {
            val childSize = (fontSize.value * 0.82f).sp
            Column(
                modifier = Modifier
                    .width(IntrinsicSize.Max)
                    .padding(horizontal = 3.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    modifier = Modifier.padding(horizontal = 4.dp, vertical = 1.dp),
                    contentAlignment = Alignment.Center
                ) {
                    RenderLatexNode(node.numerator, childSize, color)
                }
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(1.4.dp)
                        .background(color)
                )
                Box(
                    modifier = Modifier.padding(horizontal = 4.dp, vertical = 1.dp),
                    contentAlignment = Alignment.Center
                ) {
                    RenderLatexNode(node.denominator, childSize, color)
                }
            }
        }
        is LatexNode.Radical -> {
            Row(verticalAlignment = Alignment.CenterVertically) {
                if (node.index != null) {
                    Box(modifier = Modifier.offset(y = (-6).dp)) {
                        RenderLatexNode(node.index, (fontSize.value * 0.6f).sp, color)
                    }
                }
                Text(
                    text = "√",
                    fontFamily = NewsreaderSerifFamily,
                    fontSize = (fontSize.value * 1.15f).sp,
                    color = color
                )
                Box(
                    modifier = Modifier
                        .drawBehind {
                            drawLine(
                                color = color,
                                start = Offset(0f, 2f),
                                end = Offset(size.width, 2f),
                                strokeWidth = 2.4f
                            )
                        }
                        .padding(top = 3.dp, start = 2.dp, end = 3.dp)
                ) {
                    RenderLatexNode(node.radicand, fontSize, color)
                }
            }
        }
        is LatexNode.Script -> {
            val scriptSize = (fontSize.value * 0.7f).sp
            Row(verticalAlignment = Alignment.CenterVertically) {
                RenderLatexNode(node.base, fontSize, color)
                Column(
                    verticalArrangement = Arrangement.SpaceBetween,
                    horizontalAlignment = Alignment.Start,
                    modifier = Modifier.padding(start = 1.dp)
                ) {
                    if (node.sup != null) {
                        Box(modifier = Modifier.offset(y = (-4).dp)) {
                            RenderLatexNode(node.sup, scriptSize, color)
                        }
                    }
                    if (node.sub != null) {
                        Box(modifier = Modifier.offset(y = 3.dp)) {
                            RenderLatexNode(node.sub, scriptSize, color)
                        }
                    }
                }
            }
        }
        is LatexNode.BigOperator -> {
            val boundSize = (fontSize.value * 0.66f).sp
            if (node.symbol == "lim") {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.padding(horizontal = 4.dp)
                ) {
                    Text(
                        text = "lim",
                        fontFamily = NewsreaderSerifFamily,
                        fontSize = fontSize,
                        fontWeight = FontWeight.SemiBold,
                        color = color
                    )
                    if (node.sub != null) {
                        RenderLatexNode(node.sub, boundSize, color)
                    }
                }
            } else {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(horizontal = 3.dp)
                ) {
                    Text(
                        text = node.symbol,
                        fontFamily = NewsreaderSerifFamily,
                        fontSize = (fontSize.value * 1.45f).sp,
                        color = color
                    )
                    if (node.sup != null || node.sub != null) {
                        Column(
                            verticalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.padding(start = 2.dp)
                        ) {
                            if (node.sup != null) {
                                RenderLatexNode(node.sup, boundSize, color)
                            }
                            if (node.sub != null) {
                                RenderLatexNode(node.sub, boundSize, color)
                            }
                        }
                    }
                }
            }
        }
        is LatexNode.Delimited -> {
            Row(verticalAlignment = Alignment.CenterVertically) {
                if (node.left.isNotEmpty()) {
                    Text(
                        text = node.left,
                        fontFamily = NewsreaderSerifFamily,
                        fontSize = (fontSize.value * 1.2f).sp,
                        color = color
                    )
                }
                RenderLatexNode(node.inner, fontSize, color)
                if (node.right.isNotEmpty()) {
                    Text(
                        text = node.right,
                        fontFamily = NewsreaderSerifFamily,
                        fontSize = (fontSize.value * 1.2f).sp,
                        color = color
                    )
                }
            }
        }
        is LatexNode.Matrix -> {
            val cellSize = (fontSize.value * 0.85f).sp
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.height(IntrinsicSize.Min)
            ) {
                Text(
                    text = node.leftBracket,
                    fontFamily = NewsreaderSerifFamily,
                    fontSize = (fontSize.value * 1.6f).sp,
                    color = color,
                    modifier = Modifier.fillMaxHeight()
                )
                Column(
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                ) {
                    node.rows.forEach { row ->
                        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            row.forEach { cell ->
                                RenderLatexNode(cell, cellSize, color)
                            }
                        }
                    }
                }
                Text(
                    text = node.rightBracket,
                    fontFamily = NewsreaderSerifFamily,
                    fontSize = (fontSize.value * 1.6f).sp,
                    color = color,
                    modifier = Modifier.fillMaxHeight()
                )
            }
        }
    }
}

private sealed interface RichSegment {
    data class DisplayMath(val latex: String) : RichSegment
    data class InlineParagraph(val parts: List<InlinePart>) : RichSegment
}

private sealed interface InlinePart {
    data class Plain(val text: String) : InlinePart
    data class InlineMath(val latex: String) : InlinePart
}

private fun splitMathSegments(input: String): List<RichSegment> {
    val result = mutableListOf<RichSegment>()
    val blocks = input.split("$$")
    blocks.forEachIndexed { idx, block ->
        if (idx % 2 == 1) {
            if (block.isNotBlank()) result.add(RichSegment.DisplayMath(block.trim()))
        } else {
            block.split("\n").filter { it.isNotBlank() }.forEach { line ->
                val parts = mutableListOf<InlinePart>()
                val inlinePieces = line.split("$")
                inlinePieces.forEachIndexed { iIdx, piece ->
                    if (iIdx % 2 == 1) {
                        if (piece.isNotBlank()) parts.add(InlinePart.InlineMath(piece.trim()))
                    } else {
                        if (piece.isNotEmpty()) parts.add(InlinePart.Plain(piece))
                    }
                }
                if (parts.isNotEmpty()) result.add(RichSegment.InlineParagraph(parts))
            }
        }
    }
    return result
}

private fun copyLatexToClipboard(context: Context, latex: String) {
    val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
    clipboard?.setPrimaryClip(ClipData.newPlainText("LaTeX Formula", latex))
    Toast.makeText(context, "Copied LaTeX to clipboard", Toast.LENGTH_SHORT).show()
}
