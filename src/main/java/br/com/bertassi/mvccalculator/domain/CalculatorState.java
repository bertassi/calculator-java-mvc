package br.com.bertassi.mvccalculator.domain;

/**
 * What the Model sends back after each key: today, just the display text.
 *
 * <p>It cannot be changed after it is created, so the screen can read it
 * without any risk of changing the calculator by accident. If the display
 * ever needs more information (a memory indicator, for example), it goes
 * here.</p>
 *
 * @author eduardo
 */
public final class CalculatorState
{
    private final String display;

    CalculatorState (String display)
    {
        this.display = display;
    }

    /** The text the display should show, such as "42.0" or "Error". */
    public String display ()
    {
        return this.display;
    }
}
