package br.com.bertassi.mvccalculator.app;

import br.com.bertassi.mvccalculator.controller.CalculatorController;
import br.com.bertassi.mvccalculator.domain.CalculatorEngine;
import br.com.bertassi.mvccalculator.gui.CalculatorWindow;
import javax.swing.SwingUtilities;

/**
 * Single entry point: wires model, view and controller on the Swing event
 * thread and only then shows the window.
 *
 * @author eduardo
 */
public class Calculator
{
    public static void main (String args[])
    {
        SwingUtilities.invokeLater(() ->
        {
            CalculatorEngine calculatorEngine = new CalculatorEngine();
            CalculatorWindow calculatorView = new CalculatorWindow();
            new CalculatorController(calculatorEngine, calculatorView);
            calculatorView.setVisible(true);
        });
    }
}
