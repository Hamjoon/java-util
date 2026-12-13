package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.provider.MethodSource;
import java.nio.charset.StandardCharsets;
import java.util.stream.Stream;
import static org.junit.jupiter.params.provider.Arguments.arguments;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class StringUtilities_createString_Test {

    /**
     * Supplies the arguments for {@link #testCreateString_variousScenarios(byte[], String, Object)}.
     */
    private static Stream<org.junit.jupiter.params.provider.Arguments> provideCreateStringCases() {
        // Helper to build byte arrays from int literals
        java.util.function.IntFunction<byte[]> toByteArray = length -> new byte[length];
        return Stream.of(// 1. null bytes, any encoding -> null
        arguments(null, "UTF-8", null), // 2. Simple ASCII bytes with UTF‑8
        arguments(new byte[] { 72, 101, 108, 108, 111 }, "UTF-8", "Hello"), // 3. Empty byte array with valid charset
        arguments(new byte[0], "UTF-8", ""), // 4. Unsupported charset -> IllegalArgumentException
        arguments(new byte[] { 72, 101, 108, 108, 111 }, "INVALID-ENCODING", IllegalArgumentException.class), // 5. Null encoding -> NullPointerException (String constructor throws it)
        arguments(new byte[] { 65, 66, 67 }, null, NullPointerException.class), // 6. Japanese "こんにちは" in UTF‑8
        arguments(new byte[] { (byte) 227, (byte) 129, (byte) 147, (byte) 227, (byte) 130, (byte) 147, (byte) 227, (byte) 129, (byte) 171, (byte) 227, (byte) 129, (byte) 161, (byte) 227, (byte) 129, (byte) 175 }, "UTF-8", "こんにちは"), // 7. UTF‑16BE encoded "Hello"
        arguments(new byte[] { 0, 72, 0, 101, 0, 108, 0, 108, 0, 111 }, "UTF-16BE", "Hello"), // 8. US‑ASCII charset (supported)
        arguments(new byte[] { 65, 66, 67 }, "US-ASCII", "ABC"), // 9. Lower‑case charset name (case‑insensitive)
        arguments(new byte[] { 65, 66, 67 }, "utf-8", "ABC"), //10. Empty charset name -> IllegalArgumentException
        arguments(new byte[] { 72, 101, 108, 108, 111 }, "", IllegalArgumentException.class), //11. Whitespace‑padded charset name -> IllegalArgumentException
        arguments(new byte[] { 72, 101, 108, 108, 111 }, "   UTF-8   ", IllegalArgumentException.class), //12. Invalid UTF‑8 sequence (0xC3 0x28) -> replacement character + '('
        arguments(new byte[] { (byte) 0xC3, 0x28 }, "UTF-8", "\uFFFD("), //13. Both bytes and encoding null -> null
        arguments(null, null, null));
    }

    /**
     * Verify that a normal byte array is correctly converted using the supplied charset.
     */
    @ParameterizedTest
    @CsvSource({ "'Hello World',UTF-8", "'Café',ISO-8859-1", "'こんにちは',UTF-8", "'',UTF-8" })
    void testCreateString_success(String expected, String charset) throws Exception {
        byte[] bytes = expected.getBytes(charset);
        String result = StringUtilities.createString(bytes, charset);
        assertEquals(expected, result);
    }

    /**
     * When the byte array argument is {@code null} the method must return {@code null}
     * regardless of the encoding supplied.
     */
    @Test
    void testCreateString_nullBytes_returnsNull() {
        assertNull(StringUtilities.createString(null, "UTF-8"));
    }

    /**
     * An empty byte array should result in an empty string (not {@code null}).
     */
    @Test
    void testCreateString_emptyBytes_returnsEmptyString() {
        byte[] empty = new byte[0];
        String result = StringUtilities.createString(empty, "UTF-8");
        assertEquals("", result);
    }

    /**
     * Supplying an unsupported charset must cause an {@link IllegalArgumentException}
     * with a message that mentions the problematic encoding.
     */
    @Test
    void testCreateString_unsupportedEncoding_throwsIllegalArgumentException() {
        // default platform charset – content is irrelevant
        byte[] data = "test".getBytes();
        String bogusEncoding = "this-encoding-does-not-exist";
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> StringUtilities.createString(data, bogusEncoding));
        assertTrue(ex.getMessage().contains(bogusEncoding), "Exception message should contain the unsupported encoding");
    }

    /**
     * Parameterised test that covers the exhaustive set of scenarios described in the
     * JSON test‑case document.  The expected value may be:
     * <ul>
     *   <li>a {@link String} – the method should return that exact string,</li>
     *   <li>{@code null} – the method should return {@code null},</li>
     *   <li>a {@link Class} representing an exception – the method must throw that exception.</li>
     * </ul>
     */
    @ParameterizedTest
    @MethodSource("provideCreateStringCases")
    void testCreateString_variousScenarios(byte[] bytes, String encoding, Object expected) {
        if (expected instanceof Class) {
            Class<? extends Throwable> exClass = (Class<? extends Throwable>) expected;
            Throwable thrown = assertThrows(exClass, () -> StringUtilities.createString(bytes, encoding));
            // Verify that IllegalArgumentException mentions the problematic charset (if any)
            if (exClass == IllegalArgumentException.class && encoding != null) {
                assertTrue(thrown.getMessage().contains(encoding.trim()), "Exception message should contain the problematic encoding");
            }
        } else {
            // Expected is either a String or null
            String result = StringUtilities.createString(bytes, encoding);
            assertEquals(expected, result);
        }
    }
}