package com.example.integrate.core.latex

sealed interface LatexNode {
    data class Sequence(val nodes: List<LatexNode>) : LatexNode
    data class Text(val value: String, val italic: Boolean = false, val bold: Boolean = false) : LatexNode
    data class Fraction(val numerator: LatexNode, val denominator: LatexNode) : LatexNode
    data class Radical(val radicand: LatexNode, val index: LatexNode? = null) : LatexNode
    data class Script(val base: LatexNode, val sup: LatexNode?, val sub: LatexNode?) : LatexNode
    data class BigOperator(val symbol: String, val sub: LatexNode?, val sup: LatexNode?) : LatexNode
    data class Delimited(val left: String, val right: String, val inner: LatexNode) : LatexNode
    data class Matrix(val rows: List<List<LatexNode>>, val leftBracket: String = "(", val rightBracket: String = ")") : LatexNode
}

object LatexParser {

    private val symbolMap = mapOf(
        "alpha" to "α", "beta" to "β", "gamma" to "γ", "delta" to "δ",
        "epsilon" to "ε", "varepsilon" to "ε", "zeta" to "ζ", "eta" to "η",
        "theta" to "θ", "vartheta" to "ϑ", "iota" to "ι", "kappa" to "κ",
        "lambda" to "λ", "mu" to "μ", "nu" to "ν", "xi" to "ξ",
        "pi" to "π", "rho" to "ρ", "sigma" to "σ", "tau" to "τ",
        "upsilon" to "υ", "phi" to "φ", "varphi" to "ϕ", "chi" to "χ",
        "psi" to "ψ", "omega" to "ω",
        "Gamma" to "Γ", "Delta" to "Δ", "Theta" to "Θ", "Lambda" to "Λ",
        "Xi" to "Ξ", "Pi" to "Π", "Sigma" to "Σ", "Phi" to "Φ",
        "Psi" to "Ψ", "Omega" to "Ω",
        "cdot" to "·", "times" to "×", "div" to "÷", "pm" to "±", "mp" to "∓",
        "leq" to "≤", "le" to "≤", "geq" to "≥", "ge" to "≥", "neq" to "≠", "ne" to "≠",
        "approx" to "≈", "equiv" to "≡", "sim" to "∼", "propto" to "∝",
        "to" to "→", "rightarrow" to "→", "leftarrow" to "←", "Rightarrow" to "⇒",
        "Leftrightarrow" to "⇔", "iff" to "⟺", "mapsto" to "↦",
        "infty" to "∞", "partial" to "∂", "nabla" to "∇",
        "forall" to "∀", "exists" to "∃", "nexists" to "∄",
        "in" to "∈", "notin" to "∉", "subset" to "⊂", "subseteq" to "⊆",
        "cup" to "∪", "cap" to "∩", "emptyset" to "∅", "varnothing" to "∅",
        "land" to "∧", "lor" to "∨", "neg" to "¬", "therefore" to "∴",
        "dots" to "…", "cdots" to "⋯", "ldots" to "…",
        "quad" to "  ", "qquad" to "    ", "," to " ", ";" to " ", "!" to ""
    )

    private val functionNames = setOf(
        "sin", "cos", "tan", "sec", "csc", "cot",
        "arcsin", "arccos", "arctan", "sinh", "cosh", "tanh",
        "ln", "log", "exp", "det", "dim", "ker", "sup", "inf", "max", "min", "arg", "Re", "Im"
    )

    fun parse(latex: String): LatexNode {
        val state = ParserState(latex.trim())
        return parseSequence(state, stopAt = null)
    }

    private class ParserState(val src: String) {
        var pos = 0
        fun hasNext(): Boolean = pos < src.length
        fun peek(): Char = src[pos]
        fun startsWith(prefix: String): Boolean = src.startsWith(prefix, pos)
        fun consume(count: Int = 1) {
            pos = (pos + count).coerceAtMost(src.length)
        }
        fun skipWhitespace() {
            while (pos < src.length && src[pos].isWhitespace()) pos++
        }
    }

    private fun parseSequence(state: ParserState, stopAt: Set<String>?): LatexNode {
        val nodes = mutableListOf<LatexNode>()
        while (state.hasNext()) {
            state.skipWhitespace()
            if (!state.hasNext()) break
            if (stopAt != null && stopAt.any { state.startsWith(it) }) break
            nodes.add(parseAtomWithScripts(state))
        }
        return if (nodes.size == 1) nodes.first() else LatexNode.Sequence(nodes)
    }

    private fun parseAtomWithScripts(state: ParserState): LatexNode {
        val base = parsePrimaryAtom(state)
        var sub: LatexNode? = null
        var sup: LatexNode? = null

        while (true) {
            state.skipWhitespace()
            if (!state.hasNext()) break
            when (state.peek()) {
                '_' -> {
                    state.consume()
                    sub = parseGroupOrSingle(state)
                }
                '^' -> {
                    state.consume()
                    sup = parseGroupOrSingle(state)
                }
                else -> break
            }
        }

        if (sub == null && sup == null) return base
        return if (base is LatexNode.BigOperator) {
            base.copy(sub = sub ?: base.sub, sup = sup ?: base.sup)
        } else {
            LatexNode.Script(base = base, sup = sup, sub = sub)
        }
    }

    private fun parseGroupOrSingle(state: ParserState): LatexNode {
        state.skipWhitespace()
        if (!state.hasNext()) return LatexNode.Text("")
        return if (state.peek() == '{') {
            state.consume()
            val content = parseSequence(state, setOf("}"))
            if (state.hasNext() && state.peek() == '}') state.consume()
            content
        } else {
            parsePrimaryAtom(state)
        }
    }

    private fun parsePrimaryAtom(state: ParserState): LatexNode {
        state.skipWhitespace()
        if (!state.hasNext()) return LatexNode.Text("")
        val c = state.peek()
        return when {
            c == '{' -> {
                state.consume()
                val inner = parseSequence(state, setOf("}"))
                if (state.hasNext() && state.peek() == '}') state.consume()
                inner
            }
            c == '\\' -> parseCommand(state)
            c.isDigit() || c == '.' -> {
                val sb = StringBuilder()
                while (state.hasNext() && (state.peek().isDigit() || state.peek() == '.')) {
                    sb.append(state.peek())
                    state.consume()
                }
                LatexNode.Text(sb.toString(), italic = false)
            }
            c.isLetter() -> {
                state.consume()
                LatexNode.Text(c.toString(), italic = true)
            }
            c in charArrayOf('+', '-', '=', '<', '>', '(', ')', '[', ']', ',', ':', ';', '|', '!', '\'') -> {
                state.consume()
                val text = if (c == '-') "−" else c.toString()
                val padded = if (c in charArrayOf('+', '-', '=', '<', '>')) " $text " else text
                LatexNode.Text(padded, italic = false)
            }
            else -> {
                state.consume()
                LatexNode.Text(c.toString(), italic = false)
            }
        }
    }

    private fun parseCommand(state: ParserState): LatexNode {
        state.consume() // skip '\'
        if (!state.hasNext()) return LatexNode.Text("")
        if (!state.peek().isLetter()) {
            val sym = state.peek().toString()
            state.consume()
            return LatexNode.Text(symbolMap[sym] ?: sym)
        }
        val sb = StringBuilder()
        while (state.hasNext() && state.peek().isLetter()) {
            sb.append(state.peek())
            state.consume()
        }
        val cmd = sb.toString()

        return when (cmd) {
            "frac", "dfrac", "tfrac" -> {
                val num = parseGroupOrSingle(state)
                val den = parseGroupOrSingle(state)
                LatexNode.Fraction(num, den)
            }
            "sqrt" -> {
                state.skipWhitespace()
                var index: LatexNode? = null
                if (state.hasNext() && state.peek() == '[') {
                    state.consume()
                    index = parseSequence(state, setOf("]"))
                    if (state.hasNext() && state.peek() == ']') state.consume()
                }
                val rad = parseGroupOrSingle(state)
                LatexNode.Radical(rad, index)
            }
            "int" -> LatexNode.BigOperator("∫", null, null)
            "iint" -> LatexNode.BigOperator("∬", null, null)
            "iiint" -> LatexNode.BigOperator("∭", null, null)
            "oint" -> LatexNode.BigOperator("∮", null, null)
            "sum" -> LatexNode.BigOperator("∑", null, null)
            "prod" -> LatexNode.BigOperator("∏", null, null)
            "lim" -> LatexNode.BigOperator("lim", null, null)
            "mathbb" -> {
                val inner = parseGroupOrSingle(state)
                val letter = extractPlainText(inner)
                val mapped = when (letter) {
                    "R" -> "ℝ"
                    "C" -> "ℂ"
                    "Z" -> "ℤ"
                    "N" -> "ℕ"
                    "Q" -> "ℚ"
                    else -> letter
                }
                LatexNode.Text(mapped, bold = true)
            }
            "text", "mathrm", "operatorname" -> {
                val inner = parseGroupOrSingle(state)
                LatexNode.Text(extractPlainText(inner), italic = false)
            }
            "mathbf" -> {
                val inner = parseGroupOrSingle(state)
                LatexNode.Text(extractPlainText(inner), bold = true)
            }
            "left" -> {
                val leftDelim = readDelimiter(state)
                val inner = parseSequence(state, setOf("\\right"))
                val rightDelim = if (state.startsWith("\\right")) {
                    state.consume("\\right".length)
                    readDelimiter(state)
                } else ""
                LatexNode.Delimited(leftDelim, rightDelim, inner)
            }
            "begin" -> {
                val env = extractPlainText(parseGroupOrSingle(state))
                if (env.endsWith("matrix")) {
                    parseMatrixEnv(state, env)
                } else {
                    parseSequence(state, setOf("\\end{$env}"))
                }
            }
            in functionNames -> LatexNode.Text(cmd, italic = false)
            else -> LatexNode.Text(symbolMap[cmd] ?: cmd, italic = false)
        }
    }

    private fun readDelimiter(state: ParserState): String {
        state.skipWhitespace()
        if (!state.hasNext()) return ""
        return if (state.peek() == '\\') {
            state.consume()
            if (state.startsWith("{")) { state.consume(); "{" }
            else if (state.startsWith("}")) { state.consume(); "}" }
            else if (state.startsWith("langle")) { state.consume(6); "⟨" }
            else if (state.startsWith("rangle")) { state.consume(6); "⟩" }
            else if (state.startsWith("lvert") || state.startsWith("rvert")) { state.consume(5); "|" }
            else ""
        } else {
            val ch = state.peek()
            state.consume()
            if (ch == '.') "" else ch.toString()
        }
    }

    private fun parseMatrixEnv(state: ParserState, env: String): LatexNode {
        val rows = mutableListOf<MutableList<LatexNode>>()
        var currentRow = mutableListOf<LatexNode>()
        val endTag = "\\end{$env}"
        while (state.hasNext() && !state.startsWith(endTag)) {
            val cell = parseSequence(state, setOf("&", "\\\\", endTag))
            currentRow.add(cell)
            when {
                state.startsWith("&") -> state.consume(1)
                state.startsWith("\\\\") -> {
                    state.consume(2)
                    rows.add(currentRow)
                    currentRow = mutableListOf()
                }
                else -> break
            }
        }
        if (currentRow.isNotEmpty()) rows.add(currentRow)
        if (state.startsWith(endTag)) state.consume(endTag.length)

        val (l, r) = when (env) {
            "bmatrix" -> "[" to "]"
            "vmatrix" -> "|" to "|"
            "Bmatrix" -> "{" to "}"
            else -> "(" to ")"
        }
        return LatexNode.Matrix(rows, l, r)
    }

    private fun extractPlainText(node: LatexNode): String = when (node) {
        is LatexNode.Text -> node.value
        is LatexNode.Sequence -> node.nodes.joinToString("") { extractPlainText(it) }
        else -> ""
    }
}
