/*
 *  Swing Calculator
 *  Developed by Bertassi
 *  Copyright 2018 All Rights Reserved
 */
package br.com.bertassi.mvccalculator.controller;

import br.com.bertassi.mvccalculator.gui.NewCalculatorGUI;
import br.com.bertassi.mvccalculator.domain.CalculatorEngine;
import br.com.bertassi.mvccalculator.domain.CalculatorState;
import br.com.bertassi.mvccalculator.domain.Operation;
import java.awt.event.ActionListener;
import java.awt.event.ActionEvent;

/**
 * Thin coordination layer between the Swing view ({@link NewCalculatorGUI})
 * and the pure domain state machine ({@link CalculatorEngine}). The
 * controller no longer keeps any calculator state of its own: every button
 * press is translated into a single call on the engine, and the returned
 * {@link CalculatorState} is rendered onto the view's display label.
 *
 * @author eduardo
 */
public class CalculatorController
{
    private final CalculatorEngine engine;
    private final NewCalculatorGUI view;

    public CalculatorController (CalculatorEngine calculatorEngine, NewCalculatorGUI calculatorView)
    {
        this.engine = calculatorEngine;
        this.view = calculatorView;
        this.initiateListeners();
        this.view.setJLabelVisor("0");
    }

    // <editor-fold defaultstate="collapsed" desc="Listeners">
    private void initiateListeners ()
    {
        this.view.getJButtonZero().addActionListener(new ActionListener()
        {
            @Override
            public void actionPerformed (ActionEvent evt)
            {
                render(engine.digit(0));
            }
        });

        this.view.getJButtonOne().addActionListener(new ActionListener()
        {
            @Override
            public void actionPerformed (ActionEvent evt)
            {
                render(engine.digit(1));
            }
        });

        this.view.getJButtonTwo().addActionListener(new ActionListener()
        {
            @Override
            public void actionPerformed (ActionEvent evt)
            {
                render(engine.digit(2));
            }
        });

        this.view.getJButtonThree().addActionListener(new ActionListener()
        {
            @Override
            public void actionPerformed (ActionEvent evt)
            {
                render(engine.digit(3));
            }
        });

        this.view.getJButtonFour().addActionListener(new ActionListener()
        {
            @Override
            public void actionPerformed (ActionEvent evt)
            {
                render(engine.digit(4));
            }
        });

        this.view.getJButtonFive().addActionListener(new ActionListener()
        {
            @Override
            public void actionPerformed (ActionEvent evt)
            {
                render(engine.digit(5));
            }
        });

        this.view.getJButtonSix().addActionListener(new ActionListener()
        {
            @Override
            public void actionPerformed (ActionEvent evt)
            {
                render(engine.digit(6));
            }
        });

        this.view.getJButtonSeven().addActionListener(new ActionListener()
        {
            @Override
            public void actionPerformed (ActionEvent evt)
            {
                render(engine.digit(7));
            }
        });

        this.view.getJButtonEight().addActionListener(new ActionListener()
        {
            @Override
            public void actionPerformed (ActionEvent evt)
            {
                render(engine.digit(8));
            }
        });

        this.view.getJButtonNine().addActionListener(new ActionListener()
        {
            @Override
            public void actionPerformed (ActionEvent evt)
            {
                render(engine.digit(9));
            }
        });

        this.view.getJButtonComma().addActionListener(new ActionListener()
        {
            @Override
            public void actionPerformed (ActionEvent evt)
            {
                render(engine.dot());
            }
        });

        this.view.getJButtonSum().addActionListener(new ActionListener()
        {
            @Override
            public void actionPerformed (ActionEvent evt)
            {
                render(engine.operation(Operation.ADD));
            }
        });

        this.view.getJButtonSubtraction().addActionListener(new ActionListener()
        {
            @Override
            public void actionPerformed (ActionEvent evt)
            {
                render(engine.operation(Operation.SUBTRACT));
            }
        });

        this.view.getJButtonMultiplication().addActionListener(new ActionListener()
        {
            @Override
            public void actionPerformed (ActionEvent evt)
            {
                render(engine.operation(Operation.MULTIPLY));
            }
        });

        this.view.getJButtonDivision().addActionListener(new ActionListener()
        {
            @Override
            public void actionPerformed (ActionEvent evt)
            {
                render(engine.operation(Operation.DIVIDE));
            }
        });

        this.view.getJButtonEqual().addActionListener(new ActionListener()
        {
            @Override
            public void actionPerformed (ActionEvent evt)
            {
                render(engine.equals());
            }
        });

        this.view.getJButtonAcumulatorClear().addActionListener(new ActionListener()
        {
            @Override
            public void actionPerformed (ActionEvent evt)
            {
                render(engine.clear());
            }
        });

        this.view.getJButtonChangeSignal().addActionListener(new ActionListener()
        {
            @Override
            public void actionPerformed (ActionEvent evt)
            {
                render(engine.changeSignal());
            }
        });

        this.view.getJButtonPercentage().addActionListener(new ActionListener()
        {
            @Override
            public void actionPerformed (ActionEvent evt)
            {
                render(engine.percentage());
            }
        });
    }// </editor-fold>

    private void render (CalculatorState state)
    {
        this.view.setJLabelVisor(state.display());
    }
}
