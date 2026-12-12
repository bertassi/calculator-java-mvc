/*
 *  Swing Calculator
 *  Developed by Bertassi
 *  Copyright 2018 All Rights Reserved
 */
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
