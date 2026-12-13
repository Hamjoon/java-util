package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.io.UnsupportedEncodingException;
import java.nio.charset.StandardCharsets;
import java.util.stream.Stream;

class StringUtilities_createString_Test {

    private static Stream<Arguments> provideNormalBehavior() {
        return Stream.of(Arguments.of(new byte[] { 72, 101, 108, 108, 111 }, "UTF-8", "Hello"), Arguments.of(new byte[] { 65, 66, 67 }, "US-ASCII", "ABC"));
    }

    private static Stream<Arguments> provideVariousSupportedEncodings() {
        return Stream.of(// ISO‑8859‑1: 0xE9 -> 'é'
        Arguments.of(new byte[] { (byte) 0xE9 }, "ISO-8859-1", "é"), // UTF‑16BE: 0x6F 0x22 -> '漢'
        Arguments.of(new byte[] { 0x6F, 0x22 }, "UTF-16BE", "漢"), // UTF‑8 emoji 😀 : 0xF0 0x9F 0x98 0x80
        Arguments.of(new byte[] { (byte) 0xF0, (byte) 0x9F, (byte) 0x98, (byte) 0x80 }, "UTF-8", "😀"));
    }

    private static Stream<Arguments> provideInvalidCharsetNames() {
        return Stream.of(// underscore
        Arguments.of(new byte[] { 65 }, "UTF_8"), // only whitespace
        Arguments.of(new byte[] { 66, 67 }, "   "), // trailing space
        Arguments.of(new byte[] { 68 }, "UTF-8 "), // internal space
        Arguments.of(new byte[] { 69 }, "utf 8"));
    }

    @Test
    void createString_NullBytes_ReturnsNull() {
        // given
        byte[] bytes = null;
        String encoding = "UTF-8";
        // when
        String result = StringUtilities.createString(bytes, encoding);
        // then
        assertNull(result, "When the byte array is null the method should return null");
    }

    @Test
    void createString_EmptyBytes_ReturnsEmptyString() {
        // given
        byte[] bytes = new byte[0];
        String encoding = "UTF-8";
        // when
        String result = StringUtilities.createString(bytes, encoding);
        // then
        assertEquals("", result, "Empty byte array should produce an empty string");
    }

    @Test
    void createString_ValidBytesAndEncoding_ReturnsExpectedString() {
        // given
        String original = "Hello, 世界!";
        byte[] bytes = original.getBytes(java.nio.charset.StandardCharsets.UTF_8);
        String encoding = "UTF-8";
        // when
        String result = StringUtilities.createString(bytes, encoding);
        // then
        assertEquals(original, result, "The string created from bytes should match the original");
    }

    @Test
    void createString_UnsupportedEncoding_ThrowsIllegalArgumentException() {
        // given
        byte[] bytes = { 65, 66, 67 };
        String unsupportedEncoding = "UNSUPPORTED-ENCODING";
        // when / then
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> StringUtilities.createString(bytes, unsupportedEncoding));
        assertTrue(ex.getMessage().contains(unsupportedEncoding), "Exception message should contain the unsupported encoding name");
    }

    /**
     * Group: createString - normal behavior
     * Two simple positive cases with UTF‑8 and US‑ASCII.
     */
    @ParameterizedTest(name = "[{index}] bytes={0}, encoding={1}")
    @MethodSource("provideNormalBehavior")
    void createString_NormalBehavior(byte[] bytes, String encoding, String expected) {
        String actual = StringUtilities.createString(bytes, encoding);
        assertEquals(expected, actual);
    }

    /**
     * Group: createString - null encoding (runtime NPE)
     * The JDK String constructor throws NullPointerException when charset name is null.
     */
    @Test
    void createString_NullEncoding_ThrowsNullPointerException() {
        byte[] bytes = { 100, 101 };
        assertThrows(NullPointerException.class, () -> StringUtilities.createString(bytes, null));
    }

    /**
     * Group: createString - various supported encodings
     * Tests ISO‑8859‑1, UTF‑16BE and UTF‑8 (emoji) decoding.
     */
    @ParameterizedTest(name = "[{index}] encoding={1}")
    @MethodSource("provideVariousSupportedEncodings")
    void createString_VariousSupportedEncodings(byte[] bytes, String encoding, String expected) {
        assertEquals(expected, StringUtilities.createString(bytes, encoding));
    }

    /**
     * Group: createString - encoding name case insensitivity
     */
    @Test
    void createString_EncodingNameCaseInsensitivity() {
        byte[] bytes = { 65, 66, 67 };
        String result = StringUtilities.createString(bytes, "utf-8");
        assertEquals("ABC", result);
    }

    /**
     * Group: createString - malformed UTF‑8 sequence
     * The invalid two‑byte sequence should produce the replacement character
     * followed by the valid '(' character.
     */
    @Test
    void createString_MalformedUtf8Sequence() {
        // 0xC3 expects a continuation byte, 0x28 is '('
        byte[] bytes = { (byte) 0xC3, 0x28 };
        String result = StringUtilities.createString(bytes, "UTF-8");
        // Expected result is the Unicode replacement character (U+FFFD) + '('
        assertEquals("\uFFFD(", result);
    }

    /**
     * Group: createString - empty encoding string
     */
    @Test
    void createString_EmptyEncodingString_ThrowsIllegalArgumentException() {
        byte[] bytes = { 65, 66 };
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> StringUtilities.createString(bytes, ""));
        assertTrue(ex.getMessage().contains(""), "Message should mention the empty charset name");
    }

    /**
     * Group: createString - bytes containing null character
     */
    @Test
    void createString_BytesContainingNullCharacter() {
        byte[] bytes = { 0, 65, 66 };
        String result = StringUtilities.createString(bytes, "UTF-8");
        assertEquals("\u0000AB", result);
    }

    /**
     * Group: createString - negative byte values with ISO‑8859‑1
     */
    @Test
    void createString_NegativeBytes_Iso88591() {
        // 0xFF, 0xFE
        byte[] bytes = { (byte) -1, (byte) -2 };
        String result = StringUtilities.createString(bytes, "ISO-8859-1");
        assertEquals("ÿþ", result);
    }

    /**
     * Group: createString - invalid charset name formats
     * Four distinct malformed charset identifiers should all result in
     * IllegalArgumentException wrapping UnsupportedEncodingException.
     */
    @ParameterizedTest(name = "[{index}] encoding=''{1}''")
    @MethodSource("provideInvalidCharsetNames")
    void createString_InvalidCharsetNames(byte[] bytes, String encoding) {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> StringUtilities.createString(bytes, encoding));
        // The cause should be UnsupportedEncodingException
        assertTrue(ex.getCause() instanceof UnsupportedEncodingException, "Cause should be UnsupportedEncodingException");
    }
}
