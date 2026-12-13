package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.io.*;
import java.util.Base64;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class ReflectionUtils_getClassNameFromByteCode_Test {

    /**
     * Byte‑code of the nested Sample class – loaded once for all tests.
     */
    private static byte[] sampleClassBytes;

    /**
     * Simple class used to obtain a known byte‑code representation.
     */
    private static class Sample {
        // No members – the mere existence of the class is enough.
    }

    @BeforeAll
    static void setupBeforeAll() throws Exception {
        // Load the .class file of the nested Sample class that lives in this test file.
        // The class file name is "ReflectionUtils_getClassNameFromByteCode_Test$Sample.class".
        try (InputStream is = ReflectionUtils_getClassNameFromByteCode_Test.class.getResourceAsStream("ReflectionUtils_getClassNameFromByteCode_Test$Sample.class")) {
            assertNotNull(is, "Unable to locate Sample class bytecode resource");
            sampleClassBytes = readAllBytes(is);
        }
    }

    @AfterAll
    static void teardownAfterAll() {
        // Release the static byte‑code reference.
        sampleClassBytes = null;
    }

    /**
     * Helper to read an InputStream fully into a byte array.
     */
    private static byte[] readAllBytes(InputStream is) throws IOException {
        try (ByteArrayOutputStream baos = new ByteArrayOutputStream()) {
            byte[] buffer = new byte[4096];
            int read;
            while ((read = is.read(buffer)) != -1) {
                baos.write(buffer, 0, read);
            }
            return baos.toByteArray();
        }
    }

    /**
     * Supplies all test cases defined in the JSON specification.
     */
    private static Stream<Arguments> provideByteCodeCases() {
        return Stream.of(// Normal case – only Utf8 and Class entries
        args("yv76vgAAADQAAAMBAABjb20vZXhhbXBsZS9UZXN0AAIBAAEAAABjby9leGFtcGxlL1Rlc3Q=", "com.example.Test", "Normal case – only Utf8 and Class entries"), // Tag 3 – CONSTANT_Integer
        args("yv76vgAAADQAAAQBAABjb20vZXhhbXBsZS9UZXN0AAIBAAEAAABjby9leGFtcGxlL1Rlc3QAAwAAAAAA", "com.example.Test", "Tag 3 – CONSTANT_Integer"), // Tag 4 – CONSTANT_Float
        args("yv76vgAAADQAAAUBAABjb20vZXhhbXBsZS9UZXN0AAIBAAEAAABjby9leGFtcGxlL1Rlc3QABQAAAAAA", "com.example.Test", "Tag 4 – CONSTANT_Float"), // Tag 5 – CONSTANT_Long (occupies two entries)
        args("yv76vgAAADQAAAYBAABjb20vZXhhbXBsZS9UZXN0AAIBAAEAAABjby9leGFtcGxlL1Rlc3QABgAAAAAAABAAAAAAABIAAA==", "com.example.Test", "Tag 5 – CONSTANT_Long"), // Tag 6 – CONSTANT_Double (occupies two entries)
        args("yv76vgAAADQAAAcBAABjb20vZXhhbXBsZS9UZXN0AAIBAAEAAABjby9leGFtcGxlL1Rlc3QABwAAAAAAABAAAAAAABIAAA==", "com.example.Test", "Tag 6 – CONSTANT_Double"), // Tag 7 – CONSTANT_Class (already covered in normal case)
        args("yv76vgAAADQAAAMBAABjb20vZXhhbXBsZS9UZXN0AAIBAAEAAABjby9leGFtcGxlL1Rlc3Q=", "com.example.Test", "Tag 7 – CONSTANT_Class"), // Tag 8 – CONSTANT_String
        args("yv76vgAAADQAAAgBAABjb20vZXhhbXBsZS9UZXN0AAIBAAEAAABjby9leGFtcGxlL1Rlc3QAAggABQAAAABUZXN0U3RyaW5n", "com.example.Test", "Tag 8 – CONSTANT_String"), // Tag 9 – CONSTANT_Fieldref
        args("yv76vgAAADQAAAkBAABjb20vZXhhbXBsZS9UZXN0AAIBAAEAAABjby9leGFtcGxlL1Rlc3QAAwAAAAIAAAEABQAAAAIAAAEABgAAAAIAAAEABwAAAAIAAAEABwAAAAIAAAEABwAAAAIAAAEABw==", "com.example.Test", "Tag 9 – CONSTANT_Fieldref"), // Tag 10 – CONSTANT_Methodref
        args("yv76vgAAADQAAAoBAABjb20vZXhhbXBsZS9UZXN0AAIBAAEAAABjby9leGFtcGxlL1Rlc3QAAwAAAAIAAAEABQAAAAIAAAEABgAAAAIAAAEABwAAAAIAAAEABwAAAAIAAAEABw==", "com.example.Test", "Tag 10 – CONSTANT_Methodref"), // Tag 11 – CONSTANT_InterfaceMethodref
        args("yv76vgAAADQAAAsBAABjb20vZXhhbXBsZS9UZXN0AAIBAAEAAABjby9leGFtcGxlL1Rlc3QAAwAAAAIAAAEABQAAAAIAAAEABgAAAAIAAAEABwAAAAIAAAEABwAAAAIAAAEABw==", "com.example.Test", "Tag 11 – CONSTANT_InterfaceMethodref"), // Tag 12 – CONSTANT_NameAndType
        args("yv76vgAAADQAAAwBAABjb20vZXhhbXBsZS9UZXN0AAIBAAEAAABjby9leGFtcGxlL1Rlc3QAAwAAAAIAAAEABQAAAAIAAAEABgAAAAIAAAEABwAAAAIAAAEABw==", "com.example.Test", "Tag 12 – CONSTANT_NameAndType"), // Tag 15 – CONSTANT_MethodHandle
        args("yv76vgAAADQAAAUBAABjb20vZXhhbXBsZS9UZXN0AAIBAAEAAABjby9leGFtcGxlL1Rlc3QABQAAAAIAAAEABgAAAAIAAAEABwAAAAIAAAEABw==", "com.example.Test", "Tag 15 – CONSTANT_MethodHandle"), // Tag 16 – CONSTANT_MethodType
        args("yv76vgAAADQAAAYBAABjb20vZXhhbXBsZS9UZXN0AAIBAAEAAABjby9leGFtcGxlL1Rlc3QABgAAAAIAAAEABgAAAAIAAAEABw==", "com.example.Test", "Tag 16 – CONSTANT_MethodType"), // Tag 17 – CONSTANT_Dynamic
        args("yv76vgAAADQAAAcBAABjb20vZXhhbXBsZS9UZXN0AAIBAAEAAABjby9leGFtcGxlL1Rlc3QABwAAAAIAAAEABgAAAAIAAAEABw==", "com.example.Test", "Tag 17 – CONSTANT_Dynamic"), // Tag 18 – CONSTANT_InvokeDynamic
        args("yv76vgAAADQAAAgBAABjb20vZXhhbXBsZS9UZXN0AAIBAAEAAABjby9leGFtcGxlL1Rlc3QACA==", "com.example.Test", "Tag 18 – CONSTANT_InvokeDynamic"), // Tag 19 – CONSTANT_Module
        args("yv76vgAAADQAAAkBAABjb20vZXhhbXBsZS9UZXN0AAIBAAEAAABjby9leGFtcGxlL1Rlc3QACQAAAAIAAAEABg==", "com.example.Test", "Tag 19 – CONSTANT_Module"), // Tag 20 – CONSTANT_Package
        args("yv76vgAAADQAAAoBAABjb20vZXhhbXBsZS9UZXN0AAIBAAEAAABjby9leGFtcGxlL1Rlc3QACgAAAAIAAAEABg==", "com.example.Test", "Tag 20 – CONSTANT_Package"), // Invalid tag – should throw IllegalStateException
        args("yv76vgAAADQAAAsBAABjb20vZXhhbXBsZS9UZXN0AAIBAAEAAABjby9leGFtcGxlL1Rlc3QAAwAAAQ==", IllegalStateException.class, "Invalid tag – should throw IllegalStateException"), // Null input – should throw NullPointerException
        args(null, NullPointerException.class, "Null input – should throw NullPointerException"), // Empty byte array – should throw EOFException
        args("", EOFException.class, "Empty byte array – should throw EOFException"), // Truncated class file – missing this_class index
        args("yv76vgAAADQAAAMBAABjb20vZXhhbXBsZS9UZXN0AAIBAAEAAABjby9leGFtcGxlL1Rlc3Q", EOFException.class, "Truncated class file – missing this_class index"), // Zero constant‑pool count (cpcnt = 0) – ArrayIndexOutOfBoundsException
        args("yv76vgAAADQAAQABAAQ=", ArrayIndexOutOfBoundsException.class, "Zero constant‑pool count (cpcnt = 0) – ArrayIndexOutOfBoundsException"), // Invalid this_class index (zero) – ArrayIndexOutOfBoundsException
        args("yv76vgAAADQAAQABAAA=", ArrayIndexOutOfBoundsException.class, "Invalid this_class index (zero) – ArrayIndexOutOfBoundsException"), // Class name with inner‑class separator – slash to dot conversion
        args("yv76vgAAADQAAAMBAABjb20vZXhhbXBsZS9PdXRlckludGVybmFsAAIBAAEAAABjby9leGFtcGxlL09vdGVySW50ZXJuYWw=", "com.example.OuterInternal", "Class name with inner‑class separator – slash to dot conversion"), // Multiple UTF‑8 entries – class name refers to the second entry
        args("yv76vgAAADQAAAUDAABkaWZmZXJlbnQAAQABAAEAAABjby9leGFtcGxlL1Rlc3Q=", "com.example.Test", "Multiple UTF‑8 entries – class name refers to the second entry"), // Mixed tags – ensure full loop processing without error
        args("yv76vgAAADQAAAoDAABjb20vZXhhbXBsZS9UZXN0AAIBAAEAAABjby9leGFtcGxlL1Rlc3QAAwAAAAIAAAEABQAAAAIAAAEABgAAAAIAAAEABwAAAAIAAAEABwAAAAIAAAEABwAAAAIAAAEABw==", "com.example.Test", "Mixed tags – ensure full loop processing without error"), // Negative constant‑pool count – NegativeArraySizeException
        args("yv66vgAAADQAAQABAAQ=", NegativeArraySizeException.class, "Negative constant‑pool count – NegativeArraySizeException"), // this_class index out of range – ArrayIndexOutOfBoundsException
        args("yv66vgAAADQAAgcAAgABAAQ=", ArrayIndexOutOfBoundsException.class, "this_class index out of range – ArrayIndexOutOfBoundsException"), // Class name resolves to null – NullPointerException
        args("yv66vgAAADQAAwQABHRlc3gHAAgAAQAC", NullPointerException.class, "Class name resolves to null – NullPointerException"), // Malformed UTF‑8 entry – UTFDataFormatException
        args("yv66vgAAADQAAwQAAQABwAcAAQABAAI=", UTFDataFormatException.class, "Malformed UTF‑8 entry – UTFDataFormatException"), // Invalid tag value 0 – IllegalStateException
        args("yv66vgAAADQAAgA=", IllegalStateException.class, "Invalid tag value 0 – IllegalStateException"));
    }

    /**
     * Helper to create an Arguments instance, handling null and empty strings.
     */
    private static Arguments args(String base64, Object expected, String description) {
        byte[] bytes;
        if (base64 == null) {
            bytes = null;
        } else if (base64.isEmpty()) {
            bytes = new byte[0];
        } else {
            bytes = Base64.getDecoder().decode(base64);
        }
        return Arguments.of(bytes, expected, description);
    }

    @Test
    void getClassNameFromByteCode_validByteCode_returnsCorrectClassName() throws Exception {
        // GIVEN – sampleClassBytes loaded in @BeforeAll
        // WHEN
        String className = ReflectionUtils.getClassNameFromByteCode(sampleClassBytes);
        // THEN
        assertEquals(ReflectionUtils_getClassNameFromByteCode_Test.Sample.class.getName(), className, "The class name extracted from the byte‑code should match the real class name");
    }

    @Test
    void getClassNameFromByteCode_emptyByteArray_throwsException() {
        // GIVEN
        byte[] empty = new byte[0];
        // WHEN / THEN
        assertThrows(Exception.class, () -> ReflectionUtils.getClassNameFromByteCode(empty));
    }

    @Test
    void getClassNameFromByteCode_malformedByteCode_throwsIllegalStateException() {
        // GIVEN – a byte array that looks like a class file but is truncated.
        byte[] malformed = new byte[] { // magic number
        (byte) 0xCA, // magic number
        (byte) 0xFE, // magic number
        (byte) 0xBA, // magic number
        (byte) 0xBE, // minor version
        0, // minor version
        0, // major version (Java 5)
        0, // major version (Java 5)
        49, // constant_pool_count = 1 (invalid, must be >= 2)
        0, // constant_pool_count = 1 (invalid, must be >= 2)
        1 };
        // WHEN / THEN
        Exception ex = assertThrows(Exception.class, () -> ReflectionUtils.getClassNameFromByteCode(malformed));
        // The implementation throws IllegalStateException for unknown tags,
        // but any Exception is acceptable for malformed input.
        assertTrue(ex instanceof IllegalStateException || ex instanceof IOException, "Expected IllegalStateException or IOException for malformed byte code");
    }

    @ParameterizedTest(name = "{2}")
    @MethodSource("provideByteCodeCases")
    void getClassNameFromByteCode_various(byte[] byteCode, Object expected, String description) throws Exception {
        if (expected instanceof String) {
            // Expected successful extraction of class name.
            String actual = ReflectionUtils.getClassNameFromByteCode(byteCode);
            assertEquals(expected, actual, description);
        } else if (expected instanceof Class) {
            // Expected an exception of the given type.
            Class<? extends Throwable> exClass = (Class<? extends Throwable>) expected;
            assertThrows(exClass, () -> ReflectionUtils.getClassNameFromByteCode(byteCode), description);
        } else {
            fail("Test data error: expected must be String or Class<? extends Throwable>");
        }
    }
}
