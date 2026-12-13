package br.com.bertassi.mvccalculator.controller;

import br.com.bertassi.mvccalculator.domain.CalculatorEngine;
import br.com.bertassi.mvccalculator.domain.CalculatorState;
import br.com.bertassi.mvccalculator.view.CalculatorView;

/**
 * The Controller: the go-between of the screen and the Model.
 *
 * <p>It does not compute anything and does not draw anything. For each key
 * the screen reports, it calls the matching method of
 * {@link CalculatorEngine} and hands the answer back to the screen. Since it
 * only knows the {@link CalculatorView} contract, and not Swing, the tests
 * can give it a fake screen (see {@code CalculatorControllerTest}).</p>
 *
 * @author eduardo
 */
public class CalculatorController
{
    private final CalculatorEngine engine;
    private final CalculatorView view;

    public CalculatorController (CalculatorEngine calculatorEngine, CalculatorView calculatorView)
    {
        this.engine = calculatorEngine;
        this.view = calculatorView;

        // Tell the screen what to do on each key. Every line reads the same
        // way: "when this key is pressed, ask the engine and show the answer".
        this.view.onDigit(digit -> this.render(this.engine.digit(digit)));
        this.view.onDot(() -> this.render(this.engine.dot()));
        this.view.onOperation(operation -> this.render(this.engine.operation(operation)));
        this.view.onEquals(() -> this.render(this.engine.equals()));
        this.view.onClear(() -> this.render(this.engine.clear()));
        this.view.onChangeSignal(() -> this.render(this.engine.changeSignal()));
        this.view.onPercentage(() -> this.render(this.engine.percentage()));

        // Show the initial "0" before the first key is pressed.
        this.render(this.engine.state());
    }

    /** Hands the engine's answer to the screen. */
    private void render (CalculatorState state)
    {
        this.view.render(state);
    }
}
