/* Copyright (c) 2015-2016 MIT 6.005 course staff, all rights reserved.
 * Redistribution of original or derived work requires permission of course staff.
 */
package expressivo;

/**
 * An immutable representation of an addition expression.
 * 
 * <p>This class represents the addition of two expressions: left + right.
 * 
 * <p>Abstraction function:
 *   AF(left, right) = the expression "left + right"
 * 
 * <p>Representation invariant:
 *   left != null && right != null
 * 
 * <p>Safety from rep exposure:
 *   All fields are private and final. The left and right fields are
 *   immutable Expression objects, so there is no risk of rep exposure.
 */
public class PlusExpression implements Expression {
    
    private final Expression left;
    private final Expression right;
    
    /**
     * Create a new PlusExpression with the given left and right operands.
     * @param left the left operand, must not be null
     * @param right the right operand, must not be null
     * @throws IllegalArgumentException if left or right is null
     */
    public PlusExpression(Expression left, Expression right) {
        if (left == null || right == null) {
            throw new IllegalArgumentException("Operands must not be null");
        }
        this.left = left;
        this.right = right;
        checkRep();
    }
    
    /**
     * Get the left operand.
     * @return the left operand
     */
    public Expression getLeft() {
        return left;
    }
    
    /**
     * Get the right operand.
     * @return the right operand
     */
    public Expression getRight() {
        return right;
    }
    
    /**
     * Check the representation invariant.
     */
    private void checkRep() {
        assert left != null : "Left operand must not be null";
        assert right != null : "Right operand must not be null";
    }
    
    @Override
    public boolean isPlus() {
        return true;
    }
    
    @Override
    public String toString() {
        // Recursive: delegate to left and right operands
        // Add parentheses around operands for clarity, but we can simplify
        // by only adding parentheses when necessary
        String leftStr = left.toString();
        String rightStr = right.toString();
        
        // If right is a PlusExpression, we need parentheses to maintain grouping
        // For left, we don't need parentheses for PlusExpression (left-associative)
        // But we do need parentheses if right is a PlusExpression
        if (right.isPlus()) {
            rightStr = "(" + rightStr + ")";
        }
        
        return leftStr + " + " + rightStr;
    }
    
    @Override
    public boolean equals(Object thatObject) {
        if (!(thatObject instanceof PlusExpression)) {
            return false;
        }
        PlusExpression that = (PlusExpression) thatObject;
        // Structural equality: both left and right must be equal
        return left.equals(that.left) && right.equals(that.right);
    }
    
    @Override
    public int hashCode() {
        // Recursive: combine hash codes of left and right
        // Cannot use instanceof, so we rely on the hashCode() method
        return left.hashCode() + right.hashCode() * 31;
    }
    
    @Override
    public Expression differentiate(String variable) {
        if (variable == null || variable.isEmpty() || !variable.matches("[A-Za-z]+")) {
            throw new IllegalArgumentException("Variable must be a nonempty string of letters");
        }
        // d/dx(u + v) = d/dx(u) + d/dx(v)
        // Recursive: differentiate left and right, then combine
        return new PlusExpression(left.differentiate(variable), right.differentiate(variable));
    }
}

