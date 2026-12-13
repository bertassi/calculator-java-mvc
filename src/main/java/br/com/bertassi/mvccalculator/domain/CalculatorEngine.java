package br.com.bertassi.mvccalculator.domain;

/**
 * Pure domain port of the calculator's behavior, with no dependency on
 * Swing or AWT. This absorbs two things that used to live apart in the
 * previous controller-centric design (see the git history at commit
 * {@code 9bb4a00} for the original code):
 * <ul>
 *   <li>the arithmetic ({@code add}, {@code subtract}, {@code multiply},
 *       {@code divide}, {@code percentage}, {@code changeSignal});</li>
 *   <li>the state machine ({@code accumulator}, {@code register},
 *       {@code operation}, {@code append}, and the digit/operator
 *       dispatch that used to live in the view's button handlers).</li>
 * </ul>
 *
 * <p>The engine keeps its own display text, mirroring what used to be
 * the display label's text, because several quirks inherited from the
 * previous controller are driven by the displayed text rather than by
 * the numeric accumulator alone. Those quirks are preserved here, so
 * that this engine behaves the way the original calculator did, except
 * for two keys. The decimal point: a point typed right after an operator
 * or a result now starts a fresh "0." instead of being glued to the
 * previous number, which used to crash on the next digit. The percentage:
 * it now follows common calculators inside an operation (see
 * {@link #percentage()}) instead of dropping the pending operation.</p>
 *
 * @author eduardo
 */
public final class CalculatorEngine
{
    private static final int MAX_DISPLAY_LENGTH = 18;

    private double accumulator;
    private double register;
    private Operation operation;
    private boolean append;
    private String display;

    /**
     * Mirrors a quirk of the previous controller (see the git history at
     * commit {@code 9bb4a00} for the original code): its sign-change case
     * sets its operation field to a non-arithmetic marker unconditionally
     * (even when the zero guard skips the actual sign flip), overwriting
     * whatever binary operator (add/subtract/multiply/divide) was pending,
     * and it never resets that field back to idle afterwards. So after any
     * call to {@link #changeSignal()}, any operator the user had already
     * selected is discarded: the next {@code =} no longer applies it. This
     * flag reproduces that marker without adding a non-arithmetic value to
     * the public {@link Operation} enum: {@link #changeSignal()} also sets
     * {@link #operation} back to {@code null}, which is what actually makes
     * {@link #equals()} a no-op afterwards (it only recognizes a pending
     * ADD/SUBTRACT/MULTIPLY/DIVIDE); this flag is what keeps
     * {@link #digit(int)} and {@link #dot()} routed through the "operation
     * pending" branch (same branch a real pending operator would take) even
     * though {@link #operation} is now {@code null}.
     */
    private boolean signChangeMarker;

    public CalculatorEngine ()
    {
        this.accumulator = 0;
        this.register = 0;
        this.operation = null;
        this.append = false;
        this.display = "0";
        this.signChangeMarker = false;
    }

    private boolean isOperationPending ()
    {
        return this.operation != null || this.signChangeMarker;
    }

    /**
     * Digit button (0-9), equivalent to the previous controller's button
     * handler for the ten digit buttons.
     */
    public CalculatorState digit (int value)
    {
        String digitText = String.valueOf(value);

        if (this.display.equals("0") && !this.append && !this.isOperationPending())
        {
            this.append = true;
            this.display = digitText;
            this.accumulator = Double.parseDouble(digitText);
        }
        else if (!this.display.equals("0") && this.append && !this.isOperationPending())
        {
            if (this.display.length() < MAX_DISPLAY_LENGTH)
            {
                this.display = this.display + digitText;
                this.accumulator = Double.parseDouble(this.display);
            }
        }

        if (!this.display.equals("0") && !this.append && this.isOperationPending())
        {
            this.append = true;
            this.display = digitText;
            this.accumulator = Double.parseDouble(digitText);
        }
        else if (!this.display.equals("0") && this.append && this.isOperationPending())
        {
            if (this.display.length() < MAX_DISPLAY_LENGTH)
            {
                this.display = this.display + digitText;
                this.accumulator = Double.parseDouble(this.display);
            }
        }

        return this.snapshot();
    }

    /**
     * Decimal point button. When no number is being typed (start, after an
     * operator or after a result), it starts a new number "0."; otherwise
     * it adds the point to the number being typed, at most once.
     */
    public CalculatorState dot ()
    {
        if (!this.append)
        {
            this.append = true;
            this.display = "0.";
            this.accumulator = 0;
        }
        else if (this.display.length() < MAX_DISPLAY_LENGTH && !this.display.contains("."))
        {
            this.display = this.display + ".";
        }

        return this.snapshot();
    }

    /**
     * Registers a pending binary operation, equivalent to the previous
     * controller's handler for the add/subtract/multiply/divide buttons.
     */
    public CalculatorState operation (Operation op)
    {
        this.operation = op;
        this.signChangeMarker = false;
        this.append = false;
        this.register = this.accumulator;

        return this.snapshot();
    }

    /**
     * Applies the pending operation, equivalent to the previous
     * controller's handler for the equals button. If there is no
     * pending operation, this is a no-op (the screen is left
     * untouched) -- which is also what happens right after
     * {@link #changeSignal()} overwrites the pending operator, see its
     * Javadoc.
     */
    public CalculatorState equals ()
    {
        if (this.operation == Operation.ADD)
        {
            this.accumulator = add(this.register, this.accumulator);
            this.display = String.valueOf(this.accumulator);
            this.append = false;
        }
        if (this.operation == Operation.SUBTRACT)
        {
            this.accumulator = subtract(this.register, this.accumulator);
            this.display = String.valueOf(this.accumulator);
            this.append = false;
        }
        if (this.operation == Operation.MULTIPLY)
        {
            this.accumulator = multiply(this.register, this.accumulator);
            this.display = String.valueOf(this.accumulator);
            this.append = false;
        }
        if (this.operation == Operation.DIVIDE)
        {
            try
            {
                this.accumulator = divide(this.register, this.accumulator);
                this.display = String.valueOf(this.accumulator);
            }
            catch (DivideByZeroException ex)
            {
                this.accumulator = 0;
                this.register = 0;
                this.operation = null;
                this.display = "Error";
            }
            this.append = false;
        }

        return this.snapshot();
    }

    /**
     * Equivalent to the previous controller's "clear" button: resets the
     * engine back to its initial state.
     */
    public CalculatorState clear ()
    {
        this.operation = null;
        this.signChangeMarker = false;
        this.accumulator = 0;
        this.register = 0;
        this.append = false;
        this.display = "0";

        return this.snapshot();
    }

    /**
     * Equivalent to the previous controller's "change sign" button: sets
     * the non-IDLE marker unconditionally (ported from the controller
     * setting its operation field to a non-arithmetic marker at the top
     * of its case, before the guard) and only flips the sign if the
     * accumulator is not zero, replicating the "accumulator not zero"
     * guard.
     *
     * <p>This also overwrites any pending binary operator
     * ({@link #operation}), exactly like the previous controller
     * overwrote its own operation field: if the user had already
     * pressed add/subtract/multiply/divide before pressing this button,
     * that pending operator is discarded, and the next {@code =} does
     * nothing with it (see {@link #equals()}). Just like the previous
     * controller, the {@link #signChangeMarker} itself is never cleared
     * here -- it stays until a real operator, {@link #clear()}, or
     * {@link #percentage()} is applied, so the next {@code digit}/
     * {@code dot} call is routed through the "operation pending"
     * branch.</p>
     */
    public CalculatorState changeSignal ()
    {
        this.signChangeMarker = true;
        this.operation = null;
        if (this.accumulator != 0)
        {
            this.accumulator = Double.parseDouble(this.display);
            this.accumulator = changeSignal(this.accumulator);
            this.display = String.valueOf(this.accumulator);
        }

        return this.snapshot();
    }

    /**
     * Percentage button, following common calculators. With a pending add
     * or subtract, the number typed becomes that percent of the first
     * number ({@code 200 + 10 %} shows 20, then {@code =} gives 220). With
     * a pending multiply or divide, it is divided by 100 ({@code 200 * 10 %}
     * shows 0.1, then {@code =} gives 20). The pending operation is kept
     * for {@code =}, and the next digit starts a new number. Without a
     * pending operation, the number is divided by 100, with the same zero
     * guard as {@link #changeSignal()}.
     */
    public CalculatorState percentage ()
    {
        this.signChangeMarker = false;

        if (this.operation != null)
        {
            double typed = Double.parseDouble(this.display);
            boolean ofFirstNumber = this.operation == Operation.ADD || this.operation == Operation.SUBTRACT;
            this.accumulator = ofFirstNumber ? this.register * percentage(typed) : percentage(typed);
            this.display = String.valueOf(this.accumulator);
            this.append = false;
        }
        else if (this.accumulator != 0)
        {
            this.accumulator = Double.parseDouble(this.display);
            this.accumulator = percentage(this.accumulator);
            this.display = String.valueOf(this.accumulator);
        }

        return this.snapshot();
    }

    /**
     * Current state, without pressing any key.
     */
    public CalculatorState state ()
    {
        return this.snapshot();
    }

    private CalculatorState snapshot ()
    {
        return new CalculatorState(this.display);
    }

    // --- Arithmetic ported verbatim from the previous controller's model ---

    private static double add (double a, double b)
    {
        return a + b;
    }

    private static double subtract (double a, double b)
    {
        return a - b;
    }

    private static double multiply (double a, double b)
    {
        return a * b;
    }

    private static double divide (double dividend, double divisor) throws DivideByZeroException
    {
        if (divisor == 0)
        {
            throw new DivideByZeroException("Error: Division by zero.");
        }
        else
        {
            return dividend / divisor;
        }
    }

    private static double percentage (double a)
    {
        return a / 100;
    }

    private static double changeSignal (double a)
    {
        return -a;
    }
}
