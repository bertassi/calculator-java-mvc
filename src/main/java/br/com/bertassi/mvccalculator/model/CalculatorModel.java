/*
 *  Swing Calculator
 *  Developed by Bertassi
 *  Copyright 2018 All Rights Reserved
 */
package br.com.bertassi.mvccalculator.model;

import br.com.bertassi.mvccalculator.model.exceptions.DivideByZeroException;

/**
 *
 * @author eduardo
 */
public class CalculatorModel
{
    public double add (double a, double b)
    {
        return a + b;
    }

    public double subtract (double a, double b)
    {
        return a - b;
    }

    public double multiply (double a, double b)
    {
        return a * b;
    }

    public double divide (double dividend, double divisor) throws DivideByZeroException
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

    public double percentage (double a)
    {
        return a / 100;
    }

    public double changeSignal (double a)
    {
        return -a;
    }
}
