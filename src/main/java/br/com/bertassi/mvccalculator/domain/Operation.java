package br.com.bertassi.mvccalculator.domain;

/**
 * The four operations of the calculator. Each one takes two numbers: the
 * one typed before the operator and the one typed after it.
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
