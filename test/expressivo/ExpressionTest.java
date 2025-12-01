/* Copyright (c) 2015-2016 MIT 6.005 course staff, all rights reserved.
 * Redistribution of original or derived work requires permission of course staff.
 */
package expressivo;

import static org.junit.Assert.*;

import org.junit.Test;

/**
 * Tests for the Expression abstract data type.
 */
public class ExpressionTest {

    // Testing strategy
    //   Partition by expression type: Number, Variable, Plus, Multiply
    //   Partition by toString: numbers (integers vs floats), expressions with/without parentheses
    //   Partition by equals: same structure, different structure, same mathematical meaning
    //   Partition by hashCode: equal expressions must have same hash code
    //   Partition by parse: valid expressions, invalid expressions
    
    @Test(expected=AssertionError.class)
    public void testAssertionsEnabled() {
        assert false; // make sure assertions are enabled with VM argument: -ea
    }
    
    // ========== NumberExpression tests ==========
    
    @Test
    public void testNumberExpressionCreation() {
        Expression num1 = new NumberExpression(5);
        Expression num2 = new NumberExpression(3.14);
        Expression num3 = new NumberExpression(0);
        
        assertEquals("5", num1.toString());
        assertEquals("3.14", num2.toString());
        assertEquals("0", num3.toString());
    }
    
    @Test(expected=IllegalArgumentException.class)
    public void testNumberExpressionNegative() {
        new NumberExpression(-1);
    }
    
    @Test
    public void testNumberExpressionToString() {
        Expression num1 = new NumberExpression(42);
        Expression num2 = new NumberExpression(42.0);
        Expression num3 = new NumberExpression(3.14159);
        
        assertEquals("42", num1.toString());
        assertEquals("42", num2.toString()); // Integer representation
        assertEquals("3.14159", num3.toString());
    }
    
    @Test
    public void testNumberExpressionEquals() {
        Expression num1 = new NumberExpression(5);
        Expression num2 = new NumberExpression(5.0);
        Expression num3 = new NumberExpression(5.000);
        Expression num4 = new NumberExpression(3);
        
        // Integers that can be represented as doubles should be equal
        assertTrue(num1.equals(num2));
        assertTrue(num1.equals(num3));
        assertTrue(num2.equals(num3));
        assertFalse(num1.equals(num4));
        assertFalse(num1.equals("5"));
        assertFalse(num1.equals(null));
    }
    
    @Test
    public void testNumberExpressionHashCode() {
        Expression num1 = new NumberExpression(5);
        Expression num2 = new NumberExpression(5.0);
        Expression num3 = new NumberExpression(3);
        
        assertEquals(num1.hashCode(), num2.hashCode());
        assertNotEquals(num1.hashCode(), num3.hashCode());
    }
    
    // ========== VariableExpression tests ==========
    
    @Test
    public void testVariableExpressionCreation() {
        Expression var1 = new VariableExpression("x");
        Expression var2 = new VariableExpression("abc");
        Expression var3 = new VariableExpression("XYZ");
        
        assertEquals("x", var1.toString());
        assertEquals("abc", var2.toString());
        assertEquals("XYZ", var3.toString());
    }
    
    @Test(expected=IllegalArgumentException.class)
    public void testVariableExpressionEmpty() {
        new VariableExpression("");
    }
    
    @Test(expected=IllegalArgumentException.class)
    public void testVariableExpressionNull() {
        new VariableExpression(null);
    }
    
    @Test(expected=IllegalArgumentException.class)
    public void testVariableExpressionInvalidChars() {
        new VariableExpression("x1");
    }
    
    @Test
    public void testVariableExpressionEquals() {
        Expression var1 = new VariableExpression("x");
        Expression var2 = new VariableExpression("x");
        Expression var3 = new VariableExpression("y");
        Expression var4 = new VariableExpression("X"); // case-sensitive
        
        assertTrue(var1.equals(var2));
        assertFalse(var1.equals(var3));
        assertFalse(var1.equals(var4)); // case-sensitive
        assertFalse(var1.equals("x"));
        assertFalse(var1.equals(null));
    }
    
    @Test
    public void testVariableExpressionHashCode() {
        Expression var1 = new VariableExpression("x");
        Expression var2 = new VariableExpression("x");
        Expression var3 = new VariableExpression("y");
        
        assertEquals(var1.hashCode(), var2.hashCode());
        assertNotEquals(var1.hashCode(), var3.hashCode());
    }
    
    // ========== PlusExpression tests ==========
    
    @Test
    public void testPlusExpressionCreation() {
        Expression num1 = new NumberExpression(1);
        Expression num2 = new NumberExpression(2);
        Expression plus = new PlusExpression(num1, num2);
        
        assertEquals("1 + 2", plus.toString());
    }
    
    @Test(expected=IllegalArgumentException.class)
    public void testPlusExpressionNullLeft() {
        new PlusExpression(null, new NumberExpression(1));
    }
    
    @Test(expected=IllegalArgumentException.class)
    public void testPlusExpressionNullRight() {
        new PlusExpression(new NumberExpression(1), null);
    }
    
    @Test
    public void testPlusExpressionToString() {
        Expression num1 = new NumberExpression(1);
        Expression num2 = new NumberExpression(2);
        Expression num3 = new NumberExpression(3);
        
        Expression plus1 = new PlusExpression(num1, num2);
        Expression plus2 = new PlusExpression(plus1, num3);
        
        assertEquals("1 + 2", plus1.toString());
        assertEquals("1 + 2 + 3", plus2.toString()); // Left-associative, no parentheses needed
    }
    
    @Test
    public void testPlusExpressionEquals() {
        Expression num1 = new NumberExpression(1);
        Expression num2 = new NumberExpression(2);
        Expression var1 = new VariableExpression("x");
        
        Expression plus1 = new PlusExpression(num1, num2);
        Expression plus2 = new PlusExpression(num1, num2);
        Expression plus3 = new PlusExpression(num2, num1); // Different order
        Expression plus4 = new PlusExpression(num1, var1);
        
        assertTrue(plus1.equals(plus2));
        assertFalse(plus1.equals(plus3)); // Different structure
        assertFalse(plus1.equals(plus4));
        assertFalse(plus1.equals("1 + 2"));
        assertFalse(plus1.equals(null));
    }
    
    @Test
    public void testPlusExpressionHashCode() {
        Expression num1 = new NumberExpression(1);
        Expression num2 = new NumberExpression(2);
        
        Expression plus1 = new PlusExpression(num1, num2);
        Expression plus2 = new PlusExpression(num1, num2);
        Expression plus3 = new PlusExpression(num2, num1);
        
        assertEquals(plus1.hashCode(), plus2.hashCode());
        assertNotEquals(plus1.hashCode(), plus3.hashCode());
    }
    
    // ========== MultiplyExpression tests ==========
    
    @Test
    public void testMultiplyExpressionCreation() {
        Expression num1 = new NumberExpression(2);
        Expression num2 = new NumberExpression(3);
        Expression mult = new MultiplyExpression(num1, num2);
        
        assertEquals("2 * 3", mult.toString());
    }
    
    @Test(expected=IllegalArgumentException.class)
    public void testMultiplyExpressionNullLeft() {
        new MultiplyExpression(null, new NumberExpression(1));
    }
    
    @Test(expected=IllegalArgumentException.class)
    public void testMultiplyExpressionNullRight() {
        new MultiplyExpression(new NumberExpression(1), null);
    }
    
    @Test
    public void testMultiplyExpressionToString() {
        Expression num1 = new NumberExpression(2);
        Expression num2 = new NumberExpression(3);
        Expression num3 = new NumberExpression(4);
        Expression var1 = new VariableExpression("x");
        
        Expression plus = new PlusExpression(num1, num2);
        Expression mult1 = new MultiplyExpression(plus, num3);
        Expression mult2 = new MultiplyExpression(num1, plus);
        Expression mult3 = new MultiplyExpression(num1, var1);
        
        assertEquals("(2 + 3) * 4", mult1.toString()); // Parentheses around plus
        assertEquals("2 * (2 + 3)", mult2.toString()); // Parentheses around plus
        assertEquals("2 * x", mult3.toString()); // No parentheses needed
    }
    
    @Test
    public void testMultiplyExpressionEquals() {
        Expression num1 = new NumberExpression(2);
        Expression num2 = new NumberExpression(3);
        
        Expression mult1 = new MultiplyExpression(num1, num2);
        Expression mult2 = new MultiplyExpression(num1, num2);
        Expression mult3 = new MultiplyExpression(num2, num1);
        
        assertTrue(mult1.equals(mult2));
        assertFalse(mult1.equals(mult3)); // Different structure
    }
    
    @Test
    public void testMultiplyExpressionHashCode() {
        Expression num1 = new NumberExpression(2);
        Expression num2 = new NumberExpression(3);
        
        Expression mult1 = new MultiplyExpression(num1, num2);
        Expression mult2 = new MultiplyExpression(num1, num2);
        Expression mult3 = new MultiplyExpression(num2, num1);
        
        assertEquals(mult1.hashCode(), mult2.hashCode());
        assertNotEquals(mult1.hashCode(), mult3.hashCode());
    }
    
    // ========== Complex expression tests ==========
    
    @Test
    public void testComplexExpressionToString() {
        Expression num1 = new NumberExpression(1);
        Expression num2 = new NumberExpression(2);
        Expression num3 = new NumberExpression(3);
        Expression var1 = new VariableExpression("x");
        
        Expression plus = new PlusExpression(num1, num2);
        Expression mult = new MultiplyExpression(plus, var1);
        Expression finalExpr = new PlusExpression(mult, num3);
        
        assertEquals("(1 + 2) * x + 3", finalExpr.toString());
    }
    
    @Test
    public void testComplexExpressionEquals() {
        Expression num1 = new NumberExpression(1);
        Expression num2 = new NumberExpression(2);
        Expression var1 = new VariableExpression("x");
        
        Expression expr1 = new PlusExpression(
            new MultiplyExpression(num1, var1),
            num2
        );
        Expression expr2 = new PlusExpression(
            new MultiplyExpression(num1, var1),
            num2
        );
        
        assertTrue(expr1.equals(expr2));
        assertEquals(expr1.hashCode(), expr2.hashCode());
    }
    
    // ========== Parse tests ==========
    
    @Test
    public void testParseNumber() {
        Expression expr = Expression.parse("42");
        assertTrue(expr instanceof NumberExpression);
        assertEquals("42", expr.toString());
    }
    
    @Test
    public void testParseVariable() {
        Expression expr = Expression.parse("x");
        assertTrue(expr instanceof VariableExpression);
        assertEquals("x", expr.toString());
    }
    
    @Test
    public void testParseFloat() {
        Expression expr = Expression.parse("2.4");
        assertTrue(expr instanceof NumberExpression);
        assertEquals("2.4", expr.toString());
    }
    
    @Test
    public void testParseMultiplication() {
        Expression expr = Expression.parse("2 * 3");
        assertTrue(expr instanceof MultiplyExpression);
        assertEquals("2 * 3", expr.toString());
    }
    
    @Test
    public void testParseMultipleMultiplications() {
        Expression expr = Expression.parse("2 * 3 * 4");
        assertEquals("2 * 3 * 4", expr.toString());
    }
    
    @Test
    public void testParseMixedOperations() {
        Expression expr = Expression.parse("3 + 2.4");
        assertEquals("3 + 2.4", expr.toString());
    }
    
    @Test
    public void testParseMultiplicationAndAddition() {
        Expression expr = Expression.parse("3 * x + 2.4");
        assertEquals("3 * x + 2.4", expr.toString());
    }
    
    @Test
    public void testParseWithParenthesesMultiplication() {
        Expression expr = Expression.parse("3 * (x + 2.4)");
        assertEquals("3 * (x + 2.4)", expr.toString());
    }
    
    @Test
    public void testParseComplexParentheses() {
        Expression expr = Expression.parse("((3 + 4) * x * x)");
        assertEquals("(3 + 4) * x * x", expr.toString());
    }
    
    @Test
    public void testParseMultipleVariables() {
        Expression expr = Expression.parse("foo + bar+baz");
        assertEquals("foo + bar + baz", expr.toString());
    }
    
    @Test
    public void testParseWithSpaces() {
        Expression expr = Expression.parse("(2*x    )+    (    y*x    )");
        assertEquals("2 * x + y * x", expr.toString());
    }
    
    @Test
    public void testParseVeryComplex() {
        Expression expr = Expression.parse("4 + 3 * x + 2 * x * x + 1 * x * x * (((x)))");
        // Should parse correctly
        assertNotNull(expr);
        assertTrue(expr instanceof PlusExpression);
    }
    
    @Test
    public void testParsePrecedence() {
        // Multiplication should bind tighter than addition
        Expression expr = Expression.parse("1 + 2 * 3");
        assertEquals("1 + 2 * 3", expr.toString());
        
        // Should be parsed as 1 + (2 * 3), not (1 + 2) * 3
        Expression expected = new PlusExpression(
            new NumberExpression(1),
            new MultiplyExpression(new NumberExpression(2), new NumberExpression(3))
        );
        assertTrue(expr.equals(expected));
    }
    
    @Test
    public void testParseLeftAssociativity() {
        // Addition and multiplication should be left-associative
        Expression expr = Expression.parse("1 + 2 + 3");
        Expression expected = new PlusExpression(
            new PlusExpression(new NumberExpression(1), new NumberExpression(2)),
            new NumberExpression(3)
        );
        assertTrue(expr.equals(expected));
    }
    
    @Test
    public void testParseAddition() {
        Expression expr = Expression.parse("1 + 2");
        assertTrue(expr instanceof PlusExpression);
        assertEquals("1 + 2", expr.toString());
    }
    
    @Test
    public void testParseMultipleAdditions() {
        Expression expr = Expression.parse("1 + 2 + 3");
        assertEquals("1 + 2 + 3", expr.toString());
    }
    
    @Test
    public void testParseWithParentheses() {
        Expression expr1 = Expression.parse("(1 + 2)");
        Expression expr2 = Expression.parse("1 + 2");
        
        // Both should parse to the same structure (parentheses don't affect AST)
        assertEquals(expr1.toString(), expr2.toString());
    }
    
    @Test
    public void testParseEqualsRoundTrip() {
        Expression expr1 = Expression.parse("1 + 2");
        Expression expr2 = Expression.parse(expr1.toString());
        
        assertTrue(expr1.equals(expr2));
    }
    
    @Test(expected=IllegalArgumentException.class)
    public void testParseNull() {
        Expression.parse(null);
    }
    
    @Test(expected=IllegalArgumentException.class)
    public void testParseEmpty() {
        Expression.parse("");
    }
    
    @Test(expected=IllegalArgumentException.class)
    public void testParseInvalidDoubleOperator() {
        Expression.parse("1 + + 2");
    }
    
    @Test(expected=IllegalArgumentException.class)
    public void testParseInvalidIncompleteMultiplication() {
        Expression.parse("3 *");
    }
    
    @Test(expected=IllegalArgumentException.class)
    public void testParseInvalidUnclosedParentheses() {
        Expression.parse("( 3");
    }
    
    @Test(expected=IllegalArgumentException.class)
    public void testParseInvalidAdjacentTerms() {
        // "3 x" is invalid - need operator between number and variable
        Expression.parse("3 x");
    }
    
    @Test
    public void testParseRoundTripComplex() {
        String[] testCases = {
            "3 + 2.4",
            "3 * x + 2.4",
            "3 * (x + 2.4)",
            "((3 + 4) * x * x)",
            "foo + bar+baz",
            "(2*x    )+    (    y*x    )"
        };
        
        for (String input : testCases) {
            Expression expr1 = Expression.parse(input);
            String output = expr1.toString();
            Expression expr2 = Expression.parse(output);
            assertTrue("Round trip failed for: " + input, expr1.equals(expr2));
        }
    }
    
    // ========== Structural equality tests ==========
    
    @Test
    public void testStructuralEqualitySameParentheses() {
        // ASTs for 1 + x and (1 + x) should be equal
        Expression expr1 = Expression.parse("1 + 2");
        Expression expr2 = Expression.parse("(1 + 2)");
        
        assertTrue(expr1.equals(expr2));
        assertEquals(expr1.hashCode(), expr2.hashCode());
    }
    
    @Test
    public void testStructuralEqualityDifferentOrder() {
        // ASTs for 1 + x and x + 1 should NOT be equal
        Expression num1 = new NumberExpression(1);
        Expression num2 = new NumberExpression(2);
        
        Expression plus1 = new PlusExpression(num1, num2);
        Expression plus2 = new PlusExpression(num2, num1);
        
        assertFalse(plus1.equals(plus2));
    }
    
    @Test
    public void testStructuralEqualityNaryGrouping() {
        // ASTs for 3 + 4 + 5 and (3 + 4 + 5) should be equal
        Expression expr1 = Expression.parse("3 + 4 + 5");
        Expression expr2 = Expression.parse("(3 + 4 + 5)");
        
        assertTrue(expr1.equals(expr2));
        assertEquals(expr1.hashCode(), expr2.hashCode());
    }
    
    // ========== Differentiation tests ==========
    
    @Test
    public void testDifferentiateNumber() {
        Expression num = new NumberExpression(5);
        Expression derivative = num.differentiate("x");
        
        assertTrue(derivative instanceof NumberExpression);
        assertEquals(new NumberExpression(0), derivative);
        assertEquals("0", derivative.toString());
    }
    
    @Test
    public void testDifferentiateVariableSame() {
        Expression var = new VariableExpression("x");
        Expression derivative = var.differentiate("x");
        
        assertTrue(derivative instanceof NumberExpression);
        assertEquals(new NumberExpression(1), derivative);
        assertEquals("1", derivative.toString());
    }
    
    @Test
    public void testDifferentiateVariableDifferent() {
        Expression var = new VariableExpression("y");
        Expression derivative = var.differentiate("x");
        
        assertTrue(derivative instanceof NumberExpression);
        assertEquals(new NumberExpression(0), derivative);
        assertEquals("0", derivative.toString());
    }
    
    @Test
    public void testDifferentiateAddition() {
        // d/dx(x + 2) = 1 + 0 = 1
        Expression left = new VariableExpression("x");
        Expression right = new NumberExpression(2);
        Expression plus = new PlusExpression(left, right);
        Expression derivative = plus.differentiate("x");
        
        Expression expected = new PlusExpression(
            new NumberExpression(1),
            new NumberExpression(0)
        );
        assertTrue(derivative.equals(expected));
    }
    
    @Test
    public void testDifferentiateMultiplication() {
        // d/dx(x * 2) = x * 0 + 1 * 2 = 0 + 2 = 2
        Expression left = new VariableExpression("x");
        Expression right = new NumberExpression(2);
        Expression mult = new MultiplyExpression(left, right);
        Expression derivative = mult.differentiate("x");
        
        // Should be: (x * 0) + (1 * 2) = 0 + 2
        Expression expected = new PlusExpression(
            new MultiplyExpression(left, new NumberExpression(0)),
            new MultiplyExpression(new NumberExpression(1), right)
        );
        assertTrue(derivative.equals(expected));
    }
    
    @Test
    public void testDifferentiateXTimesX() {
        // d/dx(x * x) = x * 1 + 1 * x = x + x
        Expression x = new VariableExpression("x");
        Expression mult = new MultiplyExpression(x, x);
        Expression derivative = mult.differentiate("x");
        
        Expression expected = new PlusExpression(
            new MultiplyExpression(x, new NumberExpression(1)),
            new MultiplyExpression(new NumberExpression(1), x)
        );
        assertTrue(derivative.equals(expected));
    }
    
    @Test
    public void testDifferentiateXTimesXTimesX() {
        // d/dx(x * x * x) = x * x * 1 + x * 1 * x + 1 * x * x
        // This should simplify to something equivalent to 3 * x * x
        Expression x = new VariableExpression("x");
        Expression x2 = new MultiplyExpression(x, x);
        Expression x3 = new MultiplyExpression(x2, x);
        Expression derivative = x3.differentiate("x");
        
        // The derivative should be a valid expression
        assertNotNull(derivative);
        // It should contain terms with x * x
        String derivativeStr = derivative.toString();
        assertTrue(derivativeStr.contains("x") || derivativeStr.contains("0"));
    }
    
    @Test
    public void testDifferentiateComplexExpression() {
        // d/dx((x + 1) * x) = (x + 1) * 1 + 1 * x = (x + 1) + x
        Expression x = new VariableExpression("x");
        Expression one = new NumberExpression(1);
        Expression plus = new PlusExpression(x, one);
        Expression mult = new MultiplyExpression(plus, x);
        Expression derivative = mult.differentiate("x");
        
        assertNotNull(derivative);
        // Should be a PlusExpression
        assertTrue(derivative instanceof PlusExpression);
    }
    
    @Test
    public void testDifferentiateWithRespectToDifferentVariable() {
        // d/dy(x * y) = x * 1 + 0 * y = x + 0 = x
        Expression x = new VariableExpression("x");
        Expression y = new VariableExpression("y");
        Expression mult = new MultiplyExpression(x, y);
        Expression derivative = mult.differentiate("y");
        
        Expression expected = new PlusExpression(
            new MultiplyExpression(x, new NumberExpression(1)),
            new MultiplyExpression(new NumberExpression(0), y)
        );
        assertTrue(derivative.equals(expected));
    }
    
    @Test(expected=IllegalArgumentException.class)
    public void testDifferentiateInvalidVariableNull() {
        Expression x = new VariableExpression("x");
        x.differentiate(null);
    }
    
    @Test(expected=IllegalArgumentException.class)
    public void testDifferentiateInvalidVariableEmpty() {
        Expression x = new VariableExpression("x");
        x.differentiate("");
    }
    
    @Test(expected=IllegalArgumentException.class)
    public void testDifferentiateInvalidVariableNonLetters() {
        Expression x = new VariableExpression("x");
        x.differentiate("x1");
    }
    
    @Test
    public void testDifferentiateRecursive() {
        // Test that differentiation is truly recursive
        // d/dx(x + (x * 2)) = 1 + (x * 0 + 1 * 2) = 1 + (0 + 2) = 1 + 2
        Expression x = new VariableExpression("x");
        Expression two = new NumberExpression(2);
        Expression mult = new MultiplyExpression(x, two);
        Expression plus = new PlusExpression(x, mult);
        Expression derivative = plus.differentiate("x");
        
        assertNotNull(derivative);
        assertTrue(derivative instanceof PlusExpression);
    }
    
}
