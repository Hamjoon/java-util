package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.io.IOException;
import java.io.InputStream;
import java.util.Objects;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class ReflectionUtils_getClassNameFromByteCode_Test {

    /**
     * Simple class whose compiled byte‑code is used in the original test file.
     */
    static class SampleClass {
        // No members needed – the mere existence of the class is sufficient.
    }

    /**
     * Reads the {@code .class} file of the supplied class into a byte array.
     *
     * @param clazz class whose compiled byte‑code should be loaded
     * @return byte array containing the class file contents
     * @throws IOException if the class resource cannot be read
     */
    private static byte[] readClassBytes(Class<?> clazz) throws IOException {
        /*
         * The original implementation used {@code clazz.getSimpleName() + ".class"} which
         * works only for top‑level classes.  For inner classes (like the one used in this
         * test) the generated class file name contains the outer class name and a '$'.
         * Using the fully‑qualified binary name converted to a resource path works for
         * both top‑level and inner classes.
         */
        String resourceName = clazz.getName().replace('.', '/').concat(".class");
        try (InputStream is = Objects.requireNonNull(clazz.getClassLoader().getResourceAsStream(resourceName), () -> "Class resource not found: " + resourceName)) {
            return is.readAllBytes();
        }
    }

    /**
     * Helper that converts an {@code int[]} (0‑255 values) to a {@code byte[]}
     */
    private static byte[] toByteArray(int[] ints) {
        if (ints == null) {
            return null;
        }
        byte[] bytes = new byte[ints.length];
        for (int i = 0; i < ints.length; i++) {
            bytes[i] = (byte) ints[i];
        }
        return bytes;
    }

    private static Stream<Arguments> normalClassNameProvider() {
        return Stream.of(Arguments.of(new int[] { // magic
        0xCA, // magic
        0xFE, // magic
        0xBA, // magic
        0xBE, // minor version
        0, // minor version
        0, // major version (Java 8)
        0, // major version (Java 8)
        52, // constant‑pool count = 3 (index 0 unused)
        0, // constant‑pool count = 3 (index 0 unused)
        3, // #1 = UTF8 length = 16
        1, // #1 = UTF8 length = 16
        0, // #1 = UTF8 length = 16
        16, // "com/example/Test"
        99, // "com/example/Test"
        111, // "com/example/Test"
        109, // "com/example/Test"
        47, // "com/example/Test"
        101, // "com/example/Test"
        120, // "com/example/Test"
        97, // "com/example/Test"
        109, // "com/example/Test"
        112, // "com/example/Test"
        108, // "com/example/Test"
        101, // "com/example/Test"
        47, // "com/example/Test"
        84, // "com/example/Test"
        101, // "com/example/Test"
        115, // "com/example/Test"
        116, // #2 = CLASS referencing #1
        7, // #2 = CLASS referencing #1
        0, // #2 = CLASS referencing #1
        1, // access flags (unused)
        0, // access flags (unused)
        33, // this_class = #2
        0, // this_class = #2
        2 }, "com.example.Test"), Arguments.of(new int[] { 0xCA, 0xFE, 0xBA, 0xBE, 0, 0, 0, 52, 0, 3, // UTF8 length = 23
        1, // UTF8 length = 23
        0, // UTF8 length = 23
        23, // "org/example/Outer$Inner"
        111, // "org/example/Outer$Inner"
        114, // "org/example/Outer$Inner"
        103, // "org/example/Outer$Inner"
        47, // "org/example/Outer$Inner"
        101, // "org/example/Outer$Inner"
        120, // "org/example/Outer$Inner"
        97, // "org/example/Outer$Inner"
        109, // "org/example/Outer$Inner"
        112, // "org/example/Outer$Inner"
        108, // "org/example/Outer$Inner"
        101, // "org/example/Outer$Inner"
        47, // "org/example/Outer$Inner"
        79, // "org/example/Outer$Inner"
        117, // "org/example/Outer$Inner"
        116, // "org/example/Outer$Inner"
        101, // "org/example/Outer$Inner"
        114, // "org/example/Outer$Inner"
        36, // "org/example/Outer$Inner"
        73, // "org/example/Outer$Inner"
        110, // "org/example/Outer$Inner"
        110, // "org/example/Outer$Inner"
        101, // "org/example/Outer$Inner"
        114, 7, 0, 1, 0, 33, 0, 2 }, "org.example.Outer$Inner"));
    }

    private static Stream<Arguments> unrecognizedTagProvider() {
        return Stream.of(Arguments.of(new int[] { 0xCA, 0xFE, 0xBA, 0xBE, 0, 0, 0, 52, 0, 3, 0x63, 0, 16, 99, 111, 109, 47, 101, 120, 97, 109, 112, 108, 101, 47, 84, 101, 115, 116, 7, 0, 1, 0, 33, 0, 2 }, IllegalStateException.class));
    }

    private static Stream<Arguments> longConstantProvider() {
        return Stream.of(Arguments.of(new int[] { 0xCA, 0xFE, 0xBA, 0xBE, 0, 0, 0, 52, // constant‑pool count = 5 (includes two extra slots for LONG)
        0, // constant‑pool count = 5 (includes two extra slots for LONG)
        5, 1, 0, 16, 99, 111, 109, 47, 101, 120, 97, 109, 112, 108, 101, 47, 84, 101, 115, 116, // CONSTANT_LONG tag
        5, // 8‑byte value (ignored)
        0, // 8‑byte value (ignored)
        0, // 8‑byte value (ignored)
        0, // 8‑byte value (ignored)
        0, // 8‑byte value (ignored)
        0, // 8‑byte value (ignored)
        0, // 8‑byte value (ignored)
        0, // 8‑byte value (ignored)
        0, // padding slot (skipped)
        1, // CLASS referencing UTF8 #1
        7, // CLASS referencing UTF8 #1
        0, // CLASS referencing UTF8 #1
        1, 0, 33, 0, 2 }, "com.example.Test"));
    }

    private static Stream<Arguments> doubleConstantProvider() {
        return Stream.of(Arguments.of(new int[] { 0xCA, 0xFE, 0xBA, 0xBE, 0, 0, 0, 52, 0, 5, 1, 0, 16, 99, 111, 109, 47, 101, 120, 97, 109, 112, 108, 101, 47, 84, 101, 115, 116, // CONSTANT_DOUBLE tag
        6, // 8‑byte value (ignored)
        0, // 8‑byte value (ignored)
        0, // 8‑byte value (ignored)
        0, // 8‑byte value (ignored)
        0, // 8‑byte value (ignored)
        0, // 8‑byte value (ignored)
        0, // 8‑byte value (ignored)
        0, // 8‑byte value (ignored)
        0, 7, 0, 1, 0, 33, 0, 2 }, "com.example.Test"));
    }

    private static Stream<Arguments> methodHandleProvider() {
        return Stream.of(Arguments.of(new int[] { 0xCA, 0xFE, 0xBA, 0xBE, 0, 0, 0, 52, 0, 4, 1, 0, 16, 99, 111, 109, 47, 101, 120, 97, 109, 112, 108, 101, 47, 84, 101, 115, 116, 7, 0, 1, // METHODHANDLE tag
        15, // reference_kind (ignored)
        1, // reference_index (ignored)
        0, // reference_index (ignored)
        1, 0, 33, 0, 2 }, "com.example.Test"));
    }

    private static Stream<Arguments> emptyByteArrayProvider() {
        return Stream.of(Arguments.of(new int[] {}, IOException.class));
    }

    private static Stream<Arguments> insufficientHeaderProvider() {
        return Stream.of(Arguments.of(new int[] { 0xCA, 0xFE, 0xBA, 0xBE }, IOException.class));
    }

    private static Stream<Arguments> negativeCpCountProvider() {
        return Stream.of(Arguments.of(new int[] { 0xCA, 0xFE, 0xBA, 0xBE, 0, 0, 0, 52, 0, 0 }, NegativeArraySizeException.class));
    }

    private static Stream<Arguments> invalidThisClassProvider() {
        return Stream.of(Arguments.of(new int[] { 0xCA, 0xFE, 0xBA, 0xBE, 0, 0, 0, 52, 0, 3, 1, 0, 16, 99, 111, 109, 47, 101, 120, 97, 109, 112, 108, 101, 47, 84, 101, 115, 116, 7, 0, 1, 0, 33, // this_class = 3 → out of bounds
        0, // this_class = 3 → out of bounds
        3 }, ArrayIndexOutOfBoundsException.class));
    }

    private static Stream<Arguments> nullArgumentProvider() {
        return Stream.of(Arguments.of(null, NullPointerException.class));
    }

    private static Stream<Arguments> eofBeforeCpEntryProvider() {
        return Stream.of(Arguments.of(new int[] { 0xCA, 0xFE, 0xBA, 0xBE, 0, 0, 0, 52, // constant‑pool count = 2 (one usable entry)
        0, // constant‑pool count = 2 (one usable entry)
        2, // stream ends – no tag byte
        2 }, IllegalStateException.class));
    }

    private static Stream<Arguments> missingUtf8Provider() {
        return Stream.of(Arguments.of(new int[] { 0xCA, 0xFE, 0xBA, 0xBE, 0, 0, 0, 52, 0, 3, // UTF8 length = 4
        1, // UTF8 length = 4
        0, // UTF8 length = 4
        4, // "Test"
        84, // "Test"
        101, // "Test"
        115, // "Test"
        116, // CLASS referencing index 2 (which is NOT a UTF8)
        7, // CLASS referencing index 2 (which is NOT a UTF8)
        0, // CLASS referencing index 2 (which is NOT a UTF8)
        2, 0, 33, 0, 2 }, NullPointerException.class));
    }

    private static Stream<Arguments> zeroThisClassProvider() {
        return Stream.of(Arguments.of(new int[] { 0xCA, 0xFE, 0xBA, 0xBE, 0, 0, 0, 52, 0, 3, 1, 0, 4, 84, 101, 115, 116, 7, 0, 1, 0, 33, // this_class = 0 → illegal
        0, // this_class = 0 → illegal
        0 }, ArrayIndexOutOfBoundsException.class));
    }

    @Test
    void getClassNameFromByteCode_validClass_returnsCorrectName() throws IOException {
        byte[] byteCode = readClassBytes(SampleClass.class);
        String extractedName = ReflectionUtils.getClassNameFromByteCode(byteCode);
        assertEquals(SampleClass.class.getName(), extractedName, "The class name extracted from byte‑code should be the fully qualified name");
    }

    @Test
    void getClassNameFromByteCode_invalidByteArray_throwsIOException() {
        byte[] malformed = new byte[0];
        assertThrows(IOException.class, () -> ReflectionUtils.getClassNameFromByteCode(malformed), "An empty byte array should cause an IOException while parsing the class file");
    }

    @Test
    void getClassNameFromByteCode_randomData_throwsIllegalStateException() {
        byte[] random = new byte[] { (byte) 0xCA, (byte) 0xFE, (byte) 0xBA, (byte) 0xBE, 0, 0, 0, 52, // constant‑pool count = 1 (invalid)
        0, // constant‑pool count = 1 (invalid)
        1, // no entries – malformed
        0 };
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> ReflectionUtils.getClassNameFromByteCode(random), "Malformed constant‑pool data should result in IllegalStateException");
        assertTrue(ex.getMessage().contains("Invalid constant pool count") || ex.getMessage().contains("Unrecognized constant pool tag"));
    }

    @ParameterizedTest(name = "[{index}] Normal class name extraction")
    @MethodSource("normalClassNameProvider")
    void getClassNameFromByteCode_normalClassNameExtraction(int[] byteInts, String expected) throws IOException {
        byte[] byteCode = toByteArray(byteInts);
        String actual = ReflectionUtils.getClassNameFromByteCode(byteCode);
        assertEquals(expected, actual);
    }

    @ParameterizedTest(name = "[{index}] Unrecognized constant‑pool tag")
    @MethodSource("unrecognizedTagProvider")
    void getClassNameFromByteCode_unrecognizedConstantTag(int[] byteInts, Class<? extends Throwable> expectedException) {
        byte[] byteCode = toByteArray(byteInts);
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> ReflectionUtils.getClassNameFromByteCode(byteCode));
        assertTrue(ex.getMessage().contains("Unrecognized constant pool tag"));
    }

    @ParameterizedTest(name = "[{index}] Handling of 8‑byte CONSTANT_LONG")
    @MethodSource("longConstantProvider")
    void getClassNameFromByteCode_longConstant(int[] byteInts, String expected) throws IOException {
        byte[] byteCode = toByteArray(byteInts);
        String actual = ReflectionUtils.getClassNameFromByteCode(byteCode);
        assertEquals(expected, actual);
    }

    @ParameterizedTest(name = "[{index}] Handling of 8‑byte CONSTANT_DOUBLE")
    @MethodSource("doubleConstantProvider")
    void getClassNameFromByteCode_doubleConstant(int[] byteInts, String expected) throws IOException {
        byte[] byteCode = toByteArray(byteInts);
        String actual = ReflectionUtils.getClassNameFromByteCode(byteCode);
        assertEquals(expected, actual);
    }

    @ParameterizedTest(name = "[{index}] MethodHandle constant processing")
    @MethodSource("methodHandleProvider")
    void getClassNameFromByteCode_methodHandle(int[] byteInts, String expected) throws IOException {
        byte[] byteCode = toByteArray(byteInts);
        String actual = ReflectionUtils.getClassNameFromByteCode(byteCode);
        assertEquals(expected, actual);
    }

    @ParameterizedTest(name = "[{index}] Empty byte array")
    @MethodSource("emptyByteArrayProvider")
    void getClassNameFromByteCode_emptyByteArray(int[] byteInts, Class<? extends Throwable> expected) {
        byte[] byteCode = toByteArray(byteInts);
        assertThrows(expected, () -> ReflectionUtils.getClassNameFromByteCode(byteCode));
    }

    @ParameterizedTest(name = "[{index}] Insufficient header")
    @MethodSource("insufficientHeaderProvider")
    void getClassNameFromByteCode_insufficientHeader(int[] byteInts, Class<? extends Throwable> expected) {
        byte[] byteCode = toByteArray(byteInts);
        assertThrows(expected, () -> ReflectionUtils.getClassNameFromByteCode(byteCode));
    }

    @ParameterizedTest(name = "[{index}] Negative constant‑pool count")
    @MethodSource("negativeCpCountProvider")
    void getClassNameFromByteCode_negativeConstantPoolCount(int[] byteInts, Class<? extends Throwable> expected) {
        byte[] byteCode = toByteArray(byteInts);
        assertThrows(expected, () -> ReflectionUtils.getClassNameFromByteCode(byteCode));
    }

    @ParameterizedTest(name = "[{index}] Invalid this_class index (out of bounds)")
    @MethodSource("invalidThisClassProvider")
    void getClassNameFromByteCode_invalidThisClassIndex(int[] byteInts, Class<? extends Throwable> expected) {
        byte[] byteCode = toByteArray(byteInts);
        assertThrows(expected, () -> ReflectionUtils.getClassNameFromByteCode(byteCode));
    }

    @ParameterizedTest(name = "[{index}] Null byteCode argument")
    @MethodSource("nullArgumentProvider")
    void getClassNameFromByteCode_nullArgument(int[] byteInts, Class<? extends Throwable> expected) {
        byte[] byteCode = toByteArray(byteInts);
        assertThrows(expected, () -> ReflectionUtils.getClassNameFromByteCode(byteCode));
    }

    @ParameterizedTest(name = "[{index}] EOF before constant‑pool entry")
    @MethodSource("eofBeforeCpEntryProvider")
    void getClassNameFromByteCode_eofBeforeConstantPoolEntry(int[] byteInts, Class<? extends Throwable> expected) {
        byte[] byteCode = toByteArray(byteInts);
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> ReflectionUtils.getClassNameFromByteCode(byteCode));
        assertTrue(ex.getMessage().contains("Unrecognized constant pool tag"));
    }

    @ParameterizedTest(name = "[{index}] Missing UTF8 constant for class name")
    @MethodSource("missingUtf8Provider")
    void getClassNameFromByteCode_missingUtf8Constant(int[] byteInts, Class<? extends Throwable> expected) {
        byte[] byteCode = toByteArray(byteInts);
        assertThrows(expected, () -> ReflectionUtils.getClassNameFromByteCode(byteCode));
    }

    @ParameterizedTest(name = "[{index}] Zero this_class index")
    @MethodSource("zeroThisClassProvider")
    void getClassNameFromByteCode_zeroThisClassIndex(int[] byteInts, Class<? extends Throwable> expected) {
        byte[] byteCode = toByteArray(byteInts);
        assertThrows(expected, () -> ReflectionUtils.getClassNameFromByteCode(byteCode));
    }
}
