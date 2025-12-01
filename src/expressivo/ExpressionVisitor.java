/* Copyright (c) 2015-2016 MIT 6.005 course staff, all rights reserved.
 * Redistribution of original or derived work requires permission of course staff.
 */
package expressivo;

import java.util.Stack;
import expressivo.parser.ExpressionBaseListener;
import expressivo.parser.ExpressionParser;

/**
 * A listener that builds an Expression AST from an ANTLR parse tree.
 * Uses a stack to build expressions bottom-up.
 */
public class ExpressionVisitor extends ExpressionBaseListener {
    
    private final Stack<Expression> stack = new Stack<>();
    
    /**
     * Get the resulting Expression from the parse tree.
     * @return the Expression AST
     */
    public Expression getResult() {
        if (stack.size() != 1) {
            throw new IllegalStateException("Expected exactly one expression on stack, got " + stack.size());
        }
        return stack.pop();
    }
    
    @Override
    public void exitPrimitive(ExpressionParser.PrimitiveContext ctx) {
        // primitive : NUMBER | VARIABLE | '(' expression ')';
        if (ctx.NUMBER() != null) {
            String numberText = ctx.NUMBER().getText();
            double value = Double.parseDouble(numberText);
            if (value < 0) {
                throw new IllegalArgumentException("Numbers must be nonnegative");
            }
            stack.push(new NumberExpression(value));
        } else if (ctx.VARIABLE() != null) {
            String variableName = ctx.VARIABLE().getText();
            stack.push(new VariableExpression(variableName));
        }
        // If it's a parenthesized expression, the expression is already on the stack
    }
    
    @Override
    public void exitExpression(ExpressionParser.ExpressionContext ctx) {
        // expression : sum;
        // The sum is already on the stack, nothing to do
    }
    
    @Override
    public void exitSum(ExpressionParser.SumContext ctx) {
        // sum : product ('+' product)*;
        // Build left-associative PlusExpressions
        int count = ctx.product().size();
        if (count == 1) {
            return;
        }
        
        // Pop all expressions (they're in reverse order on stack)
        Expression[] exprs = new Expression[count];
        for (int i = count - 1; i >= 0; i--) {
            exprs[i] = stack.pop();
        }
        
        // Build left-associative tree
        Expression result = exprs[0];
        for (int i = 1; i < count; i++) {
            result = new PlusExpression(result, exprs[i]);
        }
        stack.push(result);
    }
    
    @Override
    public void exitProduct(ExpressionParser.ProductContext ctx) {
        // product : primitive ('*' primitive)*;
        // Build left-associative MultiplyExpressions
        int count = ctx.primitive().size();
        if (count == 1) {
            return;
        }
        
        // Pop all expressions
        Expression[] exprs = new Expression[count];
        for (int i = count - 1; i >= 0; i--) {
            exprs[i] = stack.pop();
        }
        
        // Build left-associative tree
        Expression result = exprs[0];
        for (int i = 1; i < count; i++) {
            result = new MultiplyExpression(result, exprs[i]);
        }
        stack.push(result);
    }
}

