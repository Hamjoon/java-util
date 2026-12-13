package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import java.nio.charset.StandardCharsets;
import java.util.stream.Stream;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class StringUtilities_createUTF8String_Test {

    private static Stream<Arguments> utf8StringProvider() {
        // Helper to create a large expected string ("abc" repeated 1000 times)
        final String largeExpected = "abc".repeat(1000);
        return Stream.of(// -----------------------------------------------------------------
        // Null and Empty Input
        // -----------------------------------------------------------------
        Arguments.of("Null input should return null", null, null), Arguments.of("Empty byte array should return empty string", toByteArray(new Integer[] {}), ""), // -----------------------------------------------------------------
        // ASCII Characters
        // -----------------------------------------------------------------
        Arguments.of("ASCII only – \"Hello\"", toByteArray(new Integer[] { 72, 101, 108, 108, 111 }), "Hello"), // -----------------------------------------------------------------
        // Multi‑byte UTF‑8 Characters
        // -----------------------------------------------------------------
        Arguments.of("Mixed ASCII and two‑byte character – \"Café\"", toByteArray(new Integer[] { 67, 97, 102, 195, 169 }), "Café"), Arguments.of("Four‑byte character – 😀 (U+1F600)", // Java's surrogate pair for 😀
        toByteArray(new Integer[] { -16, -97, -104, -128 }), "\uD83D\uDE00"), Arguments.of("Two‑byte character – ¢ (U+00A2)", toByteArray(new Integer[] { -62, -94 }), "\u00A2"), Arguments.of("Three‑byte character – अ (U+0905)", toByteArray(new Integer[] { -32, -92, -123 }), "\u0905"), Arguments.of("String containing a NUL byte – \"a\\0b\"", toByteArray(new Integer[] { 97, 0, 98 }), "a\u0000b"), // -----------------------------------------------------------------
        // Invalid UTF‑8 Sequences
        // -----------------------------------------------------------------
        Arguments.of("Single continuation byte (0x80) – replacement char", toByteArray(new Integer[] { -128 }), "\uFFFD"), Arguments.of("Overlong NUL encoding (0xC0 0x80) – replacement char", toByteArray(new Integer[] { -64, -128 }), "\uFFFD"), // -----------------------------------------------------------------
        // Boundary Byte Lengths
        // -----------------------------------------------------------------
        Arguments.of("Single‑byte ASCII character – \"A\"", toByteArray(new Integer[] { 65 }), "A"), Arguments.of("Two‑byte boundary – \"¢\"", toByteArray(new Integer[] { -62, -94 }), "\u00A2"), Arguments.of("Three‑byte boundary – \"अ\"", toByteArray(new Integer[] { -32, -92, -123 }), "\u0905"), Arguments.of("Four‑byte boundary – 😀", toByteArray(new Integer[] { -16, -97, -104, -128 }), "\uD83D\uDE00"), // -----------------------------------------------------------------
        // Large Input (3000 bytes = "abc" repeated 1000 times)
        // -----------------------------------------------------------------
        Arguments.of("Large input (3000 bytes) – \"abc\" repeated 1000 times", toByteArray(generateLargeByteArray()), largeExpected));
    }

    /**
     * Converts an {@link Integer Integer[]} (which may be {@code null}) into a
     * primitive {@code byte[]} suitable for the method under test.
     *
     * @param wrapper the boxed byte values, possibly {@code null}
     * @return a {@code byte[]} or {@code null} if the input is {@code null}
     */
    private static byte[] toByteArray(Integer[] wrapper) {
        if (wrapper == null) {
            return null;
        }
        byte[] result = new byte[wrapper.length];
        for (int i = 0; i < wrapper.length; i++) {
            // Cast to byte to preserve the two‑s complement representation
            result[i] = (byte) (int) wrapper[i];
        }
        return result;
    }

    /**
     * Generates the byte array for the large test case: the UTF‑8 bytes of
     * {@code "abc"} repeated 1000 times (total length 3000).
     *
     * @return an {@code Integer[]} representing the byte values
     */
    private static Integer[] generateLargeByteArray() {
        byte[] abcBytes = "abc".getBytes(StandardCharsets.UTF_8);
        Integer[] result = new Integer[abcBytes.length * 1000];
        for (int i = 0; i < 1000; i++) {
            int offset = i * abcBytes.length;
            for (int j = 0; j < abcBytes.length; j++) {
                result[offset + j] = (int) abcBytes[j];
            }
        }
        return result;
    }

    /**
     * Verify that a normal UTF‑8 encoded byte array is correctly transformed
     * into a {@link String}.
     */
    @Test
    void createUTF8String_simpleAscii_returnsExpectedString() {
        byte[] bytes = "Hello, world!".getBytes(StandardCharsets.UTF_8);
        String result = StringUtilities.createUTF8String(bytes);
        assertEquals("Hello, world!", result);
    }

    /**
     * Verify that multibyte (non‑ASCII) characters are decoded correctly.
     */
    @Test
    void createUTF8String_multibyteCharacters_returnsExpectedString() {
        // contains accented, German sharp s, CJK, emoji
        String original = "Café ß漢字🌍";
        byte[] bytes = original.getBytes(StandardCharsets.UTF_8);
        String result = StringUtilities.createUTF8String(bytes);
        assertEquals(original, result);
    }

    /**
     * An empty byte array should result in an empty string (not {@code null}).
     */
    @Test
    void createUTF8String_emptyArray_returnsEmptyString() {
        byte[] empty = new byte[0];
        String result = StringUtilities.createUTF8String(empty);
        assertEquals("", result);
    }

    /**
     * Passing {@code null} should safely return {@code null}.  The utility class
     * is designed to be null‑safe for its conversion methods.
     */
    @Test
    void createUTF8String_nullInput_returnsNull() {
        assertNull(StringUtilities.createUTF8String(null));
    }

    /**
     * Malformed UTF‑8 sequences are tolerated by the JDK decoder and are
     * replaced with the Unicode replacement character (U+FFFD).  This test
     * confirms that the method does not throw an exception for such data.
     */
    @Test
    void createUTF8String_malformedUtf8_returnsStringWithReplacementChar() {
        // 0xC3 is a lead byte for a 2‑byte sequence, but the trailing byte is missing.
        byte[] malformed = new byte[] { (byte) 0xC3 };
        String result = StringUtilities.createUTF8String(malformed);
        assertEquals("\uFFFD", result);
    }

    /**
     * Parameterized test that checks a variety of inputs, including null,
     * empty, ASCII and multibyte strings.
     */
    @ParameterizedTest
    @MethodSource("utf8StringProvider")
    void createUTF8String_variousInputs(String description, byte[] input, String expected) {
        String actual = StringUtilities.createUTF8String(input);
        assertEquals(expected, actual, description);
    }
}
