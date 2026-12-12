/*
 *  Swing Calculator
 *  Developed by Bertassi
 *  Copyright 2018 All Rights Reserved
 */
package br.com.bertassi.mvccalculator.domain;

/**
 * Pure domain port of the calculator's behavior, with no dependency on
 * Swing or AWT. This absorbs two things that used to live apart:
 * <ul>
 *   <li>the arithmetic from {@code CalculatorModel} ({@code add},
 *       {@code subtract}, {@code multiply}, {@code divide},
 *       {@code percentage}, {@code changeSignal});</li>
 *   <li>the state machine from {@code CalculatorController}
 *       ({@code acumulator}, {@code register}, {@code operation},
 *       {@code append}, and the digit/operator dispatch inside
 *       {@code buttonActionPerformed}/{@code operationActionPerformed}).</li>
 * </ul>
 *
 * <p>The engine keeps its own display text, mirroring what used to be
 * {@code view.getJLabelVisor().getText()}, because several legacy
 * quirks are driven by the displayed text rather than by the numeric
 * accumulator alone (for example, a decimal point typed right after an
 * operator is appended to the previous operand's text instead of
 * starting a fresh "0."). Those quirks are preserved here exactly, not
 * cleaned up, because this task's mandate is behavior parity.</p>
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
     * Mirrors a quirk of the real controller: {@code operationActionPerformed}'s
     * {@code CHANGESIGNAL} case sets {@code this.operation = OperationID.CHANGESIGNAL}
     * unconditionally (even when the zero guard skips the actual sign flip),
     * and unlike {@code PERCENTAGE} it never resets {@code operation} back to
     * {@code IDLE} afterwards. So after any call to {@link #changeSignal()},
     * the controller's {@code operation} field is stuck on a non-IDLE,
     * non-arithmetic marker until a real operator or
     * {@code ACUMULATORCLEAR} is pressed. This flag reproduces that marker
     * without adding a non-arithmetic value to the public {@link Operation}
     * enum. While set, {@link #digit(int)} and {@link #dot()} behave as if
     * an operation were pending (same branch as a real ADD/SUBTRACT/etc.),
     * and {@link #equals()} stays a no-op, exactly like the controller.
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
     * Digit button (0-9), equivalent to {@code buttonActionPerformed}
     * for {@code ButtonID.ZERO}..{@code ButtonID.NINE}.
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
     * Decimal point button, equivalent to {@code buttonActionPerformed}
     * for {@code ButtonID.DOT}.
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
     * Registers a pending binary operation, equivalent to
     * {@code operationActionPerformed} for
     * {@code ADD}/{@code SUBTRACT}/{@code MULTIPLY}/{@code DIVIDE}.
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
     * Applies the pending operation, equivalent to
     * {@code operationActionPerformed} for {@code OperationID.EQUAL}.
     * If there is no pending operation, this is a no-op (the screen is
     * left untouched), matching the current controller.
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
     * Equivalent to {@code OperationID.ACUMULATORCLEAR}: resets the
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
     * Equivalent to {@code OperationID.CHANGESIGNAL}: sets the
     * non-IDLE marker unconditionally (ported from
     * {@code this.operation = OperationID.CHANGESIGNAL;} at the top of
     * the controller's case, before the guard) and only flips the sign
     * if the accumulator is not zero, replicating the
     * {@code if (this.acumulator != 0)} guard. Just like the real
     * controller, this marker is never cleared here -- it stays until a
     * real operator or {@link #clear()} is applied, so the next
     * {@code digit}/{@code dot} call is routed through the
     * "operation pending" branch and {@link #equals()} stays a no-op.
     */
    public CalculatorState changeSignal ()
    {
        this.signChangeMarker = true;
        if (this.acumulator != 0)
        {
            this.acumulator = Double.parseDouble(this.display);
            this.acumulator = changeSignal(this.acumulator);
            this.display = String.valueOf(this.acumulator);
        }

        return this.snapshot();
    }

    /**
     * Equivalent to {@code OperationID.PERCENTAGE}: same zero guard as
     * {@link #changeSignal()}; divides the accumulator by 100. Unlike
     * {@code changeSignal()}, the controller resets {@code operation}
     * back to {@code IDLE} unconditionally at the end of this case, so
     * the marker is cleared here too.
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

    // --- Arithmetic ported verbatim from CalculatorModel ---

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
