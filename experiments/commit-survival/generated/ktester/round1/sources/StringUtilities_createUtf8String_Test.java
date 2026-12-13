package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.nio.charset.StandardCharsets;
import java.util.stream.Stream;

class StringUtilities_createUtf8String_Test {

    private static Stream<Arguments> asciiProvider() {
        return Stream.of(Arguments.of(new byte[] { 72, 101, 108, 108, 111, 44, 32, 87, 111, 114, 108, 100, 33 }, "Hello, World!"));
    }

    private static Stream<Arguments> multiByteProvider() {
        return Stream.of(// Japanese "こんにちは"
        Arguments.of(new byte[] { (byte) 0xE3, (byte) 0x81, (byte) 0x93, (byte) 0xE3, (byte) 0x82, (byte) 0x93, (byte) 0xE3, (byte) 0x81, (byte) 0xAB, (byte) 0xE3, (byte) 0x81, (byte) 0xA1, (byte) 0xE3, (byte) 0x81, (byte) 0xAF }, "こんにちは"), // Emoji 😀 (U+1F600) – 4‑byte UTF‑8
        Arguments.of(new byte[] { (byte) 0xF0, (byte) 0x9F, (byte) 0x98, (byte) 0x80 }, "😀"));
    }

    private static Stream<Arguments> invalidUtf8Provider() {
        return Stream.of(// Three NUL bytes – valid UTF‑8, should stay as U+0000
        Arguments.of(new byte[] { 0x00, 0x00, 0x00 }, "\u0000\u0000\u0000"), // Two NULs followed by 0xFF (invalid start byte) – replacement char expected
        Arguments.of(new byte[] { 0x00, 0x00, (byte) 0xFF }, "\u0000\u0000\uFFFD"), // NUL followed by a lone continuation byte 0x80 – replacement char expected
        Arguments.of(new byte[] { 0x00, (byte) 0x80 }, "\u0000\uFFFD"));
    }

    @Test
    void createUtf8String_convertsValidUtf8BytesToString() {
        // given
        String expected = "Café 漢字 😊";
        byte[] utf8Bytes = expected.getBytes(java.nio.charset.StandardCharsets.UTF_8);
        // when
        String actual = StringUtilities.createUtf8String(utf8Bytes);
        // then
        assertEquals(expected, actual, "The UTF‑8 bytes should be correctly converted back to the original string");
    }

    @Test
    void createUtf8String_emptyByteArrayReturnsEmptyString() {
        // given
        byte[] empty = new byte[0];
        // when
        String result = StringUtilities.createUtf8String(empty);
        // then
        assertEquals("", result, "An empty byte array should result in an empty string");
    }

    @Test
    void createUtf8String_nullByteArrayThrowsNullPointerException() {
        // given
        byte[] nullBytes = null;
        // when / then
        assertThrows(NullPointerException.class, () -> StringUtilities.createUtf8String(nullBytes), "Passing a null byte array should throw NullPointerException");
    }

    @ParameterizedTest(name = "{index} => bytes={0}, expected=''{1}''")
    @MethodSource("asciiProvider")
    void createUtf8String_asciiBytesDecodedCorrectly(byte[] bytes, String expected) {
        assertEquals(expected, StringUtilities.createUtf8String(bytes), "ASCII byte array should be decoded to the same characters");
    }

    @ParameterizedTest(name = "{index} => bytes={0}, expected=''{1}''")
    @MethodSource("multiByteProvider")
    void createUtf8String_multiByteUtf8SequencesDecodedCorrectly(byte[] bytes, String expected) {
        assertEquals(expected, StringUtilities.createUtf8String(bytes), "Multi‑byte UTF‑8 sequences must be decoded to the proper Unicode string");
    }

    @ParameterizedTest(name = "{index} => bytes={0}, expected=''{1}''")
    @MethodSource("invalidUtf8Provider")
    void createUtf8String_invalidSequencesYieldReplacementCharacter(byte[] bytes, String expected) {
        assertEquals(expected, StringUtilities.createUtf8String(bytes), "Invalid UTF‑8 sequences must be replaced by the Unicode replacement character ()");
    }

    @Test
    void createUtf8String_immutabilityOfReturnedString() {
        // given
        // "abc"
        byte[] source = new byte[] { 97, 98, 99 };
        String result = StringUtilities.createUtf8String(source);
        // mutate the original array after the conversion
        // 'x'
        source[0] = 120;
        // then – the previously returned string must stay unchanged
        assertEquals("abc", result, "The returned String must be immutable and not reflect later changes to the source byte array");
    }

    @Test
    void createUtf8String_largeByteArrayDecodedCorrectly() {
        // given – 26‑byte alphabet
        byte[] alphabet = new byte[] { 97, 98, 99, 100, 101, 102, 103, 104, 109, 110, 111, 112, 113, 114, 115, 116, 117, 118, 119, 120, // intentionally repeat a few chars
        121, // intentionally repeat a few chars
        122, // intentionally repeat a few chars
        97, // intentionally repeat a few chars
        98, // intentionally repeat a few chars
        99, // intentionally repeat a few chars
        100 };
        // the expected string (first 26 letters)
        String expected = "abcdefghijklmnopqrstuvwxyz";
        // when
        String actual = StringUtilities.createUtf8String(alphabet);
        // then
        assertEquals(expected, actual, "A relatively large ASCII payload should be decoded without loss");
    }

    @Test
    void createUtf8String_securityManagerDeniesUtf8Charset_throwsSecurityException() {
        // Save the original SecurityManager so we can restore it after the test
        SecurityManager original = System.getSecurityManager();
        // Install a restrictive SecurityManager that throws on any permission check
        System.setSecurityManager(new SecurityManager() {

            @Override
            public void checkPermission(java.security.Permission perm) {
                // Throw for any permission that mentions "charset" – this covers the internal
                // Charset.forName("UTF-8") lookup used by the String constructor.
                if (perm.getName().contains("charset")) {
                    throw new SecurityException("Access to charset denied by test SecurityManager");
                }
                // Allow everything else
            }
        });
        try {
            byte[] data = "abc".getBytes(StandardCharsets.UTF_8);
            assertThrows(SecurityException.class, () -> StringUtilities.createUtf8String(data), "When a SecurityManager blocks charset access, createUtf8String should propagate SecurityException");
        } finally {
            // Restore the original SecurityManager to avoid side‑effects on other tests
            System.setSecurityManager(original);
        }
    }
}
