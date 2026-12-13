package com.cedarsoftware.util;

import com.cedarsoftware.util.ByteUtilities;
import org.junit.Test;

import static org.junit.Assert.*;

public class ByteUtilitiesTest {

    /* --------------------------------------------------------------------- */
    /*  Public method signatures extracted from ByteUtilities                  */
    /* --------------------------------------------------------------------- */
    // public static byte[] decode(final String s)
    // public static String encode(final byte[] bytes)
    // public static boolean isGzipped(byte[] bytes)

    /* --------------------------------------------------------------------- */
    /*  Basic functionality tests                                            */
    /* --------------------------------------------------------------------- */

    @Test
    public void testDecodeValidHex() {
        String hex = "0A1B2C3D4E5F";
        byte[] expected = new byte[] {
                (byte)0x0A, (byte)0x1B, (byte)0x2C,
                (byte)0x3D, (byte)0x4E, (byte)0x5F };
        assertArrayEquals(expected, ByteUtilities.decode(hex));
    }

    @Test
    public void testEncodeValidBytes() {
        byte[] data = new byte[] { (byte)0x0A, (byte)0x1B, (byte)0xFF };
        // 0A 1B FF -> "0A1BFF"
        assertEquals("0A1BFF", ByteUtilities.encode(data));
    }

    @Test
    public void testIsGzippedTrue() {
        byte[] gzipped = new byte[] { (byte)0x1F, (byte)0x8B, (byte)0x08 };
        assertTrue(ByteUtilities.isGzipped(gzipped));
    }

    @Test
    public void testIsGzippedFalse() {
        byte[] notGzipped = new byte[] { (byte)0x00, (byte)0x00 };
        assertFalse(ByteUtilities.isGzipped(notGzipped));
    }

    /* --------------------------------------------------------------------- */
    /*  Edge‑case and exception handling tests                               */
    /* --------------------------------------------------------------------- */

    // ---------- decode ----------
    @Test
    public void testDecodeEmptyStringReturnsEmptyArray() {
        assertArrayEquals(new byte[0], ByteUtilities.decode(""));
    }

    @Test
    public void testDecodeOddLengthReturnsNull() {
        assertNull(ByteUtilities.decode("ABC")); // length 3, odd
    }

    @Test
    public void testDecodeInvalidHexCharacters() {
        // 'G' and 'Z' are not valid hex digits; Character.digit returns -1
        String badHex = "GZ";
        byte[] result = ByteUtilities.decode(badHex);
        // Expected byte: (byte)((-1)*16 + (-1)) == (byte)-17 == 0xEF
        assertEquals(1, result.length);
        assertEquals((byte)0xEF, result[0]);
    }

    @Test(expected = NullPointerException.class)
    public void testDecodeNullStringThrowsNPE() {
        ByteUtilities.decode(null);
    }

    // ---------- encode ----------
    @Test
    public void testEncodeEmptyArrayReturnsEmptyString() {
        assertEquals("", ByteUtilities.encode(new byte[0]));
    }

    @Test
    public void testEncodeNegativeByteValues() {
        // Java bytes are signed; -1 == 0xFF, -128 == 0x80
        byte[] data = new byte[] { (byte)-1, (byte)-128 };
        assertEquals("FF80", ByteUtilities.encode(data));
    }

    @Test(expected = NullPointerException.class)
    public void testEncodeNullArrayThrowsNPE() {
        ByteUtilities.encode(null);
    }

    // ---------- isGzipped ----------
    @Test(expected = NullPointerException.class)
    public void testIsGzippedNullArrayThrowsNPE() {
        ByteUtilities.isGzipped(null);
    }

    @Test(expected = ArrayIndexOutOfBoundsException.class)
    public void testIsGzippedArrayTooShortThrowsAIOOB() {
        ByteUtilities.isGzipped(new byte[] { (byte)0x1F }); // only 1 byte
    }

    @Test
    public void testIsGzippedFirstTwoBytesMatchOnly() {
        // Only first two bytes matter; extra data should be ignored
        byte[] data = new byte[] { (byte)0x1F, (byte)0x8B, (byte)0x00, (byte)0x01 };
        assertTrue(ByteUtilities.isGzipped(data));
    }

    @Test
    public void testIsGzippedFirstByteMismatch() {
        byte[] data = new byte[] { (byte)0x00, (byte)0x8B };
        assertFalse(ByteUtilities.isGzipped(data));
    }

    @Test
    public void testIsGzippedSecondByteMismatch() {
        byte[] data = new byte[] { (byte)0x1F, (byte)0x00 };
        assertFalse(ByteUtilities.isGzipped(data));
    }
}
