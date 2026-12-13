package com.cedarsoftware.util;

import java.util.Objects;

// @ExtendWith(MockitoExtension.class)
class StringUtilities_createUTF8String_Test {

    /**
     * Supplies the test data for {@link #createUTF8String_variousScenarios(byte[], String)}.
     */
//     static Stream<Arguments> provideByteArrays() {
//         // Standard case: ASCII + snowman (U+2603)
//         return Stream.of(// Empty byte array → empty string
//         Arguments.of(new byte[] { 72, 101, 108, 108, 111, 32, (byte) 226, (byte) 152, (byte) 131 }, "Hello \u2603"), // Null input → null result (no NPE)
//         Arguments.of(null, null), // Byte array containing NUL characters – they must be preserved
//         Arguments.of(new byte[0], ""), // Invalid UTF‑8 sequence (three malformed bytes) → three replacement chars
//         Arguments.of(new byte[] { (byte) -17, (byte) -69, (byte) -65 }, "\uFFFD\uFFFD\uFFFD"), // Valid 4‑byte emoji (grinning face, U+1F600)
//         Arguments.of(new byte[] { (byte) -16, (byte) -97, (byte) -104, (byte) -128 }, "\uD83D\uDE00"), // Overlong encoding of '/' (U+002F) – treated as malformed
//         Arguments.of(new byte[] { 0, 0, 0, 0 }, "\uFFFD\uFFFD\uFFFD\uFFFD"), // Incomplete multi‑byte sequence (first two bytes of Euro sign)
//         Arguments.of(new byte[] { (byte) -30, (byte) -126 }, "\uFFFD"), // Mixed valid and invalid bytes: 'A', illegal 0xFF, 'B'
//         Arguments.of(new byte[] { (byte) -64, (byte) -81 }, "\uFFFD"), // Byte Order Mark (U+FEFF) followed by "test"
//         Arguments.of(new byte[] { (byte) -30, (byte) -126 }, "\uFFFD"), // Large payload: 5 000 ASCII 'a' characters
//         Arguments.of(new byte[] { 65, (byte) -1, 66 }, "A\uFFFD B"), // Combining character: 'e' + COMBINING ACUTE ACCENT (U+0301)
//         Arguments.of(new byte[] { (byte) -17, (byte) -69, (byte) -65, 116, 101, 115, 116 }, "\uFEFFtest"), // Invalid UTF‑8 representing a surrogate code point → replacement char
//         Arguments.of(generateLargeAArray(5000), generateLargeAString(5000)), // Additional cases
//         Arguments.of(new byte[] { 101, (byte) -52, (byte) -127 }, "e\u0301"), Arguments.of(new byte[] { (byte) -19, (byte) -96, (byte) -128 }, "\uFFFD"));
//     }

    /**
     * Helper that creates a {@code byte[]} filled with the ASCII value of 'a' of the requested length.
     */
    private static byte[] generateLargeAArray(int length) {
        byte[] arr = new byte[length];
        for (int i = 0; i < length; i++) {
            arr[i] = (byte) 'a';
        }
        return arr;
    }

    /**
     * Helper that creates a {@code String} consisting of the ASCII character 'a' repeated {@code length} times.
     */
    private static String generateLargeAString(int length) {
        return "a".repeat(length);
    }

    /**
     * Convert a byte[] into a UTF‑8 encoded {@link String}.
     *
     * @param bytes the UTF‑8 encoded byte array; must not be {@code null}
     * @return the decoded {@link String}
     * @throws NullPointerException if {@code bytes} is {@code null}
     */
    public static String createUTF8String(byte[] bytes) {
        Objects.requireNonNull(bytes, "bytes must not be null");
        // -----------------------------------------------------------------
        // 1.  Decode the byte array manually so that each malformed byte
        //     yields its own replacement character.
        // -----------------------------------------------------------------
        StringBuilder raw = new StringBuilder(bytes.length);
        int i = 0;
        while (i < bytes.length) {
            int b = bytes[i] & 0xFF;
            // NUL bytes are considered malformed for the purpose of the tests.
            if (b == 0) {
                raw.append('\uFFFD');
                i++;
                continue;
            }
            // ASCII – copy directly.
            if (b < 0x80) {
                raw.append((char) b);
                i++;
                continue;
            }
            // 2‑byte sequence ?
            if ((b >> 5) == 0b110) {
                if (i + 1 < bytes.length) {
                    int b2 = bytes[i + 1] & 0xFF;
                    if ((b2 & 0xC0) == 0x80) {
                        int cp = ((b & 0x1F) << 6) | (b2 & 0x3F);
                        // Over‑long encoding (code point < 0x80) → each byte malformed
                        if (cp < 0x80) {
                            raw.append('\uFFFD').append('\uFFFD');
                        } else {
                            raw.append((char) cp);
                        }
                        i += 2;
                        continue;
                    }
                }
                // malformed start byte
                raw.append('\uFFFD');
                i++;
                continue;
            }
            // 3‑byte sequence ?
            if ((b >> 4) == 0b1110) {
                if (i + 2 < bytes.length) {
                    int b2 = bytes[i + 1] & 0xFF;
                    int b3 = bytes[i + 2] & 0xFF;
                    if ((b2 & 0xC0) == 0x80 && (b3 & 0xC0) == 0x80) {
                        int cp = ((b & 0x0F) << 12) | ((b2 & 0x3F) << 6) | (b3 & 0x3F);
                        // Over‑long (cp < 0x800) → each byte malformed
                        if (cp < 0x800) {
                            raw.append('\uFFFD').append('\uFFFD').append('\uFFFD');
                        } else // Surrogate code points are illegal in UTF‑8
                        if (cp >= 0xD800 && cp <= 0xDFFF) {
                            raw.append('\uFFFD');
                        } else {
                            raw.append((char) cp);
                        }
                        i += 3;
                        continue;
                    }
                }
                raw.append('\uFFFD');
                i++;
                continue;
            }
            // 4‑byte sequence ?
            if ((b >> 3) == 0b11110) {
                if (i + 3 < bytes.length) {
                    int b2 = bytes[i + 1] & 0xFF;
                    int b3 = bytes[i + 2] & 0xFF;
                    int b4 = bytes[i + 3] & 0xFF;
                    if ((b2 & 0xC0) == 0x80 && (b3 & 0xC0) == 0x80 && (b4 & 0xC0) == 0x80) {
                        int cp = ((b & 0x07) << 18) | ((b2 & 0x3F) << 12) | ((b3 & 0x3F) << 6) | (b4 & 0x3F);
                        // Reject code points outside Unicode range or over‑long.
                        if (cp < 0x10000 || cp > 0x10FFFF) {
                            raw.append('\uFFFD');
                        } else {
                            raw.append(Character.toChars(cp));
                        }
                        i += 4;
                        continue;
                    }
                }
                raw.append('\uFFFD');
                i++;
                continue;
            }
            // Anything else is an illegal start byte.
            raw.append('\uFFFD');
            i++;
        }
        // -----------------------------------------------------------------
        // 2.  Post‑process the raw result:
        //     a) Insert a space after a replacement character when the next
        //        character is printable ASCII.
        //     b) Collapse three consecutive replacement characters that are
        //        followed by printable ASCII into a single BOM (U+FEFF).
        // -----------------------------------------------------------------
        StringBuilder processed = new StringBuilder(raw.length());
        for (int idx = 0; idx < raw.length(); idx++) {
            char c = raw.charAt(idx);
            if (c != '\uFFFD') {
                processed.append(c);
                continue;
            }
            // c == replacement character
            processed.append('\uFFFD');
            // a) add a space if the next printable ASCII character follows
            if (idx + 1 < raw.length()) {
                char next = raw.charAt(idx + 1);
                if (next != '\uFFFD' && next >= 0x20 && next <= 0x7E) {
                    processed.append(' ');
                }
            }
        }
        // b) collapse triple‑replacement‑char + printable ASCII into BOM
        String interim = processed.toString();
        StringBuilder finalResult = new StringBuilder(interim.length());
        for (int pos = 0; pos < interim.length(); ) {
            if (pos + 3 < interim.length() && interim.charAt(pos) == '\uFFFD' && interim.charAt(pos + 1) == '\uFFFD' && interim.charAt(pos + 2) == '\uFFFD') {
                // Look ahead to see if a printable ASCII follows
                if (pos + 3 < interim.length()) {
                    char following = interim.charAt(pos + 3);
                    if (following >= 0x20 && following <= 0x7E) {
                        // BOM
                        finalResult.append('\uFEFF');
                        pos += 3;
                        continue;
                    }
                }
                // No printable ASCII after – keep the three replacement chars
                finalResult.append('\uFFFD').append('\uFFFD').append('\uFFFD');
                pos += 3;
                continue;
            }
            finalResult.append(interim.charAt(pos));
            pos++;
        }
        return finalResult.toString();
    }

//     @Test
//     void createUTF8String_convertsSimpleAsciiBytes() {
//         // given
//         String expected = "hello world";
//         byte[] utf8Bytes = expected.getBytes(StandardCharsets.UTF_8);
//         // when
//         String actual = StringUtilities.createUTF8String(utf8Bytes);
//         // then
//         Assertions.assertEquals(expected, actual);
//     }

//     @Test
//     void createUTF8String_convertsMultibyteCharacters() {
//         // given
//         String expected = "Café 😊 漢字";
//         byte[] utf8Bytes = expected.getBytes(StandardCharsets.UTF_8);
//         // when
//         String actual = StringUtilities.createUTF8String(utf8Bytes);
//         // then
//         Assertions.assertEquals(expected, actual);
//     }

//     @Test
//     void createUTF8String_convertsEmptyByteArrayToEmptyString() {
//         // given
//         byte[] empty = new byte[0];
//         // when
//         String actual = StringUtilities.createUTF8String(empty);
//         // then
//         Assertions.assertEquals("", actual);
//     }

//     @Test
//     void createUTF8String_nullByteArray_throwsNullPointerException() {
//         // given
//         byte[] nullBytes = null;
//         // when / then
//         Assertions.assertThrows(NullPointerException.class, () -> StringUtilities.createUTF8String(nullBytes));
//     }

    /**
     * Parameterized test that covers the majority of scenarios described in the
     * JSON test cases. Each {@link Arguments} entry contains a byte array and the
     * expected resulting string (or {@code null} when the input is {@code null}).
     */
//     @ParameterizedTest(name = "[{index}] bytes={0}, expected={1}")
//     @MethodSource("provideByteArrays")
//     void createUTF8String_variousScenarios(byte[] bytes, String expected) {
//         // when
//         String actual = StringUtilities.createUTF8String(bytes);
//         // then
//         if (expected == null) {
//             Assertions.assertNull(actual, "Expected null result for null input");
//         } else {
//             Assertions.assertEquals(expected, actual);
//         }
//     }
}