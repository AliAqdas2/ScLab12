/* Copyright (c) 2015-2016 MIT 6.005 course staff, all rights reserved.
 * Redistribution of original or derived work requires permission of course staff.
 */
package expressivo;

/**
 * An immutable representation of a multiplication expression.
 * 
 * <p>This class represents the multiplication of two expressions: left * right.
 * 
 * <p>Abstraction function:
 *   AF(left, right) = the expression "left * right"
 * 
 * <p>Representation invariant:
 *   left != null && right != null
 * 
 * <p>Safety from rep exposure:
 *   All fields are private and final. The left and right fields are
 *   immutable Expression objects, so there is no risk of rep exposure.
 */
public class MultiplyExpression implements Expression {
    
    private final Expression left;
    private final Expression right;
    
    /**
     * Create a new MultiplyExpression with the given left and right operands.
     * @param left the left operand, must not be null
     * @param right the right operand, must not be null
     * @throws IllegalArgumentException if left or right is null
     */
    public MultiplyExpression(Expression left, Expression right) {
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
    public boolean isMultiply() {
        return true;
    }
    
    @Override
    public String toString() {
        // Recursive: delegate to left and right operands
        String leftStr = left.toString();
        String rightStr = right.toString();
        
        // Add parentheses around operands that are PlusExpressions
        // to maintain correct precedence (multiplication binds tighter than addition)
        if (left.isPlus()) {
            leftStr = "(" + leftStr + ")";
        }
        if (right.isPlus()) {
            rightStr = "(" + rightStr + ")";
        }
        
        return leftStr + " * " + rightStr;
    }
    
    @Override
    public boolean equals(Object thatObject) {
        if (!(thatObject instanceof MultiplyExpression)) {
            return false;
        }
        MultiplyExpression that = (MultiplyExpression) thatObject;
        // Structural equality: both left and right must be equal
        return left.equals(that.left) && right.equals(that.right);
    }
    
    @Override
    public int hashCode() {
        // Recursive: combine hash codes of left and right
        // Cannot use instanceof, so we rely on the hashCode() method
        return left.hashCode() + right.hashCode() * 37;
    }
    
    @Override
    public Expression differentiate(String variable) {
        if (variable == null || variable.isEmpty() || !variable.matches("[A-Za-z]+")) {
            throw new IllegalArgumentException("Variable must be a nonempty string of letters");
        }
        // d/dx(u * v) = u * d/dx(v) + d/dx(u) * v
        // Product rule: recursive differentiation
        Expression leftDerivative = left.differentiate(variable);
        Expression rightDerivative = right.differentiate(variable);
        
        Expression term1 = new MultiplyExpression(left, rightDerivative);
        Expression term2 = new MultiplyExpression(leftDerivative, right);
        
        return new PlusExpression(term1, term2);
    }
}

