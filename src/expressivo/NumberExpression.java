/* Copyright (c) 2015-2016 MIT 6.005 course staff, all rights reserved.
 * Redistribution of original or derived work requires permission of course staff.
 */
package expressivo;

/**
 * An immutable representation of a numeric expression.
 * 
 * <p>This class represents a numeric literal in an expression tree.
 * Numbers can be integers or floating-point values.
 * 
 * <p>Abstraction function:
 *   AF(n) = the numeric value n
 * 
 * <p>Representation invariant:
 *   value >= 0 (nonnegative numbers only)
 * 
 * <p>Safety from rep exposure:
 *   All fields are private and final. The value is a primitive type,
 *   so there is no risk of rep exposure.
 */
public class NumberExpression implements Expression {
    
    private final double value;
    
    /**
     * Create a new NumberExpression with the given value.
     * @param value the numeric value, must be nonnegative
     * @throws IllegalArgumentException if value < 0
     */
    public NumberExpression(double value) {
        if (value < 0) {
            throw new IllegalArgumentException("Numbers must be nonnegative");
        }
        this.value = value;
        checkRep();
    }
    
    /**
     * Get the numeric value of this expression.
     * @return the numeric value
     */
    public double getValue() {
        return value;
    }
    
    /**
     * Check the representation invariant.
     */
    private void checkRep() {
        assert value >= 0 : "Number must be nonnegative";
    }
    
    @Override
    public String toString() {
        // Format integers without decimal point, floats with decimal point
        if (value == (long) value) {
            return String.valueOf((long) value);
        } else {
            return String.valueOf(value);
        }
    }
    
    @Override
    public boolean equals(Object thatObject) {
        if (!(thatObject instanceof NumberExpression)) {
            return false;
        }
        NumberExpression that = (NumberExpression) thatObject;
        
        // Two numbers are equal if they represent the same mathematical value
        // Integers that can be represented exactly as doubles should be considered equal
        // e.g., 1.0 == 1, 1.000 == 1
        if (value == (long) value && that.value == (long) that.value) {
            return (long) value == (long) that.value;
        }
        // For floating point numbers, use exact equality
        return Double.compare(value, that.value) == 0;
    }
    
    @Override
    public int hashCode() {
        // Use the same logic as equals: integers use long hash, floats use double hash
        if (value == (long) value) {
            return Long.hashCode((long) value);
        } else {
            return Double.hashCode(value);
        }
    }
    
    @Override
    public Expression differentiate(String variable) {
        if (variable == null || variable.isEmpty() || !variable.matches("[A-Za-z]+")) {
            throw new IllegalArgumentException("Variable must be a nonempty string of letters");
        }
        // d/dx(c) = 0 where c is a constant
        return new NumberExpression(0);
    }
}

