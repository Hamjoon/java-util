package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;

class ByteUtilities_encode_Test{

    @BeforeAll
    static void setupBeforeAll() {
        // No global resources needed for these tests
    }

    @BeforeEach
    void setupBeforeEach() {
        // No per‑test initialization required
    }

    @AfterEach
    void teardownAfterEach() {
        // No per‑test cleanup required
    }

    @AfterAll
    static void teardownAfterAll() {
        // No global cleanup required
    }

    /**
     * Helper that reproduces the expected hex encoding using the JDK.
     * The {@code ByteUtilities.encode} method converts each byte to two
     * hexadecimal characters using lower‑case digits (0‑9, a‑f).
     */
    private static String expectedEncode(byte[] bytes) {
        StringBuilder sb = new StringBuilder(bytes.length * 2);
        for (byte b : bytes) {
            int hi = (b >> 4) & 0xF;
            int lo = b & 0xF;
            sb.append(Character.forDigit(hi, 16));
            sb.append(Character.forDigit(lo, 16));
        }
        return sb.toString();
    }

    @Test
    @DisplayName("encode should return empty string for empty array")
    void encodeEmptyArray() {
        // given
        byte[] input = new byte[0];
        String expected = "";

        // when
        String actual = ByteUtilities.encode(input);

        // then
        assertEquals(expected, actual, "Encoding an empty array must produce an empty string");
    }

    @Test
    @DisplayName("encode should correctly convert a single byte")
    void encodeSingleByte() {
        // given
        byte[] input = new byte[] { (byte) 0xAB };
        String expected = expectedEncode(input); // "ab"

        // when
        String actual = ByteUtilities.encode(input);

        // then
        assertEquals(expected, actual);
    }

    @Test
    @DisplayName("encode should correctly convert a typical byte array")
    void encodeTypicalArray() {
        // given
        byte[] input = new byte[] { (byte) 0x00, (byte) 0x7F, (byte) 0x80, (byte) 0xFF };
        String expected = expectedEncode(input); // "007f80ff"

        // when
        String actual = ByteUtilities.encode(input);

        // then
        assertEquals(expected, actual);
    }

    @Test
    @DisplayName("encode should handle the full range of byte values")
    void encodeAllByteValues() {
        // given
        byte[] input = new byte[256];
        for (int i = 0; i < 256; i++) {
            input[i] = (byte) i;
        }
        String expected = expectedEncode(input);

        // when
        String actual = ByteUtilities.encode(input);

        // then
        assertEquals(expected, actual);
    }

    @Test
    @DisplayName("encode should throw NullPointerException when input is null")
    void encodeNullArray() {
        // given
        byte[] input = null;

        // when / then
        assertThrows(NullPointerException.class, () -> ByteUtilities.encode(input));
    }
}