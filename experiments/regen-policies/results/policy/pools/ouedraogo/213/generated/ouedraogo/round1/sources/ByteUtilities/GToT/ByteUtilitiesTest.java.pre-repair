package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;

public class ByteUtilitiesTest {

    /* -------------------------------------------------
     * Tests for toHexChar(int)
     * ------------------------------------------------- */

    @Test
    public void testToHexCharBasicValues() {
        assertEquals('0', ByteUtilities.toHexChar(0));
        assertEquals('9', ByteUtilities.toHexChar(9));
        assertEquals('A', ByteUtilities.toHexChar(10));
        assertEquals('F', ByteUtilities.toHexChar(15));
    }

    @Test
    public void testToHexCharMaskingBehaviour() {
        // Values larger than 15 are masked to the low‑order 4 bits
        assertEquals('0', ByteUtilities.toHexChar(16));   // 0x10 & 0x0F == 0
        assertEquals('1', ByteUtilities.toHexChar(17));   // 0x11 & 0x0F == 1
        // Negative values are also masked
        assertEquals('F', ByteUtilities.toHexChar(-1));   // 0xFFFFFFFF & 0x0F == 0xF
        assertEquals('0', ByteUtilities.toHexChar(-16)); // 0xFFFFFFF0 & 0x0F == 0
    }

    /* -------------------------------------------------
     * Tests for encode(byte[])
     * ------------------------------------------------- */

    @Test
    public void testEncodeEmptyArray() {
        assertEquals("", ByteUtilities.encode(new byte[0]));
    }

    @Test
    public void testEncodeTypicalValues() {
        byte[] data = {
                (byte) 0x00,
                (byte) 0x01,
                (byte) 0x0F,
                (byte) 0x10,
                (byte) 0xFF,
                (byte) 0xAB
        };
        String expected = "00010F10FFAB";
        assertEquals(expected, ByteUtilities.encode(data));
    }

    @Test(expected = NullPointerException.class)
    public void testEncodeNullArray() {
        ByteUtilities.encode(null);
    }

    /* -------------------------------------------------
     * Tests for decode(String)
     * ------------------------------------------------- */

    @Test
    public void testDecodeEmptyString() {
        assertArrayEquals(new byte[0], ByteUtilities.decode(""));
    }

    @Test
    public void testDecodeValidUppercase() {
        String hex = "1F8B3C";
        byte[] expected = {(byte) 0x1F, (byte) 0x8B, (byte) 0x3C};
        assertArrayEquals(expected, ByteUtilities.decode(hex));
    }

    @Test
    public void testDecodeValidMixedCase() {
        String hex = "aBcDeF";
        byte[] expected = {(byte) 0xAB, (byte) 0xCD, (byte) 0xEF};
        assertArrayEquals(expected, ByteUtilities.decode(hex));
    }

    @Test
    public void testDecodeOddLengthReturnsNull() {
        assertNull(ByteUtilities.decode("ABC")); // length 3 -> odd
    }

    @Test
    public void testDecodeInvalidHexCharacterReturnsNull() {
        assertNull(ByteUtilities.decode("ZZ")); // 'Z' is not a valid hex digit
    }

    @Test
    public void testDecodeNonAsciiCharacterReturnsNull() {
        // First character is Unicode 0x0100 (> 127), second is a valid hex digit.
        String s = "\u0100A";
        assertNull(ByteUtilities.decode(s));
    }

    @Test(expected = NullPointerException.class)
    public void testDecodeNullString() {
        ByteUtilities.decode(null);
    }

    /* -------------------------------------------------
     * Tests for isGzipped(byte[])
     * ------------------------------------------------- */

    @Test
    public void testIsGzippedTrue() {
        byte[] gzipped = {(byte) 0x1F, (byte) 0x8B, (byte) 0x00};
        assertTrue(ByteUtilities.isGzipped(gzipped));
    }

    @Test
    public void testIsGzippedFalseWhenTooShort() {
        assertFalse(ByteUtilities.isGzipped(new byte[0]));
        assertFalse(ByteUtilities.isGzipped(new byte[1]));
    }

    @Test
    public void testIsGzippedFalseWrongHeader() {
        byte[] notGz = {(byte) 0x1F, (byte) 0x00};
        assertFalse(ByteUtilities.isGzipped(notGz));
    }

    @Test
    public void testIsGzippedNullArray() {
        assertFalse(ByteUtilities.isGzipped(null));
    }
}
