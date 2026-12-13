package br.com.bertassi.mvccalculator.domain;

/**
 * The Model of the calculator: it keeps the numbers and does the math.
 * It knows nothing about Swing, buttons or windows, which is why it can be
 * tested on its own (see {@code CalculatorEngineTest}).
 *
 * <p>Each public method is one key of the calculator. The method changes the
 * internal state and returns a {@link CalculatorState} with the text the
 * display should show next. The controller takes that state and hands it
 * to the screen.</p>
 *
 * <p>How the state works, using {@code 12 + 30 =} as an example:</p>
 * <ul>
 *   <li>typing {@code 1} and {@code 2} builds the text "12" in
 *       {@code display}, and {@code accumulator} follows it as the
 *       number 12;</li>
 *   <li>pressing {@code +} saves 12 in {@code register}, remembers ADD in
 *       {@code operation} and sets {@code append} to false, so the next
 *       digit starts a new number instead of being glued to "12";</li>
 *   <li>typing {@code 3} and {@code 0} builds "30" in the same way;</li>
 *   <li>pressing {@code =} computes {@code register + accumulator}
 *       (12 + 30) and shows "42.0".</li>
 * </ul>
 *
 * <p>This class was extracted from an older controller that did everything
 * at once. Its odd behaviors were kept on purpose, so the calculator still
 * works the way it always did. Three things were fixed: a digit typed
 * after a lone "0" or after "Error" used to be ignored, the decimal point
 * used to crash after an operator, and the percent key now works like on
 * common calculators (see {@link #percentage()}).</p>
 *
 * @author eduardo
 */
public final class CalculatorEngine
{
    /** The display fits at most 18 characters; extra digits are ignored. */
    private static final int MAX_DISPLAY_LENGTH = 18;

    /** The number currently on the display, as a number. */
    private double accumulator;

    /** The first number of the operation, saved when an operator is pressed. */
    private double register;

    /** The operator waiting for {@code =}, or {@code null} when there is none. */
    private Operation operation;

    /**
     * True while a number is being typed, so the next digit is added to it.
     * False right after an operator or a result, so the next digit starts a
     * new number.
     */
    private boolean append;

    /** The exact text on the display, such as "0", "12", "0." or "Error". */
    private String display;

    public CalculatorEngine ()
    {
        this.accumulator = 0;
        this.register = 0;
        this.operation = null;
        this.append = false;
        this.display = "0";
    }

    /**
     * Digit keys, 0 to 9. If no number is being typed ({@code append} is
     * false: at the start, after an operator, a result or an error), the
     * digit starts a new number. Otherwise it is added to the end of the
     * number being typed, up to the display limit. A lone "0" is replaced
     * instead of becoming "05".
     */
    public CalculatorState digit (int value)
    {
        String digitText = String.valueOf(value);

        if (!this.append || this.display.equals("0"))
        {
            // Start a new number, or replace the lone "0".
            this.append = true;
            this.display = digitText;
        }
        else if (this.display.length() < MAX_DISPLAY_LENGTH)
        {
            // Add the digit to the end of the number being typed.
            this.display = this.display + digitText;
        }

        this.accumulator = Double.parseDouble(this.display);
        return this.snapshot();
    }

    /**
     * Decimal point key. With no number being typed (at the start, after an
     * operator or after a result), it starts a new number "0.". Otherwise it
     * adds the point to the number being typed, only once: "1.5" never
     * becomes "1.5.".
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
     * Operator keys: +, -, * and /. Saves the number on the display as the
     * first number of the operation and waits for the second one. Nothing
     * is computed yet; that happens on {@link #equals()}.
     */
    public CalculatorState operation (Operation op)
    {
        this.operation = op;
        this.append = false;
        this.register = this.accumulator;

        return this.snapshot();
    }

    /**
     * Equals key. Computes "first number, operator, number on the display"
     * and shows the result. Dividing by zero shows "Error" and resets the
     * calculator. With no operator waiting, nothing happens, which is also
     * the case right after the sign key (see {@link #changeSignal()}).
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

    /** Clear key (AC). Forgets everything and goes back to "0". */
    public CalculatorState clear ()
    {
        this.operation = null;
        this.accumulator = 0;
        this.register = 0;
        this.append = false;
        this.display = "0";

        return this.snapshot();
    }

    /**
     * Sign key (+/-). Turns the number on the display from positive to
     * negative or back. A zero is left alone, since -0 would make no sense.
     *
     * <p>Watch out: this key also throws away any operator waiting for
     * {@code =}, as the original calculator did. So in {@code 5 + 3 +/- =},
     * the {@code =} does nothing, because the {@code +} is gone.</p>
     */
    public CalculatorState changeSignal ()
    {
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
     * Percent key, working like on common calculators:
     * <ul>
     *   <li>with + or - waiting, the number becomes that percent of the first
     *       number: {@code 200 + 10 %} shows 20, and {@code =} gives 220;</li>
     *   <li>with * or / waiting, the number is divided by 100:
     *       {@code 200 * 10 %} shows 0.1, and {@code =} gives 20;</li>
     *   <li>with no operator waiting, the number is divided by 100
     *       (a zero is left alone).</li>
     * </ul>
     * The operator stays waiting for {@code =}, and the next digit starts a
     * new number.
     */
    public CalculatorState percentage ()
    {

        if (this.operation != null)
        {
            double typed = Double.parseDouble(this.display);
            // "Percent of the first number" only makes sense for + and -.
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

    /** What the display shows right now, without pressing any key. */
    public CalculatorState state ()
    {
        return this.snapshot();
    }

    /** Packs the display text into the object handed to the controller. */
    private CalculatorState snapshot ()
    {
        return new CalculatorState(this.display);
    }

    // --- The arithmetic itself: small helpers, kept as in the original code ---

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

    /** Throws instead of returning Infinity, so {@link #equals()} can show "Error". */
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
