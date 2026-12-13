package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.nio.charset.StandardCharsets;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.Arrays;
import java.util.stream.Stream;
// added import
import java.util.stream.IntStream;

@ExtendWith(MockitoExtension.class)
class StringUtilities_getBytes_Test {

    private static Stream<Arguments> validEncodingProvider() {
        return Stream.of(// empty string, UTF‑8
        Arguments.of("", "UTF-8"), // normal ASCII
        Arguments.of("Hello, World!", "UTF-8"), // Japanese greeting
        Arguments.of("こんにちは", "UTF-8"), // Latin‑1 character (café) with ISO‑8859‑1
        Arguments.of("café", "ISO-8859-1"));
    }

    private static Stream<Arguments> utf16EncodingProvider() {
        return Stream.of(// UTF‑16 (includes BOM FE FF)
        Arguments.of("UTF-16", new byte[] { (byte) 0xFE, (byte) 0xFF, 0, 65, 0, 66 }), // UTF‑16BE (no BOM)
        Arguments.of("UTF-16BE", new byte[] { 0, 65, 0, 66 }), // UTF‑16LE (no BOM)
        Arguments.of("UTF-16LE", new byte[] { 65, 0, 66, 0 }));
    }

    @Test
    void getBytes_withValidEncoding_returnsExpectedBytes() {
        // given
        String input = "Hello, World!";
        String encoding = "UTF-8";
        // when
        byte[] result = StringUtilities.getBytes(input, encoding);
        // then
        assertArrayEquals(StandardCharsets.UTF_8.encode(input).array(), result);
    }

    @Test
    void getBytes_whenStringIsNull_returnsNull() {
        // given
        String input = null;
        String encoding = "UTF-8";
        // when
        byte[] result = StringUtilities.getBytes(input, encoding);
        // then
        assertNull(result);
    }

    @Test
    void getBytes_withUnsupportedEncoding_throwsIllegalArgumentException() {
        // given
        String input = "test";
        String badEncoding = "UNSUPPORTED_ENCODING";
        // when / then
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> StringUtilities.getBytes(input, badEncoding));
        assertTrue(ex.getMessage().contains(String.format("Encoding (%s) is not supported by your JVM", badEncoding)));
    }

    @Test
    void getBytes_withNullEncoding_throwsNullPointerException() {
        // given
        String input = "non‑null";
        // when / then
        assertThrows(NullPointerException.class, () -> StringUtilities.getBytes(input, null));
    }

    /**
     * Valid encoding cases:
     * - empty string
     * - normal ASCII string
     * - Japanese Unicode string
     * - Latin‑1 string with a character outside the ASCII range
     */
    @ParameterizedTest(name = "[{index}] s=\"{0}\" encoding={1}")
    @MethodSource("validEncodingProvider")
    void getBytes_validEncodings(String s, String encoding) throws Exception {
        // when
        byte[] result = StringUtilities.getBytes(s, encoding);
        // then – expected bytes are produced by the JDK directly
        byte[] expected = s.getBytes(encoding);
        assertArrayEquals(expected, result);
    }

    /**
     * Different supported encodings for the same content ("AB").
     * Verifies BOM handling for UTF‑16 and the exact byte order for BE/LE.
     */
    @ParameterizedTest(name = "[{index}] encoding={1}")
    @MethodSource("utf16EncodingProvider")
    void getBytes_utf16Variants(String encoding, byte[] expected) {
        // given
        String s = "AB";
        // when
        byte[] result = StringUtilities.getBytes(s, encoding);
        // then
        assertArrayEquals(expected, result);
    }

    /**
     * Encoding a character that cannot be represented in ISO‑8859‑1.
     * The JDK replaces it with '?' (0x3F).
     */
    @Test
    void getBytes_unrepresentableCharacter_iso88591() {
        // given
        String s = "😀";
        String encoding = "ISO-8859-1";
        // when
        byte[] result = StringUtilities.getBytes(s, encoding);
        // then
        assertArrayEquals(new byte[] { '?' }, result);
    }

    /**
     * Large input (2000 'a' characters) encoded with UTF‑8.
     * Each 'a' becomes the byte value 97.
     */
    @Test
    void getBytes_largeInput_utf8() {
        // given
        char[] chars = new char[2000];
        Arrays.fill(chars, 'a');
        String s = new String(chars);
        String encoding = "UTF-8";
        // when
        byte[] result = StringUtilities.getBytes(s, encoding);
        // then
        assertEquals(2000, result.length);
        // Verify every byte equals 97 ('a')
        assertTrue(IntStream.range(0, result.length).allMatch(i -> result[i] == 97));
    }

    /**
     * String containing an explicit null character (U+0000).
     * In UTF‑8 it is encoded as a single zero byte.
     */
    @Test
    void getBytes_stringWithNullChar_utf8() {
        // given
        String s = "a\u0000b";
        String encoding = "UTF-8";
        // when
        byte[] result = StringUtilities.getBytes(s, encoding);
        // then
        assertArrayEquals(new byte[] { 97, 0, 98 }, result);
    }

    /**
     * Empty encoding string should be treated as unsupported and wrapped
     * in an IllegalArgumentException with a clear message.
     */
    @Test
    void getBytes_emptyEncoding_throwsIllegalArgumentException() {
        // given
        String s = "test";
        String emptyEncoding = "";
        // when / then
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> StringUtilities.getBytes(s, emptyEncoding));
        assertTrue(ex.getMessage().contains(String.format("Encoding (%s) is not supported by your JVM", emptyEncoding)));
    }
}
