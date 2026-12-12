/*
 *  Swing Calculator
 *  Developed by Bertassi
 *  Copyright 2018 All Rights Reserved
 */
package br.com.bertassi.mvccalculator.domain;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * Behavioral coverage for {@link CalculatorEngine}, porting the state
 * machine that today lives split between {@code CalculatorModel}
 * (arithmetic) and {@code CalculatorController} (digit/operator/append
 * bookkeeping). Every scenario here was traced against the current
 * controller logic before being written, so a green suite here is
 * evidence the domain layer reproduces today's visible behavior exactly.
 *
 * @author eduardo
 */
public class CalculatorEngineTest
{
    // --- Examples given by the task brief ---

    @Test
    void addsTwoNumbers ()
    {
        CalculatorEngine engine = new CalculatorEngine();
        engine.digit(1); engine.digit(2);
        engine.operation(Operation.ADD);
        engine.digit(3); engine.digit(0);
        CalculatorState state = engine.equals();
        assertEquals("42.0", state.display());
    }

    @Test
    void divisionByZeroShowsErrorAndResetsState ()
    {
        CalculatorEngine engine = new CalculatorEngine();
        engine.digit(5);
        engine.operation(Operation.DIVIDE);
        engine.digit(0);
        CalculatorState state = engine.equals();
        assertEquals("Error", state.display());
    }

    @Test
    void chainedOperationsReuseTheAccumulator ()
    {
        // Traced against the real CalculatorController: pressing an
        // operator always sets register = current accumulator, even when
        // the same operator is pressed twice in a row. So "10 + 5 + 5 ="
        // does NOT add 10+5+5=20; the second "+" overwrites the register
        // with 5 (the value just typed), and only the last operand pair
        // (5 + 5) is actually applied. Confirmed with a standalone trace
        // of the exact controller logic: result is 10.0, not 20.0.
        CalculatorEngine engine = new CalculatorEngine();
        engine.digit(1); engine.digit(0);
        engine.operation(Operation.ADD);
        engine.digit(5);
        engine.operation(Operation.ADD);
        engine.digit(5);
        CalculatorState state = engine.equals();
        assertEquals("10.0", state.display());
    }

    @Test
    void percentageDoesNothingWhenAccumulatorIsZero ()
    {
        // The task brief's own example asserts "0.0" here, but that does
        // not match the real controller: the initial screen text is the
        // literal "0" (set via updateScreen("0") in the constructor), and
        // the zero guard (if (this.acumulator != 0)) means percentage()
        // never touches the screen when the accumulator is zero. Verified
        // with a standalone trace of the exact controller logic. "0.0"
        // would only appear after an arithmetic operation actually ran.
        CalculatorEngine engine = new CalculatorEngine();
        CalculatorState state = engine.percentage();
        assertEquals("0", state.display());
    }

    // --- T-014 scenarios not covered by the examples above ---

    @Test
    void subtractsTwoNumbers ()
    {
        CalculatorEngine engine = new CalculatorEngine();
        engine.digit(9); engine.digit(0);
        engine.operation(Operation.SUBTRACT);
        engine.digit(4); engine.digit(0);
        CalculatorState state = engine.equals();
        assertEquals("50.0", state.display());
    }

    @Test
    void multipliesTwoNumbers ()
    {
        CalculatorEngine engine = new CalculatorEngine();
        engine.digit(6);
        engine.operation(Operation.MULTIPLY);
        engine.digit(7);
        CalculatorState state = engine.equals();
        assertEquals("42.0", state.display());
    }

    @Test
    void dividesTwoNumbers ()
    {
        CalculatorEngine engine = new CalculatorEngine();
        engine.digit(9); engine.digit(0);
        engine.operation(Operation.DIVIDE);
        engine.digit(3);
        CalculatorState state = engine.equals();
        assertEquals("30.0", state.display());
    }

    @Test
    void decimalEntryIsPreservedThroughAnOperation ()
    {
        // 1.5 + 2.5 = 4.0
        CalculatorEngine engine = new CalculatorEngine();
        engine.digit(1); engine.dot(); engine.digit(5);
        engine.operation(Operation.ADD);
        engine.digit(2); engine.dot(); engine.digit(5);
        CalculatorState state = engine.equals();
        assertEquals("4.0", state.display());
    }

    @Test
    void dotIsIgnoredWhenAlreadyPresentInTheCurrentOperand ()
    {
        CalculatorEngine engine = new CalculatorEngine();
        engine.digit(1); engine.dot(); engine.digit(5); engine.dot(); engine.digit(9);
        CalculatorState state = engine.equals();
        // No pending operation, equals() is a no-op: screen stays "1.59"
        assertEquals("1.59", state.display());
    }

    @Test
    void changeSignalDoesNothingWhenAccumulatorIsZero ()
    {
        // Same reasoning as percentageDoesNothingWhenAccumulatorIsZero:
        // the zero guard means the screen is left untouched at the
        // literal "0" set by the constructor.
        CalculatorEngine engine = new CalculatorEngine();
        CalculatorState state = engine.changeSignal();
        assertEquals("0", state.display());
    }

    @Test
    void changeSignalFlipsSignWhenAccumulatorIsNonZero ()
    {
        CalculatorEngine engine = new CalculatorEngine();
        engine.digit(7);
        CalculatorState state = engine.changeSignal();
        assertEquals("-7.0", state.display());
    }

    @Test
    void percentageDividesAccumulatorByOneHundredWhenNonZero ()
    {
        CalculatorEngine engine = new CalculatorEngine();
        engine.digit(2); engine.digit(0); engine.digit(0);
        CalculatorState state = engine.percentage();
        assertEquals("2.0", state.display());
    }

    @Test
    void clearResetsAccumulatorRegisterAndDisplay ()
    {
        CalculatorEngine engine = new CalculatorEngine();
        engine.digit(1); engine.digit(2); engine.digit(3);
        engine.operation(Operation.ADD);
        engine.digit(4);
        CalculatorState state = engine.clear();
        // clear() sets the literal "0" (no arithmetic involved), same as
        // the constructor and the controller's updateScreen("0").
        assertEquals("0", state.display());

        // After clear, the engine behaves like a fresh instance: a new
        // digit starts a brand-new operand instead of appending.
        CalculatorState next = engine.digit(9);
        assertEquals("9", next.display());
    }

    @Test
    void repeatingEqualsReappliesTheSameRegisterEachTime ()
    {
        // 10 + 5 = = = -> register (10) stays fixed, each "=" adds it
        // again to the previous result: 15, 25, 35.
        CalculatorEngine engine = new CalculatorEngine();
        engine.digit(1); engine.digit(0);
        engine.operation(Operation.ADD);
        engine.digit(5);
        assertEquals("15.0", engine.equals().display());
        assertEquals("25.0", engine.equals().display());
        assertEquals("35.0", engine.equals().display());
    }

    @Test
    void displayStopsGrowingPastEighteenCharacters ()
    {
        CalculatorEngine engine = new CalculatorEngine();
        engine.digit(1);
        CalculatorState state = null;
        for (int i = 0; i < 25; i++)
        {
            state = engine.digit(2);
        }
        assertEquals(18, state.display().length());
        assertEquals("122222222222222222", state.display());
    }

    @Test
    void equalsWithNoPendingOperationIsANoOp ()
    {
        // No operator was ever pressed, so equals() has nothing to apply
        // and the screen keeps the raw digits exactly as typed ("42",
        // not "42.0" -- the ".0" only appears once String.valueOf(double)
        // is used to write a computed result back to the screen).
        CalculatorEngine engine = new CalculatorEngine();
        engine.digit(4); engine.digit(2);
        CalculatorState state = engine.equals();
        assertEquals("42", state.display());
    }
}
