package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class ByteArrayConversions_toString_Test {

    @Mock
    private Converter mockConverter;

    @Mock
    private ConverterOptions mockOptions;

    @BeforeEach
    void setupBeforeEach() {
        // Wire the mockConverter to return the mockOptions
        when(mockConverter.getOptions()).thenReturn(mockOptions);
        // Default charset for most tests
        when(mockOptions.getCharset()).thenReturn(StandardCharsets.UTF_8);
    }

    /**
     * Provides arguments for the parameterized conversion tests.
     * Each {@link Arguments} consists of:
     * <ul>
     *   <li>byte array (as int[] for readability)</li>
     *   <li>charset to be returned by the mock ConverterOptions (null means the mock returns null)</li>
     *   <li>expected result – either a String or the fully‑qualified name of an exception class</li>
     *   <li>description (used only for readability in the test name)</li>
     * </ul>
     */
    static Stream<Arguments> conversionScenarios() {
        return Stream.of(// UTF‑8 multibyte Euro sign
        Arguments.of(new int[] { 0xE2, 0x82, 0xAC }, StandardCharsets.UTF_8, "€", "UTF‑8 multibyte character: Euro sign"), // Mixed ASCII and multibyte UTF‑8
        Arguments.of(new int[] { 0x41, 0xE2, 0x82, 0xAC, 0x42 }, StandardCharsets.UTF_8, "A€B", "Mixed ASCII and multibyte UTF‑8"), // Charset mismatch – ASCII (replacement character)
        Arguments.of(new int[] { 0xE2, 0x82, 0xAC }, StandardCharsets.US_ASCII, "\uFFFD", "UTF‑8 bytes interpreted as US‑ASCII → replacement char"), // Null charset → NullPointerException
        Arguments.of(new int[] { 0x48, 0x65, 0x6C, 0x6C, 0x6F }, null, "java.lang.NullPointerException", "Converter returns null charset"), // ClassCastException – source is not a byte[]
        Arguments.of(null, StandardCharsets.UTF_8, "java.lang.ClassCastException", "Source object is a String, not a byte[]"), // Negative byte values representing UTF‑8 Euro sign
        Arguments.of(new int[] { -30, -126, -84 }, StandardCharsets.UTF_8, "€", "Negative byte values for UTF‑8 Euro sign"), // Large 1000‑byte array of 'a'
        Arguments.of(largeAArray(), StandardCharsets.UTF_8, repeat("a", 1000), "Large byte array (1000 'a's)"), // Byte array containing a NUL byte
        Arguments.of(new int[] { 0x61, 0x00, 0x62 }, StandardCharsets.UTF_8, "a\u0000b", "Byte array with embedded NUL character"));
    }

    /**
     * Helper that builds a 1000‑element int[] filled with the ASCII code for 'a'.
     */
    private static int[] largeAArray() {
        int[] arr = new int[1000];
        for (int i = 0; i < arr.length; i++) {
            // 'a'
            arr[i] = 0x61;
        }
        return arr;
    }

    /**
     * Helper that repeats a string {@code count} times.
     */
    private static String repeat(String s, int count) {
        return s.repeat(count);
    }

    /**
     * Converts an {@code int[]} (values 0‑255 or signed) to a {@code byte[]} suitable for the method under test.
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

    @Test
    void toString_NullByteArray_ReturnsEmptyString() {
        // GIVEN
        // byte[] is null
        Object from = null;
        // WHEN
        String result = ByteArrayConversions.toString(from, mockConverter);
        // THEN
        assertEquals("", result, "When the byte array is null the method should return an empty string");
    }

    @Test
    void toString_EmptyByteArray_ReturnsEmptyString() {
        // GIVEN
        byte[] empty = new byte[0];
        Object from = empty;
        // WHEN
        String result = ByteArrayConversions.toString(from, mockConverter);
        // THEN
        assertEquals("", result, "An empty byte array should produce an empty string");
    }

    @Test
    void toString_NonEmptyByteArray_UsesUtf8Charset() {
        // GIVEN
        byte[] bytes = "hello".getBytes(StandardCharsets.UTF_8);
        Object from = bytes;
        // WHEN
        String result = ByteArrayConversions.toString(from, mockConverter);
        // THEN
        assertEquals("hello", result);
    }

    @Test
    void toString_NonEmptyByteArray_UsesCustomCharset() {
        // GIVEN
        Charset iso = StandardCharsets.ISO_8859_1;
        when(mockOptions.getCharset()).thenReturn(iso);
        // The character 'ñ' (U+00F1) encoded in ISO‑8859‑1 is 0xF1
        byte[] bytes = new byte[] { (byte) 0xF1 };
        Object from = bytes;
        // WHEN
        String result = ByteArrayConversions.toString(from, mockConverter);
        // THEN
        assertEquals("ñ", result);
    }

    @ParameterizedTest(name = "[{index}] {3}")
    @MethodSource("conversionScenarios")
    void toString_Parameterized(int[] intValues, Charset charset, String expected, String description) {
        // -----------------------------------------------------------------
        // Arrange
        // -----------------------------------------------------------------
        // Build the source object – special handling for ClassCastException case
        Object from;
        if (description.contains("ClassCastException")) {
            // deliberately not a byte[]
            from = "Hello";
        } else {
            from = toByteArray(intValues);
        }
        // Create a fresh mock Converter for each iteration to allow per‑case stubbing
        Converter converter = mock(Converter.class);
        ConverterOptions options = mock(ConverterOptions.class);
        when(converter.getOptions()).thenReturn(options);
        // Stub charset (may be null)
        when(options.getCharset()).thenReturn(charset);
        // -----------------------------------------------------------------
        // Act & Assert
        // -----------------------------------------------------------------
        if (expected.startsWith("java.lang.")) {
            // Expected exception path
            Class<? extends Throwable> exClass;
            try {
                exClass = (Class<? extends Throwable>) Class.forName(expected);
            } catch (ClassNotFoundException e) {
                fail("Exception class not found: " + expected);
                return;
            }
            assertThrows(exClass, () -> ByteArrayConversions.toString(from, converter), "Expected " + expected + " for case: " + description);
        } else {
            // Normal conversion
            String result = ByteArrayConversions.toString(from, converter);
            assertEquals(expected, result, "Incorrect conversion for case: " + description);
        }
    }

    @Test
    void toString_NullConverter_ThrowsNullPointerException() {
        // GIVEN
        byte[] empty = new byte[0];
        Object from = empty;
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> ByteArrayConversions.toString(from, null), "Passing a null Converter should result in NPE");
    }

    @Test
    void toString_NullConverterOptions_ThrowsNullPointerException() {
        // GIVEN
        byte[] empty = new byte[0];
        Object from = empty;
        // Mock a converter that returns null options
        Converter converter = mock(Converter.class);
        when(converter.getOptions()).thenReturn(null);
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> ByteArrayConversions.toString(from, converter), "When Converter.getOptions() returns null, a NPE is expected");
    }
}
