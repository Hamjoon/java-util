package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import java.nio.charset.StandardCharsets;
import java.util.Random;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;

// kept from the template; no mocks are required
@ExtendWith(MockitoExtension.class)
class StringUtilities_createUTF8String_Test {

    /**
     * Supplies the test data extracted from the JSON document.
     *
     * <p>Byte values are expressed as signed bytes (Java's {@code byte} type).  The helper
     * method {@code toByteArray} performs the conversion from {@code int[]} to {@code byte[]}.</p>
     */
    private static Stream<Arguments> jsonTestCases() {
        return Stream.of(// Group: StringUtilities.createUTF8String Tests
        Arguments.of("When the input byte array is null, the method should return null.", null, null), Arguments.of("An empty byte array should produce an empty string.", toByteArray(), ""), Arguments.of("Valid UTF‑8 bytes representing the Japanese greeting \"こんにちは\" must be decoded correctly.", toByteArray(227, 129, 147, 227, 130, 147, 227, 129, 171, 227, 129, 161, 227, 129, 175), "こんにちは"), Arguments.of("A byte sequence containing an invalid UTF‑8 continuation byte (0x80) should be replaced by the Unicode replacement character (U+FFFD). The surrounding valid bytes ('H' and 'i') must remain unchanged.", toByteArray(72, 128, 105), "H\uFFFDi"), // Group: StringUtilities.createUTF8String Additional Tests
        Arguments.of("A simple ASCII byte array should be decoded to the same characters.", toByteArray(65, 66, 67), "ABC"), Arguments.of("Two‑byte UTF‑8 sequence representing the cent sign (U+00A2) must be decoded correctly.", toByteArray(194, 162), "¢"), Arguments.of("Four‑byte UTF‑8 sequence for the grinning‑face emoji (U+1F600) should be decoded to the proper surrogate pair.", toByteArray(240, 159, 152, 128), "😀"), Arguments.of("A byte array containing only malformed UTF‑8 bytes must result in a string of replacement characters (U+FFFD) for each invalid byte.", toByteArray(255, 254, 192), "\uFFFD\uFFFD\uFFFD"), Arguments.of("Byte Order Mark (EF BB BF) is interpreted as the ZERO WIDTH NO‑BREAK SPACE (U+FEFF) followed by 'A'.", toByteArray(239, 187, 191, 65), "\uFEFFA"), Arguments.of("A valid three‑byte Euro sign (U+20AC) followed by an invalid continuation byte and then a valid ASCII 'a' should produce '€a'.", toByteArray(226, 130, 172, 128, 97), "€\uFFFDa"), Arguments.of("A single zero byte should be decoded to the null character (U+0000) inside the resulting string.", toByteArray(0), "\u0000"));
    }

    /**
     * Helper that converts a var‑args list of {@code int} values (0‑255) into a {@code byte[]}
     * using Java's signed byte representation.
     *
     * @param values integer values representing unsigned bytes
     * @return a newly allocated byte array
     */
    private static byte[] toByteArray(int... values) {
        if (values == null) {
            return null;
        }
        byte[] bytes = new byte[values.length];
        for (int i = 0; i < values.length; i++) {
            bytes[i] = (byte) (values[i] & 0xFF);
        }
        return bytes;
    }

    @Test
    @DisplayName("createUTF8String returns null when input is null")
    void createUTF8String_nullInput_returnsNull() {
        assertNull(StringUtilities.createUTF8String(null));
    }

    @Test
    @DisplayName("createUTF8String returns empty string for empty byte array")
    void createUTF8String_emptyArray_returnsEmptyString() {
        byte[] empty = new byte[0];
        String result = StringUtilities.createUTF8String(empty);
        assertNotNull(result);
        assertEquals("", result);
    }

    @Test
    @DisplayName("createUTF8String correctly decodes simple ASCII bytes")
    void createUTF8String_asciiBytes_decodesCorrectly() {
        String original = "Hello, World!";
        byte[] bytes = original.getBytes(StandardCharsets.UTF_8);
        String decoded = StringUtilities.createUTF8String(bytes);
        assertEquals(original, decoded);
    }

    @Test
    @DisplayName("createUTF8String correctly decodes multi‑byte UTF‑8 characters")
    void createUTF8String_multiByteCharacters_decodesCorrectly() {
        String original = "こんにちは世界 🌍";
        byte[] bytes = original.getBytes(StandardCharsets.UTF_8);
        String decoded = StringUtilities.createUTF8String(bytes);
        assertEquals(original, decoded);
    }

    @Test
    @DisplayName("createUTF8String replaces malformed byte sequences with the Unicode replacement character")
    void createUTF8String_malformedBytes_containsReplacementChar() {
        // 0xC3 is a leading byte for a 2‑byte UTF‑8 sequence, but 0x28 is not a valid continuation byte.
        byte[] malformed = new byte[] { (byte) 0xC3, (byte) 0x28 };
        String decoded = StringUtilities.createUTF8String(malformed);
        // The result should contain the replacement character  (U+FFFD)
        assertTrue(decoded.contains("\uFFFD"));
        // The length should be 2: replacement char + '('
        assertEquals(2, decoded.length());
        assertEquals('\uFFFD', decoded.charAt(0));
        assertEquals('(', decoded.charAt(1));
    }

    @Test
    @DisplayName("createUTF8String does not modify the supplied byte array")
    void createUTF8String_doesNotMutateInputArray() {
        byte[] original = "Immutable".getBytes(StandardCharsets.UTF_8);
        byte[] copy = original.clone();
        // Call the method
        StringUtilities.createUTF8String(original);
        // Verify the array content is unchanged
        assertArrayEquals(copy, original);
    }

    @Test
    @DisplayName("createUTF8String works with randomly generated UTF‑8 strings")
    void createUTF8String_randomUtf8Strings() {
        Random random = new Random(0);
        for (int i = 0; i < 20; i++) {
            // Generate a random length between 0 and 30
            int len = random.nextInt(31);
            // Build a string consisting of random Unicode code points in the BMP (excluding surrogates)
            StringBuilder sb = new StringBuilder(len);
            for (int j = 0; j < len; j++) {
                // stay below surrogate range
                int codePoint = random.nextInt(0xD800);
                sb.append((char) codePoint);
            }
            String original = sb.toString();
            byte[] bytes = original.getBytes(StandardCharsets.UTF_8);
            String decoded = StringUtilities.createUTF8String(bytes);
            assertEquals(original, decoded, "Failed for generated string: " + original);
        }
    }

    /**
     * Executes the test cases that were supplied in JSON format.
     *
     * <p>Each {@link Arguments} instance contains:
     * <ul>
     *   <li>a description (used only for readability in the test report),</li>
     *   <li>the byte array to feed into {@code createUTF8String},</li>
     *   <li>the expected String result (or {@code null}).</li>
     * </ul>
     * </p>
     */
    @ParameterizedTest(name = "{0}")
    @MethodSource("jsonTestCases")
    void createUTF8String_jsonDrivenTests(String description, byte[] input, String expected) {
        String actual = StringUtilities.createUTF8String(input);
        assertEquals(expected, actual, description);
    }
}