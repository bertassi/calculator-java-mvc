package br.com.bertassi.mvccalculator.controller;

import br.com.bertassi.mvccalculator.domain.CalculatorEngine;
import br.com.bertassi.mvccalculator.domain.CalculatorState;
import br.com.bertassi.mvccalculator.domain.Operation;
import br.com.bertassi.mvccalculator.view.CalculatorView;
import java.util.function.Consumer;
import java.util.function.IntConsumer;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * Exercises the controller against a fake view: no window is opened,
 * which is only possible because the controller depends on
 * {@link CalculatorView} instead of a concrete Swing screen.
 */
public class CalculatorControllerTest
{
    private static final class FakeView implements CalculatorView
    {
        IntConsumer digit;
        Runnable dot;
        Consumer<Operation> operation;
        Runnable equals;
        Runnable clear;
        Runnable changeSignal;
        Runnable percentage;
        String display;

        @Override public void onDigit (IntConsumer handler) { this.digit = handler; }
        @Override public void onDot (Runnable handler) { this.dot = handler; }
        @Override public void onOperation (Consumer<Operation> handler) { this.operation = handler; }
        @Override public void onEquals (Runnable handler) { this.equals = handler; }
        @Override public void onClear (Runnable handler) { this.clear = handler; }
        @Override public void onChangeSignal (Runnable handler) { this.changeSignal = handler; }
        @Override public void onPercentage (Runnable handler) { this.percentage = handler; }
        @Override public void render (CalculatorState state) { this.display = state.display(); }
    }

    private static FakeView start ()
    {
        FakeView view = new FakeView();
        new CalculatorController(new CalculatorEngine(), view);
        return view;
    }

    @Test
    void showsZeroOnStart ()
    {
        assertEquals("0", start().display);
    }

    @Test
    void sumTypedOnTheViewIsRenderedBack ()
    {
        FakeView view = start();
        view.digit.accept(1); view.digit.accept(2);
        view.operation.accept(Operation.ADD);
        view.digit.accept(3); view.digit.accept(0);
        view.equals.run();
        assertEquals("42.0", view.display);
    }

    @Test
    void dotChangeSignalAndPercentageReachTheEngine ()
    {
        FakeView view = start();
        view.digit.accept(5); view.dot.run(); view.digit.accept(5);
        assertEquals("5.5", view.display);
        view.changeSignal.run();
        assertEquals("-5.5", view.display);
        view.percentage.run();
        assertEquals("-0.055", view.display);
    }

    @Test
    void clearResetsTheDisplay ()
    {
        FakeView view = start();
        view.digit.accept(9);
        view.clear.run();
        assertEquals("0", view.display);
    }

    @Test
    void divisionByZeroShowsError ()
    {
        FakeView view = start();
        view.digit.accept(8);
        view.operation.accept(Operation.DIVIDE);
        view.digit.accept(0);
        view.equals.run();
        assertEquals("Error", view.display);
    }
}
