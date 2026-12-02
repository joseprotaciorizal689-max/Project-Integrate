package com.example.integrate.domain.curriculum

object CurriculumAdvanced {
    val topics: List<CurriculumTopic> = listOf(
        CurriculumTopic(
            id = "calc3_vectors",
            strand = MathStrand.CALCULUS_3,
            moduleName = "3D Geometry & Vectors",
            title = "Vectors, Dot/Cross Products & 3D Geometry",
            description = "Manipulate vectors in \$\\mathbb{R}^3\$, dot and cross products, projections, planes, and parametric space curves.",
            difficulty = 4,
            learningObjectives = listOf(
                "Compute dot products for angles/projections and cross products for orthogonal normals",
                "Write equations of lines and planes in 3D space",
                "Differentiate vector-valued curves \$\\mathbf{r}(t)\$ for velocity and curvature"
            ),
            prerequisiteIds = listOf("precalc_trig_polar", "calc1_derivative_intuition"),
            relatedTopicIds = listOf("calc3_partial_gradient", "vec_fields_theorems"),
            level1Intuitive = IntuitiveContent(
                hook = "Numbers measure size; vectors capture BOTH size and direction—like wind blowing northeast at 20 knots.",
                explanation = "The dot product measures how much two arrows point along each other. The cross product creates a brand-new arrow pointing perpendicular to both—the exact axis of a spinning wrench.",
                analogy = "Walking across a moving train uses vector addition: your velocity relative to the ground is train velocity + walking velocity.",
                realWorldExample = "3D game engines use dot products for lighting angles and cross products for surface normals."
            ),
            level2Visual = VisualContent(
                summary = "Explore 3D surfaces and vector fields in the Multivariable 3D & Vector Labs.",
                defaultExpression = "x^2 + y^2",
                recommendedLab = LabMode.MULTIVARIABLE_3D_LAB,
                experimentPrompt = "Rotate the 3D paraboloid \$z = x^2 + y^2\$ and inspect how normal vectors tilt outward as you move away from the origin."
            ),
            level3Formal = FormalContent(
                formalSummary = "In \$\\mathbb{R}^3\$, \$\\mathbf{u}\\cdot\\mathbf{v} = \\|\\mathbf{u}\\|\\|\\mathbf{v}\\|\\cos\\theta\$ and \$\\|\\mathbf{u}\\times\\mathbf{v}\\| = \\|\\mathbf{u}\\|\\|\\mathbf{v}\\|\\sin\\theta\$.",
                keyDefinitionsLatex = listOf(
                    "\\mathbf{u} \\cdot \\mathbf{v} = u_1 v_1 + u_2 v_2 + u_3 v_3",
                    "\\mathbf{n} \\cdot (\\mathbf{r} - \\mathbf{r}_0) = 0 \\text{ (Plane Equation)}"
                ),
                keyRules = listOf(
                    "u . v = 0 iff orthogonal; u x v = 0 iff parallel.",
                    "Cross product is anti-commutative: u x v = -(v x u)."
                ),
                derivation = "Applying the Law of Cosines to triangle \$(\\mathbf{u}, \\mathbf{v}, \\mathbf{u}-\\mathbf{v})\$ yields \$\\mathbf{u}\\cdot\\mathbf{v} = \\|\\mathbf{u}\\|\\|\\mathbf{v}\\|\\cos\\theta\$.",
                misconceptions = listOf("Thinking cross product exists in 2D without embedding in 3D.", "Assuming cross product is associative.")
            ),
            level4Rigor = RigorContent(
                formalDefinition = "\$\\mathbb{R}^n\$ equipped with inner product \$\\langle u,v \\rangle\$ satisfies Cauchy-Schwarz: \$|\\langle u,v \\rangle| \\le \\|u\\|\\|v\\|\$.",
                theoremStatementLatex = "|\\mathbf{u} \\cdot \\mathbf{v}| \\le \\|\\mathbf{u}\\| \\|\\mathbf{v}\\|",
                proofOutline = "Expand \$0 \\le \\|\\mathbf{u} - t\\mathbf{v}\\|^2 = \\|\\mathbf{u}\\|^2 - 2t(\\mathbf{u}\\cdot\\mathbf{v}) + t^2\\|\\mathbf{v}\\|^2\$ and inspect the quadratic discriminant \$\\le 0\$.",
                edgeCases = listOf("Zero vector is orthogonal to every vector."),
                counterexample = "\$(\\mathbf{i} \\times \\mathbf{i}) \\times \\mathbf{j} = \\mathbf{0}\$, whereas \$\\mathbf{i} \\times (\\mathbf{i} \\times \\mathbf{j}) = \\mathbf{i} \\times \\mathbf{k} = -\\mathbf{j}\$."
            ),
            workedExamples = listOf(
                WorkedExample(
                    title = "Orthogonality Test",
                    problemLatex = "(2, -1, 3) \\cdot (1, 5, 1)",
                    steps = listOf(
                        "Multiply components: \$2(1) + (-1)(5) + 3(1) = 2 - 5 + 3 = 0\$.",
                        "Since dot product is 0, the vectors are perpendicular."
                    ),
                    solutionLatex = "0 \\text{ (orthogonal)}"
                )
            ),
            exercises = listOf(
                LessonExercise(
                    id = "ex_vec_1",
                    topicId = "calc3_vectors",
                    prompt = "Compute the dot product of (3, 4) and (2, -1).",
                    promptLatex = "(3, 4) \\cdot (2, -1)",
                    type = QuestionType.NUMERICAL,
                    difficulty = 1,
                    expectedAnswer = "2",
                    hints = listOf("Multiply x-components and y-components, then add: 3*2 + 4*(-1)."),
                    fullSolution = "6 - 4 = 2.",
                    concepts = listOf("dot product")
                )
            ),
            masteryCriteria = "Compute dot products, norms, and 3D plane equations accurately.",
            summaryPoints = listOf("Dot product gives scalar projection & angle", "Cross product gives orthogonal normal", "Cauchy-Schwarz bounds inner products")
        ),
        CurriculumTopic(
            id = "calc3_partial_gradient",
            strand = MathStrand.CALCULUS_3,
            moduleName = "Multivariable Differentiation",
            title = "Partial Derivatives, Gradient, Tangent Planes & Lagrange Multipliers",
            description = "Differentiate functions of several variables, compute \$\\nabla f\$, tangent planes, Jacobians, Hessians, and constrained optima.",
            difficulty = 5,
            learningObjectives = listOf(
                "Compute partial derivatives \$\\partial f/\\partial x\$ and \$\\partial f/\\partial y\$",
                "Interpret the gradient \$\\nabla f\$ as the direction of steepest ascent",
                "Optimize \$f(x,y)\$ subject to \$g(x,y) = c\$ with Lagrange multipliers"
            ),
            prerequisiteIds = listOf("calc3_vectors", "calc1_applications"),
            relatedTopicIds = listOf("calc3_multiple_integrals", "vec_fields_theorems"),
            level1Intuitive = IntuitiveContent(
                hook = "Standing on a mountainside, how steep is the slope if you walk due east versus due north?",
                explanation = "Partial derivatives freeze all directions except one. Put the east slope and north slope together into one vector—the gradient \$\\nabla f\$—and it points straight up the steepest possible climb!",
                analogy = "A topographic contour map: the gradient always crosses contour rings at 90-degree angles toward higher elevation.",
                realWorldExample = "Neural networks train using gradient descent, stepping opposite to \$\\nabla L\$ to minimize prediction error."
            ),
            level2Visual = VisualContent(
                summary = "Rotate \$z = \\sin(x)\\cos(y)\$ or \$z = x^2 - y^2\$ in the 3D Multivariable Lab and inspect the gradient vector.",
                defaultExpression = "sin(x)*cos(y)",
                recommendedLab = LabMode.MULTIVARIABLE_3D_LAB,
                experimentPrompt = "Switch between the paraboloid, saddle \$x^2 - y^2\$, and wave surface in 3D Lab while dragging \$(x_0, y_0)\$ to see \$\\nabla f\$."
            ),
            level3Formal = FormalContent(
                formalSummary = "The directional derivative along unit vector \$\\mathbf{u}\$ is \$D_{\\mathbf{u}} f = \\nabla f \\cdot \\mathbf{u}\$.",
                keyDefinitionsLatex = listOf(
                    "\\nabla f(x, y) = \\left(\\frac{\\partial f}{\\partial x}, \\frac{\\partial f}{\\partial y}\\right)",
                    "\\nabla f = \\lambda \\nabla g \\text{ (Lagrange Multipliers)}"
                ),
                keyRules = listOf(
                    "Clairaut's Theorem: mixed partials f_xy = f_yx when continuous.",
                    "Hessian determinant D = f_xx f_yy - (f_xy)^2 classifies local min, max, and saddle points."
                ),
                derivation = "By Cauchy-Schwarz, \$D_{\\mathbf{u}} f = \\|\\nabla f\\|\\cos\\theta\$ is maximized when \$\\theta = 0\$, i.e. \$\\mathbf{u}\$ aligns with \$\\nabla f\$.",
                misconceptions = listOf("Assuming existence of partial derivatives guarantees continuity or differentiability.")
            ),
            level4Rigor = RigorContent(
                formalDefinition = "\$f: U \\subset \\mathbb{R}^n \\to \\mathbb{R}^m\$ is differentiable at \$a\$ iff \$\\exists\$ linear map \$J_f(a)\$ such that \$\\lim_{h\\to 0} \\frac{\\|f(a+h) - f(a) - J_f(a)h\\|}{\\|h\\|} = 0\$.",
                theoremStatementLatex = "f_x, f_y \\text{ continuous near } a \\implies f \\text{ differentiable at } a",
                proofOutline = "Write \$f(a+h, b+k) - f(a,b) = [f(a+h,b+k)-f(a,b+k)] + [f(a,b+k)-f(a,b)]\$, apply 1D MVT twice, and use continuity of partials.",
                edgeCases = listOf("Saddle points have \$\\nabla f = 0\$ yet neither a local min nor max."),
                counterexample = "\$f(x,y) = \\frac{xy}{x^2+y^2}\$ (\$0\$ at origin) has \$f_x(0,0) = f_y(0,0) = 0\$, yet is discontinuous along \$y=x\$!"
            ),
            workedExamples = listOf(
                WorkedExample(
                    title = "Gradient Vector Computation",
                    problemLatex = "f(x, y) = x^2 y + 3y^2 \\text{ at } (2, 1)",
                    steps = listOf(
                        "Compute \$f_x = 2xy \\implies f_x(2,1) = 4\$.",
                        "Compute \$f_y = x^2 + 6y \\implies f_y(2,1) = 4 + 6 = 10\$."
                    ),
                    solutionLatex = "\\nabla f(2,1) = (4, 10)"
                )
            ),
            exercises = listOf(
                LessonExercise(
                    id = "ex_partial_1",
                    topicId = "calc3_partial_gradient",
                    prompt = "Find the partial derivative ∂/∂x of x^3 * y + 5y^2 (treating y as constant).",
                    promptLatex = "\\frac{\\partial}{\\partial x}(x^3 y + 5y^2)",
                    type = QuestionType.SYMBOLIC,
                    difficulty = 3,
                    expectedAnswer = "3*x^2*y",
                    hints = listOf("Treat y as a constant: derivative of 5y^2 with respect to x is 0."),
                    fullSolution = "3x^2 y + 0 = 3x^2 y.",
                    concepts = listOf("partial derivative")
                )
            ),
            masteryCriteria = "Compute partial derivatives, gradients, tangent planes, and classify multivariable critical points.",
            summaryPoints = listOf("Gradient points in steepest ascent", "Lagrange aligns constraint and objective gradients", "Continuous partials guarantee differentiability")
        ),
        CurriculumTopic(
            id = "calc3_multiple_integrals",
            strand = MathStrand.CALCULUS_3,
            moduleName = "Multiple Integrals",
            title = "Double/Triple Integrals & Polar/Cylindrical/Spherical Coordinates",
            description = "Integrate over 2D/3D regions, reverse integration order, and apply Jacobian change of variables.",
            difficulty = 5,
            learningObjectives = listOf(
                "Evaluate iterated double and triple integrals via Fubini's Theorem",
                "Transform area/volume elements using Polar (\$r\\,dr\\,d\\theta\$), Cylindrical, and Spherical (\$\\rho^2\\sin\\phi\\,d\\rho\\,d\\phi\\,d\\theta\$) Jacobians"
            ),
            prerequisiteIds = listOf("calc3_partial_gradient", "calc2_ftc"),
            relatedTopicIds = listOf("vec_fields_theorems"),
            level1Intuitive = IntuitiveContent(
                hook = "Double integrals add up columns of a 3D surface standing over a floor map, just like a 1D integral adds up rectangles.",
                explanation = "When the floor map is a circle or a sphere, rectangular grid squares leave jagged edges. Polar and spherical coordinates use wedge-shaped tiles that fit circles cleanly, scaled by a stretching factor called the Jacobian.",
                analogy = "On a globe, longitude wedges shrink near the poles—that's why spherical volume includes \$\\sin\\phi\$!",
                realWorldExample = "Computing center of mass, gravitational potential, and moments of inertia of 3D aerospace parts."
            ),
            level2Visual = VisualContent(
                summary = "Inspect 3D volumes under surfaces like \$z = 4 - x^2 - y^2\$ in the Multivariable 3D Lab.",
                defaultExpression = "4 - x^2 - y^2",
                recommendedLab = LabMode.MULTIVARIABLE_3D_LAB,
                experimentPrompt = "Rotate the paraboloid dome to visualize integrating height over a circular disk."
            ),
            level3Formal = FormalContent(
                formalSummary = "Change of variables scales the area/volume element by \$|\\det J|\$, the Jacobian determinant.",
                keyDefinitionsLatex = listOf(
                    "dA = r\\,dr\\,d\\theta, \\quad dV_{\\text{sph}} = \\rho^2\\sin\\phi\\,d\\rho\\,d\\phi\\,d\\theta",
                    "\\iint_R f(x,y)\\,dx\\,dy = \\iint_S f(x(u,v), y(u,v))\\left|\\frac{\\partial(x,y)}{\\partial(u,v)}\\right|\\,du\\,dv"
                ),
                keyRules = listOf(
                    "Never forget the Jacobian factor r in polar or ρ²sin(φ) in spherical coordinates!"
                ),
                derivation = "For \$x=r\\cos\\theta, y=r\\sin\\theta\$, \$\\det\\begin{pmatrix}\\cos\\theta & -r\\sin\\theta\\\\ \\sin\\theta & r\\cos\\theta\\end{pmatrix} = r(\\cos^2\\theta+\\sin^2\\theta) = r\$.",
                misconceptions = listOf("Writing \$dx\\,dy = dr\\,d\\theta\$ without the \$r\$ factor.")
            ),
            level4Rigor = RigorContent(
                formalDefinition = "Fubini's Theorem equates a multidimensional Riemann/Lebesgue integral to iterated 1D integrals when \$f\$ is integrable on the product domain.",
                theoremStatementLatex = "\\iint_{[a,b]\\times[c,d]} f = \\int_a^b \\left(\\int_c^d f(x,y)\\,dy\\right)dx",
                proofOutline = "Approximate \$f\$ by step functions on rectangular partitions, where finite sums commute unconditionally.",
                edgeCases = listOf("Non-absolutely integrable functions can produce different values when swapping integration order."),
                counterexample = "\$\\int_0^1\\int_0^1 \\frac{x^2-y^2}{(x^2+y^2)^2}\\,dy\\,dx = \\frac{\\pi}{4}\$ while the reversed order gives \$-\\frac{\\pi}{4}\$."
            ),
            workedExamples = listOf(
                WorkedExample(
                    title = "Gaussian Integral via Polar Jacobian",
                    problemLatex = "I^2 = \\int_{-\\infty}^{\\infty}\\int_{-\\infty}^{\\infty} e^{-(x^2+y^2)}\\,dx\\,dy",
                    steps = listOf(
                        "Switch to polar: \$x^2 + y^2 = r^2\$, \$dx\\,dy = r\\,dr\\,d\\theta\$.",
                        "\$\\int_0^{2\\pi} d\\theta \\int_0^\\infty r e^{-r^2}\\,dr = 2\\pi \\cdot \\frac{1}{2} = \\pi\$.",
                        "Take positive square root: \$I = \\sqrt{\\pi}\$."
                    ),
                    solutionLatex = "\\sqrt{\\pi}"
                )
            ),
            exercises = listOf(
                LessonExercise(
                    id = "ex_multint_1",
                    topicId = "calc3_multiple_integrals",
                    prompt = "Evaluate ∫_0^1 ∫_0^2 (x + y) dy dx.",
                    promptLatex = "\\int_0^1 \\int_0^2 (x + y)\\,dy\\,dx",
                    type = QuestionType.NUMERICAL,
                    difficulty = 3,
                    expectedAnswer = "3",
                    hints = listOf("Inner integral wrt y: [xy + y^2/2]_0^2 = 2x + 2.", "Outer integral: ∫_0^1 (2x+2) dx."),
                    fullSolution = "[x^2 + 2x]_0^1 = 1 + 2 = 3.",
                    concepts = listOf("iterated integral")
                )
            ),
            masteryCriteria = "Set up iterated bounds and apply Polar/Spherical Jacobians without missing scaling factors.",
            summaryPoints = listOf("Fubini allows reversing order on integrable domains", "Polar dA = r dr dθ", "Spherical dV = ρ² sin φ dρ dφ dθ")
        ),
        CurriculumTopic(
            id = "vec_fields_theorems",
            strand = MathStrand.VECTOR_CALCULUS,
            moduleName = "Fields & Integral Theorems",
            title = "Vector Fields, Divergence, Curl, Green's, Stokes' & Divergence Theorems",
            description = "Unify line integrals, flux, conservative fields, divergence, curl, and the fundamental vector calculus theorems.",
            difficulty = 6,
            learningObjectives = listOf(
                "Compute divergence \$\\nabla\\cdot\\mathbf{F}\$ and curl \$\\nabla\\times\\mathbf{F}\$",
                "Test conservative fields and find scalar potential functions",
                "Apply Green's, Stokes', and Gauss Divergence Theorems"
            ),
            prerequisiteIds = listOf("calc3_multiple_integrals"),
            relatedTopicIds = listOf("complex_cauchy"),
            level1Intuitive = IntuitiveContent(
                hook = "Drop a tiny paddlewheel into a flowing river: curl measures how fast it spins; divergence measures whether water is bubbling up from a spring or draining away.",
                explanation = "Green's, Stokes', and the Divergence Theorem are all higher-dimensional cousins of the Fundamental Theorem of Calculus: adding up tiny spins or tiny sources inside a region equals measuring what happens right on its outer boundary!",
                analogy = "Counting net money entering a vault each day equals counting cash crossing the vault door.",
                realWorldExample = "Maxwell's equations of electromagnetism are written directly in terms of divergence and curl."
            ),
            level2Visual = VisualContent(
                summary = "Inspect rotational, radial source, and saddle vector fields with live divergence and curl readouts in Vector/Complex Lab.",
                defaultExpression = "(-y, x)",
                recommendedLab = LabMode.VECTOR_COMPLEX_LAB,
                experimentPrompt = "Compare the swirling field \$(-y, x)\$ (curl \$= 2\$, div \$= 0\$) with the source field \$(x, y)\$ (div \$= 2\$, curl \$= 0\$)."
            ),
            level3Formal = FormalContent(
                formalSummary = "Generalized Stokes' Theorem: \$\\int_{\\Omega} d\\omega = \\int_{\\partial \\Omega} \\omega\$.",
                keyDefinitionsLatex = listOf(
                    "\\oint_C (P\\,dx + Q\\,dy) = \\iint_D \\left(\\frac{\\partial Q}{\\partial x} - \\frac{\\partial P}{\\partial y}\\right)\\,dA \\text{ (Green)}",
                    "\\iiint_E (\\nabla \\cdot \\mathbf{F})\\,dV = \\iint_{\\partial E} \\mathbf{F} \\cdot d\\mathbf{S} \\text{ (Divergence)}"
                ),
                keyRules = listOf(
                    "If F = ∇f on a connected domain, line integrals depend only on endpoints.",
                    "curl F = 0 implies conservative ONLY on simply connected domains (no holes!)."
                ),
                derivation = "For a tiny rectangle \$\\Delta x \\times \\Delta y\$, net boundary circulation divides into \$(\\partial Q/\\partial x - \\partial P/\\partial y)\\Delta x\\Delta y\$; interior edges cancel in pairs.",
                misconceptions = listOf("Assuming \$\\partial Q/\\partial x = \\partial P/\\partial y\$ guarantees a conservative field when the domain has a hole at the origin.")
            ),
            level4Rigor = RigorContent(
                formalDefinition = "In differential forms on oriented smooth manifolds with boundary, Stokes' theorem states \$\\int_M d\\omega = \\int_{\\partial M} \\omega\$.",
                theoremStatementLatex = "\\iint_S (\\nabla \\times \\mathbf{F}) \\cdot d\\mathbf{S} = \\oint_{\\partial S} \\mathbf{F} \\cdot d\\mathbf{r}",
                proofOutline = "Partition surface \$S\$ via smooth charts and partitions of unity, pull back to \$\\mathbb{R}^2\$ where Green's Theorem reduces the boundary integral to the interior curl.",
                edgeCases = listOf("Orientability matters: non-orientable surfaces like the Möbius strip lack a consistent normal for flux."),
                counterexample = "The vortex field \$\\mathbf{F} = \\left(\\frac{-y}{x^2+y^2}, \\frac{x}{x^2+y^2}\\right)\$ on \$\\mathbb{R}^2 \\setminus \\{(0,0)\\}\$ has zero curl yet circulation \$2\\pi\$ around the unit circle!"
            ),
            workedExamples = listOf(
                WorkedExample(
                    title = "Checking Conservative Field & Potential",
                    problemLatex = "\\mathbf{F}(x, y) = (2xy, x^2 + 3y^2)",
                    steps = listOf(
                        "Check \$Q_x - P_y = 2x - 2x = 0\$ on all of \$\\mathbb{R}^2\$ (simply connected).",
                        "Integrate \$f_x = 2xy \\implies f(x,y) = x^2y + g(y)\$.",
                        "Differentiate: \$f_y = x^2 + g'(y) = x^2 + 3y^2 \\implies g(y) = y^3\$."
                    ),
                    solutionLatex = "f(x, y) = x^2 y + y^3"
                )
            ),
            exercises = listOf(
                LessonExercise(
                    id = "ex_vec_calc_1",
                    topicId = "vec_fields_theorems",
                    prompt = "Compute the 2D divergence ∂P/∂x + ∂Q/∂y of F(x,y) = (3x, 4y).",
                    promptLatex = "\\nabla \\cdot (3x, 4y)",
                    type = QuestionType.NUMERICAL,
                    difficulty = 2,
                    expectedAnswer = "7",
                    hints = listOf("∂(3x)/∂x = 3 and ∂(4y)/∂y = 4."),
                    fullSolution = "3 + 4 = 7.",
                    concepts = listOf("divergence")
                )
            ),
            masteryCriteria = "Compute divergence, curl, scalar potentials, and identify domain topology assumptions.",
            summaryPoints = listOf("Divergence measures source density", "Curl measures local rotation", "Green/Stokes/Divergence unify interior vs boundary")
        ),
        CurriculumTopic(
            id = "series_tests",
            strand = MathStrand.SERIES,
            moduleName = "Infinite Series",
            title = "Sequences, Series & Convergence Tests",
            description = "Analyze infinite sequences and series using Divergence, Comparison, Ratio, Root, and Alternating Series Tests.",
            difficulty = 5,
            learningObjectives = listOf(
                "Distinguish sequence convergence \$a_n \\to L\$ from series convergence \$\\sum a_n\$",
                "Apply Geometric, \$p\$-series, Comparison, Ratio, Root, and Alternating tests",
                "Differentiate absolute vs conditional convergence"
            ),
            prerequisiteIds = listOf("calc2_techniques"),
            relatedTopicIds = listOf("series_taylor", "real_completeness"),
            level1Intuitive = IntuitiveContent(
                hook = "If you walk half the remaining distance to a wall each second—1/2, then 1/4, then 1/8—you take infinitely many steps yet walk only 1 unit total!",
                explanation = "An infinite series converges if its running totals (partial sums) settle toward a finite ceiling. Simply having terms shrink toward zero is NOT enough—the harmonic series \$1 + 1/2 + 1/3 + \\dots\$ still climbs to infinity!",
                analogy = "Stacking smaller and smaller bricks: geometric bricks shrink fast enough to stay under a doorway, harmonic bricks grow endlessly tall.",
                realWorldExample = "Signal processing and compound annuities sum infinite geometric series."
            ),
            level2Visual = VisualContent(
                summary = "Watch partial sums \$S_N\$ of Taylor & infinite series converge in the Series Lab.",
                defaultExpression = "exp(x)",
                recommendedLab = LabMode.SERIES_LAB,
                experimentPrompt = "Increase degree \$N\$ in the Series Lab to watch polynomial partial sums lock onto \$e^x\$ or \$\\sin(x)\$."
            ),
            level3Formal = FormalContent(
                formalSummary = "\$\\sum_{n=1}^\\infty a_n\$ converges to \$S\$ iff the partial sum sequence \$S_N = \\sum_{n=1}^N a_n\$ converges to \$S\$.",
                keyDefinitionsLatex = listOf(
                    "\\sum_{n=0}^\\infty ar^n = \\frac{a}{1-r} \\; (|r|<1), \\quad \\sum \\frac{1}{n^p} \\text{ conv. } \\iff p > 1",
                    "L = \\lim_{n\\to\\infty} \\left|\\frac{a_{n+1}}{a_n}\\right| : L<1 \\text{ abs. conv.}, L>1 \\text{ div.}"
                ),
                keyRules = listOf(
                    "nth-Term Test ONLY proves divergence (if a_n !-> 0); a_n -> 0 NEVER proves convergence!",
                    "Ratio Test L = 1 is inconclusive."
                ),
                derivation = "For geometric series, \$(1-r)S_N = a(1-r^{N+1})\$, so if \$|r|<1\$, \$r^{N+1} \\to 0\$ and \$S_N \\to \\frac{a}{1-r}\$.",
                misconceptions = listOf("Claiming \$\\sum a_n\$ converges because \$\\lim a_n = 0\$.")
            ),
            level4Rigor = RigorContent(
                formalDefinition = "By Cauchy's Criterion, \$\\sum a_n\$ converges iff \$\\forall \\varepsilon > 0, \\exists N : m > n \\ge N \\implies |\\sum_{k=n+1}^m a_k| < \\varepsilon\$.",
                theoremStatementLatex = "\\sum |a_n| < \\infty \\implies \\sum a_n \\text{ converges}",
                proofOutline = "Apply the triangle inequality \$|\\sum_{k=n+1}^m a_k| \\le \\sum_{k=n+1}^m |a_k| < \\varepsilon\$ via Cauchy completeness of \$\\mathbb{R}\$.",
                edgeCases = listOf("Riemann Rearrangement Theorem: conditionally convergent series can be reordered to sum to ANY real number!"),
                counterexample = "\$\\sum_{n=1}^\\infty \\frac{(-1)^{n+1}}{n} = \\ln 2\$ converges conditionally, while \$\\sum \\frac{1}{n} = \\infty\$."
            ),
            workedExamples = listOf(
                WorkedExample(
                    title = "Geometric Series Sum",
                    problemLatex = "\\sum_{n=0}^\\infty 3 \\left(\\frac{1}{4}\\right)^n",
                    steps = listOf(
                        "First term \$a = 3\$, ratio \$r = 1/4\$ with \$|r| < 1\$.",
                        "Sum \$= \\frac{3}{1 - 1/4} = \\frac{3}{3/4} = 4\$."
                    ),
                    solutionLatex = "4"
                )
            ),
            exercises = listOf(
                LessonExercise(
                    id = "ex_ser_1",
                    topicId = "series_tests",
                    prompt = "Compute the sum of the infinite geometric series 1 + 1/2 + 1/4 + 1/8 + ...",
                    promptLatex = "\\sum_{n=0}^{\\infty} \\left(\\frac{1}{2}\\right)^n",
                    type = QuestionType.NUMERICAL,
                    difficulty = 2,
                    expectedAnswer = "2",
                    hints = listOf("Use a / (1 - r) with a = 1 and r = 1/2."),
                    fullSolution = "1 / (1 - 1/2) = 2.",
                    concepts = listOf("geometric series")
                )
            ),
            masteryCriteria = "Choose the right convergence test and avoid the \$a_n \\to 0\$ fallacy.",
            summaryPoints = listOf("Series converge iff partial sums converge", "a_n -> 0 is necessary, not sufficient", "Ratio test handles factorials & exponentials")
        ),
        CurriculumTopic(
            id = "series_taylor",
            strand = MathStrand.SERIES,
            moduleName = "Power & Taylor Series",
            title = "Power Series, Taylor & Maclaurin Expansions",
            description = "Approximate analytic functions by polynomials, compute radius/interval of convergence, and bound Taylor remainders.",
            difficulty = 5,
            learningObjectives = listOf(
                "Construct Taylor polynomials matching \$f(a), f'(a), f''(a), \\dots\$",
                "Find radius of convergence \$R\$ and check interval endpoints",
                "Bound truncation error using Lagrange Remainder"
            ),
            prerequisiteIds = listOf("series_tests"),
            relatedTopicIds = listOf("real_uniform_convergence", "complex_cauchy"),
            level1Intuitive = IntuitiveContent(
                hook = "If a tangent line matches a curve's position and slope, a Taylor polynomial matches its curvature, bendiness, and every higher wiggle too!",
                explanation = "By matching more derivatives at \$x = a\$, a simple polynomial mimics complex transcendental functions like \$\\sin(x)\$ or \$e^x\$ to arbitrary precision.",
                analogy = "Taylor coefficients are the genetic DNA of an analytic function stored at a single point.",
                realWorldExample = "Pocket calculators compute \$\\sin(x)\$ and \$e^x\$ internally using polynomial approximations."
            ),
            level2Visual = VisualContent(
                summary = "Slide Taylor degree \$N\$ from 1 to 11 for \$\\sin(x)\$, \$\\cos(x)\$, \$e^x\$, and \$\\ln(1+x)\$ in Series Lab.",
                defaultExpression = "sin(x)",
                recommendedLab = LabMode.SERIES_LAB,
                experimentPrompt = "Select \$\\frac{1}{1-x}\$ or \$\\ln(1+x)\$ in Series Lab and notice the approximation diverges outside \$|x| < 1\$."
            ),
            level3Formal = FormalContent(
                formalSummary = "Taylor series centered at \$a\$: \$\\sum_{n=0}^\\infty \\frac{f^{(n)}(a)}{n!}(x - a)^n\$.",
                keyDefinitionsLatex = listOf(
                    "e^x = \\sum_{n=0}^\\infty \\frac{x^n}{n!}, \\quad \\sin x = \\sum_{n=0}^\\infty \\frac{(-1)^n x^{2n+1}}{(2n+1)!}",
                    "R_n(x) = \\frac{f^{(n+1)}(c)}{(n+1)!}(x-a)^{n+1} \\text{ (Lagrange Remainder)}"
                ),
                keyRules = listOf(
                    "Always check BOTH endpoints x = a - R and x = a + R individually for convergence."
                ),
                derivation = "Assuming \$f(x) = \\sum c_k (x-a)^k\$ can be differentiated term-by-term, \$f^{(n)}(a) = n! c_n \\implies c_n = \\frac{f^{(n)}(a)}{n!}\$.",
                misconceptions = listOf("Assuming every infinitely differentiable function equals its Taylor series everywhere.")
            ),
            level4Rigor = RigorContent(
                formalDefinition = "\$f\$ is real analytic at \$a\$ iff its Taylor series converges to \$f(x)\$ on an open neighborhood of \$a\$, equivalent to \$R_n(x) \\to 0\$.",
                theoremStatementLatex = "f(x) = T_n(x) + \\frac{1}{n!}\\int_a^x f^{(n+1)}(t)(x-t)^n\\,dt",
                proofOutline = "Apply repeated Integration by Parts to \$f(x) - f(a) = \\int_a^x f'(t)\\,dt\$ using \$dv = dt\$ (selecting \$v = -(x-t)\$).",
                edgeCases = listOf("Radius of convergence of \$\\frac{1}{1+x^2}\$ at \$0\$ is \$1\$, caused by poles at \$\\pm i\$ in \$\\mathbb{C}\$!"),
                counterexample = "\$f(x) = e^{-1/x^2}\$ (\$0\$ at \$x=0\$) is \$C^\\infty\$ with \$f^{(n)}(0) = 0\$ for all \$n\$, so its Maclaurin series is identically \$0 \\neq f(x)\$."
            ),
            workedExamples = listOf(
                WorkedExample(
                    title = "Maclaurin Series of cos(x) up to x^4",
                    problemLatex = "\\cos(x) \\approx P_4(x)",
                    steps = listOf(
                        "Derivatives at \$0\$: \$f(0)=1, f'(0)=0, f''(0)=-1, f'''(0)=0, f^{(4)}(0)=1\$.",
                        "Divide by \$n!\$: \$1 - \\frac{x^2}{2!} + \\frac{x^4}{4!} = 1 - \\frac{x^2}{2} + \\frac{x^4}{24}\$."
                    ),
                    solutionLatex = "1 - \\frac{x^2}{2} + \\frac{x^4}{24}"
                )
            ),
            exercises = listOf(
                LessonExercise(
                    id = "ex_taylor_1",
                    topicId = "series_taylor",
                    prompt = "Write the degree-2 Maclaurin polynomial for e^x.",
                    promptLatex = "P_2(x) \\text{ for } e^x \\text{ at } x=0",
                    type = QuestionType.SYMBOLIC,
                    difficulty = 3,
                    expectedAnswer = "1 + x + x^2/2",
                    hints = listOf("All derivatives of e^x at 0 equal 1.", "Sum (1/n!) x^n for n=0,1,2."),
                    fullSolution = "1 + x + x^2/2.",
                    concepts = listOf("Maclaurin polynomial")
                )
            ),
            masteryCriteria = "Derive Taylor polynomials, test endpoints, and understand convergence radii.",
            summaryPoints = listOf("Taylor matches derivatives up to order n", "Always check interval endpoints", "Complex singularities dictate real radius R")
        ),
        CurriculumTopic(
            id = "real_completeness",
            strand = MathStrand.REAL_ANALYSIS,
            moduleName = "Foundations of Analysis",
            title = "Logic, Sets, Completeness, Supremum & Metric Spaces",
            description = "Master quantifiers, supremum/infimum, the Completeness Axiom of \$\\mathbb{R}\$, Cauchy sequences, open/closed sets, and compactness.",
            difficulty = 6,
            learningObjectives = listOf(
                "Distinguish maximum from supremum (least upper bound)",
                "Apply the Completeness Axiom and Archimedean Property",
                "Define open, closed, compact sets and Cauchy sequences in metric spaces"
            ),
            prerequisiteIds = listOf("series_tests", "calc1_limits"),
            relatedTopicIds = listOf("real_epsilon_delta", "real_uniform_convergence"),
            level1Intuitive = IntuitiveContent(
                hook = "Why does the number line have no hidden microscopic pinholes—even though rational numbers miss \$\\sqrt{2}\$ and \$\\pi\$?",
                explanation = "Calculus breaks if curves could jump through invisible holes in the number line. The Completeness Axiom guarantees that any bounded collection of numbers has a tightest ceiling (its supremum) right inside \$\\mathbb{R}\$.",
                analogy = "A closed and bounded suitcase (compact set) always forces any endless crowd of points inside it to cluster somewhere inside the suitcase.",
                realWorldExample = "Guaranteeing that optimization algorithms over closed bounded domains actually attain a maximum instead of escaping toward a missing hole."
            ),
            level2Visual = VisualContent(
                summary = "Explore \$\\varepsilon\$-bands around limits in Limit Lab to build geometric intuition for \$\\varepsilon\$-\$\\delta\$ proofs.",
                defaultExpression = "1/x",
                recommendedLab = LabMode.LIMIT_LAB,
                defaultX = 1.0,
                experimentPrompt = "Compare \$\\varepsilon\$-closeness on \$y\$ with \$\\delta\$-closeness on \$x\$ near \$x = 1\$."
            ),
            level3Formal = FormalContent(
                formalSummary = "Every nonempty subset \$S \\subset \\mathbb{R}\$ bounded above has a least upper bound \$\\sup S \\in \\mathbb{R}\$.",
                keyDefinitionsLatex = listOf(
                    "s = \\sup S \\iff (\\forall x \\in S, x \\le s) \\land (\\forall \\varepsilon > 0, \\exists x \\in S : x > s - \\varepsilon)",
                    "\\text{Cauchy: } \\forall \\varepsilon > 0, \\exists N : m, n \\ge N \\implies d(x_n, x_m) < \\varepsilon"
                ),
                keyRules = listOf(
                    "A supremum need not belong to S (e.g., sup(0, 1) = 1).",
                    "In R^n, compact <=> closed and bounded (Heine-Borel)."
                ),
                derivation = "To show bounded monotone increasing \$(a_n)\$ converges, set \$L = \\sup\\{a_n\\}\$; for any \$\\varepsilon > 0\$, some \$a_N > L - \\varepsilon\$, and monotonicity keeps \$L - \\varepsilon < a_n \\le L\$ for all \$n \\ge N\$.",
                misconceptions = listOf("Confusing upper bound with supremum, or thinking every set has a maximum.")
            ),
            level4Rigor = RigorContent(
                formalDefinition = "A metric space \$(X,d)\$ is compact iff every open cover admits a finite subcover; \$(X,d)\$ is complete iff every Cauchy sequence converges in \$X\$.",
                theoremStatementLatex = "K \\subset \\mathbb{R}^n \\text{ compact } \\iff K \\text{ closed and bounded}",
                proofOutline = "Use nested intervals / Bolzano-Weierstrass: every sequence in bounded closed \$K\$ has a convergent subsequence whose limit stays in \$K\$ by closedness.",
                edgeCases = listOf("In infinite-dimensional spaces (like \$\\ell^2\$), closed and bounded unit balls are NOT compact."),
                counterexample = "The rational sequence \$3, 3.1, 3.14, 3.141, \\dots\$ is Cauchy in \$\\mathbb{Q}\$ yet fails to converge in \$\\mathbb{Q}\$ because \$\\pi \\notin \\mathbb{Q}\$."
            ),
            workedExamples = listOf(
                WorkedExample(
                    title = "Proving Supremum of an Open Interval",
                    problemLatex = "S = \\{1 - 1/n : n \\in \\mathbb{N}\\} \\implies \\sup S = 1",
                    steps = listOf(
                        "Upper bound: for every \$n \\ge 1\$, \$1 - 1/n < 1\$.",
                        "Least upper bound: given \$\\varepsilon > 0\$, by Archimedean property choose \$N > 1/\\varepsilon\$, so \$1 - 1/N > 1 - \\varepsilon\$."
                    ),
                    solutionLatex = "\\sup S = 1 \\text{ (no maximum)}"
                )
            ),
            exercises = listOf(
                LessonExercise(
                    id = "ex_real_1",
                    topicId = "real_completeness",
                    prompt = "What is the supremum (least upper bound) of the open interval (2, 5)?",
                    promptLatex = "\\sup(2, 5)",
                    type = QuestionType.NUMERICAL,
                    difficulty = 2,
                    expectedAnswer = "5",
                    hints = listOf("The supremum is the tightest ceiling, even if not inside the set."),
                    fullSolution = "5 is an upper bound, and for any ε > 0, 5 - ε/2 ∈ (2,5), so sup(2,5) = 5.",
                    concepts = listOf("supremum")
                )
            ),
            masteryCriteria = "Distinguish supremum vs maximum and verify Cauchy & compactness properties rigorously.",
            summaryPoints = listOf("Completeness fills all irrational gaps", "Every bounded monotone sequence converges", "Heine-Borel: compact = closed + bounded in ℝⁿ")
        ),
        CurriculumTopic(
            id = "real_epsilon_delta",
            strand = MathStrand.REAL_ANALYSIS,
            moduleName = "Rigor of Limits & Continuity",
            title = "Epsilon-Delta Proofs, Uniform Continuity & Uniform Convergence",
            description = "Construct \$\\varepsilon\$-\$\\delta\$ limit proofs, distinguish pointwise vs uniform continuity, and analyze uniform convergence of function sequences.",
            difficulty = 7,
            learningObjectives = listOf(
                "Construct explicit \$\\delta(\\varepsilon)\$ bounds in limit proofs",
                "Distinguish continuity from uniform continuity",
                "Explain why uniform convergence preserves continuity and Riemann integrability"
            ),
            prerequisiteIds = listOf("real_completeness"),
            relatedTopicIds = listOf("series_taylor"),
            level1Intuitive = IntuitiveContent(
                hook = "If continuity says 'give me a point and an error tolerance, and I can stay inside it', uniform continuity says 'one tolerance works across the ENTIRE domain at once!'",
                explanation = "Steep cliffs like \$1/x\$ near zero require tighter and tighter \$x\$-steps as you near zero, failing uniform continuity on \$(0,1)\$. Uniform convergence of functions acts the same way: a shrinking uniform tube wraps around the limit curve.",
                analogy = "Uniform convergence is like laying a carpet of uniform thickness \$\\varepsilon\$ around the limit curve so the whole approximating curve fits inside.",
                realWorldExample = "Justifying term-by-term integration of Fourier and power series in physics and signal analysis."
            ),
            level2Visual = VisualContent(
                summary = "Observe \$1/x\$ steepening near \$0\$ vs \$\\sin(x)\$ uniform slope in Limit Lab.",
                defaultExpression = "1/x",
                recommendedLab = LabMode.LIMIT_LAB,
                defaultX = 0.2,
                experimentPrompt = "Compare the required \$\\delta\$-width around \$x = 0.2\$ vs \$x = 2.0\$ for the same \$y\$-change."
            ),
            level3Formal = FormalContent(
                formalSummary = "Uniform continuity removes the dependence of \$\\delta\$ on \$x\$: \$\\delta\$ depends ONLY on \$\\varepsilon\$.",
                keyDefinitionsLatex = listOf(
                    "\\forall \\varepsilon > 0\\; \\exists \\delta > 0\\; \\forall x,y \\in D: |x-y|<\\delta \\implies |f(x)-f(y)|<\\varepsilon",
                    "f_n \\to f \\text{ uniformly } \\iff \\lim_{n\\to\\infty} \\sup_{x \\in D} |f_n(x) - f(x)| = 0"
                ),
                keyRules = listOf(
                    "Continuous functions on compact sets are automatically uniformly continuous.",
                    "Pointwise limits of continuous functions need NOT be continuous; uniform limits MUST be continuous."
                ),
                derivation = "For uniform limit \$f_n \\to f\$ of continuous \$f_n\$, use the \$\\varepsilon/3\$ trick: \$|f(x)-f(y)| \\le |f(x)-f_n(x)| + |f_n(x)-f_n(y)| + |f_n(y)-f(y)| < \\varepsilon\$.",
                misconceptions = listOf("Swapping \$\\exists \\delta \\forall x\$ with \$\\forall x \\exists \\delta\$.")
            ),
            level4Rigor = RigorContent(
                formalDefinition = "Weierstrass M-Test: if \$|u_n(x)| \\le M_n\$ on \$D\$ and \$\\sum M_n < \\infty\$, then \$\\sum u_n(x)\$ converges uniformly on \$D\$.",
                theoremStatementLatex = "f_n \\in C(K), \\; f_n \\xrightarrow{\\text{unif}} f \\implies \\int_a^b f_n \\to \\int_a^b f",
                proofOutline = "\$\\left|\\int_a^b f_n - \\int_a^b f\\right| \\le (b-a)\\|f_n - f\\|_\\infty \\to 0\$.",
                edgeCases = listOf("Uniform convergence of \$f_n\$ does NOT guarantee \$f_n' \\to f'\$; you need uniform convergence of \$f_n'\$."),
                counterexample = "\$f_n(x) = x^n\$ on \$[0,1]\$ is continuous for every \$n\$, yet converges pointwise to the discontinuous indicator of \$\\{1\\}\$!"
            ),
            workedExamples = listOf(
                WorkedExample(
                    title = "Quadratic Epsilon-Delta Proof",
                    problemLatex = "\\lim_{x \\to 2} x^2 = 4",
                    steps = listOf(
                        "Factor \$|x^2 - 4| = |x - 2|\\cdot|x + 2|\$.",
                        "First restrict \$\\delta \\le 1\$, so \$1 < x < 3 \\implies |x + 2| < 5\$.",
                        "Choose \$\\delta = \\min(1, \\varepsilon / 5)\$; then \$|x^2 - 4| < 5(\\varepsilon/5) = \\varepsilon\$."
                    ),
                    solutionLatex = "\\delta = \\min(1, \\varepsilon/5)"
                )
            ),
            exercises = listOf(
                LessonExercise(
                    id = "ex_eps_1",
                    topicId = "real_epsilon_delta",
                    prompt = "For proving lim_{x->4} (3x - 2) = 10, if δ = ε / k, what is the tightest constant k?",
                    promptLatex = "|(3x - 2) - 10| = k|x - 4| < \\varepsilon",
                    type = QuestionType.NUMERICAL,
                    difficulty = 3,
                    expectedAnswer = "3",
                    hints = listOf("Factor |(3x - 2) - 10| = |3x - 12| = 3|x - 4|."),
                    fullSolution = "3|x - 4| < ε requires |x - 4| < ε/3, so k = 3.",
                    concepts = listOf("epsilon-delta proof")
                )
            ),
            masteryCriteria = "Handle quantifier ordering and distinguish pointwise vs uniform convergence.",
            summaryPoints = listOf("Quantifier order defines uniformity", "Compactness upgrades continuity to uniform", "Uniform limits preserve continuity & integrals")
        ),
        CurriculumTopic(
            id = "complex_plane_analytic",
            strand = MathStrand.COMPLEX_ANALYSIS,
            moduleName = "Complex Functions",
            title = "Complex Plane, Polar Form & Cauchy-Riemann Equations",
            description = "Understand complex numbers, Euler's formula \$e^{i\\theta}\$, complex differentiability, analytic functions, and harmonic conjugates.",
            difficulty = 6,
            learningObjectives = listOf(
                "Convert between \$x + iy\$ and polar \$re^{i\\theta}\$",
                "Verify holomorphicity using the Cauchy-Riemann equations \$u_x = v_y, u_y = -v_x\$",
                "Connect analytic functions to harmonic functions \$\\Delta u = 0\$"
            ),
            prerequisiteIds = listOf("calc3_partial_gradient", "series_taylor"),
            relatedTopicIds = listOf("complex_cauchy"),
            level1Intuitive = IntuitiveContent(
                hook = "Multiplying by \$i\$ isn't mysterious—it simply rotates any point in the 2D plane by 90 degrees counterclockwise!",
                explanation = "While real derivatives only check slope from left and right on a line, a complex derivative requires the same ratio from EVERY 360-degree direction in the 2D plane. That strict requirement makes complex-differentiable functions extraordinarily rigid and magical.",
                analogy = "Real differentiability is walking smoothly along a tightrope; complex differentiability is rotating and stretching a smooth conformal map without tearing angles.",
                realWorldExample = "Fluid flow around airplane wings, quantum wavefunctions, and AC circuit impedance all rely on complex analytic functions."
            ),
            level2Visual = VisualContent(
                summary = "Inspect roots of unity, complex spirals, and domain-colored \$z^2\$ / \$e^z\$ maps in the Complex & Vector Lab.",
                defaultExpression = "z^2",
                recommendedLab = LabMode.VECTOR_COMPLEX_LAB,
                experimentPrompt = "Switch to the Complex Plane tab in Lab and inspect the 5th roots of unity and domain coloring of \$f(z) = z^2\$."
            ),
            level3Formal = FormalContent(
                formalSummary = "For \$f(x+iy) = u(x,y) + i v(x,y)\$, complex differentiability requires the Cauchy-Riemann equations.",
                keyDefinitionsLatex = listOf(
                    "e^{i\\theta} = \\cos\\theta + i\\sin\\theta",
                    "\\frac{\\partial u}{\\partial x} = \\frac{\\partial v}{\\partial y}, \\quad \\frac{\\partial u}{\\partial y} = -\\frac{\\partial v}{\\partial x}"
                ),
                keyRules = listOf(
                    "Complex conjugate f(z) = z̄ satisfies no Cauchy-Riemann equations and is nowhere analytic.",
                    "Real and imaginary parts of analytic functions are automatically harmonic (∇²u = 0)."
                ),
                derivation = "Approaching along real axis (\$h \\in \\mathbb{R}\$) gives \$u_x + i v_x\$; along imaginary axis (\$ih\$) gives \$\\frac{u_y + i v_y}{i} = v_y - i u_y\$. Equating real and imaginary parts gives \$u_x = v_y\$ and \$u_y = -v_x\$.",
                misconceptions = listOf("Thinking \$f(z) = |z|^2\$ is analytic everywhere because it is smooth in \$x,y\$; it is only complex differentiable at \$z=0\$.")
            ),
            level4Rigor = RigorContent(
                formalDefinition = "\$f: \\Omega \\to \\mathbb{C}\$ is holomorphic on open \$\\Omega\$ iff \$\\lim_{h\\to 0} \\frac{f(z+h)-f(z)}{h}\$ exists in \$\\mathbb{C}\$ at every \$z \\in \\Omega\$.",
                theoremStatementLatex = "f = u + iv \\text{ holomorphic} \\implies u_{xx} + u_{yy} = 0",
                proofOutline = "Differentiate \$u_x = v_y\$ wrt \$x\$ and \$u_y = -v_x\$ wrt \$y\$, then add: \$u_{xx} + u_{yy} = v_{yx} - v_{xy} = 0\$ by Clairaut.",
                edgeCases = listOf("Complex logarithm \$\\text{Log}(z)\$ requires a branch cut (typically \$(-\\infty, 0]\$) to become single-valued."),
                counterexample = "\$f(z) = \\bar{z} = x - iy\$ has \$u_x = 1 \\neq -1 = v_y\$, failing holomorphicity everywhere despite being smooth."
            ),
            workedExamples = listOf(
                WorkedExample(
                    title = "Verifying Cauchy-Riemann for z^2",
                    problemLatex = "f(x + iy) = (x^2 - y^2) + i(2xy)",
                    steps = listOf(
                        "\$u = x^2 - y^2 \\implies u_x = 2x, \\; u_y = -2y\$.",
                        "\$v = 2xy \\implies v_x = 2y, \\; v_y = 2x\$.",
                        "\$u_x = v_y = 2x\$ and \$u_y = -v_x = -2y\$, confirming holomorphicity everywhere."
                    ),
                    solutionLatex = "\\text{Entire (analytic on } \\mathbb{C}\\text{)}"
                )
            ),
            exercises = listOf(
                LessonExercise(
                    id = "ex_complex_1",
                    topicId = "complex_plane_analytic",
                    prompt = "Compute the modulus |3 + 4i|.",
                    promptLatex = "|3 + 4i|",
                    type = QuestionType.NUMERICAL,
                    difficulty = 1,
                    expectedAnswer = "5",
                    hints = listOf("Use sqrt(x^2 + y^2)."),
                    fullSolution = "sqrt(3^2 + 4^2) = 5.",
                    concepts = listOf("complex modulus")
                )
            ),
            masteryCriteria = "Apply Euler's formula, verify Cauchy-Riemann equations, and spot non-analytic expressions like z̄ or |z|².",
            summaryPoints = listOf("e^(iθ) = cos θ + i sin θ", "Cauchy-Riemann encodes 90° rotation invariance", "Analytic functions are infinitely differentiable")
        ),
        CurriculumTopic(
            id = "complex_cauchy",
            strand = MathStrand.COMPLEX_ANALYSIS,
            moduleName = "Contour Integration & Residues",
            title = "Cauchy's Theorem, Laurent Series & Residue Theorem",
            description = "Evaluate complex contour integrals, classify singularities, and compute real integrals using the Residue Theorem.",
            difficulty = 7,
            learningObjectives = listOf(
                "Apply Cauchy's Integral Theorem and Cauchy's Integral Formula",
                "Classify removable singularities, poles, and essential singularities from Laurent series",
                "Compute \$\\oint_\\gamma f(z)\\,dz = 2\\pi i \\sum \\text{Res}(f, z_k)\$"
            ),
            prerequisiteIds = listOf("complex_plane_analytic", "vec_fields_theorems"),
            relatedTopicIds = listOf("series_taylor"),
            level1Intuitive = IntuitiveContent(
                hook = "Around a closed loop in the complex plane, everything smooth inside cancels out to zero—ONLY the trapped singularities inside the loop determine the integral!",
                explanation = "You can rubber-band stretch a contour path any way you like without changing the integral, as long as you never drag the loop across a singularity (pole). Each singularity carries a single 'charge' called its residue.",
                analogy = "Just like Gauss's Law in physics counts total enclosed electric charge inside a shell, the Residue Theorem sums the enclosed residues inside a loop.",
                realWorldExample = "Evaluating real improper integrals like \$\\int_{-\\infty}^{\\infty} \\frac{1}{1+x^2}\\,dx = \\pi\$ in two lines via upper-half-plane residues."
            ),
            level2Visual = VisualContent(
                summary = "Inspect roots and poles on the complex plane in the Complex & Vector Lab.",
                defaultExpression = "1/z",
                recommendedLab = LabMode.VECTOR_COMPLEX_LAB,
                experimentPrompt = "Switch to Complex Plane in Lab to see how phase wraps \$2\\pi\$ around a simple pole at the origin."
            ),
            level3Formal = FormalContent(
                formalSummary = "Holomorphic functions inside a simple closed contour have zero integral; isolated singularities are captured by the \$c_{-1}\$ Laurent coefficient.",
                keyDefinitionsLatex = listOf(
                    "f(z_0) = \\frac{1}{2\\pi i}\\oint_\\gamma \\frac{f(z)}{z - z_0}\\,dz",
                    "\\oint_\\gamma f(z)\\,dz = 2\\pi i \\sum_{k} \\text{Res}(f, z_k)"
                ),
                keyRules = listOf(
                    "Simple pole residue: Res(f, z0) = lim_{z->z0} (z - z0) f(z).",
                    "Holomorphic once on an open set => infinitely differentiable and locally equal to its Taylor series."
                ),
                derivation = "For \$f(z) = \\sum_{n=-\\infty}^\\infty c_n (z-z_0)^n\$, integrating around \$|z-z_0|=r\$ makes every term vanish except \$n=-1\$, giving \$2\\pi i c_{-1}\$.",
                misconceptions = listOf("Forgetting the \$2\\pi i\$ factor or including poles located OUTSIDE the contour.")
            ),
            level4Rigor = RigorContent(
                formalDefinition = "Goursat's Theorem proves Cauchy's Theorem \$\\oint_T f(z)\\,dz = 0\$ on triangles without assuming continuity of \$f'\$.",
                theoremStatementLatex = "\\text{Bounded entire function } f \\implies f \\text{ is constant (Liouville's Theorem)}",
                proofOutline = "By Cauchy's estimate for derivatives, \$|f'(z_0)| \\le \\frac{\\sup |f|}{R} \\xrightarrow{R\\to\\infty} 0\$, forcing \$f' \\equiv 0\$.",
                edgeCases = listOf("Casorati-Weierstrass: near an essential singularity like \$e^{1/z}\$, the image of every punctured neighborhood is dense in \$\\mathbb{C}\$."),
                counterexample = "\$\\oint_{|z|=1} \\frac{1}{z}\\,dz = 2\\pi i \\neq 0\$ because \$0\$ lies inside \$|z|=1\$ where \$1/z\$ fails to be holomorphic."
            ),
            workedExamples = listOf(
                WorkedExample(
                    title = "Contour Integral via Residue",
                    problemLatex = "\\oint_{|z|=2} \\frac{e^z}{z - 1}\\,dz",
                    steps = listOf(
                        "Pole at \$z_0 = 1\$ lies inside \$|z| = 2\$.",
                        "By Cauchy's Integral Formula (or residue \$e^1\$), integral equals \$2\\pi i \\cdot e^1\$."
                    ),
                    solutionLatex = "2\\pi i e"
                )
            ),
            exercises = listOf(
                LessonExercise(
                    id = "ex_res_1",
                    topicId = "complex_cauchy",
                    prompt = "What is the residue of f(z) = 5 / (z - 3) at z = 3?",
                    promptLatex = "\\text{Res}\\left(\\frac{5}{z-3}, 3\\right)",
                    type = QuestionType.NUMERICAL,
                    difficulty = 2,
                    expectedAnswer = "5",
                    hints = listOf("Compute lim_{z->3} (z - 3) * f(z)."),
                    fullSolution = "(z - 3) * 5/(z - 3) = 5.",
                    concepts = listOf("residue", "simple pole")
                )
            ),
            masteryCriteria = "Apply Cauchy's formula, locate poles inside contours, and compute simple residues.",
            summaryPoints = listOf("Cauchy's theorem annihilates loops without enclosed poles", "Residue = c₋₁ Laurent coefficient", "Liouville implies Fundamental Theorem of Algebra")
        )
    )
}
