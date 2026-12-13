package br.com.bertassi.mvccalculator.view;

import br.com.bertassi.mvccalculator.domain.CalculatorState;
import br.com.bertassi.mvccalculator.domain.Operation;
import java.util.function.Consumer;
import java.util.function.IntConsumer;

/**
 * What the controller needs from a screen, with no UI toolkit in sight:
 * a way to be told about each key press and a way to show a state.
 * Any screen (Swing today, a fake one in tests) can implement it.
 */
public interface CalculatorView
{
    void onDigit (IntConsumer handler);

    void onDot (Runnable handler);

    void onOperation (Consumer<Operation> handler);

    void onEquals (Runnable handler);

    void onClear (Runnable handler);

    void onChangeSignal (Runnable handler);

    void onPercentage (Runnable handler);

    void render (CalculatorState state);
}
