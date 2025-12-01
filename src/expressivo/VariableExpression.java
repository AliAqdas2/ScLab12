/* Copyright (c) 2015-2016 MIT 6.005 course staff, all rights reserved.
 * Redistribution of original or derived work requires permission of course staff.
 */
package expressivo;

/**
 * An immutable representation of a variable expression.
 * 
 * <p>This class represents a variable name in an expression tree.
 * Variables are case-sensitive nonempty strings of letters.
 * 
 * <p>Abstraction function:
 *   AF(name) = the variable with name "name"
 * 
 * <p>Representation invariant:
 *   name != null && !name.isEmpty() && name.matches("[A-Za-z]+")
 * 
 * <p>Safety from rep exposure:
 *   The name field is private and final, and is a String which is immutable.
 */
public class VariableExpression implements Expression {
    
    private final String name;
    
    /**
     * Create a new VariableExpression with the given variable name.
     * @param name the variable name, must be a nonempty string of letters
     * @throws IllegalArgumentException if name is null, empty, or contains non-letter characters
     */
    public VariableExpression(String name) {
        if (name == null || name.isEmpty()) {
            throw new IllegalArgumentException("Variable name must be nonempty");
        }
        if (!name.matches("[A-Za-z]+")) {
            throw new IllegalArgumentException("Variable name must contain only letters");
        }
        this.name = name;
        checkRep();
    }
    
    /**
     * Get the variable name.
     * @return the variable name
     */
    public String getName() {
        return name;
    }
    
    /**
     * Check the representation invariant.
     */
    private void checkRep() {
        assert name != null : "Name must not be null";
        assert !name.isEmpty() : "Name must not be empty";
        assert name.matches("[A-Za-z]+") : "Name must contain only letters";
    }
    
    @Override
    public String toString() {
        return name;
    }
    
    @Override
    public boolean equals(Object thatObject) {
        if (!(thatObject instanceof VariableExpression)) {
            return false;
        }
        VariableExpression that = (VariableExpression) thatObject;
        return name.equals(that.name);
    }
    
    @Override
    public int hashCode() {
        return name.hashCode();
    }
    
    @Override
    public Expression differentiate(String variable) {
        if (variable == null || variable.isEmpty() || !variable.matches("[A-Za-z]+")) {
            throw new IllegalArgumentException("Variable must be a nonempty string of letters");
        }
        // d/dx(x) = 1, d/dx(c) = 0 where c is a variable other than x
        if (name.equals(variable)) {
            return new NumberExpression(1);
        } else {
            return new NumberExpression(0);
        }
    }
}

