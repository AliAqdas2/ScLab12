/* Copyright (c) 2015-2016 MIT 6.005 course staff, all rights reserved.
 * Redistribution of original or derived work requires permission of course staff.
 */
package expressivo;

/**
 * An immutable data type representing a polynomial expression of:
 *   + and *
 *   nonnegative integers and floating-point numbers
 *   variables (case-sensitive nonempty strings of letters)
 * 
 * <p>PS3 instructions: this is a required ADT interface.
 * You MUST NOT change its name or package or the names or type signatures of existing methods.
 * You may, however, add additional methods, or strengthen the specs of existing methods.
 * Declare concrete variants of Expression in their own Java source files.
 */
public interface Expression {
    
    // Datatype definition
    //   Expression = Number(value: double)
    //              + Variable(name: String)
    //              + Plus(left: Expression, right: Expression)
    //              + Multiply(left: Expression, right: Expression)
    
    /**
     * Parse an expression.
     * @param input expression to parse, as defined in the PS3 handout.
     * @return expression AST for the input
     * @throws IllegalArgumentException if the expression is invalid
     */
    public static Expression parse(String input) {
        if (input == null || input.trim().isEmpty()) {
            throw new IllegalArgumentException("Input cannot be null or empty");
        }
        
        try {
            org.antlr.v4.runtime.ANTLRInputStream stream = 
                new org.antlr.v4.runtime.ANTLRInputStream(input);
            expressivo.parser.ExpressionLexer lexer = 
                new expressivo.parser.ExpressionLexer(stream);
            lexer.reportErrorsAsExceptions();
            org.antlr.v4.runtime.CommonTokenStream tokens = 
                new org.antlr.v4.runtime.CommonTokenStream(lexer);
            expressivo.parser.ExpressionParser parser = 
                new expressivo.parser.ExpressionParser(tokens);
            parser.reportErrorsAsExceptions();
            
            expressivo.parser.ExpressionParser.RootContext tree = parser.root();
            
            ExpressionVisitor visitor = new ExpressionVisitor();
            org.antlr.v4.runtime.tree.ParseTreeWalker walker = 
                new org.antlr.v4.runtime.tree.ParseTreeWalker();
            walker.walk(visitor, tree);
            
            return visitor.getResult();
        } catch (org.antlr.v4.runtime.misc.ParseCancellationException e) {
            throw new IllegalArgumentException("Invalid expression: " + e.getMessage(), e);
        } catch (Exception e) {
            throw new IllegalArgumentException("Error parsing expression: " + e.getMessage(), e);
        }
    }
    
    /**
     * @return a parsable representation of this expression, such that
     * for all e:Expression, e.equals(Expression.parse(e.toString())).
     */
    @Override 
    public String toString();

    /**
     * @param thatObject any object
     * @return true if and only if this and thatObject are structurally-equal
     * Expressions, as defined in the PS3 handout.
     */
    @Override
    public boolean equals(Object thatObject);
    
    /**
     * @return hash code value consistent with the equals() definition of structural
     * equality, such that for all e1,e2:Expression,
     *     e1.equals(e2) implies e1.hashCode() == e2.hashCode()
     */
    @Override
    public int hashCode();
    
    /**
     * Check if this expression is a PlusExpression.
     * Used by toString() to determine when parentheses are needed.
     * @return true if this is a PlusExpression, false otherwise
     */
    default boolean isPlus() {
        return false;
    }
    
    /**
     * Check if this expression is a MultiplyExpression.
     * Used by toString() to determine when parentheses are needed.
     * @return true if this is a MultiplyExpression, false otherwise
     */
    default boolean isMultiply() {
        return false;
    }
    
    /**
     * Differentiate this expression with respect to a variable.
     * 
     * <p>Differentiation rules:
     * <ul>
     *   <li>d/dx(c) = 0 where c is a constant or variable other than x</li>
     *   <li>d/dx(x) = 1</li>
     *   <li>d/dx(u + v) = d/dx(u) + d/dx(v)</li>
     *   <li>d/dx(u * v) = u * d/dx(v) + d/dx(u) * v</li>
     * </ul>
     * 
     * @param variable the variable to differentiate with respect to, must be a valid variable name
     * @return the derivative of this expression with respect to variable
     * @throws IllegalArgumentException if variable is null, empty, or invalid
     */
    Expression differentiate(String variable);
    
}
