package de.uni_passau.fim.se2.sa.sign.interpretation;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.EnumSource;
import org.junit.jupiter.params.provider.CsvSource;
import static org.junit.jupiter.api.Assertions.*;

import java.util.stream.Stream;

/**
 * Comprehensive test suite for SignValue to achieve 100% line, branch, and mutation coverage.
 */
class SignValueTest {

    // ========== BASIC ENUM TESTS ==========

    @Test
    @DisplayName("Test enum values exist and are in correct order")
    void testEnumValues() {
        SignValue[] values = SignValue.values();
        assertEquals(9, values.length, "SignValue should have 9 enum values");
        
        // Test the ordinal values to ensure correct order
        assertEquals(0, SignValue.BOTTOM.ordinal());
        assertEquals(1, SignValue.MINUS.ordinal());
        assertEquals(2, SignValue.ZERO.ordinal());
        assertEquals(3, SignValue.ZERO_MINUS.ordinal());
        assertEquals(4, SignValue.PLUS.ordinal());
        assertEquals(5, SignValue.PLUS_MINUS.ordinal());
        assertEquals(6, SignValue.ZERO_PLUS.ordinal());
        assertEquals(7, SignValue.TOP.ordinal());
        assertEquals(8, SignValue.UNINITIALIZED_VALUE.ordinal());
    }

    @ParameterizedTest
    @EnumSource(SignValue.class)
    @DisplayName("Test getSize() always returns 1")
    void testGetSize(SignValue value) {
        assertEquals(1, value.getSize(), "getSize() should always return 1");
    }

    @Test
    @DisplayName("Test toString() returns correct string representations")
    void testToString() {
        assertEquals("⊥", SignValue.BOTTOM.toString());
        assertEquals("{–}", SignValue.MINUS.toString());
        assertEquals("{0}", SignValue.ZERO.toString());
        assertEquals("{0,–}", SignValue.ZERO_MINUS.toString());
        assertEquals("{+}", SignValue.PLUS.toString());
        assertEquals("{+,–}", SignValue.PLUS_MINUS.toString());
        assertEquals("{0,+}", SignValue.ZERO_PLUS.toString());
        assertEquals("⊤", SignValue.TOP.toString());
        assertEquals("∅", SignValue.UNINITIALIZED_VALUE.toString());
    }

    // ========== JOIN METHOD TESTS ==========

    @Test
    @DisplayName("Test join with UNINITIALIZED_VALUE throws exception")
    void testJoinWithUninitializedThrowsException() {
        // Test both sides of the precondition
        IllegalStateException ex1 = assertThrows(IllegalStateException.class, () -> 
            SignValue.UNINITIALIZED_VALUE.join(SignValue.PLUS));
        assertTrue(ex1.getMessage().contains("Dummy shall not be used as a value"));
        
        IllegalStateException ex2 = assertThrows(IllegalStateException.class, () -> 
            SignValue.PLUS.join(SignValue.UNINITIALIZED_VALUE));
        assertTrue(ex2.getMessage().contains("Dummy shall not be used as a value"));
    }

    @Test
    @DisplayName("Test join with BOTTOM (identity element)")
    void testJoinWithBottom() {
        // BOTTOM is the identity element for join
        for (SignValue value : SignValue.values()) {
            if (value != SignValue.UNINITIALIZED_VALUE) {
                assertEquals(value, SignValue.BOTTOM.join(value), "BOTTOM.join(" + value + ") should be " + value);
                assertEquals(value, value.join(SignValue.BOTTOM), value + ".join(BOTTOM) should be " + value);
            }
        }
    }

    @ParameterizedTest
    @MethodSource("joinTestCases")
    @DisplayName("Test join with all combinations")
    void testJoinCombinations(SignValue a, SignValue b, SignValue expected) {
        assertEquals(expected, a.join(b), a + ".join(" + b + ") should be " + expected);
        
        // Join should be commutative
        assertEquals(expected, b.join(a), b + ".join(" + a + ") should be " + expected);
    }

    static Stream<Arguments> joinTestCases() {
        return Stream.of(
            // Self joins (idempotence)
            Arguments.of(SignValue.MINUS, SignValue.MINUS, SignValue.MINUS),
            Arguments.of(SignValue.ZERO, SignValue.ZERO, SignValue.ZERO),
            Arguments.of(SignValue.PLUS, SignValue.PLUS, SignValue.PLUS),
            Arguments.of(SignValue.ZERO_MINUS, SignValue.ZERO_MINUS, SignValue.ZERO_MINUS),
            Arguments.of(SignValue.ZERO_PLUS, SignValue.ZERO_PLUS, SignValue.ZERO_PLUS),
            Arguments.of(SignValue.PLUS_MINUS, SignValue.PLUS_MINUS, SignValue.PLUS_MINUS),
            Arguments.of(SignValue.TOP, SignValue.TOP, SignValue.TOP),
            
            // Basic combinations
            Arguments.of(SignValue.MINUS, SignValue.ZERO, SignValue.ZERO_MINUS),
            Arguments.of(SignValue.MINUS, SignValue.PLUS, SignValue.PLUS_MINUS),
            Arguments.of(SignValue.ZERO, SignValue.PLUS, SignValue.ZERO_PLUS),
            
            // More complex combinations
            Arguments.of(SignValue.MINUS, SignValue.ZERO_PLUS, SignValue.TOP),
            Arguments.of(SignValue.PLUS, SignValue.ZERO_MINUS, SignValue.TOP),
            Arguments.of(SignValue.ZERO_MINUS, SignValue.ZERO_PLUS, SignValue.TOP),
            Arguments.of(SignValue.PLUS_MINUS, SignValue.ZERO, SignValue.TOP),
            Arguments.of(SignValue.PLUS_MINUS, SignValue.ZERO_PLUS, SignValue.TOP),
            Arguments.of(SignValue.PLUS_MINUS, SignValue.ZERO_MINUS, SignValue.TOP)
        );
    }

    @Test
    @DisplayName("Test join with TOP")
    void testJoinWithTop() {
        // Joining with TOP should always result in TOP
        for (SignValue value : SignValue.values()) {
            if (value != SignValue.UNINITIALIZED_VALUE && value != SignValue.BOTTOM) {
                assertEquals(SignValue.TOP, SignValue.TOP.join(value), "TOP.join(" + value + ") should be TOP");
                assertEquals(SignValue.TOP, value.join(SignValue.TOP), value + ".join(TOP) should be TOP");
            }
        }
    }

    @Test
    @DisplayName("Test join bitwise OR implementation")
    void testJoinBitwiseImplementation() {
        // Test specific cases to ensure the bitwise OR implementation works correctly
        assertEquals(SignValue.ZERO_MINUS, SignValue.ZERO.join(SignValue.MINUS));
        assertEquals(SignValue.ZERO_PLUS, SignValue.ZERO.join(SignValue.PLUS));
        assertEquals(SignValue.PLUS_MINUS, SignValue.PLUS.join(SignValue.MINUS));
        assertEquals(SignValue.TOP, SignValue.ZERO_PLUS.join(SignValue.MINUS));
    }

    // ========== IS_LESS_OR_EQUAL METHOD TESTS ==========

    @Test
    @DisplayName("Test isLessOrEqual with UNINITIALIZED_VALUE throws exception")
    void testIsLessOrEqualWithUninitializedThrowsException() {
        // Test both sides of the precondition
        IllegalStateException ex1 = assertThrows(IllegalStateException.class, () -> 
            SignValue.UNINITIALIZED_VALUE.isLessOrEqual(SignValue.PLUS));
        assertTrue(ex1.getMessage().contains("Dummy shall not be used as a value"));
        
        IllegalStateException ex2 = assertThrows(IllegalStateException.class, () -> 
            SignValue.PLUS.isLessOrEqual(SignValue.UNINITIALIZED_VALUE));
        assertTrue(ex2.getMessage().contains("Dummy shall not be used as a value"));
    }

    @Test
    @DisplayName("Test isLessOrEqual with BOTTOM")
    void testIsLessOrEqualWithBottom() {
        // BOTTOM is less than or equal to everything
        for (SignValue value : SignValue.values()) {
            if (value != SignValue.UNINITIALIZED_VALUE) {
                assertTrue(SignValue.BOTTOM.isLessOrEqual(value), 
                    "BOTTOM should be less than or equal to " + value);
            }
        }
        
        // Nothing except BOTTOM is less than or equal to BOTTOM
        for (SignValue value : SignValue.values()) {
            if (value != SignValue.UNINITIALIZED_VALUE && value != SignValue.BOTTOM) {
                assertFalse(value.isLessOrEqual(SignValue.BOTTOM), 
                    value + " should not be less than or equal to BOTTOM");
            }
        }
        
        // BOTTOM is less than or equal to itself
        assertTrue(SignValue.BOTTOM.isLessOrEqual(SignValue.BOTTOM), 
            "BOTTOM should be less than or equal to itself");
    }

    @ParameterizedTest
    @MethodSource("isLessOrEqualTestCases")
    @DisplayName("Test isLessOrEqual with all combinations")
    void testIsLessOrEqualCombinations(SignValue a, SignValue b, boolean expected) {
        assertEquals(expected, a.isLessOrEqual(b), 
            a + ".isLessOrEqual(" + b + ") should be " + expected);
    }

    static Stream<Arguments> isLessOrEqualTestCases() {
        return Stream.of(
            // Reflexivity (every value is less than or equal to itself)
            Arguments.of(SignValue.MINUS, SignValue.MINUS, true),
            Arguments.of(SignValue.ZERO, SignValue.ZERO, true),
            Arguments.of(SignValue.PLUS, SignValue.PLUS, true),
            Arguments.of(SignValue.ZERO_MINUS, SignValue.ZERO_MINUS, true),
            Arguments.of(SignValue.ZERO_PLUS, SignValue.ZERO_PLUS, true),
            Arguments.of(SignValue.PLUS_MINUS, SignValue.PLUS_MINUS, true),
            Arguments.of(SignValue.TOP, SignValue.TOP, true),
            
            // Basic lattice relationships
            Arguments.of(SignValue.MINUS, SignValue.ZERO_MINUS, true),
            Arguments.of(SignValue.ZERO, SignValue.ZERO_MINUS, true),
            Arguments.of(SignValue.MINUS, SignValue.PLUS_MINUS, true),
            Arguments.of(SignValue.PLUS, SignValue.PLUS_MINUS, true),
            Arguments.of(SignValue.ZERO, SignValue.ZERO_PLUS, true),
            Arguments.of(SignValue.PLUS, SignValue.ZERO_PLUS, true),
            
            // Relationships with TOP
            Arguments.of(SignValue.MINUS, SignValue.TOP, true),
            Arguments.of(SignValue.ZERO, SignValue.TOP, true),
            Arguments.of(SignValue.PLUS, SignValue.TOP, true),
            Arguments.of(SignValue.ZERO_MINUS, SignValue.TOP, true),
            Arguments.of(SignValue.ZERO_PLUS, SignValue.TOP, true),
            Arguments.of(SignValue.PLUS_MINUS, SignValue.TOP, true),
            
            // False cases
            Arguments.of(SignValue.MINUS, SignValue.ZERO, false),
            Arguments.of(SignValue.MINUS, SignValue.PLUS, false),
            Arguments.of(SignValue.MINUS, SignValue.ZERO_PLUS, false),
            Arguments.of(SignValue.ZERO, SignValue.MINUS, false),
            Arguments.of(SignValue.ZERO, SignValue.PLUS, false),
            Arguments.of(SignValue.ZERO, SignValue.PLUS_MINUS, false),
            Arguments.of(SignValue.PLUS, SignValue.MINUS, false),
            Arguments.of(SignValue.PLUS, SignValue.ZERO, false),
            Arguments.of(SignValue.PLUS, SignValue.ZERO_MINUS, false),
            Arguments.of(SignValue.TOP, SignValue.MINUS, false),
            Arguments.of(SignValue.TOP, SignValue.ZERO, false),
            Arguments.of(SignValue.TOP, SignValue.PLUS, false),
            Arguments.of(SignValue.TOP, SignValue.ZERO_MINUS, false),
            Arguments.of(SignValue.TOP, SignValue.ZERO_PLUS, false),
            Arguments.of(SignValue.TOP, SignValue.PLUS_MINUS, false)
        );
    }

    @Test
    @DisplayName("Test isLessOrEqual bitwise implementation")
    void testIsLessOrEqualBitwiseImplementation() {
        // Test specific cases to ensure the bitwise implementation works correctly
        assertTrue(SignValue.MINUS.isLessOrEqual(SignValue.ZERO_MINUS));
        assertTrue(SignValue.ZERO.isLessOrEqual(SignValue.ZERO_PLUS));
        assertTrue(SignValue.PLUS.isLessOrEqual(SignValue.PLUS_MINUS));
        
        // Test that (a | b) == b implies a <= b
        for (SignValue a : SignValue.values()) {
            for (SignValue b : SignValue.values()) {
                if (a != SignValue.UNINITIALIZED_VALUE && b != SignValue.UNINITIALIZED_VALUE) {
                    int aOrd = a.ordinal();
                    int bOrd = b.ordinal();
                    boolean bitwiseResult = (aOrd | bOrd) == bOrd;
                    
                    if (a == SignValue.BOTTOM) {
                        assertTrue(a.isLessOrEqual(b));
                    } else if (b == SignValue.BOTTOM) {
                        assertEquals(a == SignValue.BOTTOM, a.isLessOrEqual(b));
                    } else {
                        assertEquals(bitwiseResult, a.isLessOrEqual(b),
                            "Bitwise check for " + a + " <= " + b + " should match isLessOrEqual result");
                    }
                }
            }
        }
    }

    // ========== STATIC HELPER METHOD TESTS ==========

    @ParameterizedTest
    @EnumSource(SignValue.class)
    @DisplayName("Test isZero method")
    void testIsZero(SignValue value) {
        assertEquals(value == SignValue.ZERO, SignValue.isZero(value),
            "isZero(" + value + ") should be " + (value == SignValue.ZERO));
    }

    @ParameterizedTest
    @EnumSource(SignValue.class)
    @DisplayName("Test isMaybeZero method")
    void testIsMaybeZero(SignValue value) {
        boolean expected = value == SignValue.ZERO || value == SignValue.ZERO_MINUS || 
                          value == SignValue.ZERO_PLUS || value == SignValue.TOP;
        assertEquals(expected, SignValue.isMaybeZero(value),
            "isMaybeZero(" + value + ") should be " + expected);
    }

    @ParameterizedTest
    @EnumSource(SignValue.class)
    @DisplayName("Test isNegative method")
    void testIsNegative(SignValue value) {
        assertEquals(value == SignValue.MINUS, SignValue.isNegative(value),
            "isNegative(" + value + ") should be " + (value == SignValue.MINUS));
    }

    @ParameterizedTest
    @EnumSource(SignValue.class)
    @DisplayName("Test isMaybeNegative method")
    void testIsMaybeNegative(SignValue value) {
        boolean expected = value == SignValue.MINUS || value == SignValue.ZERO_MINUS || 
                          value == SignValue.PLUS_MINUS || value == SignValue.TOP;
        assertEquals(expected, SignValue.isMaybeNegative(value),
            "isMaybeNegative(" + value + ") should be " + expected);
    }

    // ========== MUTATION TESTING SPECIFIC TESTS ==========

    @Test
    @DisplayName("Test join method with mutation-specific cases")
    void testJoinMutationCases() {
        // Test for potential mutations in the join method
        
        // Test that BOTTOM is properly handled as identity element
        assertEquals(SignValue.MINUS, SignValue.BOTTOM.join(SignValue.MINUS));
        assertEquals(SignValue.MINUS, SignValue.MINUS.join(SignValue.BOTTOM));
        
        // Test that bitwise OR is used correctly
        assertEquals(SignValue.ZERO_MINUS, SignValue.ZERO.join(SignValue.MINUS));
        assertEquals(SignValue.ZERO_MINUS, SignValue.MINUS.join(SignValue.ZERO));
        
        // Test that the order of operations is correct
        SignValue result = SignValue.MINUS.join(SignValue.PLUS);
        assertEquals(SignValue.PLUS_MINUS, result);
        assertNotEquals(SignValue.ZERO_MINUS, result);
        assertNotEquals(SignValue.ZERO_PLUS, result);
    }

    @Test
    @DisplayName("Test isLessOrEqual method with mutation-specific cases")
    void testIsLessOrEqualMutationCases() {
        // Test for potential mutations in the isLessOrEqual method
        
        // Test that BOTTOM is properly handled
        assertTrue(SignValue.BOTTOM.isLessOrEqual(SignValue.MINUS));
        assertFalse(SignValue.MINUS.isLessOrEqual(SignValue.BOTTOM));
        
        // Test that the bitwise check is implemented correctly
        assertTrue(SignValue.MINUS.isLessOrEqual(SignValue.PLUS_MINUS));
        assertFalse(SignValue.PLUS_MINUS.isLessOrEqual(SignValue.MINUS));
        
        // Test boundary cases
        assertTrue(SignValue.BOTTOM.isLessOrEqual(SignValue.BOTTOM));
        assertTrue(SignValue.MINUS.isLessOrEqual(SignValue.MINUS));
        assertFalse(SignValue.TOP.isLessOrEqual(SignValue.PLUS_MINUS));
    }

    @Test
    @DisplayName("Test helper methods with mutation-specific cases")
    void testHelperMethodsMutationCases() {
        // Test for potential mutations in the helper methods
        
        // Test isZero with all values to catch == vs != mutations
        assertTrue(SignValue.isZero(SignValue.ZERO));
        assertFalse(SignValue.isZero(SignValue.PLUS));
        assertFalse(SignValue.isZero(SignValue.MINUS));
        assertFalse(SignValue.isZero(SignValue.ZERO_PLUS));
        assertFalse(SignValue.isZero(SignValue.ZERO_MINUS));
        assertFalse(SignValue.isZero(SignValue.PLUS_MINUS));
        assertFalse(SignValue.isZero(SignValue.TOP));
        assertFalse(SignValue.isZero(SignValue.BOTTOM));
        assertFalse(SignValue.isZero(SignValue.UNINITIALIZED_VALUE));
        
        // Test isMaybeZero with boundary cases to catch || vs && mutations
        assertTrue(SignValue.isMaybeZero(SignValue.ZERO));
        assertTrue(SignValue.isMaybeZero(SignValue.ZERO_PLUS));
        assertTrue(SignValue.isMaybeZero(SignValue.ZERO_MINUS));
        assertTrue(SignValue.isMaybeZero(SignValue.TOP));
        assertFalse(SignValue.isMaybeZero(SignValue.PLUS));
        assertFalse(SignValue.isMaybeZero(SignValue.MINUS));
        assertFalse(SignValue.isMaybeZero(SignValue.PLUS_MINUS));
        assertFalse(SignValue.isMaybeZero(SignValue.BOTTOM));
        assertFalse(SignValue.isMaybeZero(SignValue.UNINITIALIZED_VALUE));
        
        // Similar tests for isNegative and isMaybeNegative
        assertTrue(SignValue.isNegative(SignValue.MINUS));
        assertFalse(SignValue.isNegative(SignValue.ZERO_MINUS));
        
        assertTrue(SignValue.isMaybeNegative(SignValue.MINUS));
        assertTrue(SignValue.isMaybeNegative(SignValue.ZERO_MINUS));
        assertTrue(SignValue.isMaybeNegative(SignValue.PLUS_MINUS));
        assertTrue(SignValue.isMaybeNegative(SignValue.TOP));
        assertFalse(SignValue.isMaybeNegative(SignValue.PLUS));
        assertFalse(SignValue.isMaybeNegative(SignValue.ZERO));
        assertFalse(SignValue.isMaybeNegative(SignValue.ZERO_PLUS));
        assertFalse(SignValue.isMaybeNegative(SignValue.BOTTOM));
        assertFalse(SignValue.isMaybeNegative(SignValue.UNINITIALIZED_VALUE));
    }

    @Test
    @DisplayName("Test comprehensive combinations for join")
    void testComprehensiveJoinCombinations() {
        // Test all combinations of join to ensure 100% branch coverage
        for (SignValue a : SignValue.values()) {
            for (SignValue b : SignValue.values()) {
                if (a != SignValue.UNINITIALIZED_VALUE && b != SignValue.UNINITIALIZED_VALUE) {
                    // Just make sure it doesn't throw an exception
                    assertDoesNotThrow(() -> a.join(b));
                }
            }
        }
    }

    @Test
    @DisplayName("Test comprehensive combinations for isLessOrEqual")
    void testComprehensiveIsLessOrEqualCombinations() {
        // Test all combinations of isLessOrEqual to ensure 100% branch coverage
        for (SignValue a : SignValue.values()) {
            for (SignValue b : SignValue.values()) {
                if (a != SignValue.UNINITIALIZED_VALUE && b != SignValue.UNINITIALIZED_VALUE) {
                    // Just make sure it doesn't throw an exception
                    assertDoesNotThrow(() -> a.isLessOrEqual(b));
                }
            }
        }
    }
}
