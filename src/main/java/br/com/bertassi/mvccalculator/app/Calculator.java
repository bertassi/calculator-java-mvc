package br.com.bertassi.mvccalculator.app;

import br.com.bertassi.mvccalculator.controller.CalculatorController;
import br.com.bertassi.mvccalculator.domain.CalculatorEngine;
import br.com.bertassi.mvccalculator.gui.CalculatorWindow;
import javax.swing.SwingUtilities;

/**
 * Where the program starts. It builds the three MVC pieces, connects them
 * and opens the window.
 *
 * @author eduardo
 */
public class Calculator
{
    public static void main (String args[])
    {
        // Swing requires every screen to be created on its own thread, the
        // "event dispatch thread". invokeLater runs this block there.
        SwingUtilities.invokeLater(() ->
        {
            CalculatorEngine calculatorEngine = new CalculatorEngine();
            CalculatorWindow calculatorView = new CalculatorWindow();
            // The controller connects itself to the screen when created, so
            // there is no need to keep a reference to it here.
            new CalculatorController(calculatorEngine, calculatorView);
            // Shown only now, when every button already has its handler.
            calculatorView.setVisible(true);
        });
    }
}
