package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class ByteUtilitiesTest {

    // -----------------------------------------------------------------
    // Public method signatures extracted from ByteUtilities
    // -----------------------------------------------------------------
    // public static byte[] decode(final String s)
    // public static String encode(final byte[] bytes)
    // public static boolean isGzipped(byte[] bytes)

    // -----------------------------------------------------------------
    // Basic functional tests
    // -----------------------------------------------------------------

    @Test
    public void testDecodeValidHexString() {
        String hex = "0A1B2C3D4E5F";
        byte[] expected = new byte[] {
                (byte)0x0A, (byte)0x1B, (byte)0x2C, (byte)0x3D, (byte)0x4E, (byte)0x5F
        };
        assertArrayEquals(expected, ByteUtilities.decode(hex));
    }

    @Test
    public void testEncodeSimpleByteArray() {
        byte[] data = new byte[] { (byte)0x0A, (byte)0x1B, (byte)0xFF };
        // 0A 1B FF -> "0A1BFF"
        assertEquals("0A1BFF", ByteUtilities.encode(data));
    }

    @Test
    public void testIsGzippedTrue() {
        byte[] gzipHeader = new byte[] { (byte)0x1F, (byte)0x8B, 0x08 };
        assertTrue(ByteUtilities.isGzipped(gzipHeader));
    }

    @Test
    public void testIsGzippedFalse() {
        byte[] notGzipped = new byte[] { 0x00, 0x00, 0x01 };
        assertFalse(ByteUtilities.isGzipped(notGzipped));
    }

    // -----------------------------------------------------------------
    // Edge‑case and exception handling tests
    // -----------------------------------------------------------------

    // ----- decode() edge cases -----

    @Test
    public void testDecodeEmptyStringReturnsEmptyArray() {
        assertArrayEquals(new byte[0], ByteUtilities.decode(""));
    }

    @Test
    public void testDecodeOddLengthReturnsNull() {
        assertNull(ByteUtilities.decode("ABC")); // length 3, odd
    }

    @Test(expected = NullPointerException.class)
    public void testDecodeNullStringThrowsNPE() {
        ByteUtilities.decode(null);
    }

    @Test
    public void testDecodeInvalidHexCharacters() {
        // 'G' and 'Z' are not valid hex digits, Character.digit returns -1
        String input = "GZ";
        byte[] result = ByteUtilities.decode(input);
        // hi = -1, lo = -1 => (byte)(-1*16 + -1) = (byte)-17
        assertEquals(1, result.length);
        assertEquals((byte)-17, result[0]);
    }

    // ----- encode() edge cases -----

    @Test
    public void testEncodeEmptyArrayReturnsEmptyString() {
        assertEquals("", ByteUtilities.encode(new byte[0]));
    }

    @Test(expected = NullPointerException.class)
    public void testEncodeNullArrayThrowsNPE() {
        ByteUtilities.encode(null);
    }

    @Test
    public void testEncodeWithNegativeBytes() {
        // Negative bytes should be treated as unsigned when converting to hex
        byte[] data = new byte[] { (byte)0xFF, (byte)0x80, (byte)0x01 };
        // 0xFF -> "FF", 0x80 -> "80", 0x01 -> "01"
        assertEquals("FF8001", ByteUtilities.encode(data));
    }

    // ----- isGzipped() edge cases -----

    @Test(expected = NullPointerException.class)
    public void testIsGzippedNullArrayThrowsNPE() {
        ByteUtilities.isGzipped(null);
    }

    @Test(expected = ArrayIndexOutOfBoundsException.class)
    public void testIsGzippedArrayTooShortThrowsException() {
        // length 1 -> accessing bytes[1] throws AIOOBE
        ByteUtilities.isGzipped(new byte[] { (byte)0x1F });
    }

    @Test
    public void testIsGzippedHeaderOnly() {
        // Exactly two bytes matching gzip signature
        byte[] header = new byte[] { (byte)0x1F, (byte)0x8B };
        assertTrue(ByteUtilities.isGzipped(header));
    }

    @Test
    public void testIsGzippedHeaderMismatch() {
        byte[] header = new byte[] { (byte)0x1F, (byte)0x00 };
        assertFalse(ByteUtilities.isGzipped(header));
    }
}
