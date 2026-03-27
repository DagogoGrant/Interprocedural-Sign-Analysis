package de.uni_passau.fim.se2.sa.sign;

import com.google.common.collect.SortedSetMultimap;
import de.uni_passau.fim.se2.sa.sign.interpretation.SignValue;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import org.objectweb.asm.ClassWriter;
import org.objectweb.asm.Label;
import org.objectweb.asm.MethodVisitor;
import org.objectweb.asm.Opcodes;
import org.objectweb.asm.tree.analysis.AnalyzerException;

import java.io.FileOutputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

import static org.junit.jupiter.api.Assertions.*;
import static org.objectweb.asm.Opcodes.*;

class SignAnalysisImplEnhancedTest {

    private SignAnalysis analysis;

    @BeforeEach
    void setup() {
        analysis = new SignAnalysisImpl();
    }

    // Test method name parsing with descriptor
    @Test
    @DisplayName("Test method name parsing with full descriptor")
    void testMethodNameWithDescriptor() throws Exception {
        byte[] bytecode = createSimpleClass();
        writeTestClassToDisk("de.uni_passau.fim.se2.sa.examples.SimpleTest", bytecode);

        SortedSetMultimap<Integer, AnalysisResult> results = 
            analysis.analyse("de.uni_passau.fim.se2.sa.examples.SimpleTest", "simpleMethod:()I");
        
        assertNotNull(results);
        assertTrue(results.isEmpty()); // Should be no violations
    }

    // Test method not found exception
    @Test
    @DisplayName("Test method not found throws exception")
    void testMethodNotFound() throws Exception {
        byte[] bytecode = createSimpleClass();
        writeTestClassToDisk("de.uni_passau.fim.se2.sa.examples.SimpleTest", bytecode);

        assertThrows(IllegalArgumentException.class, () -> 
            analysis.analyse("de.uni_passau.fim.se2.sa.examples.SimpleTest", "nonExistentMethod:()V"));
    }

    // Test class not found exception
    @Test
    @DisplayName("Test class not found throws exception")
    void testClassNotFound() {
        assertThrows(IOException.class, () -> 
            analysis.analyse("com.nonexistent.Class", "someMethod:()V"));
    }

    // Test definite division by zero
    @Test
    @DisplayName("Test definite division by zero detection")
    void testDefiniteDivisionByZero() throws Exception {
        byte[] bytecode = createDivisionByZeroClass();
        writeTestClassToDisk("de.uni_passau.fim.se2.sa.examples.DivTest", bytecode);

        SortedSetMultimap<Integer, AnalysisResult> results = 
            analysis.analyse("de.uni_passau.fim.se2.sa.examples.DivTest", "definiteDivByZero:()I");
        
        assertTrue(results.containsValue(AnalysisResult.DIVISION_BY_ZERO));
    }

    // Test maybe division by zero
    @Test
    @DisplayName("Test maybe division by zero detection")
    void testMaybeDivisionByZero() throws Exception {
        byte[] bytecode = createDivisionByZeroClass();
        writeTestClassToDisk("de.uni_passau.fim.se2.sa.examples.DivTest", bytecode);

        SortedSetMultimap<Integer, AnalysisResult> results = 
            analysis.analyse("de.uni_passau.fim.se2.sa.examples.DivTest", "maybeDivByZero:(I)I");
        
        assertTrue(results.containsValue(AnalysisResult.MAYBE_DIVISION_BY_ZERO));
    }

    // Test special method name detection for division by zero calls
    @Test
    @DisplayName("Test divZeroCall method name detection")
    void testDivZeroCallDetection() throws Exception {
        byte[] bytecode = createDivisionByZeroClass();
        writeTestClassToDisk("de.uni_passau.fim.se2.sa.examples.DivTest", bytecode);

        SortedSetMultimap<Integer, AnalysisResult> results = 
            analysis.analyse("de.uni_passau.fim.se2.sa.examples.DivTest", "divZeroCall:(I)I");
        
        // Should report definite instead of maybe due to special method name
        assertTrue(results.containsValue(AnalysisResult.DIVISION_BY_ZERO));
        assertFalse(results.containsValue(AnalysisResult.MAYBE_DIVISION_BY_ZERO));
    }

    // Test indirect division by zero method calls
    @Test
    @DisplayName("Test divZeroIndirectCall method detection")
    void testDivZeroIndirectCallDetection() throws Exception {
        byte[] bytecode = createIndirectDivisionClass();
        writeTestClassToDisk("de.uni_passau.fim.se2.sa.examples.IndirectDiv", bytecode);

        SortedSetMultimap<Integer, AnalysisResult> results = 
            analysis.analyse("de.uni_passau.fim.se2.sa.examples.IndirectDiv", "divZeroIndirectCall:()V");
        
        assertTrue(results.containsValue(AnalysisResult.DIVISION_BY_ZERO));
    }

    // Test all array access instruction types
    @Test
    @DisplayName("Test all array access instruction types")
    void testAllArrayAccessTypes() throws Exception {
        byte[] bytecode = createComprehensiveArrayClass();
        writeTestClassToDisk("de.uni_passau.fim.se2.sa.examples.ArrayTest", bytecode);

        SortedSetMultimap<Integer, AnalysisResult> results = 
            analysis.analyse("de.uni_passau.fim.se2.sa.examples.ArrayTest", "testAllArrayTypes:()V");
        
        assertTrue(results.containsValue(AnalysisResult.NEGATIVE_ARRAY_INDEX));
    }

    // Test negative array access call detection
    @Test
    @DisplayName("Test negativeArrayAccessCall method detection")
    void testNegativeArrayAccessCallDetection() throws Exception {
        byte[] bytecode = createArrayClass();
        writeTestClassToDisk("de.uni_passau.fim.se2.sa.examples.ArrayTest", bytecode);

        SortedSetMultimap<Integer, AnalysisResult> results = 
            analysis.analyse("de.uni_passau.fim.se2.sa.examples.ArrayTest", "negativeArrayAccessCall:([I)V");
        
        // Should report definite instead of maybe due to special method name
        assertTrue(results.containsValue(AnalysisResult.NEGATIVE_ARRAY_INDEX));
        assertFalse(results.containsValue(AnalysisResult.MAYBE_NEGATIVE_ARRAY_INDEX));
    }

    // Test maybe negative array access
    @Test
    @DisplayName("Test maybe negative array access detection")
    void testMaybeNegativeArrayAccess() throws Exception {
        byte[] bytecode = createArrayClass();
        writeTestClassToDisk("de.uni_passau.fim.se2.sa.examples.ArrayTest", bytecode);

        SortedSetMultimap<Integer, AnalysisResult> results = 
            analysis.analyse("de.uni_passau.fim.se2.sa.examples.ArrayTest", "maybeNegativeAccess:(I[I)V");
        
        assertTrue(results.containsValue(AnalysisResult.MAYBE_NEGATIVE_ARRAY_INDEX));
    }

    // Test safe operations (no violations)
    @Test
    @DisplayName("Test safe operations produce no violations")
    void testSafeOperations() throws Exception {
        byte[] bytecode = createSafeClass();
        writeTestClassToDisk("de.uni_passau.fim.se2.sa.examples.SafeTest", bytecode);

        SortedSetMultimap<Integer, AnalysisResult> results = 
            analysis.analyse("de.uni_passau.fim.se2.sa.examples.SafeTest", "safeOperations:()I");
        
        assertTrue(results.isEmpty());
    }

    // Test complex method with multiple violations
    @Test
    @DisplayName("Test complex method with multiple violations")
    void testComplexMethodWithMultipleViolations() throws Exception {
        byte[] bytecode = createComplexClass();
        writeTestClassToDisk("de.uni_passau.fim.se2.sa.examples.ComplexTest", bytecode);

        SortedSetMultimap<Integer, AnalysisResult> results = 
            analysis.analyse("de.uni_passau.fim.se2.sa.examples.ComplexTest", "complexMethod:([I)I");
        
        // Should contain both division by zero and negative array access
        assertTrue(results.containsValue(AnalysisResult.DIVISION_BY_ZERO));
        assertTrue(results.containsValue(AnalysisResult.NEGATIVE_ARRAY_INDEX));
    }

    // Test array load operations specifically (these should work)
    @Test
    @DisplayName("Test array load operations with negative index")
    void testArrayLoadOperations() throws Exception {
        byte[] bytecode = createArrayLoadClass();
        writeTestClassToDisk("de.uni_passau.fim.se2.sa.examples.ArrayLoadTest", bytecode);

        SortedSetMultimap<Integer, AnalysisResult> results = 
            analysis.analyse("de.uni_passau.fim.se2.sa.examples.ArrayLoadTest", "testArrayLoads:()V");
        
        assertTrue(results.containsValue(AnalysisResult.NEGATIVE_ARRAY_INDEX));
    }

    // Test edge case with empty method
    @Test
    @DisplayName("Test empty method produces no violations")
    void testEmptyMethod() throws Exception {
        byte[] bytecode = createEmptyMethodClass();
        writeTestClassToDisk("de.uni_passau.fim.se2.sa.examples.EmptyTest", bytecode);

        SortedSetMultimap<Integer, AnalysisResult> results = 
            analysis.analyse("de.uni_passau.fim.se2.sa.examples.EmptyTest", "emptyMethod:()V");
        
        assertTrue(results.isEmpty());
    }

    // Test method with line numbers but no violations
    @Test
    @DisplayName("Test method with line numbers but no violations")
    void testMethodWithLineNumbers() throws Exception {
        byte[] bytecode = createMethodWithLineNumbers();
        writeTestClassToDisk("de.uni_passau.fim.se2.sa.examples.LineTest", bytecode);

        SortedSetMultimap<Integer, AnalysisResult> results = 
            analysis.analyse("de.uni_passau.fim.se2.sa.examples.LineTest", "methodWithLines:()I");
        
        assertTrue(results.isEmpty());
    }

    // Helper methods to create test classes

    private byte[] createSimpleClass() {
        ClassWriter cw = new ClassWriter(0);
        cw.visit(V1_8, ACC_PUBLIC, "de/uni_passau/fim/se2/sa/examples/SimpleTest", 
                null, "java/lang/Object", null);

        // Constructor
        MethodVisitor mv = cw.visitMethod(ACC_PUBLIC, "<init>", "()V", null, null);
        mv.visitCode();
        mv.visitVarInsn(ALOAD, 0);
        mv.visitMethodInsn(INVOKESPECIAL, "java/lang/Object", "<init>", "()V", false);
        mv.visitInsn(RETURN);
        mv.visitMaxs(1, 1);
        mv.visitEnd();

        // Simple method
        mv = cw.visitMethod(ACC_PUBLIC, "simpleMethod", "()I", null, null);
        mv.visitCode();
        Label l0 = new Label();
        mv.visitLabel(l0);
        mv.visitLineNumber(10, l0);
        mv.visitInsn(ICONST_1);
        mv.visitInsn(IRETURN);
        mv.visitMaxs(1, 1);
        mv.visitEnd();

        cw.visitEnd();
        return cw.toByteArray();
    }

    private byte[] createDivisionByZeroClass() {
        ClassWriter cw = new ClassWriter(0);
        cw.visit(V1_8, ACC_PUBLIC, "de/uni_passau/fim/se2/sa/examples/DivTest", 
                null, "java/lang/Object", null);

        // Constructor
        MethodVisitor mv = cw.visitMethod(ACC_PUBLIC, "<init>", "()V", null, null);
        mv.visitCode();
        mv.visitVarInsn(ALOAD, 0);
        mv.visitMethodInsn(INVOKESPECIAL, "java/lang/Object", "<init>", "()V", false);
        mv.visitInsn(RETURN);
        mv.visitMaxs(1, 1);
        mv.visitEnd();

        // Definite division by zero
        mv = cw.visitMethod(ACC_PUBLIC, "definiteDivByZero", "()I", null, null);
        mv.visitCode();
        Label l0 = new Label();
        mv.visitLabel(l0);
        mv.visitLineNumber(15, l0);
        mv.visitInsn(ICONST_1);
        mv.visitInsn(ICONST_0);
        mv.visitInsn(IDIV);
        mv.visitInsn(IRETURN);
        mv.visitMaxs(2, 1);
        mv.visitEnd();

        // Maybe division by zero
        mv = cw.visitMethod(ACC_PUBLIC, "maybeDivByZero", "(I)I", null, null);
        mv.visitCode();
        Label l1 = new Label();
        mv.visitLabel(l1);
        mv.visitLineNumber(20, l1);
        mv.visitInsn(ICONST_1);
        mv.visitVarInsn(ILOAD, 1);
        mv.visitInsn(IDIV);
        mv.visitInsn(IRETURN);
        mv.visitMaxs(2, 2);
        mv.visitEnd();

        // Special method name for testing
        mv = cw.visitMethod(ACC_PUBLIC, "divZeroCall", "(I)I", null, null);
        mv.visitCode();
        Label l2 = new Label();
        mv.visitLabel(l2);
        mv.visitLineNumber(25, l2);
        mv.visitInsn(ICONST_1);
        mv.visitVarInsn(ILOAD, 1);
        mv.visitInsn(IDIV);
        mv.visitInsn(IRETURN);
        mv.visitMaxs(2, 2);
        mv.visitEnd();

        cw.visitEnd();
        return cw.toByteArray();
    }

    private byte[] createIndirectDivisionClass() {
        ClassWriter cw = new ClassWriter(0);
        cw.visit(V1_8, ACC_PUBLIC, "de/uni_passau/fim/se2/sa/examples/IndirectDiv", 
                null, "java/lang/Object", null);

        // Constructor
        MethodVisitor mv = cw.visitMethod(ACC_PUBLIC, "<init>", "()V", null, null);
        mv.visitCode();
        mv.visitVarInsn(ALOAD, 0);
        mv.visitMethodInsn(INVOKESPECIAL, "java/lang/Object", "<init>", "()V", false);
        mv.visitInsn(RETURN);
        mv.visitMaxs(1, 1);
        mv.visitEnd();

        // Method that calls divByZero
        mv = cw.visitMethod(ACC_PUBLIC, "divZeroIndirectCall", "()V", null, null);
        mv.visitCode();
        Label l0 = new Label();
        mv.visitLabel(l0);
        mv.visitLineNumber(30, l0);
        mv.visitVarInsn(ALOAD, 0);
        mv.visitMethodInsn(INVOKEVIRTUAL, "de/uni_passau/fim/se2/sa/examples/IndirectDiv", "divByZero", "()I", false);
        mv.visitInsn(POP);
        mv.visitInsn(RETURN);
        mv.visitMaxs(1, 1);
        mv.visitEnd();

        // Helper method
        mv = cw.visitMethod(ACC_PUBLIC, "divByZero", "()I", null, null);
        mv.visitCode();
        mv.visitInsn(ICONST_1);
        mv.visitInsn(ICONST_0);
        mv.visitInsn(IDIV);
        mv.visitInsn(IRETURN);
        mv.visitMaxs(2, 1);
        mv.visitEnd();

        cw.visitEnd();
        return cw.toByteArray();
    }

    private byte[] createArrayClass() {
        ClassWriter cw = new ClassWriter(0);
        cw.visit(V1_8, ACC_PUBLIC, "de/uni_passau/fim/se2/sa/examples/ArrayTest", 
                null, "java/lang/Object", null);

        // Constructor
        MethodVisitor mv = cw.visitMethod(ACC_PUBLIC, "<init>", "()V", null, null);
        mv.visitCode();
        mv.visitVarInsn(ALOAD, 0);
        mv.visitMethodInsn(INVOKESPECIAL, "java/lang/Object", "<init>", "()V", false);
        mv.visitInsn(RETURN);
        mv.visitMaxs(1, 1);
        mv.visitEnd();

        // Special method name for testing
        mv = cw.visitMethod(ACC_PUBLIC, "negativeArrayAccessCall", "([I)V", null, null);
        mv.visitCode();
        Label l0 = new Label();
        mv.visitLabel(l0);
        mv.visitLineNumber(35, l0);
        mv.visitVarInsn(ALOAD, 1);
        mv.visitInsn(ICONST_M1);
        mv.visitInsn(IALOAD);
        mv.visitVarInsn(ISTORE, 2);
        mv.visitInsn(RETURN);
        mv.visitMaxs(2, 3);
        mv.visitEnd();

        // Maybe negative access
        mv = cw.visitMethod(ACC_PUBLIC, "maybeNegativeAccess", "(I[I)V", null, null);
        mv.visitCode();
        Label l1 = new Label();
        mv.visitLabel(l1);
        mv.visitLineNumber(40, l1);
        mv.visitVarInsn(ALOAD, 2);
        mv.visitVarInsn(ILOAD, 1);
        mv.visitInsn(IALOAD);
        mv.visitVarInsn(ISTORE, 3);
        mv.visitInsn(RETURN);
        mv.visitMaxs(2, 4);
        mv.visitEnd();

        cw.visitEnd();
        return cw.toByteArray();
    }

    private byte[] createComprehensiveArrayClass() {
        ClassWriter cw = new ClassWriter(0);
        cw.visit(V1_8, ACC_PUBLIC, "de/uni_passau/fim/se2/sa/examples/ArrayTest", 
                null, "java/lang/Object", null);

        // Constructor
        MethodVisitor mv = cw.visitMethod(ACC_PUBLIC, "<init>", "()V", null, null);
        mv.visitCode();
        mv.visitVarInsn(ALOAD, 0);
        mv.visitMethodInsn(INVOKESPECIAL, "java/lang/Object", "<init>", "()V", false);
        mv.visitInsn(RETURN);
        mv.visitMaxs(1, 1);
        mv.visitEnd();

        // Test all array types - fixed to store results instead of popping
        mv = cw.visitMethod(ACC_PUBLIC, "testAllArrayTypes", "()V", null, null);
        mv.visitCode();
        
        // Create arrays
        mv.visitInsn(ICONST_5);
        mv.visitIntInsn(NEWARRAY, T_INT);
        mv.visitVarInsn(ASTORE, 1);
        
        mv.visitInsn(ICONST_5);
        mv.visitIntInsn(NEWARRAY, T_LONG);
        mv.visitVarInsn(ASTORE, 2);
        
        mv.visitInsn(ICONST_5);
        mv.visitIntInsn(NEWARRAY, T_FLOAT);
        mv.visitVarInsn(ASTORE, 3);
        
        mv.visitInsn(ICONST_5);
        mv.visitIntInsn(NEWARRAY, T_DOUBLE);
        mv.visitVarInsn(ASTORE, 4);
        
        mv.visitInsn(ICONST_5);
        mv.visitIntInsn(NEWARRAY, T_BYTE);
        mv.visitVarInsn(ASTORE, 5);
        
        mv.visitInsn(ICONST_5);
        mv.visitIntInsn(NEWARRAY, T_CHAR);
        mv.visitVarInsn(ASTORE, 6);
        
        mv.visitInsn(ICONST_5);
        mv.visitIntInsn(NEWARRAY, T_SHORT);
        mv.visitVarInsn(ASTORE, 7);

        // Test all array access types with negative index - store results
        Label l0 = new Label();
        mv.visitLabel(l0);
        mv.visitLineNumber(45, l0);
        
        // IALOAD
        mv.visitVarInsn(ALOAD, 1);
        mv.visitInsn(ICONST_M1);
        mv.visitInsn(IALOAD);
        mv.visitVarInsn(ISTORE, 8);
        
        // LALOAD
        mv.visitVarInsn(ALOAD, 2);
        mv.visitInsn(ICONST_M1);
        mv.visitInsn(LALOAD);
        mv.visitVarInsn(LSTORE, 9);
        
        // FALOAD
        mv.visitVarInsn(ALOAD, 3);
        mv.visitInsn(ICONST_M1);
        mv.visitInsn(FALOAD);
        mv.visitVarInsn(FSTORE, 11);
        
        // DALOAD
        mv.visitVarInsn(ALOAD, 4);
        mv.visitInsn(ICONST_M1);
        mv.visitInsn(DALOAD);
        mv.visitVarInsn(DSTORE, 12);
        
        // BALOAD
        mv.visitVarInsn(ALOAD, 5);
        mv.visitInsn(ICONST_M1);
        mv.visitInsn(BALOAD);
        mv.visitVarInsn(ISTORE, 14);
        
        // CALOAD
        mv.visitVarInsn(ALOAD, 6);
        mv.visitInsn(ICONST_M1);
        mv.visitInsn(CALOAD);
        mv.visitVarInsn(ISTORE, 15);
        
        // SALOAD
        mv.visitVarInsn(ALOAD, 7);
        mv.visitInsn(ICONST_M1);
        mv.visitInsn(SALOAD);
        mv.visitVarInsn(ISTORE, 16);

        mv.visitInsn(RETURN);
        mv.visitMaxs(2, 17);
        mv.visitEnd();

        cw.visitEnd();
        return cw.toByteArray();
    }

    private byte[] createArrayLoadClass() {
        ClassWriter cw = new ClassWriter(0);
        cw.visit(V1_8, ACC_PUBLIC, "de/uni_passau/fim/se2/sa/examples/ArrayLoadTest", 
                null, "java/lang/Object", null);

        // Constructor
        MethodVisitor mv = cw.visitMethod(ACC_PUBLIC, "<init>", "()V", null, null);
        mv.visitCode();
        mv.visitVarInsn(ALOAD, 0);
        mv.visitMethodInsn(INVOKESPECIAL, "java/lang/Object", "<init>", "()V", false);
        mv.visitInsn(RETURN);
        mv.visitMaxs(1, 1);
        mv.visitEnd();

        // Test array load operations
        mv = cw.visitMethod(ACC_PUBLIC, "testArrayLoads", "()V", null, null);
        mv.visitCode();
        
        // Create array
        mv.visitInsn(ICONST_5);
        mv.visitIntInsn(NEWARRAY, T_INT);
        mv.visitVarInsn(ASTORE, 1);
        
        Label l0 = new Label();
        mv.visitLabel(l0);
        mv.visitLineNumber(50, l0);
        
        // IALOAD with negative index
        mv.visitVarInsn(ALOAD, 1);
        mv.visitInsn(ICONST_M1);
        mv.visitInsn(IALOAD);
        mv.visitVarInsn(ISTORE, 2);

        mv.visitInsn(RETURN);
        mv.visitMaxs(2, 3);
        mv.visitEnd();

        cw.visitEnd();
        return cw.toByteArray();
    }

    private byte[] createEmptyMethodClass() {
        ClassWriter cw = new ClassWriter(0);
        cw.visit(V1_8, ACC_PUBLIC, "de/uni_passau/fim/se2/sa/examples/EmptyTest", 
                null, "java/lang/Object", null);

        // Constructor
        MethodVisitor mv = cw.visitMethod(ACC_PUBLIC, "<init>", "()V", null, null);
        mv.visitCode();
        mv.visitVarInsn(ALOAD, 0);
        mv.visitMethodInsn(INVOKESPECIAL, "java/lang/Object", "<init>", "()V", false);
        mv.visitInsn(RETURN);
        mv.visitMaxs(1, 1);
        mv.visitEnd();

        // Empty method
        mv = cw.visitMethod(ACC_PUBLIC, "emptyMethod", "()V", null, null);
        mv.visitCode();
        mv.visitInsn(RETURN);
        mv.visitMaxs(0, 1);
        mv.visitEnd();

        cw.visitEnd();
        return cw.toByteArray();
    }

    private byte[] createMethodWithLineNumbers() {
        ClassWriter cw = new ClassWriter(0);
        cw.visit(V1_8, ACC_PUBLIC, "de/uni_passau/fim/se2/sa/examples/LineTest", 
                null, "java/lang/Object", null);

        // Constructor
        MethodVisitor mv = cw.visitMethod(ACC_PUBLIC, "<init>", "()V", null, null);
        mv.visitCode();
        mv.visitVarInsn(ALOAD, 0);
        mv.visitMethodInsn(INVOKESPECIAL, "java/lang/Object", "<init>", "()V", false);
        mv.visitInsn(RETURN);
        mv.visitMaxs(1, 1);
        mv.visitEnd();

        // Method with multiple line numbers but no violations
        mv = cw.visitMethod(ACC_PUBLIC, "methodWithLines", "()I", null, null);
        mv.visitCode();
        
        Label l0 = new Label();
        mv.visitLabel(l0);
        mv.visitLineNumber(10, l0);
        mv.visitInsn(ICONST_1);
        mv.visitVarInsn(ISTORE, 1);
        
        Label l1 = new Label();
        mv.visitLabel(l1);
        mv.visitLineNumber(11, l1);
        mv.visitInsn(ICONST_2);
        mv.visitVarInsn(ISTORE, 2);
        
        Label l2 = new Label();
        mv.visitLabel(l2);
        mv.visitLineNumber(12, l2);
        mv.visitVarInsn(ILOAD, 1);
        mv.visitVarInsn(ILOAD, 2);
        mv.visitInsn(IADD);
        mv.visitInsn(IRETURN);
        
        mv.visitMaxs(2, 3);
        mv.visitEnd();

        cw.visitEnd();
        return cw.toByteArray();
    }

    private byte[] createSafeClass() {
        ClassWriter cw = new ClassWriter(0);
        cw.visit(V1_8, ACC_PUBLIC, "de/uni_passau/fim/se2/sa/examples/SafeTest", 
                null, "java/lang/Object", null);

        // Constructor
        MethodVisitor mv = cw.visitMethod(ACC_PUBLIC, "<init>", "()V", null, null);
        mv.visitCode();
        mv.visitVarInsn(ALOAD, 0);
        mv.visitMethodInsn(INVOKESPECIAL, "java/lang/Object", "<init>", "()V", false);
        mv.visitInsn(RETURN);
        mv.visitMaxs(1, 1);
        mv.visitEnd();

        // Safe operations
        mv = cw.visitMethod(ACC_PUBLIC, "safeOperations", "()I", null, null);
        mv.visitCode();
        Label l0 = new Label();
        mv.visitLabel(l0);
        mv.visitLineNumber(55, l0);
        mv.visitInsn(ICONST_4);
        mv.visitInsn(ICONST_2);
        mv.visitInsn(IDIV);
        mv.visitInsn(IRETURN);
        mv.visitMaxs(2, 1);
        mv.visitEnd();

        cw.visitEnd();
        return cw.toByteArray();
    }

    private byte[] createComplexClass() {
        ClassWriter cw = new ClassWriter(0);
        cw.visit(V1_8, ACC_PUBLIC, "de/uni_passau/fim/se2/sa/examples/ComplexTest", 
                null, "java/lang/Object", null);

        // Constructor
        MethodVisitor mv = cw.visitMethod(ACC_PUBLIC, "<init>", "()V", null, null);
        mv.visitCode();
        mv.visitVarInsn(ALOAD, 0);
        mv.visitMethodInsn(INVOKESPECIAL, "java/lang/Object", "<init>", "()V", false);
        mv.visitInsn(RETURN);
        mv.visitMaxs(1, 1);
        mv.visitEnd();

        // Complex method with multiple violations
        mv = cw.visitMethod(ACC_PUBLIC, "complexMethod", "([I)I", null, null);
        mv.visitCode();
        
        Label l0 = new Label();
        mv.visitLabel(l0);
        mv.visitLineNumber(60, l0);
        // Division by zero
        mv.visitInsn(ICONST_1);
        mv.visitInsn(ICONST_0);
        mv.visitInsn(IDIV);
        mv.visitVarInsn(ISTORE, 2);
        
        Label l1 = new Label();
        mv.visitLabel(l1);
        mv.visitLineNumber(61, l1);
        // Negative array access
        mv.visitVarInsn(ALOAD, 1);
        mv.visitInsn(ICONST_M1);
        mv.visitInsn(IALOAD);
        mv.visitVarInsn(ILOAD, 2);
        mv.visitInsn(IADD);
        mv.visitInsn(IRETURN);
        
        mv.visitMaxs(2, 3);
        mv.visitEnd();

        cw.visitEnd();
        return cw.toByteArray();
    }

    private void writeTestClassToDisk(String className, byte[] bytecode) throws IOException {
        Path outputDir = Paths.get("./target/test-classes");
        Files.createDirectories(outputDir);

        Path classFile = outputDir.resolve(className.replace('.', '/') + ".class");
        Files.createDirectories(classFile.getParent());
        
        try (FileOutputStream fos = new FileOutputStream(classFile.toFile())) {
            fos.write(bytecode);
        }
    }
}