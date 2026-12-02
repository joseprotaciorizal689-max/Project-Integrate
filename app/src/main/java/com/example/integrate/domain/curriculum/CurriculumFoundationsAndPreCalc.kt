package com.example.integrate.domain.curriculum

object CurriculumFoundationsAndPreCalc {
    val topics: List<CurriculumTopic> = listOf(
        CurriculumTopic(
            id = "found_arithmetic_fractions",
            strand = MathStrand.FOUNDATIONS,
            moduleName = "Number Systems & Operations",
            title = "Arithmetic, Fractions & Proportions",
            description = "Master rational numbers, fraction arithmetic, percentages, ratios, and proportional scaling.",
            difficulty = 1,
            learningObjectives = listOf(
                "Add, subtract, multiply, and divide rational fractions cleanly",
                "Convert flexibly between fractions, decimals, and percentages",
                "Solve proportional scaling problems without cross-multiplication blind spots"
            ),
            prerequisiteIds = emptyList(),
            relatedTopicIds = listOf("found_exponents_radicals", "found_algebra_equations"),
            level1Intuitive = IntuitiveContent(
                hook = "Why do we need a common denominator before adding slices of pizza?",
                explanation = "A fraction tells you two things: the bottom number (denominator) sets the size of each piece, and the top number (numerator) counts how many pieces you have. You cannot directly add halves and thirds until you slice them into the same size (sixths).",
                analogy = "Adding 1/2 + 1/3 is like adding 1 meter + 1 foot: convert both into the same unit first.",
                realWorldExample = "Scaling a recipe for 6 guests when the recipe serves 4 means multiplying every ingredient by the ratio 6/4 = 3/2."
            ),
            level2Visual = VisualContent(
                summary = "Explore proportional lines \$y = \\frac{a}{b} x\$ where the slope IS the constant ratio.",
                defaultExpression = "0.75*x",
                secondaryExpression = "1.5*x",
                recommendedLab = LabMode.FUNCTION_EXPLORER,
                experimentPrompt = "Compare \$y = \\frac{3}{4}x\$ and \$y = \\frac{3}{2}x\$ to see how doubling the numerator doubles the growth rate."
            ),
            level3Formal = FormalContent(
                formalSummary = "A rational number is an equivalence class of pairs \$(p, q) \\in \\mathbb{Z} \\times (\\mathbb{Z} \\setminus \\{0\\})\$ written \$\\frac{p}{q}\$.",
                keyDefinitionsLatex = listOf(
                    "\\frac{a}{b} + \\frac{c}{d} = \\frac{ad + bc}{bd}, \\quad b, d \\neq 0",
                    "\\frac{a}{b} \\cdot \\frac{c}{d} = \\frac{ac}{bd}, \\quad \\frac{a}{b} \\div \\frac{c}{d} = \\frac{ad}{bc}"
                ),
                keyRules = listOf(
                    "Never cancel terms across addition: (x + 2)/2 != x + 1",
                    "Division by zero is undefined in real arithmetic"
                ),
                derivation = "To add \$\\frac{a}{b} + \\frac{c}{d}\$, multiply the first by \$\\frac{d}{d}\$ and the second by \$\\frac{b}{b}\$ so both share denominator \$bd\$: \$\$ \\frac{ad}{bd} + \\frac{bc}{bd} = \\frac{ad+bc}{bd} \$\$",
                misconceptions = listOf(
                    "Adding numerators and denominators directly: 1/2 + 1/3 is NOT 2/5.",
                    "Canceling terms instead of factors in rational expressions."
                )
            ),
            level4Rigor = RigorContent(
                formalDefinition = "The field \$\\mathbb{Q}\$ is constructed as the field of fractions of the integral domain \$\\mathbb{Z}\$, modulo \$(a,b) \\sim (c,d) \\iff ad = bc\$.",
                theoremStatementLatex = "\\forall x, y \\in \\mathbb{Q} \\text{ with } x < y, \\; \\exists z \\in \\mathbb{Q} \\text{ such that } x < z < y",
                proofOutline = "Take \$z = \\frac{x + y}{2}\$. Since \$\\mathbb{Q}\$ is closed under addition and division by \$2 \\neq 0\$, \$z \\in \\mathbb{Q}\$ and \$x < z < y\$, proving \$\\mathbb{Q}\$ is dense in itself.",
                edgeCases = listOf("Zero denominator makes the equivalence class invalid.", "Negative signs: -a/b = a/(-b) = -(a/b)."),
                counterexample = "The diagonal of a unit square, \$\\sqrt{2}\$, cannot be written as \$p/q\$, proving \$\\mathbb{Q}\$ is incomplete."
            ),
            workedExamples = listOf(
                WorkedExample(
                    title = "Rational Sum with Unlike Denominators",
                    problemLatex = "\\frac{3}{4} + \\frac{5}{6}",
                    steps = listOf(
                        "Find least common denominator of 4 and 6: \$\\text{lcm}(4,6) = 12\$.",
                        "Rewrite \$\\frac{3}{4} = \\frac{9}{12}\$ and \$\\frac{5}{6} = \\frac{10}{12}\$.",
                        "Add numerators: \$\\frac{9 + 10}{12} = \\frac{19}{12}\$."
                    ),
                    solutionLatex = "\\frac{19}{12}"
                )
            ),
            exercises = listOf(
                LessonExercise(
                    id = "ex_frac_1",
                    topicId = "found_arithmetic_fractions",
                    prompt = "Compute the exact value of (2/3) + (3/4).",
                    promptLatex = "\\frac{2}{3} + \\frac{3}{4}",
                    type = QuestionType.SYMBOLIC,
                    difficulty = 2,
                    expectedAnswer = "17/12",
                    hints = listOf("Use common denominator 12.", "2/3 = 8/12 and 3/4 = 9/12."),
                    fullSolution = "8/12 + 9/12 = 17/12.",
                    concepts = listOf("fraction addition", "common denominator")
                )
            ),
            masteryCriteria = "Solve fraction operations and proportions without arithmetic or cancellation errors.",
            summaryPoints = listOf("Common denominators align unit sizes", "Factors cancel, addends do not", "Ratios stay invariant under equal scaling")
        ),
        CurriculumTopic(
            id = "found_exponents_radicals",
            strand = MathStrand.FOUNDATIONS,
            moduleName = "Powers & Roots",
            title = "Exponents, Radicals & Algebraic Laws",
            description = "Understand integer and rational exponents, square/cube roots, and algebraic manipulation.",
            difficulty = 2,
            learningObjectives = listOf(
                "Apply product, quotient, and power rules for exponents",
                "Convert fractional exponents \$x^{p/q}\$ to radical notation",
                "Avoid false linearity traps like \$(a+b)^2 = a^2 + b^2\$"
            ),
            prerequisiteIds = listOf("found_arithmetic_fractions"),
            relatedTopicIds = listOf("found_algebra_equations", "precalc_exp_log"),
            level1Intuitive = IntuitiveContent(
                hook = "Exponents compress repeated multiplication the same way multiplication compresses repeated addition.",
                explanation = "Writing \$2^5\$ simply means multiply five copies of \$2\$. Fractional powers like \$9^{1/2}\$ ask the reverse question: what number multiplied by itself twice gives \$9\$?",
                analogy = "If \$x^2\$ is finding the area of a square from its side length, \$\\sqrt{A} = A^{1/2}\$ recovers the side length from the area.",
                realWorldExample = "Compound interest and bacterial growth double or triple over fixed time steps using integer powers."
            ),
            level2Visual = VisualContent(
                summary = "Compare \$y = x^2\$, \$y = x^3\$, and \$y = \\sqrt{x}\$ across \$[0, 4]\$.",
                defaultExpression = "x^2",
                secondaryExpression = "sqrt(x)",
                recommendedLab = LabMode.FUNCTION_EXPLORER,
                experimentPrompt = "Notice how \$y = x^2\$ and \$y = \\sqrt{x}\$ reflect across the line \$y = x\$ for \$x \\ge 0\$."
            ),
            level3Formal = FormalContent(
                formalSummary = "For \$a > 0\$ and rational \$m/n\$, \$a^{m/n} = (\\sqrt[n]{a})^m\$.",
                keyDefinitionsLatex = listOf(
                    "a^m \\cdot a^n = a^{m+n}, \\quad \\frac{a^m}{a^n} = a^{m-n}, \\quad (a^m)^n = a^{mn}",
                    "a^{-n} = \\frac{1}{a^n}, \\quad a^{1/n} = \\sqrt[n]{a}"
                ),
                keyRules = listOf(
                    "Power of a product distributes: (ab)^n = a^n b^n",
                    "Power of a sum does NOT distribute: (a+b)^2 = a^2 + 2ab + b^2"
                ),
                derivation = "Setting \$a^0 \\cdot a^n = a^{0+n} = a^n\$ forces \$a^0 = 1\$ for \$a \\neq 0\$. Similarly \$a^{-n} \\cdot a^n = a^0 = 1\$ forces \$a^{-n} = 1/a^n\$.",
                misconceptions = listOf("Claiming \$\\sqrt{a^2 + b^2} = a + b\$.", "Confusing \$-3^2 = -9\$ with \$(-3)^2 = 9\$.")
            ),
            level4Rigor = RigorContent(
                formalDefinition = "For \$a > 0\$ and arbitrary \$x \\in \\mathbb{R}\$, \$a^x\$ is rigorously defined via \$\\exp(x \\ln a)\$.",
                theoremStatementLatex = "\\forall a > 0, \\; \\forall x,y \\in \\mathbb{R}: \\; a^{x+y} = a^x a^y",
                proofOutline = "Using \$\\exp(u+v) = \\exp(u)\\exp(v)\$, \$a^{x+y} = e^{(x+y)\\ln a} = e^{x\\ln a} e^{y\\ln a} = a^x a^y\$.",
                edgeCases = listOf("0^0 is an indeterminate form in limits, though 1 in combinatorics.", "Even roots of negative numbers require complex numbers \$\\mathbb{C}\$."),
                counterexample = "\$(-1)^{2 \\cdot (1/2)} = (-1)^1 = -1\$, whereas \$((-1)^2)^{1/2} = \\sqrt{1} = 1\$, showing \$(a^m)^n = a^{mn}\$ can fail for negative bases and fractional exponents."
            ),
            workedExamples = listOf(
                WorkedExample(
                    title = "Simplifying Fractional & Negative Exponents",
                    problemLatex = "\\frac{x^{3/2} \\cdot x^{-1/2}}{x^{-2}}",
                    steps = listOf(
                        "Add exponents in numerator: \$3/2 + (-1/2) = 1\$, giving \$x^1\$.",
                        "Subtract denominator exponent: \$1 - (-2) = 3\$."
                    ),
                    solutionLatex = "x^3"
                )
            ),
            exercises = listOf(
                LessonExercise(
                    id = "ex_exp_1",
                    topicId = "found_exponents_radicals",
                    prompt = "Simplify (x^3 * x^4) / x^2.",
                    promptLatex = "\\frac{x^3 \\cdot x^4}{x^2}",
                    type = QuestionType.SYMBOLIC,
                    difficulty = 2,
                    expectedAnswer = "x^5",
                    hints = listOf("Add exponents when multiplying same bases.", "Subtract exponent in denominator."),
                    fullSolution = "x^(3+4-2) = x^5.",
                    concepts = listOf("exponent laws")
                )
            ),
            masteryCriteria = "Convert effortlessly between radical and rational-exponent forms when preparing calculus derivatives.",
            summaryPoints = listOf("Multiply bases -> add exponents", "Negative exponents mean reciprocals", "Fractional exponents express roots")
        ),
        CurriculumTopic(
            id = "found_algebra_equations",
            strand = MathStrand.FOUNDATIONS,
            moduleName = "Algebra & Polynomials",
            title = "Algebraic Manipulation, Equations & Factoring",
            description = "Solve linear and quadratic equations, inequalities, polynomials, and rational expressions.",
            difficulty = 2,
            learningObjectives = listOf(
                "Factor quadratics and recognize difference of squares",
                "Solve equations while guarding against extraneous or division-by-zero roots",
                "Manipulate inequalities safely when multiplying by negative values"
            ),
            prerequisiteIds = listOf("found_exponents_radicals"),
            relatedTopicIds = listOf("found_functions", "precalc_poly_rational"),
            level1Intuitive = IntuitiveContent(
                hook = "An equation is a balanced scale: whatever you do to one pan, you must do to the other.",
                explanation = "Algebra lets us reason about unknown numbers as symbols (\$x\$) and uncover their value by reversing operations in reverse order, or by factoring products to zero.",
                analogy = "Factoring \$x^2 - 9 = (x-3)(x+3)\$ turns an addition puzzle into a multiplication puzzle where if a product is zero, one factor must be zero.",
                realWorldExample = "Finding the break-even production quantity where Revenue\$(x)\$ equals Cost\$(x)\$."
            ),
            level2Visual = VisualContent(
                summary = "Roots of \$f(x) = x^2 - 5x + 6\$ appear wherever the parabola crosses the \$x\$-axis.",
                defaultExpression = "x^2 - 5*x + 6",
                recommendedLab = LabMode.FUNCTION_EXPLORER,
                experimentPrompt = "Zoom in near \$x = 2\$ and \$x = 3\$ to verify the zeros visually."
            ),
            level3Formal = FormalContent(
                formalSummary = "Zero-Product Property in an integral domain: \$AB = 0 \\iff A = 0 \\text{ or } B = 0\$.",
                keyDefinitionsLatex = listOf(
                    "ax^2 + bx + c = 0 \\implies x = \\frac{-b \\pm \\sqrt{b^2 - 4ac}}{2a}",
                    "a^2 - b^2 = (a - b)(a + b)"
                ),
                keyRules = listOf(
                    "Multiplying or dividing an inequality by a negative flips its direction.",
                    "Never divide both sides of an equation by a variable expression without checking whether it can be 0."
                ),
                derivation = "Completing the square on \$ax^2 + bx + c = 0\$ isolates \$(x + \\frac{b}{2a})^2 = \\frac{b^2 - 4ac}{4a^2}\$, yielding the quadratic formula.",
                misconceptions = listOf("Dividing \$x^2 = 3x\$ by \$x\$ and losing the root \$x = 0\$.")
            ),
            level4Rigor = RigorContent(
                formalDefinition = "A polynomial \$P(x) \\in \\mathbb{R}[x]\$ has root \$r\$ iff \$(x - r)\$ divides \$P(x)\$ in \$\\mathbb{R}[x]\$.",
                theoremStatementLatex = "P(r) = 0 \\iff \\exists Q(x) \\in \\mathbb{R}[x] : P(x) = (x - r)Q(x)",
                proofOutline = "By Euclidean division, \$P(x) = (x - r)Q(x) + R\$ where \$\\deg(R) < 1\$ so \$R\$ is constant. Evaluating at \$x=r\$ gives \$R = P(r)\$.",
                edgeCases = listOf("Discriminant \$\\Delta < 0\$ yields complex conjugate roots.", "Rational equations require checking excluded denominator zeros."),
                counterexample = "Equation \$\\frac{x-1}{x-1} = 2\$ has NO solution even though multiplying by \$(x-1)\$ yields \$x-1 = 2x-2 \\implies x=1\$."
            ),
            workedExamples = listOf(
                WorkedExample(
                    title = "Factoring & Solving Quadratic",
                    problemLatex = "x^2 - 5x + 6 = 0",
                    steps = listOf(
                        "Find two integers multiplying to \$+6\$ and adding to \$-5\$: \$-2\$ and \$-3\$.",
                        "Factor: \$(x - 2)(x - 3) = 0\$.",
                        "Apply zero-product property: \$x = 2\$ or \$x = 3\$."
                    ),
                    solutionLatex = "x \\in \\{2, 3\\}"
                )
            ),
            exercises = listOf(
                LessonExercise(
                    id = "ex_alg_1",
                    topicId = "found_algebra_equations",
                    prompt = "Expand and simplify (x + 3)(x - 3) + 9.",
                    promptLatex = "(x + 3)(x - 3) + 9",
                    type = QuestionType.SYMBOLIC,
                    difficulty = 2,
                    expectedAnswer = "x^2",
                    hints = listOf("Use (a+b)(a-b) = a^2 - b^2.", "Then add 9."),
                    fullSolution = "(x^2 - 9) + 9 = x^2.",
                    concepts = listOf("difference of squares", "polynomial simplification")
                )
            ),
            masteryCriteria = "Factor quadratics, preserve zero roots, and maintain equivalence across algebraic steps.",
            summaryPoints = listOf("Zero-product property solves factored equations", "Never divide away a variable root", "Negative multipliers reverse inequalities")
        ),
        CurriculumTopic(
            id = "found_functions",
            strand = MathStrand.FOUNDATIONS,
            moduleName = "Functions & Geometry",
            title = "Functions, Transformations & Composition",
            description = "Understand domain, range, function notation, transformations, inverses, and composition.",
            difficulty = 3,
            learningObjectives = listOf(
                "Interpret \$f(x)\$ as a deterministic rule mapping domain inputs to unique outputs",
                "Predict horizontal and vertical shifts/stretches from \$a f(b(x-h)) + k\$",
                "Compose \$(f \\circ g)(x) = f(g(x))\$ and determine when an inverse \$f^{-1}\$ exists"
            ),
            prerequisiteIds = listOf("found_algebra_equations"),
            relatedTopicIds = listOf("found_trigonometry", "precalc_exp_log", "calc1_limits"),
            level1Intuitive = IntuitiveContent(
                hook = "A function is a reliable vending machine: pressing one button always drops one predictable item.",
                explanation = "You drop an input \$x\$ into the machine \$f\$, and it outputs \$f(x)\$. Composition \$(f \\circ g)(x)\$ simply chains two machines together: the output of \$g\$ feeds directly into \$f\$.",
                analogy = "Converting Celsius to Fahrenheit then doubling the result is function composition \$f(g(C))\$.",
                realWorldExample = "GPS altitude as a function of time, or tax owed as a function of taxable income."
            ),
            level2Visual = VisualContent(
                summary = "Manipulate \$f(x) = (x - 2)^2 + 1\$ vs base \$x^2\$ to see horizontal and vertical shifts.",
                defaultExpression = "(x - 2)^2 + 1",
                secondaryExpression = "x^2",
                recommendedLab = LabMode.FUNCTION_EXPLORER,
                experimentPrompt = "Compare \$x^2\$ and \$(x-2)^2 + 1\$: notice \$(x-2)\$ shifts RIGHT by 2, not left."
            ),
            level3Formal = FormalContent(
                formalSummary = "A function \$f: A \\to B\$ assigns to each \$x \\in A\$ a unique \$f(x) \\in B\$. Composition is \$(f \\circ g)(x) = f(g(x))\$.",
                keyDefinitionsLatex = listOf(
                    "(f \\circ g)(x) = f(g(x))",
                    "f^{-1}(f(x)) = x \\iff f \\text{ is bijective}"
                ),
                keyRules = listOf(
                    "Domain restrictions arise from denominators = 0, negative even roots, and non-positive log arguments.",
                    "Horizontal transformations act inversely to intuition: f(x - h) shifts right by h."
                ),
                derivation = "If \$y = f(x)\$ is one-to-one, swapping roles and solving \$x = f(y)\$ produces \$y = f^{-1}(x)\$, geometrically reflecting across \$y = x\$.",
                misconceptions = listOf("Assuming \$f(a + b) = f(a) + f(b)\$ in general.", "Confusing \$f^{-1}(x)\$ with \$1/f(x)\$.")
            ),
            level4Rigor = RigorContent(
                formalDefinition = "Formally, \$f \\subseteq A \\times B\$ such that \$\\forall a \\in A, \\exists! b \\in B : (a,b) \\in f\$. \$f\$ is injective iff \$f(x_1)=f(x_2) \\implies x_1=x_2\$.",
                theoremStatementLatex = "(f \\circ g)^{-1} = g^{-1} \\circ f^{-1}",
                proofOutline = "Verify \$(g^{-1} \\circ f^{-1}) \\circ (f \\circ g) = g^{-1} \\circ (f^{-1} \\circ f) \\circ g = g^{-1} \\circ \\text{id} \\circ g = \\text{id}\$ (socks-and-shoes rule).",
                edgeCases = listOf("Restricted domains (e.g., \$\\sin(x)\$ on \$[-\\pi/2, \\pi/2]\$) make non-injective functions invertible."),
                counterexample = "\$f(x)=x^2\$ on \$\\mathbb{R}\$ fails injectivity since \$f(-2)=f(2)=4\$, so no global inverse exists without restricting \$x \\ge 0\$."
            ),
            workedExamples = listOf(
                WorkedExample(
                    title = "Evaluating Function Composition",
                    problemLatex = "f(x) = x^2 + 1, \\; g(x) = 2x - 3 \\implies (f \\circ g)(x)",
                    steps = listOf(
                        "Substitute \$g(x)\$ into \$f\$: \$f(2x - 3) = (2x - 3)^2 + 1\$.",
                        "Expand: \$(4x^2 - 12x + 9) + 1 = 4x^2 - 12x + 10\$."
                    ),
                    solutionLatex = "4x^2 - 12x + 10"
                )
            ),
            exercises = listOf(
                LessonExercise(
                    id = "ex_func_1",
                    topicId = "found_functions",
                    prompt = "If f(x) = 2x + 1 and g(x) = x^2, find f(g(x)).",
                    promptLatex = "f(x) = 2x + 1, \\; g(x) = x^2 \\implies f(g(x))",
                    type = QuestionType.SYMBOLIC,
                    difficulty = 2,
                    expectedAnswer = "2*x^2 + 1",
                    hints = listOf("Replace x inside f(x) with x^2."),
                    fullSolution = "f(g(x)) = 2(x^2) + 1 = 2x^2 + 1.",
                    concepts = listOf("function composition")
                )
            ),
            masteryCriteria = "Evaluate compositions, domains, and transformations accurately.",
            summaryPoints = listOf("Each input maps to at most one output", "Composition applies inner function first", "Inverses undo functions and reflect across y = x")
        ),
        CurriculumTopic(
            id = "found_trigonometry",
            strand = MathStrand.FOUNDATIONS,
            moduleName = "Trigonometry & Geometry",
            title = "Trigonometry, Unit Circle & Coordinate Geometry",
            description = "Connect right triangles, the unit circle, radians, trigonometric identities, and analytic geometry.",
            difficulty = 3,
            learningObjectives = listOf(
                "Define \$\\sin\\theta\$ and \$\\cos\\theta\$ as \$y\$- and \$x\$-coordinates on the unit circle",
                "Work natively in radians for calculus compatibility",
                "Apply the Pythagorean identity \$\\sin^2\\theta + \\cos^2\\theta = 1\$"
            ),
            prerequisiteIds = listOf("found_functions"),
            relatedTopicIds = listOf("precalc_trig_polar", "calc1_limits"),
            level1Intuitive = IntuitiveContent(
                hook = "Sine and cosine are simply the vertical and horizontal shadows of a point moving around a circle.",
                explanation = "Imagine riding a Ferris wheel of radius 1. As the wheel turns through angle \$\\theta\$, your height above the center is \$\\sin(\\theta)\$ and your horizontal position is \$\\cos(\\theta)\$.",
                analogy = "Radians measure angle directly by the distance walked along the rim of a radius-1 circle: a full lap is \$2\\pi\$.",
                realWorldExample = "Sound waves, AC electricity, and planetary orbits oscillate using sine and cosine."
            ),
            level2Visual = VisualContent(
                summary = "Inspect wave frequency and phase with \$\\sin(x)\$ and \$\\cos(x)\$.",
                defaultExpression = "sin(x)",
                secondaryExpression = "cos(x)",
                recommendedLab = LabMode.FUNCTION_EXPLORER,
                experimentPrompt = "Observe that \$\\cos(x)\$ is just \$\\sin(x)\$ shifted left by \$\\pi/2 \\approx 1.57\$."
            ),
            level3Formal = FormalContent(
                formalSummary = "On \$x^2 + y^2 = 1\$, an arc of signed length \$\\theta\$ from \$(1,0)\$ ends at \$(\\cos\\theta, \\sin\\theta)\$.",
                keyDefinitionsLatex = listOf(
                    "\\sin^2\\theta + \\cos^2\\theta = 1, \\quad \\tan\\theta = \\frac{\\sin\\theta}{\\cos\\theta}",
                    "\\sin(\\alpha + \\beta) = \\sin\\alpha\\cos\\beta + \\cos\\alpha\\sin\\beta"
                ),
                keyRules = listOf(
                    "Calculus derivatives d/dx(sin x) = cos x ONLY hold when x is measured in radians."
                ),
                derivation = "Since \$(\\cos\\theta, \\sin\\theta)\$ lies on \$x^2 + y^2 = 1\$, substituting immediately gives \$\\cos^2\\theta + \\sin^2\\theta = 1\$. Dividing by \$\\cos^2\\theta\$ gives \$1 + \\tan^2\\theta = \\sec^2\\theta\$.",
                misconceptions = listOf("Using degrees instead of radians in calculus limits or derivatives.")
            ),
            level4Rigor = RigorContent(
                formalDefinition = "Analytically, \$\\sin x\$ and \$\\cos x\$ are defined as the unique solutions to \$y'' + y = 0\$ or via power series \$\\sum (-1)^n x^{2n+1}/(2n+1)!\$.",
                theoremStatementLatex = "\\lim_{x \\to 0} \\frac{\\sin x}{x} = 1",
                proofOutline = "On \$(0, \\pi/2)\$, sector area comparison gives \$\\frac{1}{2}\\sin x \\le \\frac{1}{2}x \\le \\frac{1}{2}\\tan x\$, yielding \$\\cos x \\le \\frac{\\sin x}{x} \\le 1\$. Squeeze Theorem completes the proof.",
                edgeCases = listOf("\$\\tan x\$ has vertical asymptotes at \$x = \\pi/2 + k\\pi\$."),
                counterexample = "In degrees, \$\\lim_{x \\to 0} \\frac{\\sin(x^\\circ)}{x} = \\frac{\\pi}{180} \\neq 1\$."
            ),
            workedExamples = listOf(
                WorkedExample(
                    title = "Finding cos(theta) from sin(theta)",
                    problemLatex = "\\sin\\theta = \\frac{3}{5}, \\; \\theta \\in (0, \\pi/2)",
                    steps = listOf(
                        "Use \$\\sin^2\\theta + \\cos^2\\theta = 1\$: \$(3/5)^2 + \\cos^2\\theta = 1\$.",
                        "\$\\cos^2\\theta = 1 - 9/25 = 16/25\$.",
                        "Since \$\\theta\$ is in Quadrant I, \$\\cos\\theta = +4/5\$."
                    ),
                    solutionLatex = "\\frac{4}{5}"
                )
            ),
            exercises = listOf(
                LessonExercise(
                    id = "ex_trig_1",
                    topicId = "found_trigonometry",
                    prompt = "Evaluate sin(pi/2) + cos(0).",
                    promptLatex = "\\sin(\\pi/2) + \\cos(0)",
                    type = QuestionType.NUMERICAL,
                    difficulty = 1,
                    expectedAnswer = "2",
                    hints = listOf("sin(pi/2) = 1 and cos(0) = 1."),
                    fullSolution = "1 + 1 = 2.",
                    concepts = listOf("unit circle values")
                )
            ),
            masteryCriteria = "Compute unit-circle values in radians and apply Pythagorean identities fluently.",
            summaryPoints = listOf("(cos θ, sin θ) lives on the unit circle", "Radians are mandatory for calculus", "sin²θ + cos²θ = 1 everywhere")
        ),
        CurriculumTopic(
            id = "precalc_exp_log",
            strand = MathStrand.PRECALCULUS,
            moduleName = "Transcendental Functions",
            title = "Exponential & Logarithmic Functions",
            description = "Understand natural base \$e\$, exponential growth/decay, logarithms, and log laws.",
            difficulty = 3,
            learningObjectives = listOf(
                "Relate \$y = b^x\$ and \$x = \\log_b(y)\$ as inverse operations",
                "Apply product, quotient, and power rules of logarithms",
                "Model continuous growth with \$P_0 e^{rt}\$"
            ),
            prerequisiteIds = listOf("found_functions", "found_exponents_radicals"),
            relatedTopicIds = listOf("calc1_deriv_rules", "calc2_ftc"),
            level1Intuitive = IntuitiveContent(
                hook = "Logarithms ask: 'What power must I raise the base to in order to reach this number?'",
                explanation = "Exponentials grow by multiplying repeatedly; logarithms count how many times you multiplied. That is why logarithms turn multiplication into simple addition.",
                analogy = "The Richter earthquake scale and decibel sound scale use \$\\log_{10}\$ so huge multiplicative jumps fit on a compact ruler.",
                realWorldExample = "Carbon-14 radioactive decay \$N(t) = N_0 e^{-\\lambda t}\$ dates ancient artifacts using \$\\ln\$."
            ),
            level2Visual = VisualContent(
                summary = "Plot \$e^x\$ alongside \$\\ln(x)\$ to inspect symmetry across \$y = x\$ and the domain \$x > 0\$ of \$\\ln(x)\$.",
                defaultExpression = "exp(x)",
                secondaryExpression = "ln(x)",
                recommendedLab = LabMode.FUNCTION_EXPLORER,
                experimentPrompt = "Look at \$x = 0\$: \$e^0 = 1\$ while \$\\ln(1) = 0\$. Notice \$\\ln(x)\$ is undefined for \$x \\le 0\$."
            ),
            level3Formal = FormalContent(
                formalSummary = "For \$b > 0, b \\neq 1\$, \$\\log_b(x) = y \\iff b^y = x\$ for \$x > 0\$. The natural logarithm \$\\ln(x)\$ has base \$e \\approx 2.71828\$.",
                keyDefinitionsLatex = listOf(
                    "\\ln(ab) = \\ln a + \\ln b, \\quad \\ln\\left(\\frac{a}{b}\\right) = \\ln a - \\ln b, \\quad \\ln(a^k) = k\\ln a",
                    "\\log_b(x) = \\frac{\\ln x}{\\ln b}"
                ),
                keyRules = listOf(
                    "Domain of ln(u) strictly requires u > 0.",
                    "ln(a + b) CANNOT be split into ln(a) + ln(b)."
                ),
                derivation = "Let \$m = \\ln a\$ and \$n = \\ln b\$, so \$e^m = a\$ and \$e^n = b\$. Then \$ab = e^{m+n}\$, so \$\\ln(ab) = m + n = \\ln a + \\ln b\$.",
                misconceptions = listOf("Writing \$\\ln(x+1) = \\ln x + \\ln 1\$.")
            ),
            level4Rigor = RigorContent(
                formalDefinition = "\$\\ln(x) := \\int_1^x \\frac{1}{t}\\,dt\$ for \$x > 0\$, and \$\\exp\$ is defined as its strictly increasing inverse on \$\\mathbb{R}\$.",
                theoremStatementLatex = "e = \\lim_{n \\to \\infty} \\left(1 + \\frac{1}{n}\\right)^n",
                proofOutline = "Taking \$\\ln\$ of \$(1 + 1/n)^n\$ gives \$n \\ln(1 + 1/n) = \\frac{\\ln(1 + 1/n) - \\ln(1)}{1/n} \\to \\ln'(1) = 1\$, hence the limit is \$e^1 = e\$.",
                edgeCases = listOf("In \$\\mathbb{C}\$, \$\\ln(z)\$ becomes multi-valued due to \$e^{2\\pi i} = 1\$."),
                counterexample = "\$\\ln(x^2) = 2\\ln|x|\$, NOT \$2\\ln(x)\$, when \$x < 0\$ is permitted in the domain."
            ),
            workedExamples = listOf(
                WorkedExample(
                    title = "Solving an Exponential Equation",
                    problemLatex = "3 e^{2x} = 15",
                    steps = listOf(
                        "Divide by 3: \$e^{2x} = 5\$.",
                        "Apply natural logarithm: \$2x = \\ln(5)\$.",
                        "Solve for \$x\$: \$x = \\frac{\\ln(5)}{2}\$."
                    ),
                    solutionLatex = "\\frac{\\ln(5)}{2}"
                )
            ),
            exercises = listOf(
                LessonExercise(
                    id = "ex_exp_log_1",
                    topicId = "precalc_exp_log",
                    prompt = "Simplify ln(e^4) - ln(1).",
                    promptLatex = "\\ln(e^4) - \\ln(1)",
                    type = QuestionType.NUMERICAL,
                    difficulty = 2,
                    expectedAnswer = "4",
                    hints = listOf("ln(e^k) = k and ln(1) = 0."),
                    fullSolution = "4 - 0 = 4.",
                    concepts = listOf("logarithm identities")
                )
            ),
            masteryCriteria = "Manipulate exponential and logarithmic forms while respecting \$u > 0\$ domains.",
            summaryPoints = listOf("Logs invert exponentials", "Logs convert products to sums", "Base e is natural for calculus")
        ),
        CurriculumTopic(
            id = "precalc_trig_polar",
            strand = MathStrand.PRECALCULUS,
            moduleName = "Parametric, Polar & Conics",
            title = "Parametric Curves, Polar Coordinates & Conic Sections",
            description = "Represent motion parametrically, plot polar curves \$r(\\theta)\$, and classify ellipses, parabolas, and hyperbolas.",
            difficulty = 4,
            learningObjectives = listOf(
                "Convert between Cartesian \$(x,y)\$ and Polar \$(r,\\theta)\$ coordinates",
                "Eliminate parameter \$t\$ to relate parametric curves to Cartesian equations",
                "Identify conic sections from quadratic equations"
            ),
            prerequisiteIds = listOf("found_trigonometry", "precalc_exp_log"),
            relatedTopicIds = listOf("calc3_vectors", "calc2_area_volume"),
            level1Intuitive = IntuitiveContent(
                hook = "Instead of telling someone 'go 3 blocks east and 4 blocks north', polar coordinates say 'turn 53 degrees and walk 5 blocks'.",
                explanation = "Parametric equations track \$x(t)\$ and \$y(t)\$ separately over time \$t\$, allowing curves that loop back on themselves—something ordinary functions \$y = f(x)\$ cannot do.",
                analogy = "Radar screens locate aircraft by distance \$r\$ and bearing angle \$\\theta\$.",
                realWorldExample = "Planetary orbits are ellipses with the sun at one focus, naturally expressed in polar coordinates."
            ),
            level2Visual = VisualContent(
                summary = "Inspect conic/polar shapes via Cartesian graphs and polar rose curves in Lab.",
                defaultExpression = "sqrt(9 - x^2)",
                secondaryExpression = "-sqrt(9 - x^2)",
                recommendedLab = LabMode.FUNCTION_EXPLORER,
                experimentPrompt = "Plot top and bottom branches of \$x^2 + y^2 = 9\$ and switch to Polar mode in Lab to explore rose curves."
            ),
            level3Formal = FormalContent(
                formalSummary = "Polar-Cartesian transformation: \$x = r\\cos\\theta, \\; y = r\\sin\\theta, \\; r^2 = x^2 + y^2\$.",
                keyDefinitionsLatex = listOf(
                    "\\frac{x^2}{a^2} + \\frac{y^2}{b^2} = 1 \\text{ (Ellipse)}, \\quad \\frac{x^2}{a^2} - \\frac{y^2}{b^2} = 1 \\text{ (Hyperbola)}",
                    "r = \\frac{ed}{1 + e\\cos\\theta} \\text{ (Conic with eccentricity } e\\text{)}"
                ),
                keyRules = listOf(
                    "Parametric slope: dy/dx = (dy/dt) / (dx/dt) when dx/dt != 0."
                ),
                derivation = "Completing the square on \$Ax^2 + Cy^2 + Dx + Ey + F = 0\$ reveals the center and semi-axes of the conic.",
                misconceptions = listOf("Thinking a polar point \$(r,\\theta)\$ has unique coordinates; \$(r,\\theta) = (-r, \\theta + \\pi)\$.")
            ),
            level4Rigor = RigorContent(
                formalDefinition = "A plane curve is a smooth map \$\\gamma: I \\to \\mathbb{R}^2\$; it is regular when \$\\gamma'(t) \\neq \\mathbf{0}\$ everywhere.",
                theoremStatementLatex = "\\text{Discriminant } B^2 - 4AC < 0 \\text{ (ellipse)}, = 0 \\text{ (parabola)}, > 0 \\text{ (hyperbola)}",
                proofOutline = "Diagonalizing the symmetric quadratic form \$\\begin{pmatrix} A & B/2 \\\\ B/2 & C \\end{pmatrix}\$ via rotation preserves \$\\det = AC - B^2/4\$.",
                edgeCases = listOf("Degenerate conics (single point, two intersecting lines) satisfy the same discriminant signs."),
                counterexample = "\$x^2 + y^2 = 0\$ has \$B^2 - 4AC = -4 < 0\$ yet represents a single point, not a true ellipse."
            ),
            workedExamples = listOf(
                WorkedExample(
                    title = "Cartesian to Polar Conversion",
                    problemLatex = "(x, y) = (1, \\sqrt{3})",
                    steps = listOf(
                        "Compute radius: \$r = \\sqrt{1^2 + (\\sqrt{3})^2} = \\sqrt{4} = 2\$.",
                        "Compute angle in Quadrant I: \$\\tan\\theta = \\sqrt{3} \\implies \\theta = \\pi/3\$."
                    ),
                    solutionLatex = "(r, \\theta) = \\left(2, \\frac{\\pi}{3}\\right)"
                )
            ),
            exercises = listOf(
                LessonExercise(
                    id = "ex_polar_1",
                    topicId = "precalc_trig_polar",
                    prompt = "Find the polar radius r for the Cartesian point (3, 4).",
                    promptLatex = "r = \\sqrt{3^2 + 4^2}",
                    type = QuestionType.NUMERICAL,
                    difficulty = 1,
                    expectedAnswer = "5",
                    hints = listOf("Use r^2 = x^2 + y^2."),
                    fullSolution = "sqrt(9 + 16) = sqrt(25) = 5.",
                    concepts = listOf("polar coordinates")
                )
            ),
            masteryCriteria = "Switch fluently between Cartesian, parametric, and polar descriptions.",
            summaryPoints = listOf("Parametric equations add time orientation", "Polar uses radius r and angle θ", "Eccentricity classifies all conics")
        )
    )
}
