package br.com.bertassi.mvccalculator.domain;

/**
 * The four binary operations the calculator can register as pending
 * before {@code equals()} is pressed.
 *
 * @author eduardo
 */
public enum Operation
{
    ADD,
    SUBTRACT,
    MULTIPLY,
    DIVIDE
}
