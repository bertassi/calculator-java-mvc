/*
 *  Swing Calculator
 *  Developed by Bertassi
 *  Copyright 2018 All Rights Reserved
 */
package br.com.bertassi.mvccalculator.app;

import br.com.bertassi.mvccalculator.controller.CalculatorController;
import br.com.bertassi.mvccalculator.domain.CalculatorEngine;
import br.com.bertassi.mvccalculator.gui.NewCalculatorGUI;

/**
 *
 * @author eduardo
 */
public class Calculator
{
    public static void main (String args[])
    {
        CalculatorEngine calculatorEngine = new CalculatorEngine();
        NewCalculatorGUI calculatorView = new NewCalculatorGUI();
        CalculatorController calculatorController = new CalculatorController(calculatorEngine, calculatorView);
    }
}
