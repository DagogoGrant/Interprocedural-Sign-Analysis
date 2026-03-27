package de.uni_passau.fim.se2.sa.sign.interpretation;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.Mockito;
import org.objectweb.asm.Opcodes;
import org.objectweb.asm.Type;
import org.objectweb.asm.tree.AbstractInsnNode;
import org.objectweb.asm.tree.InsnNode;
import org.objectweb.asm.tree.IntInsnNode;
import org.objectweb.asm.tree.LdcInsnNode;
import org.objectweb.asm.tree.VarInsnNode;
import org.objectweb.asm.tree.IincInsnNode;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

/**
 * Comprehensive test suite for SignInterpreter to achieve 100% line, branch, and mutation coverage.
 */
class SignInterpreterTest implements Opcodes {

    private SignInterpreter interpreter;

    @BeforeEach
    void setUp() {
        interpreter = new SignInterpreter();
    }

    // ========== CONSTRUCTOR TESTS ==========

    @Test
    @DisplayName("Test default constructor")
    void testDefaultConstructor() {
        assertNotNull(interpreter);
    }

    @Test
    @DisplayName("Test constructor with API version")
    void testConstructorWithApiVersion() {
        SignInterpreter interpreter = new SignInterpreter(ASM9);
        assertNotNull(interpreter);
    }

    @Test
    @DisplayName("Test constructor throws exception for subclass")
    void testConstructorThrowsExceptionForSubclass() {
        class SubclassInterpreter extends SignInterpreter {
            public SubclassInterpreter() {
                super(ASM9);
            }
        }

        assertThrows(IllegalStateException.class, SubclassInterpreter::new);
    }

    // ========== NEW VALUE TESTS ==========

    @Test
    @DisplayName("Test newValue with null type")
    void testNewValueWithNullType() {
        assertEquals(SignValue.UNINITIALIZED_VALUE, interpreter.newValue(null));
    }

    @Test
    @DisplayName("Test newValue with void type")
    void testNewValueWithVoidType() {
        assertNull(interpreter.newValue(Type.VOID_TYPE));
    }

    @Test
    @DisplayName("Test newValue with non-null, non-void type")
    void testNewValueWithNonNullNonVoidType() {
        assertEquals(SignValue.TOP, interpreter.newValue(Type.INT_TYPE));
        assertEquals(SignValue.TOP, interpreter.newValue(Type.BOOLEAN_TYPE));
        assertEquals(SignValue.TOP, interpreter.newValue(Type.getObjectType("java/lang/String")));
    }

    // ========== NEW OPERATION TESTS ==========

    @Test
    @DisplayName("Test newOperation with ICONST_M1")
    void testNewOperationWithICONST_M1() {
        InsnNode insnNode = new InsnNode(ICONST_M1);
        assertEquals(SignValue.MINUS, interpreter.newOperation(insnNode));
    }

    @Test
    @DisplayName("Test newOperation with ICONST_0")
    void testNewOperationWithICONST_0() {
        InsnNode insnNode = new InsnNode(ICONST_0);
        assertEquals(SignValue.ZERO, interpreter.newOperation(insnNode));
    }

    @ParameterizedTest
    @ValueSource(ints = {ICONST_1, ICONST_2, ICONST_3, ICONST_4, ICONST_5})
    @DisplayName("Test newOperation with ICONST_1 to ICONST_5")
    void testNewOperationWithICONST_1to5(int opcode) {
        InsnNode insnNode = new InsnNode(opcode);
        assertEquals(SignValue.PLUS, interpreter.newOperation(insnNode));
    }

    @ParameterizedTest
    @ValueSource(ints = {BIPUSH, SIPUSH})
    @DisplayName("Test newOperation with BIPUSH and SIPUSH")
    void testNewOperationWithBIPUSHandSIPUSH(int opcode) {
        IntInsnNode insnNode = new IntInsnNode(opcode, 42);
        assertEquals(SignValue.TOP, interpreter.newOperation(insnNode));
    }

    @Test
    @DisplayName("Test newOperation with LDC for zero integer")
    void testNewOperationWithLDCForZeroInteger() {
        LdcInsnNode insnNode = new LdcInsnNode(0);
        assertEquals(SignValue.ZERO, interpreter.newOperation(insnNode));
    }

    @Test
    @DisplayName("Test newOperation with LDC for positive integer")
    void testNewOperationWithLDCForPositiveInteger() {
        LdcInsnNode insnNode = new LdcInsnNode(42);
        assertEquals(SignValue.PLUS, interpreter.newOperation(insnNode));
    }

    @Test
    @DisplayName("Test newOperation with LDC for negative integer")
    void testNewOperationWithLDCForNegativeInteger() {
        LdcInsnNode insnNode = new LdcInsnNode(-42);
        assertEquals(SignValue.MINUS, interpreter.newOperation(insnNode));
    }

    @Test
    @DisplayName("Test newOperation with LDC for non-integer")
    void testNewOperationWithLDCForNonInteger() {
        LdcInsnNode insnNode = new LdcInsnNode("string");
        assertEquals(SignValue.TOP, interpreter.newOperation(insnNode));
    }

    @Test
    @DisplayName("Test newOperation with default case")
    void testNewOperationWithDefaultCase() {
        InsnNode insnNode = new InsnNode(NOP);
        assertEquals(SignValue.TOP, interpreter.newOperation(insnNode));
    }

    // ========== COPY OPERATION TESTS ==========

    @Test
    @DisplayName("Test copyOperation returns the input value")
    void testCopyOperation() {
        InsnNode insnNode = new InsnNode(DUP);
        
        for (SignValue value : SignValue.values()) {
            assertEquals(value, interpreter.copyOperation(insnNode, value));
        }
    }

    // ========== UNARY OPERATION TESTS ==========

    @Test
    @DisplayName("Test unaryOperation with INEG for PLUS")
    void testUnaryOperationWithINEGForPLUS() {
        InsnNode insnNode = new InsnNode(INEG);
        assertEquals(SignValue.MINUS, interpreter.unaryOperation(insnNode, SignValue.PLUS));
    }

    @Test
    @DisplayName("Test unaryOperation with INEG for MINUS")
    void testUnaryOperationWithINEGForMINUS() {
        InsnNode insnNode = new InsnNode(INEG);
        assertEquals(SignValue.PLUS, interpreter.unaryOperation(insnNode, SignValue.MINUS));
    }

    @Test
    @DisplayName("Test unaryOperation with INEG for ZERO_PLUS")
    void testUnaryOperationWithINEGForZERO_PLUS() {
        InsnNode insnNode = new InsnNode(INEG);
        assertEquals(SignValue.ZERO_MINUS, interpreter.unaryOperation(insnNode, SignValue.ZERO_PLUS));
    }

    @Test
    @DisplayName("Test unaryOperation with INEG for ZERO_MINUS")
    void testUnaryOperationWithINEGForZERO_MINUS() {
        InsnNode insnNode = new InsnNode(INEG);
        assertEquals(SignValue.ZERO_PLUS, interpreter.unaryOperation(insnNode, SignValue.ZERO_MINUS));
    }

    @Test
    @DisplayName("Test unaryOperation with INEG for PLUS_MINUS")
    void testUnaryOperationWithINEGForPLUS_MINUS() {
        InsnNode insnNode = new InsnNode(INEG);
        assertEquals(SignValue.PLUS_MINUS, interpreter.unaryOperation(insnNode, SignValue.PLUS_MINUS));
    }

    @Test
    @DisplayName("Test unaryOperation with INEG for ZERO")
    void testUnaryOperationWithINEGForZERO() {
        InsnNode insnNode = new InsnNode(INEG);
        assertEquals(SignValue.ZERO, interpreter.unaryOperation(insnNode, SignValue.ZERO));
    }

    @Test
    @DisplayName("Test unaryOperation with INEG for TOP")
    void testUnaryOperationWithINEGForTOP() {
        InsnNode insnNode = new InsnNode(INEG);
        assertEquals(SignValue.TOP, interpreter.unaryOperation(insnNode, SignValue.TOP));
    }

    @Test
    @DisplayName("Test unaryOperation with INEG for BOTTOM")
    void testUnaryOperationWithINEGForBOTTOM() {
        InsnNode insnNode = new InsnNode(INEG);
        assertEquals(SignValue.BOTTOM, interpreter.unaryOperation(insnNode, SignValue.BOTTOM));
    }

    @Test
    @DisplayName("Test unaryOperation with INEG for UNINITIALIZED_VALUE")
    void testUnaryOperationWithINEGForUNINITIALIZED_VALUE() {
        InsnNode insnNode = new InsnNode(INEG);
        assertEquals(SignValue.UNINITIALIZED_VALUE, interpreter.unaryOperation(insnNode, SignValue.UNINITIALIZED_VALUE));
    }

    @Test
    @DisplayName("Test unaryOperation with IINC")
    void testUnaryOperationWithIINC() {
        IincInsnNode insnNode = new IincInsnNode(0, 1);
        assertEquals(SignValue.TOP, interpreter.unaryOperation(insnNode, SignValue.PLUS));
    }

    @Test
    @DisplayName("Test unaryOperation with default case")
    void testUnaryOperationWithDefaultCase() {
        InsnNode insnNode = new InsnNode(RETURN);
        
        for (SignValue value : SignValue.values()) {
            assertEquals(value, interpreter.unaryOperation(insnNode, value));
        }
    }

    // ========== BINARY OPERATION TESTS ==========

    // IADD tests
    @Test
    @DisplayName("Test binaryOperation with IADD for BOTTOM cases")
    void testBinaryOperationWithIADDForBOTTOMCases() {
        InsnNode insnNode = new InsnNode(IADD);
        assertEquals(SignValue.BOTTOM, interpreter.binaryOperation(insnNode, SignValue.BOTTOM, SignValue.PLUS));
        assertEquals(SignValue.BOTTOM, interpreter.binaryOperation(insnNode, SignValue.MINUS, SignValue.BOTTOM));
    }

    @Test
    @DisplayName("Test binaryOperation with IADD for UNINITIALIZED_VALUE and ZERO")
    void testBinaryOperationWithIADDForUNINITIALIZED_VALUEAndZERO() {
        InsnNode insnNode = new InsnNode(IADD);
        assertEquals(SignValue.TOP, interpreter.binaryOperation(insnNode, SignValue.UNINITIALIZED_VALUE, SignValue.ZERO));
        assertEquals(SignValue.TOP, interpreter.binaryOperation(insnNode, SignValue.ZERO, SignValue.UNINITIALIZED_VALUE));
    }

    @Test
    @DisplayName("Test binaryOperation with IADD for ZERO_PLUS and ZERO_PLUS")
    void testBinaryOperationWithIADDForZERO_PLUSAndZERO_PLUS() {
        InsnNode insnNode = new InsnNode(IADD);
        assertEquals(SignValue.ZERO_PLUS, interpreter.binaryOperation(insnNode, SignValue.ZERO_PLUS, SignValue.ZERO_PLUS));
    }

    @Test
    @DisplayName("Test binaryOperation with IADD for ZERO identity")
    void testBinaryOperationWithIADDForZEROIdentity() {
        InsnNode insnNode = new InsnNode(IADD);
        assertEquals(SignValue.PLUS, interpreter.binaryOperation(insnNode, SignValue.ZERO, SignValue.PLUS));
        assertEquals(SignValue.PLUS, interpreter.binaryOperation(insnNode, SignValue.PLUS, SignValue.ZERO));
        assertEquals(SignValue.MINUS, interpreter.binaryOperation(insnNode, SignValue.ZERO, SignValue.MINUS));
        assertEquals(SignValue.MINUS, interpreter.binaryOperation(insnNode, SignValue.MINUS, SignValue.ZERO));
    }

    @Test
    @DisplayName("Test binaryOperation with IADD for PLUS combinations")
    void testBinaryOperationWithIADDForPLUSCombinations() {
        InsnNode insnNode = new InsnNode(IADD);
        assertEquals(SignValue.PLUS, interpreter.binaryOperation(insnNode, SignValue.PLUS, SignValue.PLUS));
        assertEquals(SignValue.PLUS, interpreter.binaryOperation(insnNode, SignValue.PLUS, SignValue.ZERO_PLUS));
        assertEquals(SignValue.PLUS, interpreter.binaryOperation(insnNode, SignValue.ZERO_PLUS, SignValue.PLUS));
    }

    @Test
    @DisplayName("Test binaryOperation with IADD for MINUS combinations")
    void testBinaryOperationWithIADDForMINUSCombinations() {
        InsnNode insnNode = new InsnNode(IADD);
        assertEquals(SignValue.MINUS, interpreter.binaryOperation(insnNode, SignValue.MINUS, SignValue.MINUS));
        assertEquals(SignValue.MINUS, interpreter.binaryOperation(insnNode, SignValue.MINUS, SignValue.ZERO_MINUS));
        assertEquals(SignValue.MINUS, interpreter.binaryOperation(insnNode, SignValue.ZERO_MINUS, SignValue.MINUS));
        assertEquals(SignValue.ZERO_MINUS, interpreter.binaryOperation(insnNode, SignValue.ZERO_MINUS, SignValue.ZERO_MINUS));
    }

    @Test
    @DisplayName("Test binaryOperation with IADD for PLUS_MINUS combinations")
    void testBinaryOperationWithIADDForPLUS_MINUSCombinations() {
        InsnNode insnNode = new InsnNode(IADD);
        assertEquals(SignValue.TOP, interpreter.binaryOperation(insnNode, SignValue.MINUS, SignValue.PLUS_MINUS));
        assertEquals(SignValue.TOP, interpreter.binaryOperation(insnNode, SignValue.PLUS_MINUS, SignValue.MINUS));
        assertEquals(SignValue.TOP, interpreter.binaryOperation(insnNode, SignValue.PLUS_MINUS, SignValue.PLUS_MINUS));
    }

    @Test
    @DisplayName("Test binaryOperation with IADD for mixed combinations")
    void testBinaryOperationWithIADDForMixedCombinations() {
        InsnNode insnNode = new InsnNode(IADD);
        assertEquals(SignValue.TOP, interpreter.binaryOperation(insnNode, SignValue.MINUS, SignValue.PLUS));
        assertEquals(SignValue.TOP, interpreter.binaryOperation(insnNode, SignValue.MINUS, SignValue.ZERO_PLUS));
        assertEquals(SignValue.TOP, interpreter.binaryOperation(insnNode, SignValue.MINUS, SignValue.TOP));
        assertEquals(SignValue.TOP, interpreter.binaryOperation(insnNode, SignValue.MINUS, SignValue.UNINITIALIZED_VALUE));
        assertEquals(SignValue.TOP, interpreter.binaryOperation(insnNode, SignValue.ZERO_MINUS, SignValue.PLUS));
        assertEquals(SignValue.TOP, interpreter.binaryOperation(insnNode, SignValue.ZERO_PLUS, SignValue.PLUS_MINUS));
        assertEquals(SignValue.TOP, interpreter.binaryOperation(insnNode, SignValue.ZERO_MINUS, SignValue.PLUS_MINUS));
        assertEquals(SignValue.TOP, interpreter.binaryOperation(insnNode, SignValue.ZERO_MINUS, SignValue.ZERO_PLUS));
        assertEquals(SignValue.TOP, interpreter.binaryOperation(insnNode, SignValue.PLUS_MINUS, SignValue.PLUS));
    }

    // ISUB tests
    @Test
    @DisplayName("Test binaryOperation with ISUB for BOTTOM cases")
    void testBinaryOperationWithISUBForBOTTOMCases() {
        InsnNode insnNode = new InsnNode(ISUB);
        assertEquals(SignValue.BOTTOM, interpreter.binaryOperation(insnNode, SignValue.BOTTOM, SignValue.PLUS));
        assertEquals(SignValue.BOTTOM, interpreter.binaryOperation(insnNode, SignValue.MINUS, SignValue.BOTTOM));
    }

    @Test
    @DisplayName("Test binaryOperation with ISUB for UNINITIALIZED_VALUE and ZERO")
    void testBinaryOperationWithISUBForUNINITIALIZED_VALUEAndZERO() {
        InsnNode insnNode = new InsnNode(ISUB);
        assertEquals(SignValue.TOP, interpreter.binaryOperation(insnNode, SignValue.UNINITIALIZED_VALUE, SignValue.ZERO));
    }

    @Test
    @DisplayName("Test binaryOperation with ISUB for PLUS_MINUS and ZERO")
    void testBinaryOperationWithISUBForPLUS_MINUSAndZERO() {
        InsnNode insnNode = new InsnNode(ISUB);
        assertEquals(SignValue.PLUS_MINUS, interpreter.binaryOperation(insnNode, SignValue.PLUS_MINUS, SignValue.ZERO));
    }

    @Test
    @DisplayName("Test binaryOperation with ISUB for ZERO as LHS")
    void testBinaryOperationWithISUBForZEROAsLHS() {
        InsnNode insnNode = new InsnNode(ISUB);
        assertEquals(SignValue.ZERO_MINUS, interpreter.binaryOperation(insnNode, SignValue.ZERO, SignValue.ZERO_PLUS));
        assertEquals(SignValue.ZERO_PLUS, interpreter.binaryOperation(insnNode, SignValue.ZERO, SignValue.ZERO_MINUS));
        assertEquals(SignValue.PLUS_MINUS, interpreter.binaryOperation(insnNode, SignValue.ZERO, SignValue.PLUS_MINUS));
        assertEquals(SignValue.TOP, interpreter.binaryOperation(insnNode, SignValue.ZERO, SignValue.UNINITIALIZED_VALUE));
        assertEquals(SignValue.TOP, interpreter.binaryOperation(insnNode, SignValue.ZERO, SignValue.TOP));
        assertEquals(SignValue.ZERO, interpreter.binaryOperation(insnNode, SignValue.ZERO, SignValue.ZERO));
        assertEquals(SignValue.MINUS, interpreter.binaryOperation(insnNode, SignValue.ZERO, SignValue.PLUS));
        assertEquals(SignValue.PLUS, interpreter.binaryOperation(insnNode, SignValue.ZERO, SignValue.MINUS));
    }

    @Test
    @DisplayName("Test binaryOperation with ISUB for MINUS as LHS")
    void testBinaryOperationWithISUBForMINUSAsLHS() {
        InsnNode insnNode = new InsnNode(ISUB);
        assertEquals(SignValue.MINUS, interpreter.binaryOperation(insnNode, SignValue.MINUS, SignValue.PLUS));
        assertEquals(SignValue.MINUS, interpreter.binaryOperation(insnNode, SignValue.MINUS, SignValue.ZERO_PLUS));
        assertEquals(SignValue.TOP, interpreter.binaryOperation(insnNode, SignValue.MINUS, SignValue.MINUS));
        assertEquals(SignValue.MINUS, interpreter.binaryOperation(insnNode, SignValue.MINUS, SignValue.ZERO));
    }

    @Test
    @DisplayName("Test binaryOperation with ISUB for ZERO_PLUS as LHS")
    void testBinaryOperationWithISUBForZERO_PLUSAsLHS() {
        InsnNode insnNode = new InsnNode(ISUB);
        assertEquals(SignValue.PLUS, interpreter.binaryOperation(insnNode, SignValue.ZERO_PLUS, SignValue.MINUS));
        assertEquals(SignValue.ZERO_PLUS, interpreter.binaryOperation(insnNode, SignValue.ZERO_PLUS, SignValue.ZERO_MINUS));
        assertEquals(SignValue.ZERO_PLUS, interpreter.binaryOperation(insnNode, SignValue.ZERO_PLUS, SignValue.ZERO));
    }

    @Test
    @DisplayName("Test binaryOperation with ISUB for ZERO_MINUS as LHS")
    void testBinaryOperationWithISUBForZERO_MINUSAsLHS() {
        InsnNode insnNode = new InsnNode(ISUB);
        assertEquals(SignValue.MINUS, interpreter.binaryOperation(insnNode, SignValue.ZERO_MINUS, SignValue.PLUS));
        assertEquals(SignValue.ZERO_MINUS, interpreter.binaryOperation(insnNode, SignValue.ZERO_MINUS, SignValue.ZERO_PLUS));
        assertEquals(SignValue.ZERO_MINUS, interpreter.binaryOperation(insnNode, SignValue.ZERO_MINUS, SignValue.ZERO));
    }

    @Test
    @DisplayName("Test binaryOperation with ISUB for PLUS as LHS")
    void testBinaryOperationWithISUBForPLUSAsLHS() {
        InsnNode insnNode = new InsnNode(ISUB);
        assertEquals(SignValue.PLUS, interpreter.binaryOperation(insnNode, SignValue.PLUS, SignValue.ZERO_MINUS));
        assertEquals(SignValue.PLUS, interpreter.binaryOperation(insnNode, SignValue.PLUS, SignValue.MINUS));
        assertEquals(SignValue.PLUS, interpreter.binaryOperation(insnNode, SignValue.PLUS, SignValue.ZERO));
        assertEquals(SignValue.TOP, interpreter.binaryOperation(insnNode, SignValue.PLUS, SignValue.PLUS));
    }

    // IMUL tests
    @Test
    @DisplayName("Test binaryOperation with IMUL for BOTTOM cases")
    void testBinaryOperationWithIMULForBOTTOMCases() {
        InsnNode insnNode = new InsnNode(IMUL);
        assertEquals(SignValue.BOTTOM, interpreter.binaryOperation(insnNode, SignValue.BOTTOM, SignValue.PLUS));
        assertEquals(SignValue.BOTTOM, interpreter.binaryOperation(insnNode, SignValue.MINUS, SignValue.BOTTOM));
    }

    @Test
    @DisplayName("Test binaryOperation with IMUL for PLUS_MINUS combinations")
    void testBinaryOperationWithIMULForPLUS_MINUSCombinations() {
        InsnNode insnNode = new InsnNode(IMUL);
        assertEquals(SignValue.ZERO, interpreter.binaryOperation(insnNode, SignValue.PLUS_MINUS, SignValue.ZERO));
        assertEquals(SignValue.PLUS_MINUS, interpreter.binaryOperation(insnNode, SignValue.PLUS_MINUS, SignValue.PLUS_MINUS));
        assertEquals(SignValue.PLUS_MINUS, interpreter.binaryOperation(insnNode, SignValue.PLUS_MINUS, SignValue.MINUS));
        assertEquals(SignValue.PLUS_MINUS, interpreter.binaryOperation(insnNode, SignValue.PLUS_MINUS, SignValue.PLUS));
    }

    @Test
    @DisplayName("Test binaryOperation with IMUL for ZERO as LHS")
    void testBinaryOperationWithIMULForZEROAsLHS() {
        InsnNode insnNode = new InsnNode(IMUL);
        assertEquals(SignValue.ZERO, interpreter.binaryOperation(insnNode, SignValue.ZERO, SignValue.PLUS));
        assertEquals(SignValue.ZERO, interpreter.binaryOperation(insnNode, SignValue.ZERO, SignValue.MINUS));
        assertEquals(SignValue.ZERO, interpreter.binaryOperation(insnNode, SignValue.ZERO, SignValue.ZERO));
        assertEquals(SignValue.ZERO, interpreter.binaryOperation(insnNode, SignValue.ZERO, SignValue.ZERO_PLUS));
        assertEquals(SignValue.ZERO, interpreter.binaryOperation(insnNode, SignValue.ZERO, SignValue.ZERO_MINUS));
        assertEquals(SignValue.ZERO, interpreter.binaryOperation(insnNode, SignValue.ZERO, SignValue.PLUS_MINUS));
        assertEquals(SignValue.ZERO, interpreter.binaryOperation(insnNode, SignValue.ZERO, SignValue.TOP));
        assertEquals(SignValue.ZERO, interpreter.binaryOperation(insnNode, SignValue.ZERO, SignValue.UNINITIALIZED_VALUE));
    }

    @Test
    @DisplayName("Test binaryOperation with IMUL for MINUS as LHS")
    void testBinaryOperationWithIMULForMINUSAsLHS() {
        InsnNode insnNode = new InsnNode(IMUL);
        assertEquals(SignValue.MINUS, interpreter.binaryOperation(insnNode, SignValue.MINUS, SignValue.PLUS));
        assertEquals(SignValue.ZERO_MINUS, interpreter.binaryOperation(insnNode, SignValue.MINUS, SignValue.ZERO_PLUS));
        assertEquals(SignValue.PLUS, interpreter.binaryOperation(insnNode, SignValue.MINUS, SignValue.MINUS));
        assertEquals(SignValue.ZERO, interpreter.binaryOperation(insnNode, SignValue.MINUS, SignValue.ZERO));
        assertEquals(SignValue.PLUS_MINUS, interpreter.binaryOperation(insnNode, SignValue.MINUS, SignValue.PLUS_MINUS));
        assertEquals(SignValue.ZERO_PLUS, interpreter.binaryOperation(insnNode, SignValue.MINUS, SignValue.ZERO_MINUS));
        assertEquals(SignValue.TOP, interpreter.binaryOperation(insnNode, SignValue.MINUS, SignValue.TOP));
    }

    @Test
    @DisplayName("Test binaryOperation with IMUL for ZERO_PLUS as LHS")
    void testBinaryOperationWithIMULForZERO_PLUSAsLHS() {
        InsnNode insnNode = new InsnNode(IMUL);
        assertEquals(SignValue.ZERO_MINUS, interpreter.binaryOperation(insnNode, SignValue.ZERO_PLUS, SignValue.MINUS));
        assertEquals(SignValue.ZERO_MINUS, interpreter.binaryOperation(insnNode, SignValue.ZERO_PLUS, SignValue.ZERO_MINUS));
        assertEquals(SignValue.ZERO, interpreter.binaryOperation(insnNode, SignValue.ZERO_PLUS, SignValue.ZERO));
        assertEquals(SignValue.ZERO_PLUS, interpreter.binaryOperation(insnNode, SignValue.ZERO_PLUS, SignValue.PLUS));
        assertEquals(SignValue.ZERO_PLUS, interpreter.binaryOperation(insnNode, SignValue.ZERO_PLUS, SignValue.ZERO_PLUS));
        assertEquals(SignValue.TOP, interpreter.binaryOperation(insnNode, SignValue.ZERO_PLUS, SignValue.TOP));
    }

    @Test
    @DisplayName("Test binaryOperation with IMUL for ZERO_MINUS as LHS")
    void testBinaryOperationWithIMULForZERO_MINUSAsLHS() {
        InsnNode insnNode = new InsnNode(IMUL);
        assertEquals(SignValue.ZERO_MINUS, interpreter.binaryOperation(insnNode, SignValue.ZERO_MINUS, SignValue.PLUS));
        assertEquals(SignValue.ZERO_MINUS, interpreter.binaryOperation(insnNode, SignValue.ZERO_MINUS, SignValue.ZERO_PLUS));
        assertEquals(SignValue.ZERO_PLUS, interpreter.binaryOperation(insnNode, SignValue.ZERO_MINUS, SignValue.MINUS));
        assertEquals(SignValue.ZERO, interpreter.binaryOperation(insnNode, SignValue.ZERO_MINUS, SignValue.ZERO));
        assertEquals(SignValue.ZERO_PLUS, interpreter.binaryOperation(insnNode, SignValue.ZERO_MINUS, SignValue.ZERO_MINUS));
        assertEquals(SignValue.TOP, interpreter.binaryOperation(insnNode, SignValue.ZERO_MINUS, SignValue.TOP));
    }

    @Test
    @DisplayName("Test binaryOperation with IMUL for TOP and UNINITIALIZED_VALUE as LHS")
    void testBinaryOperationWithIMULForTOPAndUNINITIALIZED_VALUEAsLHS() {
        InsnNode insnNode = new InsnNode(IMUL);
        assertEquals(SignValue.ZERO, interpreter.binaryOperation(insnNode, SignValue.TOP, SignValue.ZERO));
        assertEquals(SignValue.ZERO, interpreter.binaryOperation(insnNode, SignValue.UNINITIALIZED_VALUE, SignValue.ZERO));
    }

    @Test
    @DisplayName("Test binaryOperation with IMUL for PLUS as LHS")
    void testBinaryOperationWithIMULForPLUSAsLHS() {
        InsnNode insnNode = new InsnNode(IMUL);
        assertEquals(SignValue.ZERO_MINUS, interpreter.binaryOperation(insnNode, SignValue.PLUS, SignValue.ZERO_MINUS));
        assertEquals(SignValue.MINUS, interpreter.binaryOperation(insnNode, SignValue.PLUS, SignValue.MINUS));
        assertEquals(SignValue.ZERO, interpreter.binaryOperation(insnNode, SignValue.PLUS, SignValue.ZERO));
        assertEquals(SignValue.PLUS_MINUS, interpreter.binaryOperation(insnNode, SignValue.PLUS, SignValue.PLUS_MINUS));
        assertEquals(SignValue.ZERO_PLUS, interpreter.binaryOperation(insnNode, SignValue.PLUS, SignValue.ZERO_PLUS));
        assertEquals(SignValue.PLUS, interpreter.binaryOperation(insnNode, SignValue.PLUS, SignValue.PLUS));
    }

    // IDIV tests
    @Test
    @DisplayName("Test binaryOperation with IDIV for BOTTOM cases")
    void testBinaryOperationWithIDIVForBOTTOMCases() {
        InsnNode insnNode = new InsnNode(IDIV);
        assertEquals(SignValue.BOTTOM, interpreter.binaryOperation(insnNode, SignValue.BOTTOM, SignValue.PLUS));
        assertEquals(SignValue.BOTTOM, interpreter.binaryOperation(insnNode, SignValue.MINUS, SignValue.BOTTOM));
    }

    @Test
    @DisplayName("Test binaryOperation with IDIV for division by ZERO")
    void testBinaryOperationWithIDIVForDivisionByZERO() {
        InsnNode insnNode = new InsnNode(IDIV);
        assertEquals(SignValue.BOTTOM, interpreter.binaryOperation(insnNode, SignValue.PLUS_MINUS, SignValue.ZERO));
        assertEquals(SignValue.BOTTOM, interpreter.binaryOperation(insnNode, SignValue.PLUS, SignValue.ZERO));
        assertEquals(SignValue.BOTTOM, interpreter.binaryOperation(insnNode, SignValue.MINUS, SignValue.ZERO));
        assertEquals(SignValue.BOTTOM, interpreter.binaryOperation(insnNode, SignValue.ZERO, SignValue.ZERO));
        assertEquals(SignValue.BOTTOM, interpreter.binaryOperation(insnNode, SignValue.ZERO_PLUS, SignValue.ZERO));
        assertEquals(SignValue.BOTTOM, interpreter.binaryOperation(insnNode, SignValue.ZERO_MINUS, SignValue.ZERO));
        assertEquals(SignValue.BOTTOM, interpreter.binaryOperation(insnNode, SignValue.TOP, SignValue.ZERO));
        assertEquals(SignValue.BOTTOM, interpreter.binaryOperation(insnNode, SignValue.UNINITIALIZED_VALUE, SignValue.ZERO));
    }

    @Test
    @DisplayName("Test binaryOperation with IDIV for PLUS_MINUS as LHS")
    void testBinaryOperationWithIDIVForPLUS_MINUSAsLHS() {
        InsnNode insnNode = new InsnNode(IDIV);
        assertEquals(SignValue.TOP, interpreter.binaryOperation(insnNode, SignValue.PLUS_MINUS, SignValue.PLUS));
        assertEquals(SignValue.TOP, interpreter.binaryOperation(insnNode, SignValue.PLUS_MINUS, SignValue.MINUS));
    }

    @Test
    @DisplayName("Test binaryOperation with IDIV for ZERO as LHS")
    void testBinaryOperationWithIDIVForZEROAsLHS() {
        InsnNode insnNode = new InsnNode(IDIV);
        assertEquals(SignValue.TOP, interpreter.binaryOperation(insnNode, SignValue.ZERO, SignValue.TOP));
        assertEquals(SignValue.TOP, interpreter.binaryOperation(insnNode, SignValue.ZERO, SignValue.UNINITIALIZED_VALUE));
        assertEquals(SignValue.ZERO, interpreter.binaryOperation(insnNode, SignValue.ZERO, SignValue.PLUS));
        assertEquals(SignValue.ZERO, interpreter.binaryOperation(insnNode, SignValue.ZERO, SignValue.MINUS));
        assertEquals(SignValue.ZERO, interpreter.binaryOperation(insnNode, SignValue.ZERO, SignValue.ZERO_PLUS));
        assertEquals(SignValue.ZERO, interpreter.binaryOperation(insnNode, SignValue.ZERO, SignValue.ZERO_MINUS));
        assertEquals(SignValue.ZERO, interpreter.binaryOperation(insnNode, SignValue.ZERO, SignValue.PLUS_MINUS));
    }

    @Test
    @DisplayName("Test binaryOperation with IDIV for MINUS as LHS")
    void testBinaryOperationWithIDIVForMINUSAsLHS() {
        InsnNode insnNode = new InsnNode(IDIV);
        assertEquals(SignValue.ZERO_MINUS, interpreter.binaryOperation(insnNode, SignValue.MINUS, SignValue.PLUS));
        assertEquals(SignValue.ZERO_MINUS, interpreter.binaryOperation(insnNode, SignValue.MINUS, SignValue.ZERO_PLUS));
        assertEquals(SignValue.ZERO_PLUS, interpreter.binaryOperation(insnNode, SignValue.MINUS, SignValue.MINUS));
        assertEquals(SignValue.ZERO_PLUS, interpreter.binaryOperation(insnNode, SignValue.MINUS, SignValue.ZERO_MINUS));
        assertEquals(SignValue.TOP, interpreter.binaryOperation(insnNode, SignValue.MINUS, SignValue.TOP));
    }

    @Test
    @DisplayName("Test binaryOperation with IDIV for ZERO_PLUS as LHS")
    void testBinaryOperationWithIDIVForZERO_PLUSAsLHS() {
        InsnNode insnNode = new InsnNode(IDIV);
        assertEquals(SignValue.ZERO_PLUS, interpreter.binaryOperation(insnNode, SignValue.ZERO_PLUS, SignValue.PLUS));
        assertEquals(SignValue.ZERO_PLUS, interpreter.binaryOperation(insnNode, SignValue.ZERO_PLUS, SignValue.ZERO_PLUS));
        assertEquals(SignValue.ZERO_MINUS, interpreter.binaryOperation(insnNode, SignValue.ZERO_PLUS, SignValue.MINUS));
        assertEquals(SignValue.ZERO_MINUS, interpreter.binaryOperation(insnNode, SignValue.ZERO_PLUS, SignValue.ZERO_MINUS));
        assertEquals(SignValue.TOP, interpreter.binaryOperation(insnNode, SignValue.ZERO_PLUS, SignValue.TOP));
    }

    @Test
    @DisplayName("Test binaryOperation with IDIV for ZERO_MINUS as LHS")
    void testBinaryOperationWithIDIVForZERO_MINUSAsLHS() {
        InsnNode insnNode = new InsnNode(IDIV);
        assertEquals(SignValue.ZERO_MINUS, interpreter.binaryOperation(insnNode, SignValue.ZERO_MINUS, SignValue.PLUS));
        assertEquals(SignValue.ZERO_MINUS, interpreter.binaryOperation(insnNode, SignValue.ZERO_MINUS, SignValue.ZERO_PLUS));
        assertEquals(SignValue.ZERO_PLUS, interpreter.binaryOperation(insnNode, SignValue.ZERO_MINUS, SignValue.MINUS));
        assertEquals(SignValue.ZERO_PLUS, interpreter.binaryOperation(insnNode, SignValue.ZERO_MINUS, SignValue.ZERO_MINUS));
        assertEquals(SignValue.TOP, interpreter.binaryOperation(insnNode, SignValue.ZERO_MINUS, SignValue.TOP));
    }

    @Test
    @DisplayName("Test binaryOperation with IDIV for TOP and UNINITIALIZED_VALUE as LHS")
    void testBinaryOperationWithIDIVForTOPAndUNINITIALIZED_VALUEAsLHS() {
        InsnNode insnNode = new InsnNode(IDIV);
        assertEquals(SignValue.TOP, interpreter.binaryOperation(insnNode, SignValue.TOP, SignValue.PLUS));
        assertEquals(SignValue.TOP, interpreter.binaryOperation(insnNode, SignValue.UNINITIALIZED_VALUE, SignValue.PLUS));
    }

    @Test
    @DisplayName("Test binaryOperation with IDIV for PLUS as LHS")
    void testBinaryOperationWithIDIVForPLUSAsLHS() {
        InsnNode insnNode = new InsnNode(IDIV);
        assertEquals(SignValue.ZERO_MINUS, interpreter.binaryOperation(insnNode, SignValue.PLUS, SignValue.ZERO_MINUS));
        assertEquals(SignValue.ZERO_MINUS, interpreter.binaryOperation(insnNode, SignValue.PLUS, SignValue.MINUS));
        assertEquals(SignValue.ZERO_PLUS, interpreter.binaryOperation(insnNode, SignValue.PLUS, SignValue.ZERO_PLUS));
        assertEquals(SignValue.ZERO_PLUS, interpreter.binaryOperation(insnNode, SignValue.PLUS, SignValue.PLUS));
        assertEquals(SignValue.TOP, interpreter.binaryOperation(insnNode, SignValue.PLUS, SignValue.TOP));
    }

    @Test
    @DisplayName("Test binaryOperation with default case")
    void testBinaryOperationWithDefaultCase() {
        InsnNode insnNode = new InsnNode(IAND);
        assertEquals(SignValue.TOP, interpreter.binaryOperation(insnNode, SignValue.PLUS, SignValue.PLUS));
    }

    // ========== TERNARY OPERATION TESTS ==========

    @Test
    @DisplayName("Test ternaryOperation always returns null")
    void testTernaryOperation() {
        InsnNode insnNode = new InsnNode(IASTORE);
        assertNull(interpreter.ternaryOperation(insnNode, SignValue.PLUS, SignValue.PLUS, SignValue.PLUS));
    }

    // ========== NARY OPERATION TESTS ==========

    @Test
    @DisplayName("Test naryOperation always returns TOP")
    void testNaryOperation() {
        InsnNode insnNode = new InsnNode(INVOKEVIRTUAL);
        List<SignValue> values = Arrays.asList(SignValue.PLUS, SignValue.MINUS);
        assertEquals(SignValue.TOP, interpreter.naryOperation(insnNode, values));
    }

    // ========== RETURN OPERATION TESTS ==========

    @Test
    @DisplayName("Test returnOperation does nothing")
    void testReturnOperation() {
        InsnNode insnNode = new InsnNode(IRETURN);
        // Just verify it doesn't throw an exception
        assertDoesNotThrow(() -> interpreter.returnOperation(insnNode, SignValue.PLUS, SignValue.PLUS));
    }

    // ========== MERGE TESTS ==========

    @Test
    @DisplayName("Test merge with UNINITIALIZED_VALUE")
    void testMergeWithUNINITIALIZED_VALUE() {
        assertEquals(SignValue.PLUS, interpreter.merge(SignValue.UNINITIALIZED_VALUE, SignValue.PLUS));
        assertEquals(SignValue.MINUS, interpreter.merge(SignValue.MINUS, SignValue.UNINITIALIZED_VALUE));
    }

    @Test
    @DisplayName("Test merge uses join for normal values")
    void testMergeUsesJoinForNormalValues() {
        assertEquals(SignValue.ZERO_PLUS, interpreter.merge(SignValue.ZERO, SignValue.PLUS));
        assertEquals(SignValue.ZERO_MINUS, interpreter.merge(SignValue.ZERO, SignValue.MINUS));
        assertEquals(SignValue.PLUS_MINUS, interpreter.merge(SignValue.PLUS, SignValue.MINUS));
        assertEquals(SignValue.TOP, interpreter.merge(SignValue.ZERO_PLUS, SignValue.MINUS));
    }

    // ========== COMPREHENSIVE COVERAGE TESTS ==========

    @Test
    @DisplayName("Test comprehensive coverage for newOperation")
    void testComprehensiveNewOperation() {
        // Test all opcodes to ensure 100% branch coverage
        for (int opcode = 0; opcode < 256; opcode++) {
            AbstractInsnNode insnNode;
            
            if (opcode == LDC) {
                // Special case for LDC
                insnNode = new LdcInsnNode(42);
            } else if (opcode == BIPUSH || opcode == SIPUSH) {
                // Special case for BIPUSH and SIPUSH
                insnNode = new IntInsnNode(opcode, 42);
            } else {
                // Default case
                insnNode = new InsnNode(opcode);
            }
            
            // Just make sure it doesn't throw an exception
            assertDoesNotThrow(() -> interpreter.newOperation(insnNode));
        }
    }

    @Test
    @DisplayName("Test comprehensive coverage for unaryOperation")
    void testComprehensiveUnaryOperation() {
        // Test all opcodes to ensure 100% branch coverage
        for (int opcode = 0; opcode < 256; opcode++) {
            AbstractInsnNode insnNode;
            
            if (opcode == IINC) {
                // Special case for IINC
                insnNode = new IincInsnNode(0, 1);
            } else {
                // Default case
                insnNode = new InsnNode(opcode);
            }
            
            // Test with all SignValue values
            for (SignValue value : SignValue.values()) {
                // Just make sure it doesn't throw an exception
                assertDoesNotThrow(() -> interpreter.unaryOperation(insnNode, value));
            }
        }
    }

    @Test
    @DisplayName("Test comprehensive coverage for binaryOperation")
    void testComprehensiveBinaryOperation() {
        // Test all opcodes to ensure 100% branch coverage
        for (int opcode : new int[]{IADD, ISUB, IMUL, IDIV, IAND}) {
            InsnNode insnNode = new InsnNode(opcode);
            
            // Test with all combinations of SignValue values
            for (SignValue lhs : SignValue.values()) {
                for (SignValue rhs : SignValue.values()) {
                    // Just make sure it doesn't throw an exception
                    assertDoesNotThrow(() -> interpreter.binaryOperation(insnNode, lhs, rhs));
                }
            }
        }
    }

    // ========== MUTATION TESTING SPECIFIC TESTS ==========

    @Test
    @DisplayName("Test mutation: constructor API version check")
    void testMutationConstructorApiVersionCheck() {
        // Test that the constructor accepts different API versions
        assertDoesNotThrow(() -> new SignInterpreter(ASM4));
        assertDoesNotThrow(() -> new SignInterpreter(ASM5));
        assertDoesNotThrow(() -> new SignInterpreter(ASM6));
        assertDoesNotThrow(() -> new SignInterpreter(ASM7));
        assertDoesNotThrow(() -> new SignInterpreter(ASM8));
        assertDoesNotThrow(() -> new SignInterpreter(ASM9));
    }

    @Test
    @DisplayName("Test mutation: newValue type checks")
    void testMutationNewValueTypeChecks() {
        // Test that the null check is correct
        assertEquals(SignValue.UNINITIALIZED_VALUE, interpreter.newValue(null));
        
        // Test that the VOID_TYPE check is correct
        assertNull(interpreter.newValue(Type.VOID_TYPE));
        
        // Test that other types return TOP
        assertEquals(SignValue.TOP, interpreter.newValue(Type.INT_TYPE));
        assertNotEquals(SignValue.UNINITIALIZED_VALUE, interpreter.newValue(Type.INT_TYPE));
    }

    @Test
    @DisplayName("Test mutation: newOperation LDC integer checks")
    void testMutationNewOperationLdcIntegerChecks() {
        // Test that the integer value checks are correct
        assertEquals(SignValue.ZERO, interpreter.newOperation(new LdcInsnNode(0)));
        assertEquals(SignValue.PLUS, interpreter.newOperation(new LdcInsnNode(1)));
        assertEquals(SignValue.MINUS, interpreter.newOperation(new LdcInsnNode(-1)));
        
        // Test boundary conditions
        assertEquals(SignValue.PLUS, interpreter.newOperation(new LdcInsnNode(Integer.MAX_VALUE)));
        assertEquals(SignValue.MINUS, interpreter.newOperation(new LdcInsnNode(Integer.MIN_VALUE)));
    }

    @Test
    @DisplayName("Test mutation: unaryOperation INEG sign changes")
    void testMutationUnaryOperationInegSignChanges() {
        InsnNode insnNode = new InsnNode(INEG);
        
        // Test that PLUS becomes MINUS and vice versa
        assertEquals(SignValue.MINUS, interpreter.unaryOperation(insnNode, SignValue.PLUS));
        assertEquals(SignValue.PLUS, interpreter.unaryOperation(insnNode, SignValue.MINUS));
        
        // Test that ZERO_PLUS becomes ZERO_MINUS and vice versa
        assertEquals(SignValue.ZERO_MINUS, interpreter.unaryOperation(insnNode, SignValue.ZERO_PLUS));
        assertEquals(SignValue.ZERO_PLUS, interpreter.unaryOperation(insnNode, SignValue.ZERO_MINUS));
        
        // Test that PLUS_MINUS and ZERO remain unchanged
        assertEquals(SignValue.PLUS_MINUS, interpreter.unaryOperation(insnNode, SignValue.PLUS_MINUS));
        assertEquals(SignValue.ZERO, interpreter.unaryOperation(insnNode, SignValue.ZERO));
    }

    @Test
    @DisplayName("Test mutation: binaryOperation IADD ZERO identity")
    void testMutationBinaryOperationIaddZeroIdentity() {
        InsnNode insnNode = new InsnNode(IADD);
        
        // Test that adding ZERO is an identity operation
        for (SignValue value : SignValue.values()) {
            if (value != SignValue.BOTTOM && value != SignValue.UNINITIALIZED_VALUE) {
                assertEquals(value, interpreter.binaryOperation(insnNode, SignValue.ZERO, value));
                assertEquals(value, interpreter.binaryOperation(insnNode, value, SignValue.ZERO));
            }
        }
    }

    @Test
    @DisplayName("Test mutation: binaryOperation IMUL ZERO annihilator")
    void testMutationBinaryOperationImulZeroAnnihilator() {
        InsnNode insnNode = new InsnNode(IMUL);
        
        // Test that multiplying by ZERO always gives ZERO
        for (SignValue value : SignValue.values()) {
            if (value != SignValue.BOTTOM) {
                assertEquals(SignValue.ZERO, interpreter.binaryOperation(insnNode, SignValue.ZERO, value));
                assertEquals(SignValue.ZERO, interpreter.binaryOperation(insnNode, value, SignValue.ZERO));
            }
        }
    }

    @Test
    @DisplayName("Test mutation: binaryOperation IDIV by ZERO")
    void testMutationBinaryOperationIdivByZero() {
        InsnNode insnNode = new InsnNode(IDIV);
        
        // Test that dividing by ZERO always gives BOTTOM
        for (SignValue value : SignValue.values()) {
            if (value != SignValue.BOTTOM) {
                assertEquals(SignValue.BOTTOM, interpreter.binaryOperation(insnNode, value, SignValue.ZERO));
            }
        }
    }

    @Test
    @DisplayName("Test mutation: merge with UNINITIALIZED_VALUE")
    void testMutationMergeWithUninitializedValue() {
        // Test that merging with UNINITIALIZED_VALUE returns the other value
        for (SignValue value : SignValue.values()) {
            if (value != SignValue.UNINITIALIZED_VALUE) {
                assertEquals(value, interpreter.merge(SignValue.UNINITIALIZED_VALUE, value));
                assertEquals(value, interpreter.merge(value, SignValue.UNINITIALIZED_VALUE));
            }
        }
    }
}
