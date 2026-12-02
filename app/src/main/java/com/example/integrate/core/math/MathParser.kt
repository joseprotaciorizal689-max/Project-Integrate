package com.example.integrate.core.math

sealed interface ParseResult {
    data class Success(val expr: MathExpr) : ParseResult
    data class Error(val message: String, val position: Int = 0) : ParseResult
}

object MathParser {

    private sealed interface Token {
        data class Num(val value: Double, val pos: Int) : Token
        data class Ident(val name: String, val pos: Int) : Token
        data class Op(val ch: Char, val pos: Int) : Token
        data class LParen(val pos: Int) : Token
        data class RParen(val pos: Int) : Token
        data class Bar(val pos: Int) : Token
    }

    private val functionMap = mapOf(
        "sin" to UnaryFunction.SIN,
        "cos" to UnaryFunction.COS,
        "tan" to UnaryFunction.TAN,
        "sec" to UnaryFunction.SEC,
        "csc" to UnaryFunction.CSC,
        "cot" to UnaryFunction.COT,
        "asin" to UnaryFunction.ASIN,
        "arcsin" to UnaryFunction.ASIN,
        "acos" to UnaryFunction.ACOS,
        "arccos" to UnaryFunction.ACOS,
        "atan" to UnaryFunction.ATAN,
        "arctan" to UnaryFunction.ATAN,
        "sinh" to UnaryFunction.SINH,
        "cosh" to UnaryFunction.COSH,
        "tanh" to UnaryFunction.TANH,
        "ln" to UnaryFunction.LN,
        "log" to UnaryFunction.LOG10,
        "log10" to UnaryFunction.LOG10,
        "exp" to UnaryFunction.EXP,
        "sqrt" to UnaryFunction.SQRT,
        "abs" to UnaryFunction.ABS
    )

    fun parse(rawInput: String): ParseResult {
        val normalized = normalizeInput(rawInput)
        if (normalized.isBlank()) {
            return ParseResult.Error("Expression is empty", 0)
        }
        return try {
            val tokens = tokenize(normalized)
            if (tokens.isEmpty()) {
                return ParseResult.Error("No mathematical tokens found", 0)
            }
            val parser = RecursiveParser(tokens)
            val expr = parser.parseExpression()
            if (parser.hasRemaining()) {
                val tok = parser.peek()
                return ParseResult.Error("Unexpected token near position ${tokenPos(tok)}", tokenPos(tok))
            }
            ParseResult.Success(expr)
        } catch (e: ParseException) {
            ParseResult.Error(e.message ?: "Syntax error", e.pos)
        }
    }

    fun parseOrNull(rawInput: String): MathExpr? = (parse(rawInput) as? ParseResult.Success)?.expr

    fun normalizeInput(raw: String): String {
        var s = raw.trim()
            .replace("−", "-")
            .replace("–", "-")
            .replace("×", "*")
            .replace("·", "*")
            .replace("÷", "/")
            .replace("π", "pi")
            .replace("√", "sqrt")
            .replace("²", "^2")
            .replace("³", "^3")
            .replace("⁴", "^4")
            .replace("⁵", "^5")
            .replace("**", "^")

        // Normalize basic LaTeX commands if entered
        s = s.replace("\\cdot", "*")
            .replace("\\times", "*")
            .replace("\\div", "/")
            .replace("\\pi", "pi")
            .replace("\\sin", "sin")
            .replace("\\cos", "cos")
            .replace("\\tan", "tan")
            .replace("\\sec", "sec")
            .replace("\\csc", "csc")
            .replace("\\cot", "cot")
            .replace("\\arcsin", "asin")
            .replace("\\arccos", "acos")
            .replace("\\arctan", "atan")
            .replace("\\ln", "ln")
            .replace("\\log", "log")
            .replace("\\exp", "exp")
            .replace("\\sqrt", "sqrt")
            .replace("\\left(", "(")
            .replace("\\right)", ")")
            .replace("\\left|", "|")
            .replace("\\right|", "|")

        // Convert \frac{a}{b} iteratively for simple/nested braces
        while (s.contains("\\frac{")) {
            val idx = s.indexOf("\\frac{")
            val firstClose = findMatchingBrace(s, idx + 5) ?: break
            val num = s.substring(idx + 6, firstClose)
            if (firstClose + 1 >= s.length || s[firstClose + 1] != '{') break
            val secondClose = findMatchingBrace(s, firstClose + 1) ?: break
            val den = s.substring(firstClose + 2, secondClose)
            s = s.substring(0, idx) + "(($num)/($den))" + s.substring(secondClose + 1)
        }

        s = s.replace("{", "(").replace("}", ")")
        return s
    }

    private fun findMatchingBrace(s: String, openIndex: Int): Int? {
        if (openIndex !in s.indices || s[openIndex] != '{') return null
        var depth = 0
        for (i in openIndex until s.length) {
            when (s[i]) {
                '{' -> depth++
                '}' -> {
                    depth--
                    if (depth == 0) return i
                }
            }
        }
        return null
    }

    private fun tokenize(input: String): List<Token> {
        val rawTokens = mutableListOf<Token>()
        var i = 0
        while (i < input.length) {
            val c = input[i]
            when {
                c.isWhitespace() -> i++
                c.isDigit() || (c == '.' && i + 1 < input.length && input[i + 1].isDigit()) -> {
                    val start = i
                    var seenDot = (c == '.')
                    i++
                    while (i < input.length) {
                        val ch = input[i]
                        if (ch.isDigit()) {
                            i++
                        } else if (ch == '.' && !seenDot) {
                            seenDot = true
                            i++
                        } else {
                            break
                        }
                    }
                    val numStr = input.substring(start, i)
                    val value = numStr.toDoubleOrNull()
                        ?: throw ParseException("Invalid number '$numStr'", start)
                    rawTokens.add(Token.Num(value, start))
                }
                c.isLetter() -> {
                    val start = i
                    i++
                    while (i < input.length && (input[i].isLetterOrDigit() || input[i] == '_')) {
                        i++
                    }
                    val ident = input.substring(start, i)
                    rawTokens.add(Token.Ident(ident, start))
                }
                c in charArrayOf('+', '-', '*', '/', '^') -> {
                    rawTokens.add(Token.Op(c, i))
                    i++
                }
                c == '(' -> {
                    rawTokens.add(Token.LParen(i))
                    i++
                }
                c == ')' -> {
                    rawTokens.add(Token.RParen(i))
                    i++
                }
                c == '|' -> {
                    rawTokens.add(Token.Bar(i))
                    i++
                }
                else -> throw ParseException("Unsupported character '$c'", i)
            }
        }

        // Insert implicit multiplication tokens where mathematically implied:
        // e.g. 2x, 2(x+1), (x+1)(x-1), x sin(x), x(x+1), pi x
        val withImplicitMul = mutableListOf<Token>()
        for (idx in rawTokens.indices) {
            val curr = rawTokens[idx]
            if (idx > 0) {
                val prev = rawTokens[idx - 1]
                val prevEndsValue = prev is Token.Num || prev is Token.RParen ||
                    (prev is Token.Ident && !functionMap.containsKey(prev.name.lowercase()))
                val currStartsValue = curr is Token.Num || curr is Token.LParen || curr is Token.Ident
                if (prevEndsValue && currStartsValue) {
                    withImplicitMul.add(Token.Op('*', tokenPos(curr)))
                }
            }
            withImplicitMul.add(curr)
        }
        return withImplicitMul
    }

    private fun tokenPos(token: Token): Int = when (token) {
        is Token.Num -> token.pos
        is Token.Ident -> token.pos
        is Token.Op -> token.pos
        is Token.LParen -> token.pos
        is Token.RParen -> token.pos
        is Token.Bar -> token.pos
    }

    private class ParseException(message: String, val pos: Int) : RuntimeException(message)

    private class RecursiveParser(private val tokens: List<Token>) {
        private var pos = 0

        fun hasRemaining(): Boolean = pos < tokens.size
        fun peek(): Token = tokens[pos]
        private fun consume(): Token = tokens[pos++]

        fun parseExpression(): MathExpr = parseAddSub()

        private fun parseAddSub(): MathExpr {
            var left = parseMulDiv()
            while (hasRemaining()) {
                val next = peek()
                if (next is Token.Op && (next.ch == '+' || next.ch == '-')) {
                    consume()
                    val right = parseMulDiv()
                    left = MathExpr.BinaryOp(
                        if (next.ch == '+') BinaryOperator.ADD else BinaryOperator.SUB,
                        left,
                        right
                    )
                } else {
                    break
                }
            }
            return left
        }

        private fun parseMulDiv(): MathExpr {
            var left = parseUnary()
            while (hasRemaining()) {
                val next = peek()
                if (next is Token.Op && (next.ch == '*' || next.ch == '/')) {
                    consume()
                    val right = parseUnary()
                    left = MathExpr.BinaryOp(
                        if (next.ch == '*') BinaryOperator.MUL else BinaryOperator.DIV,
                        left,
                        right
                    )
                } else {
                    break
                }
            }
            return left
        }

        private fun parseUnary(): MathExpr {
            if (hasRemaining()) {
                val next = peek()
                if (next is Token.Op && next.ch == '-') {
                    consume()
                    return MathExpr.UnaryOp(UnaryFunction.NEG, parseUnary())
                }
                if (next is Token.Op && next.ch == '+') {
                    consume()
                    return parseUnary()
                }
            }
            return parsePower()
        }

        private fun parsePower(): MathExpr {
            val base = parsePrimary()
            if (hasRemaining()) {
                val next = peek()
                if (next is Token.Op && next.ch == '^') {
                    consume()
                    val exponent = parseUnary() // Right-associative: x^2^3 = x^(2^3), x^-2
                    return MathExpr.BinaryOp(BinaryOperator.POW, base, exponent)
                }
            }
            return base
        }

        private fun parsePrimary(): MathExpr {
            if (!hasRemaining()) {
                throw ParseException("Unexpected end of expression", tokens.lastOrNull()?.let { tokenPos(it) } ?: 0)
            }
            return when (val tok = consume()) {
                is Token.Num -> MathExpr.NumberLiteral(tok.value)
                is Token.LParen -> {
                    val inner = parseExpression()
                    if (!hasRemaining() || peek() !is Token.RParen) {
                        throw ParseException("Missing closing ')'", tok.pos)
                    }
                    consume()
                    inner
                }
                is Token.Bar -> {
                    val inner = parseExpression()
                    if (!hasRemaining() || peek() !is Token.Bar) {
                        throw ParseException("Missing closing '|'", tok.pos)
                    }
                    consume()
                    MathExpr.UnaryOp(UnaryFunction.ABS, inner)
                }
                is Token.Ident -> {
                    val lower = tok.name.lowercase()
                    val fn = functionMap[lower]
                    if (fn != null) {
                        val arg = if (hasRemaining() && peek() is Token.LParen) {
                            consume()
                            val inner = parseExpression()
                            if (!hasRemaining() || peek() !is Token.RParen) {
                                throw ParseException("Missing ')' after ${tok.name}(...", tok.pos)
                            }
                            consume()
                            inner
                        } else {
                            // Support sin x or ln x without parentheses
                            parsePower()
                        }
                        MathExpr.UnaryOp(fn, arg)
                    } else if (lower == "pi") {
                        MathExpr.ConstantSymbol(MathConstant.PI_CONST)
                    } else if (lower == "e") {
                        MathExpr.ConstantSymbol(MathConstant.E_CONST)
                    } else if (tok.name.length > 1 && tok.name.all { it.isLetter() } &&
                        !tok.name.equals("theta", ignoreCase = true)
                    ) {
                        // Split multi-letter variable strings like xy into x * y
                        tok.name.map<MathExpr> { MathExpr.Variable(it.toString()) }
                            .reduce { acc, v -> MathExpr.BinaryOp(BinaryOperator.MUL, acc, v) }
                    } else {
                        MathExpr.Variable(tok.name)
                    }
                }
                is Token.Op -> throw ParseException("Unexpected operator '${tok.ch}'", tok.pos)
                is Token.RParen -> throw ParseException("Unexpected ')'", tok.pos)
            }
        }
    }
}
