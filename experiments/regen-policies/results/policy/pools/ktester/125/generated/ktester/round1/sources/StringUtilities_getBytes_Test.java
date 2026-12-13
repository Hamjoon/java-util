package com.cedarsoftware.util;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.io.UnsupportedEncodingException;
import java.util.stream.Stream;
import static org.junit.jupiter.params.provider.Arguments.arguments;

@ExtendWith(org.mockito.junit.jupiter.MockitoExtension.class)
class StringUtilities_getBytes_Test {

    static Stream<Arguments> nullInputStringProvider() {
        return Stream.of(arguments(null, "UTF-8", null));
    }

    static Stream<Arguments> validAsciiProvider() {
        return Stream.of(// "Hello" in UTF‑8 -> standard ASCII bytes
        arguments("Hello", "UTF-8", new byte[] { 72, 101, 108, 108, 111 }));
    }

    static Stream<Arguments> validUnicodeUtf8Provider() {
        return Stream.of(// "éñ" in UTF‑8 => [0xC3,0xA9,0xC3,0xB1]
        arguments("éñ", "UTF-8", new byte[] { (byte) 0xC3, (byte) 0xA9, (byte) 0xC3, (byte) 0xB1 }));
    }

    static Stream<Arguments> validUnicodeIsoProvider() {
        return Stream.of(// "é" in ISO‑8859‑1 => 0xE9 (233)
        arguments("é", "ISO-8859-1", new byte[] { (byte) 233 }));
    }

    static Stream<Arguments> emptyStringProvider() {
        return Stream.of(arguments("", "UTF-8", new byte[0]));
    }

    static Stream<Arguments> unsupportedEncodingProvider() {
        return Stream.of(arguments("test", "UNSUPPORTED-ENCODING", IllegalArgumentException.class));
    }

    static Stream<Arguments> nullEncodingProvider() {
        return Stream.of(arguments("test", null, NullPointerException.class));
    }

    static Stream<Arguments> emptyEncodingProvider() {
        return Stream.of(arguments("test", "", IllegalArgumentException.class));
    }

    static Stream<Arguments> blankEncodingProvider() {
        return Stream.of(arguments("test", "   ", IllegalArgumentException.class));
    }

    @Test
    void getBytes_validStringAndSupportedEncoding_returnsExpectedBytes()throws Exception {
        String original = "Hello, 世界!";
        String encoding = "UTF-8";
        byte[] expected = original.getBytes(encoding);
        byte[] actual = StringUtilities.getBytes(original, encoding);
        assertArrayEquals(expected, actual, "The byte array returned by getBytes should match String#getBytes for the same encoding.");
    }

    @Test
    void getBytes_nullString_returnsNull() {
        String encoding = "UTF-8";
        byte[] result = StringUtilities.getBytes(null, encoding);
        assertNull(result, "When the input string is null, getBytes should return null.");
    }

    @Test
    void getBytes_unsupportedEncoding_throwsIllegalArgumentException() {
        String original = "test";
        String bogusEncoding = "THIS-ENCODING-DOES-NOT-EXIST";
        IllegalArgumentException thrown = assertThrows(IllegalArgumentException.class, () -> StringUtilities.getBytes(original, bogusEncoding), "An unsupported encoding should cause an IllegalArgumentException.");
        assertTrue(thrown.getMessage().contains(bogusEncoding), "Exception message should contain the unsupported encoding name.");
    }

    /* --------------------------------------------------------------------- *
     *  Group: Null input string
     * --------------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] s=null, encoding={1}")
    @MethodSource("nullInputStringProvider")
    void getBytes_NullInputString_ReturnsNull(String s, String encoding, Object expected) {
        // The method should return null when the source string is null, regardless of encoding.
        byte[] result = StringUtilities.getBytes(s, encoding);
        assertNull(result, "Expected null when input string is null.");
    }

    /* --------------------------------------------------------------------- *
     *  Group: Valid encoding with ASCII string
     * --------------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] s=\"{0}\", encoding={1}")
    @MethodSource("validAsciiProvider")
    void getBytes_ValidAsciiString_ReturnsExpectedBytes(String s, String encoding, byte[] expected) {
        byte[] actual = StringUtilities.getBytes(s, encoding);
        assertArrayEquals(expected, actual, "Byte array should match the expected ASCII encoding.");
    }

    /* --------------------------------------------------------------------- *
     *  Group: Valid encoding with Unicode characters (UTF-8)
     * --------------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] s=\"{0}\", encoding={1}")
    @MethodSource("validUnicodeUtf8Provider")
    void getBytes_ValidUnicodeUtf8_ReturnsExpectedBytes(String s, String encoding, byte[] expected) {
        byte[] actual = StringUtilities.getBytes(s, encoding);
        assertArrayEquals(expected, actual, "UTF‑8 encoding of Unicode characters must match the expected byte sequence.");
    }

    /* --------------------------------------------------------------------- *
     *  Group: Valid encoding with Unicode characters (ISO-8859-1)
     * --------------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] s=\"{0}\", encoding={1}")
    @MethodSource("validUnicodeIsoProvider")
    void getBytes_ValidUnicodeIso_ReturnsExpectedBytes(String s, String encoding, byte[] expected) {
        byte[] actual = StringUtilities.getBytes(s, encoding);
        assertArrayEquals(expected, actual, "ISO‑8859‑1 encoding of characters present in the charset should produce a single byte.");
    }

    /* --------------------------------------------------------------------- *
     *  Group: Empty string
     * --------------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] s=\"{0}\", encoding={1}")
    @MethodSource("emptyStringProvider")
    void getBytes_EmptyString_ReturnsEmptyArray(String s, String encoding, byte[] expected) {
        byte[] actual = StringUtilities.getBytes(s, encoding);
        assertArrayEquals(expected, actual, "Encoding an empty string must yield an empty byte array.");
    }

    /* --------------------------------------------------------------------- *
     *  Group: Unsupported encoding
     * --------------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] s=\"{0}\", encoding={1}")
    @MethodSource("unsupportedEncodingProvider")
    void getBytes_UnsupportedEncoding_ThrowsIllegalArgumentException(String s, String encoding, Class<? extends Throwable> expectedException) {
        IllegalArgumentException thrown = assertThrows(IllegalArgumentException.class, () -> StringUtilities.getBytes(s, encoding), "Unsupported charset should be wrapped in IllegalArgumentException.");
        assertTrue(thrown.getMessage().contains(encoding), "Exception message must contain the unsupported encoding name.");
    }

    /* --------------------------------------------------------------------- *
     *  Group: Null encoding argument
     * --------------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] s=\"{0}\", encoding=null")
    @MethodSource("nullEncodingProvider")
    void getBytes_NullEncoding_PropagatesNullPointerException(String s, String encoding, Class<? extends Throwable> expectedException) {
        // String#getBytes(null) throws NullPointerException; our method does not catch it.
        NullPointerException thrown = assertThrows(NullPointerException.class, () -> StringUtilities.getBytes(s, encoding), "Passing a null encoding must result in NullPointerException.");
        // No additional assertions needed; the type check is sufficient.
    }

    /* --------------------------------------------------------------------- *
     *  Group: Empty encoding string
     * --------------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] s=\"{0}\", encoding=\"\"")
    @MethodSource("emptyEncodingProvider")
    void getBytes_EmptyEncoding_ThrowsIllegalArgumentException(String s, String encoding, Class<? extends Throwable> expectedException) {
        IllegalArgumentException thrown = assertThrows(IllegalArgumentException.class, () -> StringUtilities.getBytes(s, encoding), "Empty charset name should be wrapped in IllegalArgumentException.");
        assertTrue(thrown.getMessage().contains(encoding), "Exception message must contain the (empty) encoding string.");
    }

    /* --------------------------------------------------------------------- *
     *  Group: Blank encoding string (whitespace only)
     * --------------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] s=\"{0}\", encoding=\"{1}\"")
    @MethodSource("blankEncodingProvider")
    void getBytes_BlankEncoding_ThrowsIllegalArgumentException(String s, String encoding, Class<? extends Throwable> expectedException) {
        IllegalArgumentException thrown = assertThrows(IllegalArgumentException.class, () -> StringUtilities.getBytes(s, encoding), "Whitespace‑only charset name should be wrapped in IllegalArgumentException.");
        assertTrue(thrown.getMessage().contains(encoding.trim()), "Exception message should reference the invalid charset.");
    }
}