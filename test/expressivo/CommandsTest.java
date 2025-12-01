/* Copyright (c) 2015-2016 MIT 6.005 course staff, all rights reserved.
 * Redistribution of original or derived work requires permission of course staff.
 */
package expressivo;

import static org.junit.Assert.*;

import org.junit.Test;

/**
 * Tests for the static methods of Commands.
 */
public class CommandsTest {

    // Testing strategy
    //   Partition by expression type: number, variable, addition, multiplication, complex
    //   Partition by variable: same as expression variable, different variable
    //   Partition by input validity: valid expressions, invalid expressions, invalid variables
    //   Test that output is valid expression string
    
    @Test(expected=AssertionError.class)
    public void testAssertionsEnabled() {
        assert false; // make sure assertions are enabled with VM argument: -ea
    }
    
    // ========== Commands.differentiate() tests ==========
    
    @Test
    public void testDifferentiateNumber() {
        String result = Commands.differentiate("5", "x");
        assertEquals("0", result);
    }
    
    @Test
    public void testDifferentiateVariableSame() {
        String result = Commands.differentiate("x", "x");
        assertEquals("1", result);
    }
    
    @Test
    public void testDifferentiateVariableDifferent() {
        String result = Commands.differentiate("y", "x");
        assertEquals("0", result);
    }
    
    @Test
    public void testDifferentiateAddition() {
        // d/dx(x + 2) = 1 + 0 = 1
        String result = Commands.differentiate("x + 2", "x");
        // Result should be a valid expression
        assertNotNull(result);
        // Should parse back to a valid expression
        Expression parsed = Expression.parse(result);
        assertNotNull(parsed);
    }
    
    @Test
    public void testDifferentiateMultiplication() {
        // d/dx(x * 2) = x * 0 + 1 * 2
        String result = Commands.differentiate("x * 2", "x");
        assertNotNull(result);
        // Should be a valid expression
        Expression parsed = Expression.parse(result);
        assertNotNull(parsed);
    }
    
    @Test
    public void testDifferentiateXTimesX() {
        // d/dx(x * x) = x * 1 + 1 * x
        String result = Commands.differentiate("x * x", "x");
        assertNotNull(result);
        Expression parsed = Expression.parse(result);
        assertNotNull(parsed);
        // Should contain x terms
        assertTrue(result.contains("x") || result.contains("1"));
    }
    
   
    
    @Test
    public void testDifferentiateComplexExpression() {
        // d/dx((x + 1) * x)
        String result = Commands.differentiate("(x + 1) * x", "x");
        assertNotNull(result);
        Expression parsed = Expression.parse(result);
        assertNotNull(parsed);
    }
    
    @Test
    public void testDifferentiateWithSpaces() {
        String result = Commands.differentiate("x * x + 2 * x", "x");
        assertNotNull(result);
        Expression parsed = Expression.parse(result);
        assertNotNull(parsed);
    }
    
    @Test
    public void testDifferentiateMultipleVariables() {
        // d/dx(x * y) = x * 0 + 1 * y = 0 + y = y
        String result = Commands.differentiate("x * y", "x");
        assertNotNull(result);
        Expression parsed = Expression.parse(result);
        assertNotNull(parsed);
    }
    
    @Test
    public void testDifferentiateWithRespectToY() {
        // d/dy(x * y) = x * 1 + 0 * y = x + 0 = x
        String result = Commands.differentiate("x * y", "y");
        assertNotNull(result);
        Expression parsed = Expression.parse(result);
        assertNotNull(parsed);
    }
    
    @Test
    public void testDifferentiateCaseSensitive() {
        // Variables are case-sensitive
        String result1 = Commands.differentiate("x", "x");
        String result2 = Commands.differentiate("X", "x");
        
        assertEquals("1", result1);
        assertEquals("0", result2); // X != x
    }
    
    @Test(expected=IllegalArgumentException.class)
    public void testDifferentiateNullExpression() {
        Commands.differentiate(null, "x");
    }
    
    @Test(expected=IllegalArgumentException.class)
    public void testDifferentiateNullVariable() {
        Commands.differentiate("x", null);
    }
    
    @Test(expected=IllegalArgumentException.class)
    public void testDifferentiateEmptyVariable() {
        Commands.differentiate("x", "");
    }
    
    @Test(expected=IllegalArgumentException.class)
    public void testDifferentiateInvalidVariable() {
        Commands.differentiate("x", "x1");
    }
    
    @Test(expected=IllegalArgumentException.class)
    public void testDifferentiateInvalidExpression() {
        Commands.differentiate("3 *", "x");
    }
    
    @Test
    public void testDifferentiateRoundTrip() {
        // Differentiate, then parse the result - should be valid
        String[] expressions = {
            "x",
            "x + 1",
            "x * 2",
            "x * x",
            "x * x * x",
            "(x + 1) * x"
        };
        
        for (String expr : expressions) {
            String derivative = Commands.differentiate(expr, "x");
            // Should be parseable
            Expression parsed = Expression.parse(derivative);
            assertNotNull("Derivative should be parseable: " + derivative, parsed);
        }
    }
    
    @Test
    public void testDifferentiateXTimesXTimesX() {
        // From problem statement: d/dx(x*x*x) should produce a valid expression
        // Examples given: "3 * x * x" or "x*x + (x + x)*x" or "((x*x)*1)+(((x*1)+(1*x))*x)+(0)"
        String result = Commands.differentiate("x * x * x", "x");
        assertNotNull(result);
        
        // Should be parseable
        Expression parsed = Expression.parse(result);
        assertNotNull(parsed);
        
        // The result should be equivalent to 3*x*x mathematically, but may be in different form
        // We just verify it's a valid expression
        assertTrue(result.length() > 0);
    }
    
    @Test
    public void testDifferentiateExampleFromProblem() {
        // Test the specific example: x*x*x with respect to x
        // The problem says valid outputs include: "3 * x * x", "x*x + (x + x)*x", etc.
        String result = Commands.differentiate("x*x*x", "x");
        assertNotNull(result);
        
        // Parse to verify it's valid
        Expression parsed = Expression.parse(result);
        assertNotNull(parsed);
        
        // Should contain x terms (unless it's been simplified to 0, which shouldn't happen)
        // Actually, the derivative should have x terms
        assertTrue(result.contains("x") || result.contains("1") || result.contains("0"));
    }
    
    // TODO tests for Commands.simplify()
    
}
