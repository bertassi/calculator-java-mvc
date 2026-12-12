/*
 *  Swing Calculator
 *  Developed by Bertassi
 *  Copyright 2018 All Rights Reserved
 */
package br.com.bertassi.mvccalculator.domain;

/**
 * Immutable snapshot of the calculator's display after a command is
 * applied to {@link CalculatorEngine}. The controller reads
 * {@link #display()} to update the screen; nothing else leaks out of the
 * domain layer.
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

    public String display ()
    {
        return this.display;
    }
}
