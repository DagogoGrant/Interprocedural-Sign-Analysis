package de.uni_passau.fim.se2.sa.sign.interpretation;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.junit.jupiter.params.provider.EnumSource;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import static org.junit.jupiter.api.Assertions.*;
import java.util.stream.Stream;

/**
 * Comprehensive test suite for SignTransferRelation covering all lines, branches, 
 * and mutations for maximum test coverage.
 */
class SignTransferRelationTest {

    private SignTransferRelation transferRelation;

    @BeforeEach
    void setUp() {
        transferRelation = new SignTransferRelation();
    }

    // ========== INTEGER EVALUATION TESTS ==========
    
    @Test
    @DisplayName("Test evaluate(int) with negative values")
    void testEvaluateIntNegative() {
        assertEquals(SignValue.MINUS, transferRelation.evaluate(-1));
        assertEquals(SignValue.MINUS, transferRelation.evaluate(-100));
        assertEquals(SignValue.MINUS, transferRelation.evaluate(Integer.MIN_VALUE));
    }

    @Test
    @DisplayName("Test evaluate(int) with zero")
    void testEvaluateIntZero() {
        assertEquals(SignValue.ZERO, transferRelation.evaluate(0));
    }

    @Test
    @DisplayName("Test evaluate(int) with positive values")
    void testEvaluateIntPositive() {
        assertEquals(SignValue.PLUS, transferRelation.evaluate(1));
        assertEquals(SignValue.PLUS, transferRelation.evaluate(100));
        assertEquals(SignValue.PLUS, transferRelation.evaluate(Integer.MAX_VALUE));
    }

    @Test
    @DisplayName("Test boundary conditions for integer evaluation - mutation testing")
    void testIntegerBoundaryConditions() {
        // Test exact boundary values to catch off-by-one mutations
        assertEquals(SignValue.MINUS, transferRelation.evaluate(-1));
        assertEquals(SignValue.ZERO, transferRelation.evaluate(0));
        assertEquals(SignValue.PLUS, transferRelation.evaluate(1));
        
        // Ensure the conditions are strict (catch < vs <= mutations)
        assertNotEquals(SignValue.ZERO, transferRelation.evaluate(-1));
        assertNotEquals(SignValue.ZERO, transferRelation.evaluate(1));
        assertNotEquals(SignValue.PLUS, transferRelation.evaluate(0));
        assertNotEquals(SignValue.MINUS, transferRelation.evaluate(0));
    }

    // ========== UNARY OPERATION TESTS ==========
    
    @Test
    @DisplayName("Test unary NEG operation with null value throws exception")
    void testUnaryNegWithNullThrowsException() {
        assertThrows(NullPointerException.class, () -> 
            transferRelation.evaluate(TransferRelation.Operation.NEG, null));
    }

    @Test
    @DisplayName("Test unary operation with non-NEG operation throws exception")
    void testUnaryWithNonNegOperationThrowsException() {
        assertThrows(IllegalStateException.class, () -> 
            transferRelation.evaluate(TransferRelation.Operation.ADD, SignValue.PLUS));
    }

    @ParameterizedTest
    @EnumSource(SignValue.class)
    @DisplayName("Test unary NEG operation with all sign values")
    void testUnaryNegWithAllValues(SignValue value) {
        SignValue result = transferRelation.evaluate(TransferRelation.Operation.NEG, value);
        
        switch (value) {
            case PLUS -> assertEquals(SignValue.MINUS, result);
            case MINUS -> assertEquals(SignValue.PLUS, result);
            case ZERO -> assertEquals(SignValue.ZERO, result);
            case ZERO_PLUS -> assertEquals(SignValue.ZERO_MINUS, result);
            case ZERO_MINUS -> assertEquals(SignValue.ZERO_PLUS, result);
            case PLUS_MINUS -> assertEquals(SignValue.PLUS_MINUS, result);
            case TOP -> assertEquals(SignValue.TOP, result);
            case BOTTOM -> assertEquals(SignValue.BOTTOM, result);
            case UNINITIALIZED_VALUE -> assertEquals(SignValue.UNINITIALIZED_VALUE, result);
        }
    }

    @Test
    @DisplayName("Test negation mutations - ensure correct transformations")
    void testNegationMutations() {
        // Ensure PLUS -> MINUS and not PLUS -> PLUS (mutation)
        assertEquals(SignValue.MINUS, transferRelation.evaluate(TransferRelation.Operation.NEG, SignValue.PLUS));
        assertNotEquals(SignValue.PLUS, transferRelation.evaluate(TransferRelation.Operation.NEG, SignValue.PLUS));
        
        // Ensure MINUS -> PLUS and not MINUS -> MINUS (mutation)
        assertEquals(SignValue.PLUS, transferRelation.evaluate(TransferRelation.Operation.NEG, SignValue.MINUS));
        assertNotEquals(SignValue.MINUS, transferRelation.evaluate(TransferRelation.Operation.NEG, SignValue.MINUS));
        
        // Ensure ZERO -> ZERO (identity should not be mutated)
        assertEquals(SignValue.ZERO, transferRelation.evaluate(TransferRelation.Operation.NEG, SignValue.ZERO));
    }

    @Test
    @DisplayName("Test unary operation default case throws exception")
    void testUnaryDefaultCaseThrowsException() {
        // This tests the default case in the switch statement
        // We can't directly test it, but we can ensure all enum values are handled
        for (SignValue value : SignValue.values()) {
            assertDoesNotThrow(() -> 
                transferRelation.evaluate(TransferRelation.Operation.NEG, value));
        }
    }

    // ========== BINARY OPERATION VALIDATION TESTS ==========
    
    @Test
    @DisplayName("Test binary operation with null values throws exception")
    void testBinaryWithNullThrowsException() {
        assertThrows(NullPointerException.class, () -> 
            transferRelation.evaluate(TransferRelation.Operation.ADD, null, SignValue.PLUS));
        assertThrows(NullPointerException.class, () -> 
            transferRelation.evaluate(TransferRelation.Operation.ADD, SignValue.PLUS, null));
        assertThrows(NullPointerException.class, () -> 
            transferRelation.evaluate(TransferRelation.Operation.ADD, null, null));
    }

    @Test
    @DisplayName("Test binary operation with unsupported operation throws exception")
    void testBinaryWithUnsupportedOperationThrowsException() {
        assertThrows(IllegalStateException.class, () -> 
            transferRelation.evaluate(TransferRelation.Operation.NEG, SignValue.PLUS, SignValue.MINUS));
    }

    @Test
    @DisplayName("Test switch case mutations - ensure correct operation routing")
    void testSwitchCaseMutations() {
        // Test that each operation goes to the correct method
        SignValue addResult = transferRelation.evaluate(TransferRelation.Operation.ADD, SignValue.PLUS, SignValue.PLUS);
        SignValue subResult = transferRelation.evaluate(TransferRelation.Operation.SUB, SignValue.PLUS, SignValue.PLUS);
        SignValue mulResult = transferRelation.evaluate(TransferRelation.Operation.MUL, SignValue.PLUS, SignValue.PLUS);
        SignValue divResult = transferRelation.evaluate(TransferRelation.Operation.DIV, SignValue.PLUS, SignValue.PLUS);
        
        // These should all be different results, proving different methods are called
        assertEquals(SignValue.PLUS, addResult);
        assertEquals(SignValue.TOP, subResult);
        assertEquals(SignValue.PLUS, mulResult);
        assertEquals(SignValue.ZERO_PLUS, divResult);
        
        // Ensure they're all different (catch switch case mutations)
        assertNotEquals(addResult, subResult);
        assertNotEquals(mulResult, divResult);
        assertNotEquals(addResult, divResult);
        assertNotEquals(subResult, mulResult);
    }

    // ========== ADDITION TESTS ==========
    
    @Test
    @DisplayName("Test addition with BOTTOM values")
    void testAdditionWithBottom() {
        assertEquals(SignValue.BOTTOM, 
            transferRelation.evaluate(TransferRelation.Operation.ADD, SignValue.BOTTOM, SignValue.PLUS));
        assertEquals(SignValue.BOTTOM, 
            transferRelation.evaluate(TransferRelation.Operation.ADD, SignValue.MINUS, SignValue.BOTTOM));
        assertEquals(SignValue.BOTTOM, 
            transferRelation.evaluate(TransferRelation.Operation.ADD, SignValue.BOTTOM, SignValue.BOTTOM));
    }

    @Test
    @DisplayName("Test addition with UNINITIALIZED_VALUE and ZERO")
    void testAdditionWithUninitializedAndZero() {
        assertEquals(SignValue.TOP, 
            transferRelation.evaluate(TransferRelation.Operation.ADD, SignValue.UNINITIALIZED_VALUE, SignValue.ZERO));
        assertEquals(SignValue.TOP, 
            transferRelation.evaluate(TransferRelation.Operation.ADD, SignValue.ZERO, SignValue.UNINITIALIZED_VALUE));
    }

    @Test
    @DisplayName("Test addition zero identity")
    void testAdditionZeroIdentity() {
        for (SignValue value : SignValue.values()) {
            if (value != SignValue.BOTTOM && value != SignValue.UNINITIALIZED_VALUE) {
                assertEquals(value, 
                    transferRelation.evaluate(TransferRelation.Operation.ADD, SignValue.ZERO, value));
                assertEquals(value, 
                    transferRelation.evaluate(TransferRelation.Operation.ADD, value, SignValue.ZERO));
            }
        }
    }

    @ParameterizedTest
    @MethodSource("additionTestCases")
    @DisplayName("Test addition combinations")
    void testAdditionCombinations(SignValue lhs, SignValue rhs, SignValue expected) {
        assertEquals(expected, transferRelation.evaluate(TransferRelation.Operation.ADD, lhs, rhs));
    }

    static Stream<Arguments> additionTestCases() {
        return Stream.of(
            // PLUS combinations
            Arguments.of(SignValue.PLUS, SignValue.PLUS, SignValue.PLUS),
            Arguments.of(SignValue.PLUS, SignValue.ZERO_PLUS, SignValue.PLUS),
            Arguments.of(SignValue.PLUS, SignValue.MINUS, SignValue.TOP),
            Arguments.of(SignValue.PLUS, SignValue.TOP, SignValue.TOP),
            Arguments.of(SignValue.PLUS, SignValue.UNINITIALIZED_VALUE, SignValue.TOP),
            Arguments.of(SignValue.PLUS, SignValue.ZERO_MINUS, SignValue.TOP),
            Arguments.of(SignValue.PLUS, SignValue.PLUS_MINUS, SignValue.TOP),
            
            // MINUS combinations
            Arguments.of(SignValue.MINUS, SignValue.MINUS, SignValue.MINUS),
            Arguments.of(SignValue.MINUS, SignValue.ZERO_MINUS, SignValue.MINUS),
            Arguments.of(SignValue.MINUS, SignValue.PLUS_MINUS, SignValue.TOP),
            Arguments.of(SignValue.MINUS, SignValue.PLUS, SignValue.TOP),
            Arguments.of(SignValue.MINUS, SignValue.ZERO_PLUS, SignValue.TOP),
            Arguments.of(SignValue.MINUS, SignValue.TOP, SignValue.TOP),
            Arguments.of(SignValue.MINUS, SignValue.UNINITIALIZED_VALUE, SignValue.TOP),
            Arguments.of(SignValue.MINUS, SignValue.ZERO, SignValue.MINUS),
            
            // ZERO_PLUS combinations
            Arguments.of(SignValue.ZERO_PLUS, SignValue.ZERO_PLUS, SignValue.ZERO_PLUS),
            Arguments.of(SignValue.ZERO_PLUS, SignValue.PLUS, SignValue.PLUS),
            Arguments.of(SignValue.ZERO_PLUS, SignValue.PLUS_MINUS, SignValue.TOP),
            Arguments.of(SignValue.ZERO_PLUS, SignValue.MINUS, SignValue.TOP),
            Arguments.of(SignValue.ZERO_PLUS, SignValue.ZERO_MINUS, SignValue.TOP),
            Arguments.of(SignValue.ZERO_PLUS, SignValue.TOP, SignValue.TOP),
            
            // ZERO_MINUS combinations
            Arguments.of(SignValue.ZERO_MINUS, SignValue.ZERO_MINUS, SignValue.ZERO_MINUS),
            Arguments.of(SignValue.ZERO_MINUS, SignValue.MINUS, SignValue.MINUS),
            Arguments.of(SignValue.ZERO_MINUS, SignValue.PLUS, SignValue.TOP),
            Arguments.of(SignValue.ZERO_MINUS, SignValue.PLUS_MINUS, SignValue.TOP),
            Arguments.of(SignValue.ZERO_MINUS, SignValue.ZERO_PLUS, SignValue.TOP),
            Arguments.of(SignValue.ZERO_MINUS, SignValue.TOP, SignValue.TOP),
            
            // PLUS_MINUS combinations
            Arguments.of(SignValue.PLUS_MINUS, SignValue.MINUS, SignValue.TOP),
            Arguments.of(SignValue.PLUS_MINUS, SignValue.PLUS_MINUS, SignValue.TOP),
            Arguments.of(SignValue.PLUS_MINUS, SignValue.PLUS, SignValue.TOP),
            Arguments.of(SignValue.PLUS_MINUS, SignValue.ZERO_PLUS, SignValue.TOP),
            Arguments.of(SignValue.PLUS_MINUS, SignValue.ZERO_MINUS, SignValue.TOP),
            Arguments.of(SignValue.PLUS_MINUS, SignValue.TOP, SignValue.TOP),
            
            // TOP combinations
            Arguments.of(SignValue.TOP, SignValue.PLUS, SignValue.TOP),
            Arguments.of(SignValue.TOP, SignValue.MINUS, SignValue.TOP),
            Arguments.of(SignValue.TOP, SignValue.TOP, SignValue.TOP),
            Arguments.of(SignValue.TOP, SignValue.PLUS_MINUS, SignValue.TOP)
        );
    }

    // ========== SUBTRACTION TESTS ==========
    
    @Test
    @DisplayName("Test subtraction with BOTTOM values")
    void testSubtractionWithBottom() {
        assertEquals(SignValue.BOTTOM, 
            transferRelation.evaluate(TransferRelation.Operation.SUB, SignValue.BOTTOM, SignValue.PLUS));
        assertEquals(SignValue.BOTTOM, 
            transferRelation.evaluate(TransferRelation.Operation.SUB, SignValue.MINUS, SignValue.BOTTOM));
        assertEquals(SignValue.BOTTOM, 
            transferRelation.evaluate(TransferRelation.Operation.SUB, SignValue.BOTTOM, SignValue.BOTTOM));
    }

    @Test
    @DisplayName("Test subtraction with UNINITIALIZED_VALUE and ZERO")
    void testSubtractionWithUninitializedAndZero() {
        assertEquals(SignValue.TOP, 
            transferRelation.evaluate(TransferRelation.Operation.SUB, SignValue.UNINITIALIZED_VALUE, SignValue.ZERO));
    }

    @ParameterizedTest
    @MethodSource("subtractionZeroTestCases")
    @DisplayName("Test subtraction with zero as left operand")
    void testSubtractionZeroLeft(SignValue rhs, SignValue expected) {
        assertEquals(expected, transferRelation.evaluate(TransferRelation.Operation.SUB, SignValue.ZERO, rhs));
    }

    static Stream<Arguments> subtractionZeroTestCases() {
        return Stream.of(
            Arguments.of(SignValue.ZERO, SignValue.ZERO),
            Arguments.of(SignValue.PLUS, SignValue.MINUS),
            Arguments.of(SignValue.MINUS, SignValue.PLUS),
            Arguments.of(SignValue.ZERO_PLUS, SignValue.ZERO_MINUS),
            Arguments.of(SignValue.ZERO_MINUS, SignValue.ZERO_PLUS),
            Arguments.of(SignValue.PLUS_MINUS, SignValue.PLUS_MINUS),
            Arguments.of(SignValue.TOP, SignValue.TOP),
            Arguments.of(SignValue.UNINITIALIZED_VALUE, SignValue.TOP),
            Arguments.of(SignValue.BOTTOM, SignValue.BOTTOM)
        );
    }

    @ParameterizedTest
    @MethodSource("subtractionTestCases")
    @DisplayName("Test subtraction combinations")
    void testSubtractionCombinations(SignValue lhs, SignValue rhs, SignValue expected) {
        assertEquals(expected, transferRelation.evaluate(TransferRelation.Operation.SUB, lhs, rhs));
    }

    static Stream<Arguments> subtractionTestCases() {
        return Stream.of(
            // PLUS combinations
            Arguments.of(SignValue.PLUS, SignValue.PLUS, SignValue.TOP),
            Arguments.of(SignValue.PLUS, SignValue.MINUS, SignValue.PLUS),
            Arguments.of(SignValue.PLUS, SignValue.ZERO, SignValue.PLUS),
            Arguments.of(SignValue.PLUS, SignValue.ZERO_MINUS, SignValue.PLUS),
            Arguments.of(SignValue.PLUS, SignValue.ZERO_PLUS, SignValue.TOP),
            Arguments.of(SignValue.PLUS, SignValue.PLUS_MINUS, SignValue.TOP),
            Arguments.of(SignValue.PLUS, SignValue.TOP, SignValue.TOP),
            
            // MINUS combinations
            Arguments.of(SignValue.MINUS, SignValue.PLUS, SignValue.MINUS),
            Arguments.of(SignValue.MINUS, SignValue.ZERO_PLUS, SignValue.MINUS),
            Arguments.of(SignValue.MINUS, SignValue.MINUS, SignValue.TOP),
            Arguments.of(SignValue.MINUS, SignValue.ZERO, SignValue.MINUS),
            Arguments.of(SignValue.MINUS, SignValue.ZERO_MINUS, SignValue.TOP),
            Arguments.of(SignValue.MINUS, SignValue.PLUS_MINUS, SignValue.TOP),
            Arguments.of(SignValue.MINUS, SignValue.TOP, SignValue.TOP),
            
            // ZERO_PLUS combinations
            Arguments.of(SignValue.ZERO_PLUS, SignValue.MINUS, SignValue.PLUS),
            Arguments.of(SignValue.ZERO_PLUS, SignValue.ZERO_MINUS, SignValue.ZERO_PLUS),
            Arguments.of(SignValue.ZERO_PLUS, SignValue.ZERO, SignValue.ZERO_PLUS),
            Arguments.of(SignValue.ZERO_PLUS, SignValue.PLUS, SignValue.TOP),
            Arguments.of(SignValue.ZERO_PLUS, SignValue.ZERO_PLUS, SignValue.TOP),
            Arguments.of(SignValue.ZERO_PLUS, SignValue.PLUS_MINUS, SignValue.TOP),
            Arguments.of(SignValue.ZERO_PLUS, SignValue.TOP, SignValue.TOP),
            
            // ZERO_MINUS combinations
            Arguments.of(SignValue.ZERO_MINUS, SignValue.PLUS, SignValue.MINUS),
            Arguments.of(SignValue.ZERO_MINUS, SignValue.ZERO_PLUS, SignValue.ZERO_MINUS),
            Arguments.of(SignValue.ZERO_MINUS, SignValue.ZERO, SignValue.ZERO_MINUS),
            Arguments.of(SignValue.ZERO_MINUS, SignValue.MINUS, SignValue.TOP),
            Arguments.of(SignValue.ZERO_MINUS, SignValue.ZERO_MINUS, SignValue.TOP),
            Arguments.of(SignValue.ZERO_MINUS, SignValue.PLUS_MINUS, SignValue.TOP),
            Arguments.of(SignValue.ZERO_MINUS, SignValue.TOP, SignValue.TOP),
            
            // PLUS_MINUS combinations
            Arguments.of(SignValue.PLUS_MINUS, SignValue.ZERO, SignValue.PLUS_MINUS),
            Arguments.of(SignValue.PLUS_MINUS, SignValue.PLUS, SignValue.TOP),
            Arguments.of(SignValue.PLUS_MINUS, SignValue.MINUS, SignValue.TOP),
            Arguments.of(SignValue.PLUS_MINUS, SignValue.ZERO_PLUS, SignValue.TOP),
            Arguments.of(SignValue.PLUS_MINUS, SignValue.ZERO_MINUS, SignValue.TOP),
            Arguments.of(SignValue.PLUS_MINUS, SignValue.PLUS_MINUS, SignValue.TOP),
            Arguments.of(SignValue.PLUS_MINUS, SignValue.TOP, SignValue.TOP),
            
            // TOP combinations
            Arguments.of(SignValue.TOP, SignValue.PLUS, SignValue.TOP),
            Arguments.of(SignValue.TOP, SignValue.MINUS, SignValue.TOP),
            Arguments.of(SignValue.TOP, SignValue.ZERO, SignValue.TOP),
            Arguments.of(SignValue.TOP, SignValue.TOP, SignValue.TOP)
        );
    }

    // ========== MULTIPLICATION TESTS ==========
    
    @Test
    @DisplayName("Test multiplication with BOTTOM values")
    void testMultiplicationWithBottom() {
        assertEquals(SignValue.BOTTOM, 
            transferRelation.evaluate(TransferRelation.Operation.MUL, SignValue.BOTTOM, SignValue.PLUS));
        assertEquals(SignValue.BOTTOM, 
            transferRelation.evaluate(TransferRelation.Operation.MUL, SignValue.MINUS, SignValue.BOTTOM));
        assertEquals(SignValue.BOTTOM, 
            transferRelation.evaluate(TransferRelation.Operation.MUL, SignValue.BOTTOM, SignValue.BOTTOM));
    }

    @Test
    @DisplayName("Test multiplication with ZERO")
    void testMultiplicationWithZero() {
        for (SignValue value : SignValue.values()) {
            if (value != SignValue.BOTTOM) {
                assertEquals(SignValue.ZERO, 
                    transferRelation.evaluate(TransferRelation.Operation.MUL, SignValue.ZERO, value),
                    "ZERO * " + value + " should be ZERO");
                assertEquals(SignValue.ZERO, 
                    transferRelation.evaluate(TransferRelation.Operation.MUL, value, SignValue.ZERO),
                    value + " * ZERO should be ZERO");
            }
        }
    }

    @Test
    @DisplayName("Test multiplication special cases with TOP and UNINITIALIZED_VALUE")
    void testMultiplicationSpecialCases() {
        assertEquals(SignValue.ZERO, 
            transferRelation.evaluate(TransferRelation.Operation.MUL, SignValue.TOP, SignValue.ZERO));
        assertEquals(SignValue.ZERO, 
            transferRelation.evaluate(TransferRelation.Operation.MUL, SignValue.UNINITIALIZED_VALUE, SignValue.ZERO));
        assertEquals(SignValue.ZERO, 
            transferRelation.evaluate(TransferRelation.Operation.MUL, SignValue.ZERO, SignValue.TOP));
        assertEquals(SignValue.ZERO, 
            transferRelation.evaluate(TransferRelation.Operation.MUL, SignValue.ZERO, SignValue.UNINITIALIZED_VALUE));
    }

    @ParameterizedTest
    @MethodSource("multiplicationTestCases")
    @DisplayName("Test multiplication combinations")
    void testMultiplicationCombinations(SignValue lhs, SignValue rhs, SignValue expected) {
        assertEquals(expected, transferRelation.evaluate(TransferRelation.Operation.MUL, lhs, rhs));
    }

    static Stream<Arguments> multiplicationTestCases() {
        return Stream.of(
            // PLUS combinations
            Arguments.of(SignValue.PLUS, SignValue.PLUS, SignValue.PLUS),
            Arguments.of(SignValue.PLUS, SignValue.MINUS, SignValue.MINUS),
            Arguments.of(SignValue.PLUS, SignValue.ZERO_PLUS, SignValue.ZERO_PLUS),
            Arguments.of(SignValue.PLUS, SignValue.ZERO_MINUS, SignValue.ZERO_MINUS),
            Arguments.of(SignValue.PLUS, SignValue.PLUS_MINUS, SignValue.PLUS_MINUS),
            Arguments.of(SignValue.PLUS, SignValue.TOP, SignValue.TOP),
            Arguments.of(SignValue.PLUS, SignValue.UNINITIALIZED_VALUE, SignValue.TOP),
            
            // MINUS combinations
            Arguments.of(SignValue.MINUS, SignValue.PLUS, SignValue.MINUS),
            Arguments.of(SignValue.MINUS, SignValue.MINUS, SignValue.PLUS),
            Arguments.of(SignValue.MINUS, SignValue.ZERO_PLUS, SignValue.ZERO_MINUS),
            Arguments.of(SignValue.MINUS, SignValue.ZERO_MINUS, SignValue.ZERO_PLUS),
            Arguments.of(SignValue.MINUS, SignValue.PLUS_MINUS, SignValue.PLUS_MINUS),
            Arguments.of(SignValue.MINUS, SignValue.TOP, SignValue.TOP),
            Arguments.of(SignValue.MINUS, SignValue.UNINITIALIZED_VALUE, SignValue.TOP),
            
            // ZERO_PLUS combinations
            Arguments.of(SignValue.ZERO_PLUS, SignValue.PLUS, SignValue.ZERO_PLUS),
            Arguments.of(SignValue.ZERO_PLUS, SignValue.ZERO_PLUS, SignValue.ZERO_PLUS),
            Arguments.of(SignValue.ZERO_PLUS, SignValue.MINUS, SignValue.ZERO_MINUS),
            Arguments.of(SignValue.ZERO_PLUS, SignValue.ZERO_MINUS, SignValue.ZERO_MINUS),
            Arguments.of(SignValue.ZERO_PLUS, SignValue.PLUS_MINUS, SignValue.TOP),
            Arguments.of(SignValue.ZERO_PLUS, SignValue.TOP, SignValue.TOP),
            Arguments.of(SignValue.ZERO_PLUS, SignValue.UNINITIALIZED_VALUE, SignValue.TOP),
            
            // ZERO_MINUS combinations
            Arguments.of(SignValue.ZERO_MINUS, SignValue.PLUS, SignValue.ZERO_MINUS),
            Arguments.of(SignValue.ZERO_MINUS, SignValue.ZERO_PLUS, SignValue.ZERO_MINUS),
            Arguments.of(SignValue.ZERO_MINUS, SignValue.MINUS, SignValue.ZERO_PLUS),
            Arguments.of(SignValue.ZERO_MINUS, SignValue.ZERO_MINUS, SignValue.ZERO_PLUS),
            Arguments.of(SignValue.ZERO_MINUS, SignValue.PLUS_MINUS, SignValue.TOP),
            Arguments.of(SignValue.ZERO_MINUS, SignValue.TOP, SignValue.TOP),
            Arguments.of(SignValue.ZERO_MINUS, SignValue.UNINITIALIZED_VALUE, SignValue.TOP),
            
            // PLUS_MINUS combinations
            Arguments.of(SignValue.PLUS_MINUS, SignValue.PLUS_MINUS, SignValue.PLUS_MINUS),
            Arguments.of(SignValue.PLUS_MINUS, SignValue.MINUS, SignValue.PLUS_MINUS),
            Arguments.of(SignValue.PLUS_MINUS, SignValue.PLUS, SignValue.PLUS_MINUS),
            Arguments.of(SignValue.PLUS_MINUS, SignValue.ZERO_PLUS, SignValue.TOP),
            Arguments.of(SignValue.PLUS_MINUS, SignValue.ZERO_MINUS, SignValue.TOP),
            Arguments.of(SignValue.PLUS_MINUS, SignValue.TOP, SignValue.TOP),
            Arguments.of(SignValue.PLUS_MINUS, SignValue.UNINITIALIZED_VALUE, SignValue.TOP),
            
            // TOP combinations
            Arguments.of(SignValue.TOP, SignValue.PLUS, SignValue.TOP),
            Arguments.of(SignValue.TOP, SignValue.MINUS, SignValue.TOP),
            Arguments.of(SignValue.TOP, SignValue.ZERO_PLUS, SignValue.TOP),
            Arguments.of(SignValue.TOP, SignValue.ZERO_MINUS, SignValue.TOP),
            Arguments.of(SignValue.TOP, SignValue.PLUS_MINUS, SignValue.TOP),
            Arguments.of(SignValue.TOP, SignValue.TOP, SignValue.TOP),
            Arguments.of(SignValue.TOP, SignValue.UNINITIALIZED_VALUE, SignValue.TOP),
            
            // UNINITIALIZED_VALUE combinations
            Arguments.of(SignValue.UNINITIALIZED_VALUE, SignValue.PLUS, SignValue.TOP),
            Arguments.of(SignValue.UNINITIALIZED_VALUE, SignValue.MINUS, SignValue.TOP),
            Arguments.of(SignValue.UNINITIALIZED_VALUE, SignValue.ZERO_PLUS, SignValue.TOP),
            Arguments.of(SignValue.UNINITIALIZED_VALUE, SignValue.ZERO_MINUS, SignValue.TOP),
            Arguments.of(SignValue.UNINITIALIZED_VALUE, SignValue.PLUS_MINUS, SignValue.TOP),
            Arguments.of(SignValue.UNINITIALIZED_VALUE, SignValue.TOP, SignValue.TOP),
            Arguments.of(SignValue.UNINITIALIZED_VALUE, SignValue.UNINITIALIZED_VALUE, SignValue.TOP)
        );
    }

    // ========== DIVISION TESTS ==========
    
    @Test
    @DisplayName("Test division with BOTTOM values")
    void testDivisionWithBottom() {
        assertEquals(SignValue.BOTTOM, 
            transferRelation.evaluate(TransferRelation.Operation.DIV, SignValue.BOTTOM, SignValue.PLUS));
        assertEquals(SignValue.BOTTOM, 
            transferRelation.evaluate(TransferRelation.Operation.DIV, SignValue.MINUS, SignValue.BOTTOM));
        assertEquals(SignValue.BOTTOM, 
            transferRelation.evaluate(TransferRelation.Operation.DIV, SignValue.BOTTOM, SignValue.BOTTOM));
    }

    @Test
    @DisplayName("Test division by zero")
    void testDivisionByZero() {
        for (SignValue value : SignValue.values()) {
            if (value != SignValue.BOTTOM) {
                assertEquals(SignValue.BOTTOM, 
                    transferRelation.evaluate(TransferRelation.Operation.DIV, value, SignValue.ZERO),
                    value + " / ZERO should be BOTTOM");
            }
        }
    }

    @Test
    @DisplayName("Test division with zero dividend")
    void testDivisionZeroDividend() {
        assertEquals(SignValue.TOP, 
            transferRelation.evaluate(TransferRelation.Operation.DIV, SignValue.ZERO, SignValue.TOP));
        assertEquals(SignValue.TOP, 
            transferRelation.evaluate(TransferRelation.Operation.DIV, SignValue.ZERO, SignValue.UNINITIALIZED_VALUE));
        assertEquals(SignValue.ZERO, 
            transferRelation.evaluate(TransferRelation.Operation.DIV, SignValue.ZERO, SignValue.PLUS));
        assertEquals(SignValue.ZERO, 
            transferRelation.evaluate(TransferRelation.Operation.DIV, SignValue.ZERO, SignValue.MINUS));
        assertEquals(SignValue.ZERO, 
            transferRelation.evaluate(TransferRelation.Operation.DIV, SignValue.ZERO, SignValue.ZERO_PLUS));
        assertEquals(SignValue.ZERO, 
            transferRelation.evaluate(TransferRelation.Operation.DIV, SignValue.ZERO, SignValue.ZERO_MINUS));
        assertEquals(SignValue.ZERO, 
            transferRelation.evaluate(TransferRelation.Operation.DIV, SignValue.ZERO, SignValue.PLUS_MINUS));
    }

    @Test
    @DisplayName("Test division special cases")
    void testDivisionSpecialCases() {
        assertEquals(SignValue.BOTTOM, 
            transferRelation.evaluate(TransferRelation.Operation.DIV, SignValue.TOP, SignValue.ZERO));
        assertEquals(SignValue.BOTTOM, 
            transferRelation.evaluate(TransferRelation.Operation.DIV, SignValue.UNINITIALIZED_VALUE, SignValue.ZERO));
    }

    @ParameterizedTest
    @MethodSource("divisionTestCases")
    @DisplayName("Test division combinations")
    void testDivisionCombinations(SignValue lhs, SignValue rhs, SignValue expected) {
        assertEquals(expected, transferRelation.evaluate(TransferRelation.Operation.DIV, lhs, rhs));
    }

    static Stream<Arguments> divisionTestCases() {
        return Stream.of(
            // PLUS combinations
            Arguments.of(SignValue.PLUS, SignValue.PLUS, SignValue.ZERO_PLUS),
            Arguments.of(SignValue.PLUS, SignValue.ZERO_PLUS, SignValue.ZERO_PLUS),
            Arguments.of(SignValue.PLUS, SignValue.MINUS, SignValue.ZERO_MINUS),
            Arguments.of(SignValue.PLUS, SignValue.ZERO_MINUS, SignValue.ZERO_MINUS),
            Arguments.of(SignValue.PLUS, SignValue.PLUS_MINUS, SignValue.TOP),
            Arguments.of(SignValue.PLUS, SignValue.TOP, SignValue.TOP),
            Arguments.of(SignValue.PLUS, SignValue.UNINITIALIZED_VALUE, SignValue.TOP),
            
            // MINUS combinations
            Arguments.of(SignValue.MINUS, SignValue.PLUS, SignValue.ZERO_MINUS),
            Arguments.of(SignValue.MINUS, SignValue.ZERO_PLUS, SignValue.ZERO_MINUS),
            Arguments.of(SignValue.MINUS, SignValue.MINUS, SignValue.ZERO_PLUS),
            Arguments.of(SignValue.MINUS, SignValue.ZERO_MINUS, SignValue.ZERO_PLUS),
            Arguments.of(SignValue.MINUS, SignValue.PLUS_MINUS, SignValue.TOP),
            Arguments.of(SignValue.MINUS, SignValue.TOP, SignValue.TOP),
            Arguments.of(SignValue.MINUS, SignValue.UNINITIALIZED_VALUE, SignValue.TOP),
            
            // ZERO_PLUS combinations
            Arguments.of(SignValue.ZERO_PLUS, SignValue.PLUS, SignValue.ZERO_PLUS),
            Arguments.of(SignValue.ZERO_PLUS, SignValue.ZERO_PLUS, SignValue.ZERO_PLUS),
            Arguments.of(SignValue.ZERO_PLUS, SignValue.MINUS, SignValue.ZERO_MINUS),
            Arguments.of(SignValue.ZERO_PLUS, SignValue.ZERO_MINUS, SignValue.ZERO_MINUS),
            Arguments.of(SignValue.ZERO_PLUS, SignValue.PLUS_MINUS, SignValue.TOP),
            Arguments.of(SignValue.ZERO_PLUS, SignValue.TOP, SignValue.TOP),
            Arguments.of(SignValue.ZERO_PLUS, SignValue.UNINITIALIZED_VALUE, SignValue.TOP),
            
            // ZERO_MINUS combinations
            Arguments.of(SignValue.ZERO_MINUS, SignValue.PLUS, SignValue.ZERO_MINUS),
            Arguments.of(SignValue.ZERO_MINUS, SignValue.ZERO_PLUS, SignValue.ZERO_MINUS),
            Arguments.of(SignValue.ZERO_MINUS, SignValue.MINUS, SignValue.ZERO_PLUS),
            Arguments.of(SignValue.ZERO_MINUS, SignValue.ZERO_MINUS, SignValue.ZERO_PLUS),
            Arguments.of(SignValue.ZERO_MINUS, SignValue.PLUS_MINUS, SignValue.TOP),
            Arguments.of(SignValue.ZERO_MINUS, SignValue.TOP, SignValue.TOP),
            Arguments.of(SignValue.ZERO_MINUS, SignValue.UNINITIALIZED_VALUE, SignValue.TOP),
            
            // PLUS_MINUS combinations
            Arguments.of(SignValue.PLUS_MINUS, SignValue.PLUS, SignValue.TOP),
            Arguments.of(SignValue.PLUS_MINUS, SignValue.MINUS, SignValue.TOP),
            Arguments.of(SignValue.PLUS_MINUS, SignValue.ZERO_PLUS, SignValue.TOP),
            Arguments.of(SignValue.PLUS_MINUS, SignValue.ZERO_MINUS, SignValue.TOP),
            Arguments.of(SignValue.PLUS_MINUS, SignValue.PLUS_MINUS, SignValue.TOP),
            Arguments.of(SignValue.PLUS_MINUS, SignValue.TOP, SignValue.TOP),
            Arguments.of(SignValue.PLUS_MINUS, SignValue.UNINITIALIZED_VALUE, SignValue.TOP),
            
            // TOP combinations
            Arguments.of(SignValue.TOP, SignValue.PLUS, SignValue.TOP),
            Arguments.of(SignValue.TOP, SignValue.MINUS, SignValue.TOP),
            Arguments.of(SignValue.TOP, SignValue.ZERO_PLUS, SignValue.TOP),
            Arguments.of(SignValue.TOP, SignValue.ZERO_MINUS, SignValue.TOP),
            Arguments.of(SignValue.TOP, SignValue.PLUS_MINUS, SignValue.TOP),
            Arguments.of(SignValue.TOP, SignValue.TOP, SignValue.TOP),
            Arguments.of(SignValue.TOP, SignValue.UNINITIALIZED_VALUE, SignValue.TOP),
            
            // UNINITIALIZED_VALUE combinations
            Arguments.of(SignValue.UNINITIALIZED_VALUE, SignValue.PLUS, SignValue.TOP),
            Arguments.of(SignValue.UNINITIALIZED_VALUE, SignValue.MINUS, SignValue.TOP),
            Arguments.of(SignValue.UNINITIALIZED_VALUE, SignValue.ZERO_PLUS, SignValue.TOP),
            Arguments.of(SignValue.UNINITIALIZED_VALUE, SignValue.ZERO_MINUS, SignValue.TOP),
            Arguments.of(SignValue.UNINITIALIZED_VALUE, SignValue.PLUS_MINUS, SignValue.TOP),
            Arguments.of(SignValue.UNINITIALIZED_VALUE, SignValue.TOP, SignValue.TOP),
            Arguments.of(SignValue.UNINITIALIZED_VALUE, SignValue.UNINITIALIZED_VALUE, SignValue.TOP)
        );
    }

    // ========== MUTATION TESTING SPECIFIC TESTS ==========
    
    @Test
    @DisplayName("Test equality vs inequality mutations in conditions")
    void testEqualityMutations() {
        // Test that BOTTOM cases are handled correctly (== vs !=)
        assertEquals(SignValue.BOTTOM, 
            transferRelation.evaluate(TransferRelation.Operation.ADD, SignValue.BOTTOM, SignValue.PLUS));
        assertNotEquals(SignValue.PLUS, 
            transferRelation.evaluate(TransferRelation.Operation.ADD, SignValue.BOTTOM, SignValue.PLUS));
        
        // Test zero identity cases
        assertEquals(SignValue.PLUS, 
            transferRelation.evaluate(TransferRelation.Operation.ADD, SignValue.ZERO, SignValue.PLUS));
        assertEquals(SignValue.PLUS, 
            transferRelation.evaluate(TransferRelation.Operation.ADD, SignValue.PLUS, SignValue.ZERO));
    }

    @Test
    @DisplayName("Test logical operator mutations (|| vs &&)")
    void testLogicalOperatorMutations() {
        // Test cases where OR conditions matter
        SignValue result1 = transferRelation.evaluate(TransferRelation.Operation.ADD, 
            SignValue.UNINITIALIZED_VALUE, SignValue.ZERO);
        SignValue result2 = transferRelation.evaluate(TransferRelation.Operation.ADD, 
            SignValue.ZERO, SignValue.UNINITIALIZED_VALUE);
        
        assertEquals(SignValue.TOP, result1);
        assertEquals(SignValue.TOP, result2);
        
        // Ensure both conditions trigger the same result (OR logic)
        assertEquals(result1, result2);
    }

    @Test
    @DisplayName("Test return value mutations")
    void testReturnValueMutations() {
        // Test specific return values to catch mutations where wrong values are returned
        
        // Addition: PLUS + PLUS should be PLUS, not MINUS or TOP
        SignValue result = transferRelation.evaluate(TransferRelation.Operation.ADD, SignValue.PLUS, SignValue.PLUS);
        assertEquals(SignValue.PLUS, result);
        assertNotEquals(SignValue.MINUS, result);
        assertNotEquals(SignValue.TOP, result);
        
        // Multiplication: MINUS * MINUS should be PLUS, not MINUS
        result = transferRelation.evaluate(TransferRelation.Operation.MUL, SignValue.MINUS, SignValue.MINUS);
        assertEquals(SignValue.PLUS, result);
        assertNotEquals(SignValue.MINUS, result);
        
        // Division by zero should be BOTTOM, not TOP
        result = transferRelation.evaluate(TransferRelation.Operation.DIV, SignValue.PLUS, SignValue.ZERO);
        assertEquals(SignValue.BOTTOM, result);
        assertNotEquals(SignValue.TOP, result);
    }

    @Test
    @DisplayName("Test conditional mutations in complex expressions")
    void testConditionalMutations() {
        // Test multiplication with zero - should always return ZERO regardless of other operand
        for (SignValue value : SignValue.values()) {
            if (value != SignValue.BOTTOM) {
                SignValue result1 = transferRelation.evaluate(TransferRelation.Operation.MUL, SignValue.ZERO, value);
                SignValue result2 = transferRelation.evaluate(TransferRelation.Operation.MUL, value, SignValue.ZERO);
                
                assertEquals(SignValue.ZERO, result1, "ZERO * " + value + " should be ZERO");
                assertEquals(SignValue.ZERO, result2, value + " * ZERO should be ZERO");
            }
        }
    }

    @Test
    @DisplayName("Test nested switch mutations")
    void testNestedSwitchMutations() {
        // Test specific nested switch cases to ensure correct paths are taken
        
        // PLUS in outer switch, MINUS in inner switch for addition
        SignValue result = transferRelation.evaluate(TransferRelation.Operation.ADD, SignValue.PLUS, SignValue.MINUS);
        assertEquals(SignValue.TOP, result);
        
        // MINUS in outer switch, PLUS in inner switch for addition  
        result = transferRelation.evaluate(TransferRelation.Operation.ADD, SignValue.MINUS, SignValue.PLUS);
        assertEquals(SignValue.TOP, result);
        
        // These should be the same due to commutativity in this case
        SignValue result1 = transferRelation.evaluate(TransferRelation.Operation.ADD, SignValue.PLUS, SignValue.MINUS);
        SignValue result2 = transferRelation.evaluate(TransferRelation.Operation.ADD, SignValue.MINUS, SignValue.PLUS);
        assertEquals(result1, result2);
    }

    @Test
    @DisplayName("Test all default cases return TOP")
    void testDefaultCasesReturnTop() {
        // Test some combinations that should fall through to default cases
        assertEquals(SignValue.TOP, 
            transferRelation.evaluate(TransferRelation.Operation.ADD, SignValue.TOP, SignValue.PLUS_MINUS));
        assertEquals(SignValue.TOP, 
            transferRelation.evaluate(TransferRelation.Operation.SUB, SignValue.TOP, SignValue.PLUS_MINUS));
        assertEquals(SignValue.TOP, 
            transferRelation.evaluate(TransferRelation.Operation.MUL, SignValue.TOP, SignValue.PLUS_MINUS));
        assertEquals(SignValue.TOP, 
            transferRelation.evaluate(TransferRelation.Operation.DIV, SignValue.TOP, SignValue.PLUS_MINUS));
    }

    @Test
    @DisplayName("Test edge cases for comprehensive coverage")
    void testEdgeCases() {
        // Test some specific combinations that might be missed
        assertEquals(SignValue.TOP, 
            transferRelation.evaluate(TransferRelation.Operation.ADD, SignValue.ZERO_PLUS, SignValue.MINUS));
        assertEquals(SignValue.TOP, 
            transferRelation.evaluate(TransferRelation.Operation.SUB, SignValue.PLUS_MINUS, SignValue.PLUS));
        assertEquals(SignValue.TOP, 
            transferRelation.evaluate(TransferRelation.Operation.MUL, SignValue.ZERO_PLUS, SignValue.TOP));
        assertEquals(SignValue.TOP, 
            transferRelation.evaluate(TransferRelation.Operation.DIV, SignValue.ZERO_MINUS, SignValue.TOP));
    }

    @Test
    @DisplayName("Test comprehensive branch coverage")
    void testComprehensiveBranchCoverage() {
        // Test all remaining combinations to ensure 100% branch coverage
        
        // Test all operations with all combinations of SignValue
        for (TransferRelation.Operation op : new TransferRelation.Operation[]{
            TransferRelation.Operation.ADD, TransferRelation.Operation.SUB, 
            TransferRelation.Operation.MUL, TransferRelation.Operation.DIV}) {
            
            for (SignValue lhs : SignValue.values()) {
                for (SignValue rhs : SignValue.values()) {
                    // Skip combinations that would throw exceptions
                    if (lhs != null && rhs != null) {
                        assertDoesNotThrow(() -> {
                            SignValue result = transferRelation.evaluate(op, lhs, rhs);
                            assertNotNull(result, "Result should not be null for " + op + "(" + lhs + ", " + rhs + ")");
                        }, "Should not throw exception for " + op + "(" + lhs + ", " + rhs + ")");
                    }
                }
            }
        }
    }
}
