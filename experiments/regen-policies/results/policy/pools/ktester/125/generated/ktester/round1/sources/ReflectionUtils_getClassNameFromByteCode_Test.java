package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.io.IOException;
import java.io.InputStream;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.io.EOFException;
import java.lang.reflect.InvocationTargetException;
import java.util.stream.Stream;
import org.junit.jupiter.params.provider.Arguments;

@ExtendWith(MockitoExtension.class)
class ReflectionUtils_getClassNameFromByteCode_Test {

    /**
     * Byte‑code of a known class that will be used for the positive test case.
     */
    private static byte[] reflectionUtilsByteCode;

    /**
     * Expected fully‑qualified class name for the above byte‑code.
     */
    private static final String EXPECTED_CLASS_NAME = "com.cedarsoftware.util.ReflectionUtils";

    @BeforeAll
    static void setupBeforeAll() throws IOException {
        // Load the .class file of ReflectionUtils from the same class‑loader.
        try (InputStream is = ReflectionUtils.class.getResourceAsStream("/com/cedarsoftware/util/ReflectionUtils.class")) {
            assertNotNull(is, "Unable to locate ReflectionUtils.class on the classpath");
            reflectionUtilsByteCode = is.readAllBytes();
        }
    }

    @AfterAll
    static void teardownAfterAll() {
        // Release the static byte‑code reference for GC (optional).
        reflectionUtilsByteCode = null;
    }

    /**
     * Provides arguments for successful extraction tests.
     */
    private static Stream<Arguments> successfulExtractionProvider() {
        return Stream.of(// Group: Class name extraction
        Arguments.of("Parses a minimal class file where the constant pool contains a UTF8 entry for the class name and a CLASS entry that references it.", hexToBytes("CAFEBABE000000340003010010636F6D2F6578616D706C652F54657374070001210002"), "com.example.Test"), Arguments.of("Includes a CONSTANT_LONG entry (tag 5) which occupies two constant‑pool slots. The test ensures the loop correctly increments the index (i++) for 8‑byte constants and still retrieves the class name correctly.", hexToBytes("CAFEBABE000000340005010015636F6D2F6578616D706C652F4C6F6E67436C61737307000105000000000000000000210002"), "com.example.LongClass"), // Group: Additional class name extraction
        Arguments.of("Class file contains a CONSTANT_STRING entry (tag 8) referencing a UTF8 string. The method should ignore the STRING constant and correctly return the class name.", hexToBytes("CAFEBABE000000340005010016636F6D2F6578616D706C652F57697468437472696E6707000101000568656C6C6F080003002100020000"), "com.example.WithString"), Arguments.of("Class file includes a CONSTANT_DOUBLE entry (tag 6) which occupies two constant‑pool slots. The loop must skip the extra slot and still resolve the class name.", hexToBytes("CAFEBABE000000340005011700636F6D2F6578616D706C652F446F75626C65436C617373070001060000000000000000002100020000"), "com.example.DoubleClass"), Arguments.of("Class name contains an inner‑class separator '$'. The method should replace '/' with '.' but leave '$' untouched.", hexToBytes("CAFEBABE000000340005011700636F6D2F6578616D706C652F4F7574657224496E6E657207000102100020000"), "com.example.Outer$Inner"));
    }

    /**
     * Provides arguments for exception‑expectation tests.
     */
    private static Stream<Arguments> exceptionProvider() {
        return Stream.of(// Group: Error handling
        Arguments.of("Uses an unrecognised constant‑pool tag (0x63). The method should hit the default branch of the switch statement and throw an IllegalStateException.", hexToBytes("CAFEBABE00000034000263"), IllegalStateException.class), // Group: Boundary conditions
        Arguments.of("Empty byte array leads to premature end‑of‑file while reading the magic number; the method should propagate an EOFException (subclass of IOException).", new byte[0], EOFException.class), Arguments.of("Passing null as the byteCode argument causes ByteArrayInputStream to throw NullPointerException.", null, NullPointerException.class), Arguments.of("Constant‑pool count is 1 (no entries). The method later indexes into the empty 'classes' array, causing an ArrayIndexOutOfBoundsException.", hexToBytes("CAFEBABE000000340001002100010000"), ArrayIndexOutOfBoundsException.class), Arguments.of("CLASS entry references a name_index (4) that is outside the actual constant‑pool range (cpcnt = 3). Accessing strings[3] throws ArrayIndexOutOfBoundsException.", hexToBytes("CAFEBABE0000003400040100014107000401000142002100020000"), ArrayIndexOutOfBoundsException.class), // Group: Invalid constant pool count
        Arguments.of("constant_pool_count is zero, so cpcnt becomes -1 and the array allocation throws NegativeArraySizeException before any further processing.", hexToBytes("CAFEBABE000000340000"), NegativeArraySizeException.class), // Group: Undefined constant tag (zero)
        Arguments.of("Tag value 0 is not defined in the constant‑pool specification; the switch default branch throws IllegalStateException.", hexToBytes("CAFEBABE00000034000200"), IllegalStateException.class), // Group: Undefined constant tag (13)
        Arguments.of("Tag value 13 (0x0D) is also undefined; the method should hit the default case and raise IllegalStateException.", hexToBytes("CAFEBABE0000003400020D"), IllegalStateException.class), // Group: EOF during tag read
        Arguments.of("Constant‑pool count indicates one entry, but the byte array ends before the tag byte can be read; dis.read() returns -1, causing IllegalStateException with tag -1.", hexToBytes("CAFEBABE000000340002"), IllegalStateException.class), // Group: Malformed UTF8 constant
        Arguments.of("A CONSTANT_UTF8 entry contains an invalid modified UTF‑8 byte sequence (0xC0) which triggers UTFDataFormatException when readUTF() is invoked.", hexToBytes("CAFEBABE000000340002010001C0"), java.io.UTFDataFormatException.class), // Group: Zero this_class index
        Arguments.of("this_class index is 0, so the code attempts to access classes[-1] leading to ArrayIndexOutOfBoundsException.", hexToBytes("CAFEBABE000000340003070002010010636F6D2F6578616D706C652F54657374002100000000"), ArrayIndexOutOfBoundsException.class));
    }

    /**
     * Converts a hex string (e.g. "CAFEBABE") into a byte array.
     *
     * @param hex the hex string; may be empty or null
     * @return the corresponding byte array, or {@code null} if the input is {@code null}
     */
    private static byte[] hexToBytes(String hex) {
        if (hex == null) {
            return null;
        }
        if (hex.isEmpty()) {
            return new byte[0];
        }
        int len = hex.length();
        if (len % 2 != 0) {
            throw new IllegalArgumentException("Hex string must have an even number of characters");
        }
        byte[] data = new byte[len / 2];
        for (int i = 0; i < data.length; i++) {
            int hi = Character.digit(hex.charAt(i * 2), 16);
            int lo = Character.digit(hex.charAt(i * 2 + 1), 16);
            if (hi == -1 || lo == -1) {
                throw new IllegalArgumentException("Invalid hex character at position " + (i * 2));
            }
            data[i] = (byte) ((hi << 4) + lo);
        }
        return data;
    }

    /**
     * Positive test – verifies that the utility correctly extracts the class name
     * from a valid class file byte‑code.
     */
    @Test
    void getClassNameFromByteCode_validByteCode_returnsClassName() throws IOException {
        String className = ReflectionUtils.getClassNameFromByteCode(reflectionUtilsByteCode);
        assertEquals(EXPECTED_CLASS_NAME, className, "The extracted class name should match the fully‑qualified name of the class");
    }

    /**
     * Negative test – an empty byte array does not represent a valid class file.
     * The method is expected to throw an {@link IOException} (or a subclass thereof)
     * when it cannot read the required structure.
     */
    @Test
    void getClassNameFromByteCode_emptyByteArray_throwsIOException() {
        byte[] empty = new byte[0];
        assertThrows(IOException.class, () -> ReflectionUtils.getClassNameFromByteCode(empty), "An empty byte array should cause an IOException");
    }

    /**
     * Negative test – malformed byte‑code (e.g., a single non‑zero byte) should also
     * result in an {@link IOException}.
     */
    @Test
    void getClassNameFromByteCode_malformedByteArray_throwsIOException() {
        byte[] malformed = new byte[] { 0x01, 0x02, 0x03 };
        assertThrows(IOException.class, () -> ReflectionUtils.getClassNameFromByteCode(malformed), "Malformed byte array should cause an IOException");
    }

    /**
     * Successful extraction cases – the expected result is a fully‑qualified class name.
     */
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("successfulExtractionProvider")
    void getClassNameFromByteCode_successfulExtraction(String description, byte[] byteCode, String expectedClassName) throws Exception {
        String actual = ReflectionUtils.getClassNameFromByteCode(byteCode);
        assertEquals(expectedClassName, actual, () -> "Failed extracting class name for case: " + description);
    }

    /**
     * Exception cases – the method is expected to throw the indicated exception type.
     */
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("exceptionProvider")
    void getClassNameFromByteCode_expectedException(String description, byte[] byteCode, Class<? extends Throwable> expectedException) {
        assertThrows(expectedException, () -> ReflectionUtils.getClassNameFromByteCode(byteCode), () -> "Expected " + expectedException.getSimpleName() + " for case: " + description);
    }
}