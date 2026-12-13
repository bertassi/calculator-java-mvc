package br.com.bertassi.mvccalculator.controller;

import br.com.bertassi.mvccalculator.domain.CalculatorEngine;
import br.com.bertassi.mvccalculator.domain.CalculatorState;
import br.com.bertassi.mvccalculator.view.CalculatorView;

/**
 * Thin coordination layer between a {@link CalculatorView} and the pure
 * domain state machine ({@link CalculatorEngine}). Every key press the
 * view reports becomes a single call on the engine, and the returned
 * {@link CalculatorState} is handed back to the view to render. The
 * controller knows no UI toolkit, so it can be tested with a fake view.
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

        this.view.onDigit(digit -> this.render(this.engine.digit(digit)));
        this.view.onDot(() -> this.render(this.engine.dot()));
        this.view.onOperation(operation -> this.render(this.engine.operation(operation)));
        this.view.onEquals(() -> this.render(this.engine.equals()));
        this.view.onClear(() -> this.render(this.engine.clear()));
        this.view.onChangeSignal(() -> this.render(this.engine.changeSignal()));
        this.view.onPercentage(() -> this.render(this.engine.percentage()));

        this.render(this.engine.state());
    }

    private void render (CalculatorState state)
    {
        this.view.render(state);
    }
}
