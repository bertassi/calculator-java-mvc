/*
 *  Swing Calculator
 *  Developed by Bertassi
 *  Copyright 2018 All Rights Reserved
 */
package br.com.bertassi.mvccalculator.domain;

/**
 * Pure domain port of the calculator's behavior, with no dependency on
 * Swing or AWT. This absorbs two things that used to live apart in the
 * previous controller-centric design (see the git history at commit
 * {@code 9bb4a00} for the original code):
 * <ul>
 *   <li>the arithmetic ({@code add}, {@code subtract}, {@code multiply},
 *       {@code divide}, {@code percentage}, {@code changeSignal});</li>
 *   <li>the state machine ({@code acumulator}, {@code register},
 *       {@code operation}, {@code append}, and the digit/operator
 *       dispatch that used to live in the view's button handlers).</li>
 * </ul>
 *
 * <p>The engine keeps its own display text, mirroring what used to be
 * the visor label's text, because several quirks inherited from the
 * previous controller are driven by the displayed text rather than by
 * the numeric accumulator alone (for example, a decimal point typed
 * right after an operator is appended to the previous operand's text
 * instead of starting a fresh "0."). Those quirks are preserved here
 * exactly, not cleaned up, so that this engine behaves the same way the
 * original calculator always did.</p>
 *
 * @author eduardo
 */
public final class CalculatorEngine
{
    private static final int MAX_DISPLAY_LENGTH = 18;

    private double acumulator;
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
        this.acumulator = 0;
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
            this.acumulator = Double.parseDouble(digitText);
        }
        else if (!this.display.equals("0") && this.append && !this.isOperationPending())
        {
            if (this.display.length() < MAX_DISPLAY_LENGTH)
            {
                this.display = this.display + digitText;
                this.acumulator = Double.parseDouble(this.display);
            }
        }

        if (!this.display.equals("0") && !this.append && this.isOperationPending())
        {
            this.append = true;
            this.display = digitText;
            this.acumulator = Double.parseDouble(digitText);
        }
        else if (!this.display.equals("0") && this.append && this.isOperationPending())
        {
            if (this.display.length() < MAX_DISPLAY_LENGTH)
            {
                this.display = this.display + digitText;
                this.acumulator = Double.parseDouble(this.display);
            }
        }

        return this.snapshot();
    }

    /**
     * Decimal point button, equivalent to the previous controller's
     * button handler for the dot button.
     */
    public CalculatorState dot ()
    {
        if (this.display.equals("0") && !this.append && !this.isOperationPending())
        {
            this.append = true;
            this.display = this.display + ".";
        }
        else if (!this.display.equals("0") && this.append && !this.isOperationPending())
        {
            if (this.display.length() < MAX_DISPLAY_LENGTH && !this.display.contains("."))
            {
                this.display = this.display + ".";
            }
        }

        if (!this.display.equals("0") && !this.append && this.isOperationPending())
        {
            this.append = true;
            this.display = this.display + ".";
        }
        else if (!this.display.equals("0") && this.append && this.isOperationPending())
        {
            if (this.display.length() < MAX_DISPLAY_LENGTH && !this.display.contains("."))
            {
                this.display = this.display + ".";
            }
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
        this.register = this.acumulator;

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
            this.acumulator = add(this.register, this.acumulator);
            this.display = String.valueOf(this.acumulator);
            this.append = false;
        }
        if (this.operation == Operation.SUBTRACT)
        {
            this.acumulator = subtract(this.register, this.acumulator);
            this.display = String.valueOf(this.acumulator);
            this.append = false;
        }
        if (this.operation == Operation.MULTIPLY)
        {
            this.acumulator = multiply(this.register, this.acumulator);
            this.display = String.valueOf(this.acumulator);
            this.append = false;
        }
        if (this.operation == Operation.DIVIDE)
        {
            try
            {
                this.acumulator = divide(this.register, this.acumulator);
                this.display = String.valueOf(this.acumulator);
            }
            catch (DivideByZeroException ex)
            {
                this.acumulator = 0;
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
        this.acumulator = 0;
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
        if (this.acumulator != 0)
        {
            this.acumulator = Double.parseDouble(this.display);
            this.acumulator = changeSignal(this.acumulator);
            this.display = String.valueOf(this.acumulator);
        }

        return this.snapshot();
    }

    /**
     * Equivalent to the previous controller's "percentage" button: same
     * zero guard as {@link #changeSignal()}; divides the accumulator by
     * 100. Unlike {@link #changeSignal()}, the previous controller reset
     * its operation field back to idle unconditionally at the end of
     * this case, so the marker is cleared here too.
     */
    public CalculatorState percentage ()
    {
        if (this.acumulator != 0)
        {
            this.acumulator = Double.parseDouble(this.display);
            this.acumulator = percentage(this.acumulator);
            this.display = String.valueOf(this.acumulator);
        }
        this.operation = null;
        this.signChangeMarker = false;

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
