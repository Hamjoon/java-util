package com.cedarsoftware.util;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.io.UnsupportedEncodingException;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class StringUtilities_createString_Test {

    /**
     * Simple holder for the branch‑coverage cases.
     */
    private static final class BranchCase {

        final byte[] bytes;

        final String encoding;

        final String expectedResult;

        final Class<? extends Throwable> expectedException;

        BranchCase(byte[] bytes, String encoding, String expectedResult, Class<? extends Throwable> expectedException) {
            this.bytes = bytes;
            this.encoding = encoding;
            this.expectedResult = expectedResult;
            this.expectedException = expectedException;
        }
    }

    /**
     * Holder for edge‑case tests, which may expect a result or an exception.
     */
    private static final class EdgeCase {

        final byte[] bytes;

        final String encoding;

        final String expectedResult;

        final Class<? extends IllegalArgumentException> expectedException;

        final String exceptionMessageFragment;

        EdgeCase(byte[] bytes, String encoding, String expectedResult) {
            this(bytes, encoding, expectedResult, null, null);
        }

        EdgeCase(byte[] bytes, String encoding, String expectedResult, Class<? extends IllegalArgumentException> expectedException, String exceptionMessageFragment) {
            this.bytes = bytes;
            this.encoding = encoding;
            this.expectedResult = expectedResult;
            this.expectedException = expectedException;
            this.exceptionMessageFragment = exceptionMessageFragment;
        }
    }

    /**
     * Holder for the pure‑exception scenarios.
     */
    private static final class ExceptionCase {

        final byte[] bytes;

        final String encoding;

        final String messageFragment;

        ExceptionCase(byte[] bytes, String encoding, String messageFragment) {
            this.bytes = bytes;
            this.encoding = encoding;
            this.messageFragment = messageFragment;
        }
    }

    /**
     * Provides the simple branch‑coverage cases:
     *   – null byte array,
     *   – empty byte array,
     *   – normal ASCII with a supported charset,
     *   – null encoding (expect NPE),
     *   – unsupported charset (expect IllegalArgumentException).
     */
    private static Stream<BranchCase> branchCases() {
        return Stream.of(// bytes == null → null result
        new BranchCase(null, "UTF-8", null, null), // empty byte array → empty string
        new BranchCase(new byte[0], "UTF-8", "", null), // simple ASCII with UTF‑8
        new BranchCase(new byte[] { 72, 101, 108, 108, 111 }, "UTF-8", "Hello", null), // null encoding → NullPointerException from String ctor
        new BranchCase(new byte[] { 84, 101, 115, 116 }, null, null, NullPointerException.class), // unsupported encoding → IllegalArgumentException wrapper
        new BranchCase(new byte[] { 84, 101, 115, 116 }, "UNSUPPORTED_ENCODING", null, IllegalArgumentException.class));
    }

    private static Stream<EdgeCase> edgeCases() {
        return Stream.of(// Mismatched charset: UTF‑8 bytes interpreted as ISO‑8859‑1 → "Ã©"
        new EdgeCase(new byte[] { (byte) 195, (byte) 169 }, "ISO-8859-1", "Ã©"), // UTF‑16BE bytes for "Hi"
        new EdgeCase(new byte[] { 0, 72, 0, 105 }, "UTF-16BE", "Hi"), // Malformed UTF‑8 (overlong start byte) → replacement char + space
        new EdgeCase(new byte[] { (byte) 192, 32 }, "UTF-8", "\uFFFD "), // Empty charset name → IllegalArgumentException
        new EdgeCase(new byte[] { 84, 101, 115, 116 }, "", null, IllegalArgumentException.class, "Encoding () is not supported"), // Charset with surrounding spaces → IllegalArgumentException
        new EdgeCase(new byte[] { 84, 101, 115, 116 }, " UTF-8 ", null, IllegalArgumentException.class, "Encoding ( UTF-8 ) is not supported"), // Single NUL byte in ISO‑8859‑1 → '\0'
        new EdgeCase(new byte[] { 0 }, "ISO-8859-1", "\u0000"), // Byte -1 (0xFF) in ISO‑8859‑1 → 'ÿ'
        new EdgeCase(new byte[] { (byte) -1 }, "ISO-8859-1", "ÿ"), // Lower‑case alias "utf8" → works like UTF‑8
        new EdgeCase(new byte[] { 84, 101, 115, 116 }, "utf8", "Test"));
    }

    private static Stream<ExceptionCase> exceptionCases() {
        return Stream.of(// Completely unknown charset
        new ExceptionCase(new byte[] { 84, 101, 115, 116 }, "UNKNOWN-CHARSET-123", "Encoding (UNKNOWN-CHARSET-123) is not supported"), // Charset containing newline
        new ExceptionCase(new byte[] { 84, 101, 115, 116 }, "UTF-8\n", "Encoding (UTF-8\n) is not supported"), // Leading space
        new ExceptionCase(new byte[] { 84, 101, 115, 116 }, " UTF-8", "Encoding ( UTF-8) is not supported"), // Only whitespace
        new ExceptionCase(new byte[] { 84, 101, 115, 116 }, "   ", "Encoding (   ) is not supported"));
    }

    @Test
    void createString_withValidUtf8Encoding_returnsExpectedString() {
        String original = "Hello, 世界!";
        byte[] bytes = original.getBytes(java.nio.charset.StandardCharsets.UTF_8);
        String result = StringUtilities.createString(bytes, "UTF-8");
        assertEquals(original, result);
    }

    @Test
    void createString_withValidIsoEncoding_returnsExpectedString() {
        String original = "Café";
        byte[] bytes = original.getBytes(java.nio.charset.StandardCharsets.ISO_8859_1);
        String result = StringUtilities.createString(bytes, "ISO-8859-1");
        assertEquals(original, result);
    }

    @Test
    void createString_whenBytesIsNull_returnsNull() {
        String result = StringUtilities.createString(null, "UTF-8");
        assertNull(result);
    }

    @Test
    void createString_withUnsupportedEncoding_throwsIllegalArgumentException() {
        byte[] bytes = { 65, 66, 67 };
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> StringUtilities.createString(bytes, "UNSUPPORTED-ENCODING"));
        assertTrue(ex.getMessage().contains("Encoding (UNSUPPORTED-ENCODING) is not supported"));
    }

    @ParameterizedTest
    @MethodSource("branchCases")
    void createString_branchCoverageTests(BranchCase c) {
        if (c.expectedException != null) {
            // Expect an exception – either NPE from the String ctor or our wrapper
            assertThrows(c.expectedException, () -> StringUtilities.createString(c.bytes, c.encoding));
        } else {
            String result = StringUtilities.createString(c.bytes, c.encoding);
            assertEquals(c.expectedResult, result);
        }
    }

    @ParameterizedTest
    @MethodSource("edgeCases")
    void createString_additionalEdgeCases(EdgeCase c) {
        if (c.expectedException != null) {
            IllegalArgumentException ex = assertThrows(c.expectedException, () -> StringUtilities.createString(c.bytes, c.encoding));
            assertTrue(ex.getMessage().contains(c.exceptionMessageFragment), () -> "Expected message to contain [" + c.exceptionMessageFragment + "] but was [" + ex.getMessage() + "]");
        } else {
            String result = StringUtilities.createString(c.bytes, c.encoding);
            assertEquals(c.expectedResult, result);
        }
    }

    @ParameterizedTest
    @MethodSource("exceptionCases")
    void createString_additionalExceptionScenarios(ExceptionCase c) {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> StringUtilities.createString(c.bytes, c.encoding));
        assertTrue(ex.getMessage().contains(c.messageFragment), () -> "Message [" + ex.getMessage() + "] should contain [" + c.messageFragment + "]");
    }
}
