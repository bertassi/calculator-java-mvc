package br.com.bertassi.mvccalculator.domain;

/**
 * Thrown when a division by zero is attempted.
 *
 * <p>It extends {@link ArithmeticException}, a {@link RuntimeException}, so
 * the compiler does not force anyone to catch it. {@link CalculatorEngine}
 * catches it on purpose and shows "Error" on the display.</p>
 */
public class DivideByZeroException extends ArithmeticException {

    /** Creates the exception without a message. */
    public DivideByZeroException() {}

    /**
     * Creates the exception with a message.
     * @param msg the explanation of the error.
     */
    public DivideByZeroException(String msg) {
        super(msg);
    }
}
