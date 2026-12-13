package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class ByteUtilitiesTest {

    /*** 1. List of public methods ***/
    // public static byte[] decode(String s)
    // public static String encode(byte[] bytes)
    // public static boolean isGzipped(byte[] bytes)

    /*** 2. Basic functional tests ***/

    @Test
    public void testDecode_ValidUppercaseHex() {
        byte[] expected = new byte[] {(byte)0x1F, (byte)0x8B, (byte)0x3C};
        assertArrayEquals(expected, ByteUtilities.decode("1F8B3C"));
    }

    @Test
    public void testDecode_ValidMixedCaseHex() {
        byte[] expected = new byte[] {(byte)0xAB, (byte)0xCD, (byte)0xEF};
        assertArrayEquals(expected, ByteUtilities.decode("aBcDeF"));
    }

    @Test
    public void testDecode_EmptyString() {
        byte[] expected = new byte[0];
        assertArrayEquals(expected, ByteUtilities.decode(""));
    }

    @Test
    public void testEncode_SimpleBytes() {
        byte[] input = new byte[] {(byte)0x1F, (byte)0x8B, (byte)0x3C};
        assertEquals("1F8B3C", ByteUtilities.encode(input));
    }

    @Test
    public void testEncode_EmptyArray() {
        assertEquals("", ByteUtilities.encode(new byte[0]));
    }

    @Test
    public void testEncode_NegativeByteValues() {
        byte[] input = new byte[] {(byte)0xFF, (byte)0x00, (byte)0x7A};
        assertEquals("FF007A", ByteUtilities.encode(input));
    }

    @Test
    public void testIsGzipped_ValidHeader() {
        byte[] gzipHeader = new byte[] {(byte)0x1F, (byte)0x8B, 0x00, 0x01};
        assertTrue(ByteUtilities.isGzipped(gzipHeader));
    }

    @Test
    public void testIsGzipped_InvalidHeader() {
        byte[] notGzip = new byte[] {(byte)0x1F, (byte)0x00, 0x00};
        assertFalse(ByteUtilities.isGzipped(notGzip));
    }

    @Test
    public void testIsGzipped_TooShort() {
        assertFalse(ByteUtilities.isGzipped(new byte[0]));
        assertFalse(ByteUtilities.isGzipped(new byte[1]));
    }

    @Test
    public void testIsGzipped_NullInput() {
        // According to the implementation, ArrayUtilities.size(null) should be 0,
        // thus the method returns false without throwing.
        assertFalse(ByteUtilities.isGzipped(null));
    }

    /*** 3. Edge‑case and exception tests ***/

    @Test(expected = NullPointerException.class)
    public void testDecode_NullInputThrowsNPE() {
        ByteUtilities.decode(null);
    }

    @Test
    public void testDecode_OddLengthReturnsNull() {
        assertNull(ByteUtilities.decode("ABC")); // length 3, odd
    }

    @Test
    public void testDecode_NonHexCharacters() {
        // The current implementation does not explicitly check for non‑hex characters;
        // Character.digit returns -1, which leads to a byte value of -17 (0xEF) for "GG".
        byte[] result = ByteUtilities.decode("GG");
        assertNotNull(result);
        assertEquals(1, result.length);
        // -17 in signed byte is 0xEF
        assertEquals((byte)0xEF, result[0]);
    }

    @Test
    public void testEncodeThenDecode_RoundTrip() {
        byte[] original = new byte[] {
                (byte)0x00, (byte)0x7F, (byte)0x80, (byte)0xFF,
                (byte)0x12, (byte)0x34, (byte)0x56, (byte)0x78
        };
        String encoded = ByteUtilities.encode(original);
        byte[] decoded = ByteUtilities.decode(encoded);
        assertArrayEquals(original, decoded);
    }

    @Test
    public void testEncode_ProducesUppercaseHex() {
        byte[] input = new byte[] {(byte)0x0a, (byte)0x0b, (byte)0x0c};
        // Expected output must be uppercase according to the _hex table.
        assertEquals("0A0B0C", ByteUtilities.encode(input));
    }

    @Test
    public void testDecode_AllValidHexDigits() {
        // Build a string containing every valid hex digit twice (e.g., "0123456789ABCDEFabcdef")
        StringBuilder sb = new StringBuilder();
        String digits = "0123456789ABCDEFabcdef";
        // Ensure even length by duplicating each character
        for (char c : digits.toCharArray()) {
            sb.append(c).append(c);
        }
        // Decode should succeed and produce a non‑null array of the expected length
        byte[] result = ByteUtilities.decode(sb.toString());
        assertNotNull(result);
        assertEquals(sb.length() / 2, result.length);
    }

    @Test
    public void testIsGzipped_HeaderOnly() {
        // Exactly two bytes that match the gzip signature
        byte[] headerOnly = new byte[] {(byte)0x1F, (byte)0x8B};
        assertTrue(ByteUtilities.isGzipped(headerOnly));
    }

    @Test
    public void testIsGzipped_HeaderAtStartButShortArray() {
        // Header present but array length is 1 (invalid, should be false)
        byte[] tooShort = new byte[] {(byte)0x1F};
        assertFalse(ByteUtilities.isGzipped(tooShort));
    }
}
