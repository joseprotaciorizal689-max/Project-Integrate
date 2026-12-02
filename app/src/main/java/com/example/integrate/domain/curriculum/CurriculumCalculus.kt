package com.example.integrate.domain.curriculum

object CurriculumCalculus {
    val topics: List<CurriculumTopic> = listOf(
        CurriculumTopic(
            id = "calc1_limits",
            strand = MathStrand.CALCULUS_1,
            moduleName = "Limits & Continuity",
            title = "Limits, One-Sided Limits & Continuity",
            description = "Understand how functions behave arbitrarily close to a point, infinite limits, Squeeze Theorem, and continuity.",
            difficulty = 3,
            learningObjectives = listOf(
                "Distinguish \$\\lim_{x \\to a} f(x)\$ from the function value \$f(a)\$",
                "Evaluate one-sided limits and identify removable vs jump vs infinite discontinuities",
                "Apply Limit Laws and the Squeeze Theorem"
            ),
            prerequisiteIds = listOf("found_functions", "precalc_exp_log"),
            relatedTopicIds = listOf("calc1_derivative_intuition", "real_epsilon_delta"),
            level1Intuitive = IntuitiveContent(
                hook = "A limit asks: where is the road heading as you drive toward a bridge, even if a single plank at the middle is missing?",
                explanation = "Limits care about the journey right next to \$x = a\$, not whether \$f(a)\$ actually exists. If approaching from the left and approaching from the right agree on the same height \$L\$, the limit is \$L\$.",
                analogy = "Zooming in on a digital map near a pinpoint: the surrounding terrain points smoothly toward a single elevation even if that one pixel is blanked out.",
                realWorldExample = "Instantaneous speed cannot be measured at a single frozen photograph; we take average speeds over shrinking time windows approaching zero."
            ),
            level2Visual = VisualContent(
                summary = "Test left and right approach tables near \$x = 0\$ for \$\\frac{\\sin(x)}{x}\$ in the Limit Lab.",
                defaultExpression = "sin(x)/x",
                recommendedLab = LabMode.LIMIT_LAB,
                defaultX = 0.0,
                experimentPrompt = "Inspect \$x = \\pm 0.1, \\pm 0.01, \\pm 0.001\$ in Limit Lab to see \$\\sin(x)/x \\to 1\$ despite being undefined at \$x = 0\$."
            ),
            level3Formal = FormalContent(
                formalSummary = "\$\\lim_{x \\to a} f(x) = L\$ means \$f(x)\$ approaches \$L\$ as \$x\$ approaches \$a\$ from both sides (\$x \\neq a\$).",
                keyDefinitionsLatex = listOf(
                    "\\lim_{x \\to a} f(x) = L \\iff \\lim_{x \\to a^-} f(x) = L = \\lim_{x \\to a^+} f(x)",
                    "f \\text{ continuous at } a \\iff \\lim_{x \\to a} f(x) = f(a)"
                ),
                keyRules = listOf(
                    "If algebraic substitution produces 0/0, factor, rationalize, or apply L'Hopital's rule.",
                    "Squeeze Theorem: if g(x) <= f(x) <= h(x) near a and lim g = lim h = L, then lim f = L."
                ),
                derivation = "For \$f(x) = \\frac{x^2 - 4}{x - 2}\$ (\$x \\neq 2\$), factoring gives \$\\frac{(x-2)(x+2)}{x-2} = x + 2\$, so \$\\lim_{x \\to 2} f(x) = 4\$.",
                misconceptions = listOf("Assuming a limit does not exist whenever \$f(a)\$ is undefined.", "Confusing 0/0 (indeterminate) with c/0 for c != 0 (unbounded/DNE).")
            ),
            level4Rigor = RigorContent(
                formalDefinition = "\$\\lim_{x \\to a} f(x) = L\$ iff \$\\forall \\varepsilon > 0, \\; \\exists \\delta > 0\$ such that \$0 < |x - a| < \\delta \\implies |f(x) - L| < \\varepsilon\$.",
                theoremStatementLatex = "\\forall \\varepsilon > 0 \\; \\exists \\delta > 0 : 0 < |x-a| < \\delta \\implies |f(x) - L| < \\varepsilon",
                proofOutline = "To prove \$\\lim_{x \\to 3} (2x - 1) = 5\$, note \$|(2x-1)-5| = 2|x-3| < \\varepsilon\$ whenever \$|x-3| < \\varepsilon/2\$, so choose \$\\delta = \\varepsilon/2\$.",
                edgeCases = listOf("Oscillating functions like \$\\sin(1/x)\$ near \$0\$ fail to approach any single value."),
                counterexample = "\$f(x) = x \\sin(1/x)\$ has limit \$0\$ as \$x \\to 0\$ by Squeeze Theorem, whereas \$g(x) = \\sin(1/x)\$ has no limit at \$0\$."
            ),
            workedExamples = listOf(
                WorkedExample(
                    title = "Removing a 0/0 Hole",
                    problemLatex = "\\lim_{x \\to 3} \\frac{x^2 - 9}{x - 3}",
                    steps = listOf(
                        "Direct substitution gives \$0/0\$ (indeterminate).",
                        "Factor numerator: \$\\frac{(x - 3)(x + 3)}{x - 3} = x + 3\$ for \$x \\neq 3\$.",
                        "Take the limit: \$3 + 3 = 6\$."
                    ),
                    solutionLatex = "6"
                )
            ),
            exercises = listOf(
                LessonExercise(
                    id = "ex_lim_1",
                    topicId = "calc1_limits",
                    prompt = "Evaluate the limit as x approaches 2 of (x^2 - 4)/(x - 2).",
                    promptLatex = "\\lim_{x \\to 2} \\frac{x^2 - 4}{x - 2}",
                    type = QuestionType.NUMERICAL,
                    difficulty = 2,
                    expectedAnswer = "4",
                    hints = listOf("Factor x^2 - 4 = (x-2)(x+2).", "Cancel (x-2) since x != 2."),
                    fullSolution = "lim_{x->2} (x + 2) = 4.",
                    concepts = listOf("removable discontinuity", "factoring limits")
                )
            ),
            masteryCriteria = "Evaluate two-sided limits, distinguish discontinuities, and verify with left/right approximations.",
            summaryPoints = listOf("Limits depend on behavior near a, not at a", "Both one-sided limits must agree", "Continuity means limit equals function value")
        ),
        CurriculumTopic(
            id = "calc1_derivative_intuition",
            strand = MathStrand.CALCULUS_1,
            moduleName = "Derivatives & Rate of Change",
            title = "Derivative Intuition, Secant & Tangent Lines",
            description = "Connect instantaneous rate of change, secant slopes, tangent lines, and the limit of the difference quotient.",
            difficulty = 3,
            learningObjectives = listOf(
                "Interpret \$f'(a)\$ geometrically as the tangent slope and physically as instantaneous velocity",
                "Compute difference quotients \$\\frac{f(x+h)-f(x)}{h}\$",
                "Sketch \$f'(x)\$ from the sign and steepness of \$f(x)\$"
            ),
            prerequisiteIds = listOf("calc1_limits"),
            relatedTopicIds = listOf("calc1_deriv_rules", "calc1_applications"),
            level1Intuitive = IntuitiveContent(
                hook = "If average speed is distance divided by time over an hour, the derivative is what your car's speedometer reads right THIS millisecond.",
                explanation = "Connect two points on a hill with a straight stick (a secant line). Slide the second point closer and closer to the first. As the gap shrinks to zero, the stick settles along the exact slope touching the hill at one point: the tangent line.",
                analogy = "Zooming infinitely close into any smooth curve makes it look completely straight—its slope is the derivative.",
                realWorldExample = "Marginal cost in economics (\$C'(q)\$) tells a factory how much producing one additional unit costs."
            ),
            level2Visual = VisualContent(
                summary = "Drag \$x_0\$ and shrink \$h \\to 0\$ in the Derivative Lab to watch the secant line morph into the tangent line.",
                defaultExpression = "x^2",
                recommendedLab = LabMode.DERIVATIVE_LAB,
                defaultX = 1.5,
                experimentPrompt = "Set \$f(x) = x^2\$ at \$x_0 = 1.5\$ and slide \$h\$ from \$1.5\$ down to \$0.01\$ to watch the difference quotient converge to \$3.0\$."
            ),
            level3Formal = FormalContent(
                formalSummary = "The derivative of \$f\$ at \$x\$ is the limit of the difference quotient whenever it exists.",
                keyDefinitionsLatex = listOf(
                    "f'(x) = \\lim_{h \\to 0} \\frac{f(x + h) - f(x)}{h}",
                    "y - f(a) = f'(a)(x - a) \\text{ (Tangent Line)}"
                ),
                keyRules = listOf(
                    "Differentiability at a implies continuity at a, but continuity does NOT imply differentiability.",
                    "Where f is increasing, f' >= 0; where f is decreasing, f' <= 0."
                ),
                derivation = "For \$f(x) = x^2\$: \$\$ \\frac{(x+h)^2 - x^2}{h} = \\frac{2xh + h^2}{h} = 2x + h \\xrightarrow{h \\to 0} 2x \$\$",
                misconceptions = listOf("Evaluating h=0 before canceling h from the denominator.", "Confusing the tangent slope f'(a) with the function height f(a).")
            ),
            level4Rigor = RigorContent(
                formalDefinition = "\$f\$ is differentiable at \$a\$ iff \$\\exists L \\in \\mathbb{R}\$ such that \$f(a+h) = f(a) + Lh + o(h)\$ as \$h \\to 0\$.",
                theoremStatementLatex = "f \\text{ differentiable at } a \\implies f \\text{ continuous at } a",
                proofOutline = "Write \$f(x) - f(a) = \\frac{f(x)-f(a)}{x-a}(x-a)\$. As \$x \\to a\$, the product converges to \$f'(a) \\cdot 0 = 0\$, so \$\\lim_{x \\to a} f(x) = f(a)\$.",
                edgeCases = listOf("Sharp corners (\$|x|\$), cusps (\$x^{2/3}\$), and vertical tangents (\$x^{1/3}\$) are continuous at \$0\$ yet non-differentiable."),
                counterexample = "\$f(x) = |x|\$ is continuous at \$0\$, but left slope is \$-1\$ and right slope is \$+1\$, so \$f'(0)\$ does not exist."
            ),
            workedExamples = listOf(
                WorkedExample(
                    title = "Derivative from Definition",
                    problemLatex = "f(x) = x^2 + 3x \\implies f'(x)",
                    steps = listOf(
                        "Form quotient: \$\\frac{((x+h)^2 + 3(x+h)) - (x^2 + 3x)}{h}\$.",
                        "Expand numerator: \$\\frac{2xh + h^2 + 3h}{h} = 2x + h + 3\$.",
                        "Take \$h \\to 0\$: \$f'(x) = 2x + 3\$."
                    ),
                    solutionLatex = "2x + 3"
                )
            ),
            exercises = listOf(
                LessonExercise(
                    id = "ex_deriv_int_1",
                    topicId = "calc1_derivative_intuition",
                    prompt = "Find the slope of the tangent line to f(x) = x^2 at x = 3.",
                    promptLatex = "f(x) = x^2 \\text{ at } x = 3",
                    type = QuestionType.NUMERICAL,
                    difficulty = 2,
                    expectedAnswer = "6",
                    hints = listOf("f'(x) = 2x.", "Substitute x = 3."),
                    fullSolution = "f'(3) = 2(3) = 6.",
                    concepts = listOf("tangent slope", "instantaneous rate")
                )
            ),
            masteryCriteria = "Relate tangent slopes, difference quotients, and derivative graphs reliably.",
            summaryPoints = listOf("Derivative = limit of secant slopes", "Differentiability requires smoothness (no corners)", "Tangent line gives best linear approximation")
        ),
        CurriculumTopic(
            id = "calc1_deriv_rules",
            strand = MathStrand.CALCULUS_1,
            moduleName = "Differentiation Rules",
            title = "Power, Product, Quotient & Chain Rules",
            description = "Master symbolic differentiation rules including composite functions, implicit differentiation, and transcendental derivatives.",
            difficulty = 4,
            learningObjectives = listOf(
                "Differentiate polynomials and rational powers with the Power Rule",
                "Apply Product Rule \$(fg)' = f'g + fg'\$ and Quotient Rule",
                "Unwrap composite functions cleanly using the Chain Rule"
            ),
            prerequisiteIds = listOf("calc1_derivative_intuition", "precalc_exp_log"),
            relatedTopicIds = listOf("calc1_applications", "calc2_ftc"),
            level1Intuitive = IntuitiveContent(
                hook = "Instead of rebuilding the difference quotient from scratch every time, differentiation rules act like pre-tested power tools.",
                explanation = "The Chain Rule is the gear-ratio rule: if gear A turns 3 times as fast as gear B, and gear B turns 2 times as fast as gear C, then gear A turns 3 × 2 = 6 times as fast as gear C.",
                analogy = "Peeling an onion from outside in: differentiate the outer wrapper while keeping the inside untouched, then multiply by the derivative of what's inside.",
                realWorldExample = "Computing how fast a balloon's volume grows given the rate its radius expands (\$dV/dt = dV/dr \\cdot dr/dt\$)."
            ),
            level2Visual = VisualContent(
                summary = "Plot \$f(x) = x^3 - 3x\$ alongside its symbolic derivative \$f'(x) = 3x^2 - 3\$ in Derivative Lab.",
                defaultExpression = "x^3 - 3*x",
                secondaryExpression = "3*x^2 - 3",
                recommendedLab = LabMode.DERIVATIVE_LAB,
                defaultX = 1.0,
                experimentPrompt = "Notice that whenever \$f'(x) = 0\$ (at \$x = \\pm 1\$), \$f(x)\$ hits a horizontal tangent (local peak or valley)."
            ),
            level3Formal = FormalContent(
                formalSummary = "Linearity, Leibniz Product Rule, Quotient Rule, and Chain Rule govern all elementary symbolic differentiation.",
                keyDefinitionsLatex = listOf(
                    "\\frac{d}{dx}(x^n) = n x^{n-1}, \\quad \\frac{d}{dx}(fg) = f'g + fg'",
                    "\\frac{d}{dx}\\left(\\frac{f}{g}\\right) = \\frac{f'g - fg'}{g^2}, \\quad \\frac{d}{dx}f(g(x)) = f'(g(x))\\cdot g'(x)"
                ),
                keyRules = listOf(
                    "(fg)' is NOT f'g'!",
                    "Always multiply by g'(x) when applying the Chain Rule."
                ),
                derivation = "For Product Rule, add and subtract \$f(x+h)g(x)\$ inside the difference quotient: \$\$ \\frac{f(x+h)-f(x)}{h}g(x+h) + f(x)\\frac{g(x+h)-g(x)}{h} \\to f'(x)g(x) + f(x)g'(x) \$\$",
                misconceptions = listOf("Differentiating \$(f \\cdot g)' = f' \\cdot g'\$.", "Writing \$\\frac{d}{dx}\\sin(3x) = \\cos(3x)\$ while forgetting the \$\\times 3\$.")
            ),
            level4Rigor = RigorContent(
                formalDefinition = "The Chain Rule holds for Fréchet derivatives across \$\\mathbb{R}^n\$: \$D(f \\circ g)(a) = Df(g(a)) \\circ Dg(a)\$.",
                theoremStatementLatex = "(f \\circ g)'(a) = f'(g(a)) \\cdot g'(a)",
                proofOutline = "Define \$\\phi(y) = \\frac{f(y)-f(g(a))}{y-g(a)}\$ for \$y \\neq g(a)\$ and \$\\phi(g(a)) = f'(g(a))\$. Since \$\\phi\$ is continuous at \$g(a)\$, \$\\frac{f(g(x))-f(g(a))}{x-a} = \\phi(g(x))\\frac{g(x)-g(a)}{x-a} \\to f'(g(a))g'(a)\$ without dividing by \$g(x)-g(a)=0\$.",
                edgeCases = listOf("Implicit differentiation requires assuming \$y(x)\$ is locally differentiable (Implicit Function Theorem)."),
                counterexample = "Even if \$g'(a) = 0\$ and \$f\$ is non-differentiable at \$g(a)\$, \$f \\circ g\$ can still be differentiable, e.g., \$|x^2|\$ at \$0\$."
            ),
            workedExamples = listOf(
                WorkedExample(
                    title = "Chain Rule with Trigonometric Outer Function",
                    problemLatex = "\\frac{d}{dx}\\sin(x^2 + 1)",
                    steps = listOf(
                        "Outer function \$\\sin(u)\$ has derivative \$\\cos(u)\$.",
                        "Inner function \$u = x^2 + 1\$ has derivative \$u' = 2x\$.",
                        "Multiply: \$2x\\cos(x^2 + 1)\$."
                    ),
                    solutionLatex = "2x\\cos(x^2 + 1)"
                )
            ),
            exercises = listOf(
                LessonExercise(
                    id = "ex_rules_1",
                    topicId = "calc1_deriv_rules",
                    prompt = "Differentiate f(x) = 3x^4 - 2x + 7 with respect to x.",
                    promptLatex = "\\frac{d}{dx}(3x^4 - 2x + 7)",
                    type = QuestionType.SYMBOLIC,
                    difficulty = 2,
                    expectedAnswer = "12*x^3 - 2",
                    hints = listOf("Apply power rule to 3x^4 -> 12x^3.", "Derivative of constant 7 is 0."),
                    fullSolution = "12x^3 - 2.",
                    concepts = listOf("power rule", "linearity")
                ),
                LessonExercise(
                    id = "ex_rules_2",
                    topicId = "calc1_deriv_rules",
                    prompt = "Differentiate sin(3x) with respect to x.",
                    promptLatex = "\\frac{d}{dx}\\sin(3x)",
                    type = QuestionType.SYMBOLIC,
                    difficulty = 3,
                    expectedAnswer = "3*cos(3*x)",
                    hints = listOf("Apply Chain Rule: outer cos(3x) times inner derivative d/dx(3x)."),
                    fullSolution = "cos(3x) * 3 = 3cos(3x).",
                    concepts = listOf("chain rule", "trig derivative")
                )
            ),
            masteryCriteria = "Differentiate combinations of powers, products, quotients, and composite functions without missing inner factors.",
            summaryPoints = listOf("Product rule: f'g + fg'", "Chain rule: outer'(inner) * inner'", "Derivative of e^x is e^x; ln(x) is 1/x")
        ),
        CurriculumTopic(
            id = "calc1_applications",
            strand = MathStrand.CALCULUS_1,
            moduleName = "Applications of Derivatives",
            title = "Mean Value Theorem, Curve Sketching, Optimization & L'Hôpital",
            description = "Use first and second derivatives to locate extrema, inflection points, solve optimization problems, and resolve indeterminate limits.",
            difficulty = 4,
            learningObjectives = listOf(
                "Identify critical points, monotonicity, concavity, and inflection points",
                "Apply Rolle's Theorem and the Mean Value Theorem",
                "Solve applied optimization and L'Hôpital's Rule problems"
            ),
            prerequisiteIds = listOf("calc1_deriv_rules"),
            relatedTopicIds = listOf("calc2_ftc", "series_taylor"),
            level1Intuitive = IntuitiveContent(
                hook = "If a car averages 70 mph over a two-hour highway trip, there MUST have been at least one instant when the speedometer hit exactly 70 mph.",
                explanation = "That common-sense fact is the Mean Value Theorem! Meanwhile, derivatives tell us where a curve peaks (slope = 0, bending downward) or valleys (slope = 0, bending upward), letting engineers maximize strength or minimize cost.",
                analogy = "First derivative tells you whether you are climbing or descending; second derivative tells you whether the road curves like a smile (concave up) or a frown (concave down).",
                realWorldExample = "Designing a cylindrical soda can of fixed 355 mL volume that uses the least aluminum."
            ),
            level2Visual = VisualContent(
                summary = "Inspect local max/min at \$x = \\pm 1\$ and inflection point at \$x = 0\$ for \$x^3 - 3x\$.",
                defaultExpression = "x^3 - 3*x",
                secondaryExpression = "6*x",
                recommendedLab = LabMode.DERIVATIVE_LAB,
                defaultX = 0.0,
                experimentPrompt = "Compare \$f(x) = x^3 - 3x\$ with its second derivative \$6x\$: concavity switches sign at \$x = 0\$."
            ),
            level3Formal = FormalContent(
                formalSummary = "MVT guarantees a point where instantaneous rate equals average rate on \$[a, b]\$.",
                keyDefinitionsLatex = listOf(
                    "f'(c) = \\frac{f(b) - f(a)}{b - a} \\text{ for some } c \\in (a, b)",
                    "\\lim_{x \\to a} \\frac{f(x)}{g(x)} = \\lim_{x \\to a} \\frac{f'(x)}{g'(x)} \\text{ (for } \\frac{0}{0} \\text{ or } \\frac{\\infty}{\\infty}\\text{)}"
                ),
                keyRules = listOf(
                    "Critical points occur where f'(c) = 0 OR f'(c) is undefined.",
                    "Always verify L'Hopital prerequisites (0/0 or inf/inf) before differentiating top and bottom!"
                ),
                derivation = "Apply Rolle's theorem to \$h(x) = f(x) - f(a) - \\frac{f(b)-f(a)}{b-a}(x-a)\$, which satisfies \$h(a)=h(b)=0\$, yielding \$h'(c)=0\$.",
                misconceptions = listOf("Applying L'Hôpital's rule to a fraction that is NOT indeterminate.", "Applying quotient rule instead of differentiating numerator and denominator separately in L'Hôpital.")
            ),
            level4Rigor = RigorContent(
                formalDefinition = "By Extreme Value Theorem on compact \$[a, b]\$, continuous \$f\$ attains its global extrema; Fermat's Theorem forces \$f'(c)=0\$ at interior differentiable extrema.",
                theoremStatementLatex = "f \\in C([a,b]) \\cap D((a,b)) \\implies \\exists c \\in (a,b) : f'(c) = \\frac{f(b)-f(a)}{b-a}",
                proofOutline = "Extremum of the auxiliary function \$h(x)\$ occurs either at endpoints (where \$h=0\$) or at an interior point \$c\$ where \$h'(c)=0\$.",
                edgeCases = listOf("\$f''(c) = 0\$ is inconclusive (could be max like \$-x^4\$, min like \$x^4\$, or inflection like \$x^3\$)."),
                counterexample = "\$f(x) = |x|\$ on \$[-1, 1]\$ has \$f(-1) = f(1) = 1\$, yet no \$c\$ satisfies \$f'(c) = 0\$ because differentiability fails at \$x=0\$."
            ),
            workedExamples = listOf(
                WorkedExample(
                    title = "Finding Critical Points",
                    problemLatex = "f(x) = x^3 - 3x^2",
                    steps = listOf(
                        "Differentiate: \$f'(x) = 3x^2 - 6x = 3x(x - 2)\$.",
                        "Set \$f'(x) = 0\$: critical points at \$x = 0\$ and \$x = 2\$.",
                        "Test \$f''(x) = 6x - 6\$: \$f''(0) = -6 < 0\$ (local max), \$f''(2) = 6 > 0\$ (local min)."
                    ),
                    solutionLatex = "\\text{Local max at } x=0, \\text{ local min at } x=2"
                )
            ),
            exercises = listOf(
                LessonExercise(
                    id = "ex_app_1",
                    topicId = "calc1_applications",
                    prompt = "Find the positive x-value where f(x) = x^3 - 12x has a local minimum.",
                    promptLatex = "f(x) = x^3 - 12x",
                    type = QuestionType.NUMERICAL,
                    difficulty = 3,
                    expectedAnswer = "2",
                    hints = listOf("Set f'(x) = 3x^2 - 12 = 0.", "Check f''(x) = 6x > 0 for minimum."),
                    fullSolution = "3x^2 = 12 => x = 2 (since f''(2) = 12 > 0).",
                    concepts = listOf("critical points", "second derivative test")
                )
            ),
            masteryCriteria = "Classify extrema, justify MVT hypotheses, and avoid misusing L'Hôpital's rule.",
            summaryPoints = listOf("f'=0 finds candidates, f'' or sign charts classify them", "MVT connects average and instantaneous slope", "L'Hopital requires 0/0 or ∞/∞")
        ),
        CurriculumTopic(
            id = "calc2_riemann_sums",
            strand = MathStrand.CALCULUS_2,
            moduleName = "Integration Foundations",
            title = "Antiderivatives & Riemann Sums",
            description = "Reverse differentiation, add the constant of integration \$+C\$, and approximate definite areas with Riemann sums.",
            difficulty = 3,
            learningObjectives = listOf(
                "Compute indefinite integrals using inverse derivative rules",
                "Explain why every antiderivative family requires \$+ C\$",
                "Approximate signed area using Left, Right, Midpoint, and Trapezoid Riemann sums"
            ),
            prerequisiteIds = listOf("calc1_deriv_rules"),
            relatedTopicIds = listOf("calc2_ftc", "calc2_techniques"),
            level1Intuitive = IntuitiveContent(
                hook = "If the derivative tells you your speedometer reading from your trip log, the integral reconstructs total distance traveled from your speedometer.",
                explanation = "To measure the curved area under a curve, slice it into thin vertical rectangles. More rectangles give a sharper approximation; letting their width shrink to zero gives the exact definite integral.",
                analogy = "Knowing how fast water flows into a tank every second lets you add up tiny droplets to find the total volume accumulated.",
                realWorldExample = "Calculating total energy consumed from a power meter curve \$P(t)\$ over 24 hours."
            ),
            level2Visual = VisualContent(
                summary = "Adjust rectangle count \$n\$ and Riemann method in Integral Lab to watch the sum converge to exact area.",
                defaultExpression = "x^2",
                recommendedLab = LabMode.INTEGRAL_LAB,
                boundA = 0.0,
                boundB = 2.0,
                experimentPrompt = "Compute \$\\int_0^2 x^2\\,dx = 8/3 \\approx 2.667\$ and watch Midpoint/Trapezoid sums converge rapidly as \$n\$ increases."
            ),
            level3Formal = FormalContent(
                formalSummary = "The definite integral is the limit of Riemann sums \$\\sum_{i=1}^n f(x_i^*) \\Delta x\$ as \$\\Delta x \\to 0\$.",
                keyDefinitionsLatex = listOf(
                    "\\int x^n\\,dx = \\frac{x^{n+1}}{n+1} + C \\quad (n \\neq -1)",
                    "\\int_a^b f(x)\\,dx = \\lim_{n\\to\\infty} \\sum_{i=1}^n f(x_i^*)\\Delta x"
                ),
                keyRules = listOf(
                    "Always include + C on indefinite integrals because constants vanish under differentiation.",
                    "Signed area counts regions below the x-axis as negative."
                ),
                derivation = "For \$f(x) = x^2\$ on \$[0, b]\$ with \$n\$ right-endpoint rectangles, \$\\sum_{i=1}^n (i\\frac{b}{n})^2 \\frac{b}{n} = \\frac{b^3}{n^3}\\frac{n(n+1)(2n+1)}{6} \\to \\frac{b^3}{3}\$.",
                misconceptions = listOf("Omitting \$+C\$ in indefinite integrals.", "Forgetting that definite integrals measure signed net area, not total unsigned area.")
            ),
            level4Rigor = RigorContent(
                formalDefinition = "\$f\$ is Riemann integrable on \$[a,b]\$ iff Upper Darboux integral \$\\overline{\\int_a^b} f\$ equals Lower Darboux integral \$\\underline{\\int_a^b} f\$.",
                theoremStatementLatex = "f \\text{ continuous on } [a,b] \\implies f \\in \\mathcal{R}([a,b])",
                proofOutline = "Continuity on compact \$[a,b]\$ implies uniform continuity: choose \$\\delta\$ so oscillation on each subinterval is \$< \\varepsilon/(b-a)\$, making \$U(f,P) - L(f,P) < \\varepsilon\$.",
                edgeCases = listOf("Functions with countably many discontinuities remain Riemann integrable; Dirichlet's indicator of \$\\mathbb{Q}\$ is not."),
                counterexample = "\$f(x) = 1\$ for \$x \\in \\mathbb{Q}\$ and \$0\$ otherwise has \$U(f,P)=1\$ and \$L(f,P)=0\$ for every partition \$P\$."
            ),
            workedExamples = listOf(
                WorkedExample(
                    title = "Indefinite Integral of a Polynomial",
                    problemLatex = "\\int (6x^2 - 4x + 5)\\,dx",
                    steps = listOf(
                        "Integrate term by term: \$6 \\cdot \\frac{x^3}{3} - 4 \\cdot \\frac{x^2}{2} + 5x\$.",
                        "Simplify and add constant: \$2x^3 - 2x^2 + 5x + C\$."
                    ),
                    solutionLatex = "2x^3 - 2x^2 + 5x + C"
                )
            ),
            exercises = listOf(
                LessonExercise(
                    id = "ex_int_1",
                    topicId = "calc2_riemann_sums",
                    prompt = "Find an antiderivative of 3x^2 + 2x (include + C).",
                    promptLatex = "\\int (3x^2 + 2x)\\,dx",
                    type = QuestionType.SYMBOLIC,
                    difficulty = 2,
                    expectedAnswer = "x^3 + x^2 + C",
                    checkUpToConstant = true,
                    hints = listOf("Use power rule in reverse: add 1 to exponent and divide by new exponent."),
                    fullSolution = "x^3 + x^2 + C.",
                    concepts = listOf("antiderivative", "integration constant")
                )
            ),
            masteryCriteria = "Compute basic antiderivatives with +C and interpret Riemann sums accurately.",
            summaryPoints = listOf("Indefinite integrals produce families + C", "Riemann sums approximate area with rectangles", "Signed area subtracts below the axis")
        ),
        CurriculumTopic(
            id = "calc2_ftc",
            strand = MathStrand.CALCULUS_2,
            moduleName = "Fundamental Theorem of Calculus",
            title = "The Fundamental Theorem of Calculus",
            description = "Unite differentiation and integration as inverse processes via both parts of the Fundamental Theorem of Calculus.",
            difficulty = 4,
            learningObjectives = listOf(
                "Differentiate accumulation functions \$A(x) = \\int_a^x f(t)\\,dt\$",
                "Evaluate definite integrals using \$\\int_a^b f(x)\\,dx = F(b) - F(a)\$",
                "Combine FTC Part 1 with the Chain Rule when limits depend on \$x\$"
            ),
            prerequisiteIds = listOf("calc2_riemann_sums", "calc1_applications"),
            relatedTopicIds = listOf("calc2_techniques", "calc2_area_volume"),
            level1Intuitive = IntuitiveContent(
                hook = "The Fundamental Theorem of Calculus reveals a breathtaking secret: finding area under a curve and finding slope of a curve are exact opposites!",
                explanation = "When you accumulate area from \$a\$ up to \$x\$, the rate at which that accumulated area grows at \$x\$ is simply the current height \$f(x)\$ of the curve.",
                analogy = "The total snowfall depth accumulated since midnight increases at a rate equal to how heavily it is snowing right now.",
                realWorldExample = "Computing net displacement directly from antiderivatives of velocity without summing millions of tiny steps."
            ),
            level2Visual = VisualContent(
                summary = "Watch accumulated area \$\\int_a^b f(t)\\,dt\$ respond dynamically in the Integral Lab.",
                defaultExpression = "sin(x)",
                recommendedLab = LabMode.INTEGRAL_LAB,
                boundA = 0.0,
                boundB = 3.14159,
                experimentPrompt = "Integrate \$\\sin(x)\$ from \$0\$ to \$\\pi\$ and verify the exact value \$2.0\$ matches \$-\\cos(\\pi) - (-\\cos(0))\$."
            ),
            level3Formal = FormalContent(
                formalSummary = "FTC Part 1: \$\\frac{d}{dx}\\int_a^x f(t)\\,dt = f(x)\$. FTC Part 2: \$\\int_a^b f(x)\\,dx = F(b) - F(a)\$ where \$F' = f\$.",
                keyDefinitionsLatex = listOf(
                    "\\frac{d}{dx} \\int_a^{g(x)} f(t)\\,dt = f(g(x)) \\cdot g'(x)",
                    "\\int_a^b f(x)\\,dx = F(b) - F(a)"
                ),
                keyRules = listOf(
                    "Lower limit must be constant (or split the integral) when differentiating.",
                    "FTC Part 2 requires f to be continuous (or piecewise integrable with continuous antiderivative) on [a,b]."
                ),
                derivation = "Telescoping Riemann differences of an antiderivative \$F\$ via MVT gives \$F(x_i) - F(x_{i-1}) = f(c_i)\\Delta x\$, summing to \$F(b) - F(a)\$.",
                misconceptions = listOf("Applying FTC across an infinite vertical asymptote inside \$[a,b]\$ without treating it as an improper integral.")
            ),
            level4Rigor = RigorContent(
                formalDefinition = "For \$f \\in \\mathcal{R}([a,b])\$, \$F(x) = \\int_a^x f(t)\\,dt\$ is Lipschitz continuous on \$[a,b]\$ and differentiable wherever \$f\$ is continuous.",
                theoremStatementLatex = "f \\in C([a,b]) \\implies F(x) = \\int_a^x f(t)\\,dt \\text{ satisfies } F'(x) = f(x) \\; \\forall x \\in [a,b]",
                proofOutline = "Bound \$\\left|\\frac{F(x+h)-F(x)}{h} - f(x)\\right| \\le \\frac{1}{|h|}\\left|\\int_x^{x+h} |f(t)-f(x)|\\,dt\\right| < \\varepsilon\$ by continuity at \$x\$.",
                edgeCases = listOf("Integrating \$1/x^2\$ across \$[-1,1]\$ gives \$-2\$ if FTC is applied blindly, even though the integral diverges to \$+\\infty\$."),
                counterexample = "\$\\int_{-1}^1 x^{-2}\\,dx \\neq [-x^{-1}]_{-1}^1 = -2\$ because \$x^{-2}\$ is unbounded at \$x=0\$."
            ),
            workedExamples = listOf(
                WorkedExample(
                    title = "Definite Integral via FTC",
                    problemLatex = "\\int_1^3 (3x^2 - 2)\\,dx",
                    steps = listOf(
                        "Find an antiderivative: \$F(x) = x^3 - 2x\$.",
                        "Evaluate \$F(3) = 27 - 6 = 21\$ and \$F(1) = 1 - 2 = -1\$.",
                        "Subtract: \$21 - (-1) = 22\$."
                    ),
                    solutionLatex = "22"
                )
            ),
            exercises = listOf(
                LessonExercise(
                    id = "ex_ftc_1",
                    topicId = "calc2_ftc",
                    prompt = "Evaluate the definite integral of 2x from x = 0 to x = 4.",
                    promptLatex = "\\int_0^4 2x\\,dx",
                    type = QuestionType.NUMERICAL,
                    difficulty = 2,
                    expectedAnswer = "16",
                    hints = listOf("Antiderivative of 2x is x^2.", "Compute 4^2 - 0^2."),
                    fullSolution = "[x^2]_0^4 = 16 - 0 = 16.",
                    concepts = listOf("definite integral", "FTC")
                )
            ),
            masteryCriteria = "Apply both parts of FTC accurately and guard against singularities in the interval.",
            summaryPoints = listOf("Derivative of accumulation equals integrand", "Definite integral = F(b) - F(a)", "Check continuity on [a,b] before applying FTC")
        ),
        CurriculumTopic(
            id = "calc2_techniques",
            strand = MathStrand.CALCULUS_2,
            moduleName = "Integration Techniques",
            title = "Substitution, Integration by Parts & Improper Integrals",
            description = "Master u-substitution, integration by parts, partial fractions, and convergent/divergent improper integrals.",
            difficulty = 5,
            learningObjectives = listOf(
                "Reverse the Chain Rule with u-substitution (including updating definite bounds)",
                "Reverse the Product Rule using Integration by Parts \$\\int u\\,dv = uv - \\int v\\,du\$",
                "Evaluate improper integrals with limits at \$\\infty\$ or singularities"
            ),
            prerequisiteIds = listOf("calc2_ftc"),
            relatedTopicIds = listOf("calc2_area_volume", "series_tests"),
            level1Intuitive = IntuitiveContent(
                hook = "Every integration technique is just a differentiation rule run backward.",
                explanation = "u-substitution undoes the Chain Rule by renaming a messy inner chunk as a single letter \$u\$. Integration by parts undoes the Product Rule by trading a hard integral for an easier one.",
                analogy = "Changing currencies while traveling: convert both the integrand and the bounds into \$u\$-currency so you never have to convert back.",
                realWorldExample = "Gaussian and exponential probability integrals \$\\int_0^\\infty \\lambda e^{-\\lambda x}\\,dx = 1\$ rely on improper limits and substitution."
            ),
            level2Visual = VisualContent(
                summary = "Inspect area decay of \$e^{-x}\$ or \$1/(1+x^2)\$ on \$[0, b]\$ as \$b\$ grows large in Integral Lab.",
                defaultExpression = "exp(-x)",
                recommendedLab = LabMode.INTEGRAL_LAB,
                boundA = 0.0,
                boundB = 5.0,
                experimentPrompt = "Increase upper bound \$b\$ for \$e^{-x}\$ from \$1\$ to \$5\$ and observe the area rapidly approaching \$1.0\$."
            ),
            level3Formal = FormalContent(
                formalSummary = "Substitution and Integration by Parts systematically reduce unfamiliar integrals to elementary forms.",
                keyDefinitionsLatex = listOf(
                    "\\int f(g(x))g'(x)\\,dx = \\int f(u)\\,du",
                    "\\int u\\,dv = uv - \\int v\\,du"
                ),
                keyRules = listOf(
                    "When doing u-sub on definite integrals, change limits a -> g(a) and b -> g(b).",
                    "LIATE heuristic (Log, Inverse trig, Algebraic, Trig, Exponential) guides choosing u in IBP."
                ),
                derivation = "Integrate \$(uv)' = u'v + uv'\$ on \$[a,b]\$ and rearrange: \$\\int u\\,dv = uv - \\int v\\,du\$.",
                misconceptions = listOf("Forgetting \$du = g'(x)\\,dx\$ when substituting.", "Using original \$x\$-limits with \$u\$-variables.")
            ),
            level4Rigor = RigorContent(
                formalDefinition = "\$\\int_a^\\infty f(x)\\,dx := \\lim_{R \\to \\infty} \\int_a^R f(x)\\,dx\$, converging iff the limit exists and is finite.",
                theoremStatementLatex = "\\int_1^\\infty \\frac{1}{x^p}\\,dx \\text{ converges } \\iff p > 1",
                proofOutline = "For \$p \\neq 1\$, \$\\int_1^R x^{-p}\\,dx = \\frac{R^{1-p} - 1}{1-p}\$. This stays finite as \$R \\to \\infty\$ iff \$1-p < 0 \\iff p > 1\$.",
                edgeCases = listOf("Conditional convergence: \$\\int_1^\\infty \\frac{\\sin x}{x}\\,dx\$ converges even though \$|\\sin x|/x\$ diverges."),
                counterexample = "\$\\int_1^\\infty \\frac{1}{x}\\,dx = \\lim \\ln R = \\infty\$ diverges, even though \$1/x \\to 0\$!"
            ),
            workedExamples = listOf(
                WorkedExample(
                    title = "Integration by Parts",
                    problemLatex = "\\int x e^x\\,dx",
                    steps = listOf(
                        "Choose \$u = x \\implies du = dx\$, and \$dv = e^x\\,dx \\implies v = e^x\$.",
                        "Apply \$\\int u\\,dv = uv - \\int v\\,du\$: \$x e^x - \\int e^x\\,dx\$.",
                        "Evaluate remaining integral: \$x e^x - e^x + C\$."
                    ),
                    solutionLatex = "(x - 1)e^x + C"
                )
            ),
            exercises = listOf(
                LessonExercise(
                    id = "ex_tech_1",
                    topicId = "calc2_techniques",
                    prompt = "Find an antiderivative of 2x * cos(x^2) (include + C).",
                    promptLatex = "\\int 2x \\cos(x^2)\\,dx",
                    type = QuestionType.SYMBOLIC,
                    difficulty = 3,
                    expectedAnswer = "sin(x^2) + C",
                    checkUpToConstant = true,
                    hints = listOf("Let u = x^2 so du = 2x dx."),
                    fullSolution = "Integral becomes ∫ cos(u) du = sin(u) + C = sin(x^2) + C.",
                    concepts = listOf("u-substitution")
                )
            ),
            masteryCriteria = "Execute u-substitution, integration by parts, and improper integral limit tests.",
            summaryPoints = listOf("u-sub reverses Chain Rule", "Integration by parts reverses Product Rule", "Improper integrals require explicit limits")
        ),
        CurriculumTopic(
            id = "calc2_area_volume",
            strand = MathStrand.CALCULUS_2,
            moduleName = "Geometric & Physical Applications",
            title = "Areas Between Curves, Volumes, Arc Length & Work",
            description = "Compute planar areas, solids of revolution (disks, washers, shells), arc length, and physical work.",
            difficulty = 4,
            learningObjectives = listOf(
                "Set up area integrals between upper/lower or right/left curves",
                "Compute volumes of revolution using Disk/Washer and Cylindrical Shell methods",
                "Compute curve arc length \$\\int \\sqrt{1 + (f'(x))^2}\\,dx\$"
            ),
            prerequisiteIds = listOf("calc2_ftc"),
            relatedTopicIds = listOf("calc3_multiple_integrals"),
            level1Intuitive = IntuitiveContent(
                hook = "Slice a loaf of bread into paper-thin rounds, measure each slice's area, and add them up—you get the loaf's total volume.",
                explanation = "Whether measuring the area between two curves, the volume of a pottery vase spun around an axis, or the length of a winding mountain road, calculus slices the geometry into simple tiny pieces and integrates.",
                analogy = "Cylindrical shells are like peeling concentric onion rings off a solid and flattening each ring into a thin rectangular slab.",
                realWorldExample = "Calculating the work needed to pump water out of an underground conical cistern."
            ),
            level2Visual = VisualContent(
                summary = "Visualize area enclosed between \$y = x\$ and \$y = x^2\$ on \$[0, 1]\$.",
                defaultExpression = "x",
                secondaryExpression = "x^2",
                recommendedLab = LabMode.INTEGRAL_LAB,
                boundA = 0.0,
                boundB = 1.0,
                experimentPrompt = "Compare \$\\int_0^1 x\\,dx = 0.5\$ and \$\\int_0^1 x^2\\,dx = 0.333\$; their difference \$1/6\$ is the lens area between them."
            ),
            level3Formal = FormalContent(
                formalSummary = "Geometric integrals sum infinitesimal cross-sections \$A(x)\\,dx\$ or arc elements \$ds = \\sqrt{dx^2 + dy^2}\$.",
                keyDefinitionsLatex = listOf(
                    "V_{\\text{washer}} = \\pi \\int_a^b \\left(R(x)^2 - r(x)^2\\right)\\,dx",
                    "L = \\int_a^b \\sqrt{1 + (f'(x))^2}\\,dx"
                ),
                keyRules = listOf(
                    "Always integrate (R^2 - r^2), NEVER (R - r)^2 in the washer method."
                ),
                derivation = "By Pythagorean theorem on infinitesimal step \$(\\Delta x, \\Delta y)\$, \$ds = \\sqrt{(\\Delta x)^2 + (f'(x)\\Delta x)^2} = \\sqrt{1 + f'(x)^2}\\,dx\$.",
                misconceptions = listOf("Squaring the difference \$(R - r)^2\$ instead of subtracting squares \$R^2 - r^2\$.")
            ),
            level4Rigor = RigorContent(
                formalDefinition = "Arc length of \$\\gamma:[a,b] \\to \\mathbb{R}^2\$ is \$\\sup_P \\sum \\|\\gamma(t_i) - \\gamma(t_{i-1})\\|\$; for \$C^1\$ curves this equals \$\\int_a^b \\|\\gamma'(t)\\|\\,dt\$.",
                theoremStatementLatex = "L(\\gamma) = \\int_a^b \\sqrt{x'(t)^2 + y'(t)^2}\\,dt",
                proofOutline = "Apply MVT on each partition subinterval \$[t_{i-1}, t_i]\$ and use uniform continuity of \$\\gamma'\$ to match the Riemann sum.",
                edgeCases = listOf("Gabriel's Horn (\$y=1/x\$ on \$[1,\\infty)\$) has finite volume \$\\pi\$ yet infinite surface area!"),
                counterexample = "Continuity alone does not guarantee finite arc length (e.g., \$x\\sin(1/x)\$ on \$[0,1]\$ has infinite length)."
            ),
            workedExamples = listOf(
                WorkedExample(
                    title = "Area Between x and x^2",
                    problemLatex = "\\int_0^1 (x - x^2)\\,dx",
                    steps = listOf(
                        "On \$[0, 1]\$, \$x \\ge x^2\$.",
                        "Integrate: \$\\left[\\frac{x^2}{2} - \\frac{x^3}{3}\\right]_0^1 = \\frac{1}{2} - \\frac{1}{3} = \\frac{1}{6}\$."
                    ),
                    solutionLatex = "\\frac{1}{6}"
                )
            ),
            exercises = listOf(
                LessonExercise(
                    id = "ex_vol_1",
                    topicId = "calc2_area_volume",
                    prompt = "Compute the area between y = 4 and y = x^2 from x = -2 to x = 2 (enter decimal or fraction).",
                    promptLatex = "\\int_{-2}^{2} (4 - x^2)\\,dx",
                    type = QuestionType.SYMBOLIC,
                    difficulty = 3,
                    expectedAnswer = "32/3",
                    hints = listOf("Antiderivative is 4x - x^3/3.", "By symmetry, compute 2 * [4x - x^3/3]_0^2."),
                    fullSolution = "2 * (8 - 8/3) = 32/3.",
                    concepts = listOf("area between curves")
                )
            ),
            masteryCriteria = "Formulate area, volume, and arc-length integrals cleanly.",
            summaryPoints = listOf("Area = ∫ (top - bottom) dx", "Washer volume uses π(R² - r²)", "Arc length uses √(1 + f'(x)²)")
        )
    )
}
