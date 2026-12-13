package br.com.bertassi.mvccalculator.view;

import br.com.bertassi.mvccalculator.domain.CalculatorState;
import br.com.bertassi.mvccalculator.domain.Operation;
import java.util.function.Consumer;
import java.util.function.IntConsumer;

/**
 * The contract every calculator screen must follow.
 *
 * <p>It says what the controller needs from a screen, and nothing about how
 * the screen is drawn: there is no Swing here. Today two classes follow it,
 * the Swing window ({@code CalculatorWindow}) and a fake screen used in the
 * tests. A JavaFX or terminal version would only need to follow it too.</p>
 *
 * <p>The {@code on...} methods work like "call me when": the controller
 * passes a piece of code, and the screen runs it every time that key is
 * pressed.</p>
 */
public interface CalculatorView
{
    /** Runs the handler with the digit (0 to 9) of each digit key pressed. */
    void onDigit (IntConsumer handler);

    /** Runs the handler when the decimal point key is pressed. */
    void onDot (Runnable handler);

    /** Runs the handler with the operation of each operator key pressed. */
    void onOperation (Consumer<Operation> handler);

    /** Runs the handler when the equals key is pressed. */
    void onEquals (Runnable handler);

    /** Runs the handler when the clear key (AC) is pressed. */
    void onClear (Runnable handler);

    /** Runs the handler when the sign key (+/-) is pressed. */
    void onChangeSignal (Runnable handler);

    /** Runs the handler when the percent key is pressed. */
    void onPercentage (Runnable handler);

    /** Shows the given state, which today means updating the display text. */
    void render (CalculatorState state);
}
