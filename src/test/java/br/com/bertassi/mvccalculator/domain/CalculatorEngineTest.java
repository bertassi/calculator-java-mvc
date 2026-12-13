package br.com.bertassi.mvccalculator.domain;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * Behavioral coverage for {@link CalculatorEngine}, porting the state
 * machine that used to live split between the calculator's model
 * (arithmetic) and its controller (digit/operator/append bookkeeping) --
 * see the git history at commit {@code 9bb4a00} for the original code.
 * Every scenario here was traced against that original controller logic
 * before being written, so a green suite here is evidence the domain
 * layer reproduces the original calculator's visible behavior exactly.
 *
 * @author eduardo
 */
public class CalculatorEngineTest
{
    // --- Basic examples ---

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
        // Traced against the original controller (commit 9bb4a00):
        // pressing an operator always sets register = current
        // accumulator, even when the same operator is pressed twice in a
        // row. So "10 + 5 + 5 =" does NOT add 10+5+5=20; the second "+"
        // overwrites the register with 5 (the value just typed), and
        // only the last operand pair (5 + 5) is actually applied.
        // Confirmed with a standalone trace of the original controller
        // logic: result is 10.0, not 20.0.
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
        // "0.0" would be the naive expectation, but that does not match
        // the original controller: the initial screen text is the
        // literal "0" (set when the screen is first drawn), and the zero
        // guard (accumulator != 0) means percentage() never touches the
        // screen when the accumulator is zero. Verified with a
        // standalone trace of the original controller logic (commit
        // 9bb4a00). "0.0" would only appear after an arithmetic
        // operation actually ran.
        CalculatorEngine engine = new CalculatorEngine();
        CalculatorState state = engine.percentage();
        assertEquals("0", state.display());
    }

    // --- Additional scenarios not covered by the examples above ---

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
    void dotAfterResultStartsANewNumber ()
    {
        CalculatorEngine engine = new CalculatorEngine();
        engine.digit(1); engine.digit(0);
        engine.operation(Operation.ADD);
        engine.digit(5);
        engine.equals();
        assertEquals("0.", engine.dot().display());
        assertEquals("0.3", engine.digit(3).display());
    }

    @Test
    void dotRightAfterOperatorStartsTheSecondOperand ()
    {
        // 10 + .5 = 10.5
        CalculatorEngine engine = new CalculatorEngine();
        engine.digit(1); engine.digit(0);
        engine.operation(Operation.ADD);
        assertEquals("0.", engine.dot().display());
        engine.digit(5);
        assertEquals("10.5", engine.equals().display());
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
    void digitAfterChangeSignalIsAppendedNotDiscarded ()
    {
        // The original controller's change-sign case sets its operation
        // field to a non-arithmetic marker unconditionally (unlike
        // percentage, it is never reset back to idle). So after
        // changeSignal(), the engine's internal "operation pending" state
        // must stay true, exactly like the original controller, instead
        // of silently discarding the next digit. Right after digit(7),
        // append is already true, so the next digit after changeSignal()
        // is appended to "-7.0", not replaced and not dropped.
        CalculatorEngine engine = new CalculatorEngine();
        engine.digit(7);
        engine.changeSignal();
        CalculatorState state = engine.digit(3);
        assertEquals("-7.03", state.display());
    }

    @Test
    void digitAfterChangeSignalFollowingAnEqualsReplacesTheDisplay ()
    {
        // Same marker, but append was already false (the prior equals()
        // reset it), so the next digit replaces the screen instead of
        // appending -- same "operation pending, append=false" branch a
        // digit right after a real operator would take.
        CalculatorEngine engine = new CalculatorEngine();
        engine.digit(1); engine.digit(0);
        engine.operation(Operation.ADD);
        engine.digit(5);
        engine.equals(); // display="15.0", append=false
        engine.changeSignal(); // display="-15.0", marker set, append still false
        CalculatorState state = engine.digit(3);
        assertEquals("3", state.display());
    }

    @Test
    void digitAfterChangeSignalOnZeroAccumulatorIsDiscarded ()
    {
        // The zero guard skips the sign flip, but the "operation
        // pending" marker is still set (it was set before the guard in
        // the original controller). Display stays the literal "0", and
        // the next digit matches none of digit()'s four branches (it
        // needs display != "0" for the "operation pending" branches), so
        // it is silently discarded -- a real quirk of the original
        // controller, preserved here rather than fixed.
        CalculatorEngine engine = new CalculatorEngine();
        engine.changeSignal();
        CalculatorState state = engine.digit(9);
        assertEquals("0", state.display());
    }

    @Test
    void equalsAfterChangeSignalIsANoOp ()
    {
        // No operator was pending before changeSignal() (only a digit
        // was typed), so there was nothing for it to discard: equals()
        // simply finds no pending ADD/SUBTRACT/MULTIPLY/DIVIDE and leaves
        // the screen untouched.
        CalculatorEngine engine = new CalculatorEngine();
        engine.digit(7);
        engine.changeSignal();
        CalculatorState state = engine.equals();
        assertEquals("-7.0", state.display());
    }

    @Test
    void equalsAfterChangeSignalDiscardsThePendingOperatorEnteredBeforeIt ()
    {
        // The documented parity fix: the original controller's
        // change-sign case overwrites its operation field unconditionally,
        // so a binary operator entered before changeSignal() is pressed
        // is discarded -- the next "=" does nothing with it. "10 + 5 +/-
        // =" in the original controller gives -5.0: changeSignal() flips
        // the just-typed 5 to -5 and discards the pending "+", so the
        // final "=" finds no pending operator and leaves the screen at
        // -5.0 (it does NOT compute 10 + (-5) = 5.0). Verified against
        // the original controller logic at commit 9bb4a00.
        CalculatorEngine engine = new CalculatorEngine();
        engine.digit(1); engine.digit(0);
        engine.operation(Operation.ADD);
        engine.digit(5);
        engine.changeSignal(); // display="-5.0", pending ADD discarded
        CalculatorState state = engine.equals();
        assertEquals("-5.0", state.display());
    }

    @Test
    void equalsAfterChangeSignalDiscardsThePendingOperatorEvenAfterAPriorEquals ()
    {
        // Same parity fix, but the pending operator this time comes from
        // a register that already absorbed one "=": "10 + 5 = +/- ="
        // gives -15.0 in the original controller. After "10 + 5 =", the
        // display and accumulator are 15.0 and there is no pending
        // operator yet. changeSignal() flips it to -15.0; there is still
        // no pending operator to discard, so the final "=" is a no-op and
        // the screen stays at -15.0. Verified against the original
        // controller logic at commit 9bb4a00.
        CalculatorEngine engine = new CalculatorEngine();
        engine.digit(1); engine.digit(0);
        engine.operation(Operation.ADD);
        engine.digit(5);
        engine.equals(); // display="15.0"
        engine.changeSignal(); // display="-15.0"
        CalculatorState state = engine.equals();
        assertEquals("-15.0", state.display());
    }

    private static CalculatorEngine twoHundred (Operation op)
    {
        CalculatorEngine engine = new CalculatorEngine();
        engine.digit(2); engine.digit(0); engine.digit(0);
        engine.operation(op);
        engine.digit(1); engine.digit(0);
        return engine;
    }

    @Test
    void percentageOfAdditionIsAPercentOfTheFirstNumber ()
    {
        // 200 + 10 % = 220, like common calculators
        CalculatorEngine engine = twoHundred(Operation.ADD);
        assertEquals("20.0", engine.percentage().display());
        assertEquals("220.0", engine.equals().display());
    }

    @Test
    void percentageOfSubtractionIsAPercentOfTheFirstNumber ()
    {
        CalculatorEngine engine = twoHundred(Operation.SUBTRACT);
        assertEquals("20.0", engine.percentage().display());
        assertEquals("180.0", engine.equals().display());
    }

    @Test
    void percentageOfMultiplicationDividesTheSecondNumberByOneHundred ()
    {
        CalculatorEngine engine = twoHundred(Operation.MULTIPLY);
        assertEquals("0.1", engine.percentage().display());
        assertEquals("20.0", engine.equals().display());
    }

    @Test
    void percentageOfDivisionDividesTheSecondNumberByOneHundred ()
    {
        CalculatorEngine engine = twoHundred(Operation.DIVIDE);
        assertEquals("0.1", engine.percentage().display());
        assertEquals("2000.0", engine.equals().display());
    }

    @Test
    void digitAfterPercentageStartsANewNumber ()
    {
        CalculatorEngine engine = twoHundred(Operation.ADD);
        engine.percentage();
        assertEquals("5", engine.digit(5).display());
        assertEquals("205.0", engine.equals().display());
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

    @Test
    void chainingOperatorAfterEqualsUsesResult ()
    {
        // "10 + 5 = * 2 =" -> the first "=" produces 15.0 and leaves it
        // as the accumulator; pressing "*" then registers THAT result
        // (15) as the new register, so the second "=" computes
        // 15 * 2 = 30.0. This is different from chainedOperationsReuseTheAccumulator
        // (operator -> operator, no "=" in between) and from
        // repeatingEqualsReappliesTheSameRegisterEachTime (only "="
        // repeated): here a result produced by "=" is reused as the
        // left-hand operand of a brand-new operation.
        CalculatorEngine engine = new CalculatorEngine();
        engine.digit(1); engine.digit(0);
        engine.operation(Operation.ADD);
        engine.digit(5);
        engine.equals(); // display="15.0"
        engine.operation(Operation.MULTIPLY);
        engine.digit(2);
        CalculatorState state = engine.equals();
        assertEquals("30.0", state.display());
    }

    @Test
    void digitAfterEqualsReplacesDisplay ()
    {
        // "10 + 5 =" leaves the screen at "15.0" with append=false, so a
        // digit typed right afterwards -- with no changeSignal() in
        // between -- starts a brand-new operand and replaces the screen
        // instead of concatenating onto "15.0".
        CalculatorEngine engine = new CalculatorEngine();
        engine.digit(1); engine.digit(0);
        engine.operation(Operation.ADD);
        engine.digit(5);
        CalculatorState afterEquals = engine.equals();
        assertEquals("15.0", afterEquals.display());

        CalculatorState afterDigit = engine.digit(7);
        assertEquals("7", afterDigit.display());
    }
}
