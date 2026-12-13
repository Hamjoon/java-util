package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.nio.charset.StandardCharsets;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import java.util.stream.Stream;
import static org.junit.jupiter.params.provider.Arguments.arguments;

class StringUtilities_getBytes_Test {

    private static Stream<Arguments> validEncodingProvider() {
        return Stream.of(// Empty string with UTF‑8 → empty byte array
        arguments("", "UTF-8", new byte[0]), // Mixed ASCII + CJK characters with UTF‑8
        arguments("Hello, 世界", "UTF-8", new byte[] { 72, 101, 108, 108, 111, 44, 32, (byte) -28, (byte) -72, (byte) -83, (byte) -27, (byte) -101, (byte) -67 }), // Simple ASCII string with ISO‑8859‑1 (same byte values as chars)
        arguments("plain", "ISO-8859-1", new byte[] { 112, 108, 97, 105, 110 }));
    }

    @Test
    void getBytes_returnsCorrectByteArrayForValidEncoding() {
        // given
        String input = "Hello, World!";
        String encoding = "UTF-8";
        // when
        byte[] result = StringUtilities.getBytes(input, encoding);
        // then
        assertNotNull(result, "Result should not be null for non‑null input");
        assertArrayEquals(input.getBytes(StandardCharsets.UTF_8), result, "Byte array should match the UTF‑8 representation of the input string");
    }

    @Test
    void getBytes_returnsNullWhenInputStringIsNull() {
        // given
        String input = null;
        String encoding = "UTF-8";
        // when
        byte[] result = StringUtilities.getBytes(input, encoding);
        // then
        assertNull(result, "Result should be null when the input string is null");
    }

    @Test
    void getBytes_throwsIllegalArgumentExceptionForUnsupportedEncoding() {
        // given
        String input = "test";
        String unsupportedEncoding = "UNSUPPORTED-ENCODING-XYZ";
        // when / then
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> StringUtilities.getBytes(input, unsupportedEncoding), "Expected IllegalArgumentException for unsupported encoding");
        assertTrue(ex.getMessage().contains(unsupportedEncoding), "Exception message should contain the unsupported encoding name");
    }

    @ParameterizedTest(name = "[{index}] s=''{0}'', encoding=''{1}''")
    @MethodSource("validEncodingProvider")
    void getBytes_validEncodings(String s, String encoding, byte[] expected) {
        // when
        byte[] result = StringUtilities.getBytes(s, encoding);
        // then
        assertNotNull(result, "Result should not be null for non‑null input");
        assertArrayEquals(expected, result, () -> String.format("Encoding '%s' of \"%s\" produced unexpected bytes", encoding, s));
    }

    @Test
    void getBytes_utf16beEncodingProducesBigEndianBytes() {
        // given
        String s = "AB";
        String encoding = "UTF-16BE";
        byte[] expected = new byte[] { 0, 65, 0, 66 };
        // when
        byte[] result = StringUtilities.getBytes(s, encoding);
        // then
        assertArrayEquals(expected, result, "UTF-16BE should encode each character as two big‑endian bytes");
    }

    @Test
    void getBytes_emojiSurrogatePairEncodedAsFourBytesUtf8() {
        // given
        // U+1F600
        String s = "😀";
        String encoding = "UTF-8";
        byte[] expected = new byte[] { (byte) 0xF0, (byte) 0x9F, (byte) 0x98, (byte) 0x80 };
        // when
        byte[] result = StringUtilities.getBytes(s, encoding);
        // then
        assertArrayEquals(expected, result, "Emoji should be encoded as a four‑byte UTF‑8 sequence");
    }

    @Test
    void getBytes_iso88591SupportedAndUnsupportedCharacters() {
        // supported character 'é' (U+00E9)
        byte[] expectedSupported = new byte[] { (byte) 0xE9 };
        assertArrayEquals(expectedSupported, StringUtilities.getBytes("é", "ISO-8859-1"), "Character 'é' should be represented by 0xE9 in ISO‑8859‑1");
        // unsupported characters become '?' (0x3F)
        // two question marks
        byte[] expectedUnsupported = new byte[] { 0x3F, 0x3F };
        assertArrayEquals(expectedUnsupported, StringUtilities.getBytes("你好", "ISO-8859-1"), "Characters not representable in ISO‑8859‑1 should be replaced by '?'");
    }

    @Test
    void getBytes_nullEncodingParameterThrowsNullPointerException() {
        // given
        String s = "test";
        // when / then
        assertThrows(NullPointerException.class, () -> StringUtilities.getBytes(s, null), "Passing a null encoding should result in NullPointerException");
    }

    @Test
    void getBytes_emptyEncodingStringThrowsIllegalArgumentException() {
        // given
        String s = "test";
        String emptyEncoding = "";
        // when / then
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> StringUtilities.getBytes(s, emptyEncoding), "Empty charset name should cause IllegalArgumentException");
        assertTrue(ex.getMessage().contains("Encoding () is not supported"), "Exception message should mention the empty encoding");
    }

    @Test
    void getBytes_repeatedCallsProduceDistinctArrays() {
        // given
        String s = "repeat";
        String encoding = "UTF-8";
        // when
        byte[] first = StringUtilities.getBytes(s, encoding);
        byte[] second = StringUtilities.getBytes(s, encoding);
        // then
        assertArrayEquals(first, second, "Both calls should produce identical byte content");
        assertNotSame(first, second, "Each call must return a new byte[] instance (no caching)");
    }
}
