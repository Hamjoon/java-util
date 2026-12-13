package com.cedarsoftware.util;

import com.cedarsoftware.util.ByteUtilities;
import org.junit.Test;

import java.util.Random;

import static org.junit.Assert.*;

public class ByteUtilitiesTest {

    /* -------------------------------------------------------
     *  Public method signatures extracted from ByteUtilities
     * -------------------------------------------------------
     *  public static byte[] decode(final String s)
     *  public static String encode(final byte[] bytes)
     *  public static boolean isGzipped(byte[] bytes)
     * ------------------------------------------------------- */

    /* -------------------- Basic functionality -------------------- */

    @Test
    public void testEncodeTypical() {
        byte[] data = new byte[] { (byte) 0x1F, (byte) 0x8B, (byte) 0x3C };
        String hex = ByteUtilities.encode(data);
        assertEquals("1F8B3C", hex);
    }

    @Test
    public void testEncodeEmptyArray() {
        byte[] empty = new byte[0];
        String hex = ByteUtilities.encode(empty);
        assertEquals("", hex);
    }

    @Test
    public void testEncodeAllByteValues() {
        byte[] all = new byte[256];
        for (int i = 0; i < 256; i++) {
            all[i] = (byte) i;
        }
        String hex = ByteUtilities.encode(all);
        // length should be 512 characters (2 per byte)
        assertEquals(512, hex.length());

        // Verify first and last few characters manually
        assertEquals("00", hex.substring(0, 2));          // 0x00
        assertEquals("0F", hex.substring(2, 4));          // 0x0F
        assertEquals("10", hex.substring(4, 6));          // 0x10
        assertEquals("FF", hex.substring(510, 512));      // 0xFF
    }

    @Test
    public void testDecodeTypical() {
        String hex = "1F8B3C";
        byte[] expected = new byte[] { (byte) 0x1F, (byte) 0x8B, (byte) 0x3C };
        byte[] actual = ByteUtilities.decode(hex);
        assertArrayEquals(expected, actual);
    }

    @Test
    public void testDecodeEmptyString() {
        byte[] actual = ByteUtilities.decode("");
        assertNotNull(actual);
        assertEquals(0, actual.length);
    }

    @Test
    public void testDecodeOddLengthReturnsNull() {
        assertNull(ByteUtilities.decode("1"));
        assertNull(ByteUtilities.decode("ABC")); // 3 characters
    }

    @Test
    public void testDecodeInvalidCharactersReturnsNull() {
        // 'G' is not a hex digit
        assertNull(ByteUtilities.decode("1G"));
        // Mixed valid/invalid
        assertNull(ByteUtilities.decode("00ZZ"));
    }

    @Test(expected = NullPointerException.class)
    public void testDecodeNullThrowsNPE() {
        ByteUtilities.decode(null);
    }

    @Test
    public void testIsGzippedTrue() {
        byte[] gzipped = new byte[] { (byte) 0x1F, (byte) 0x8B, 0x00, 0x01 };
        assertTrue(ByteUtilities.isGzipped(gzipped));
    }

    @Test
    public void testIsGzippedFalse() {
        byte[] notGzipped = new byte[] { (byte) 0x00, (byte) 0x00 };
        assertFalse(ByteUtilities.isGzipped(notGzipped));
    }

    @Test
    public void testIsGzippedTooShort() {
        byte[] oneByte = new byte[] { (byte) 0x1F };
        assertFalse(ByteUtilities.isGzipped(oneByte));
        assertFalse(ByteUtilities.isGzipped(new byte[0]));
    }

    /* -------------------- Edge / Stress cases -------------------- */

    @Test
    public void testEncodeDecodeRoundTripRandomData() {
        Random rnd = new Random(12345L);
        byte[] original = new byte[1024];
        rnd.nextBytes(original);

        String encoded = ByteUtilities.encode(original);
        byte[] decoded = ByteUtilities.decode(encoded);

        assertArrayEquals("Round‑trip encode/decode must preserve data", original, decoded);
    }

    @Test
    public void testDecodeUpperAndLowerCaseHexDigits() {
        // Both upper‑case and lower‑case must be accepted.
        String mixedCase = "aBcDeF0123456789";
        byte[] expected = ByteUtilities.decode("ABCDEF0123456789"); // using only upper case for expectation
        byte[] actual = ByteUtilities.decode(mixedCase);
        assertArrayEquals(expected, actual);
    }

    @Test
    public void testDecodeAllPossibleByteValues() {
        // Build a hex string that represents bytes 0x00 .. 0xFF
        StringBuilder sb = new StringBuilder(512);
        for (int i = 0; i < 256; i++) {
            sb.append(String.format("%02X", i));
        }
        byte[] decoded = ByteUtilities.decode(sb.toString());

        assertEquals(256, decoded.length);
        for (int i = 0; i < 256; i++) {
            assertEquals((byte) i, decoded[i]);
        }
    }

    @Test
    public void testIsGzippedWithExactHeaderOnly() {
        // Only the two GZIP header bytes, no further data.
        byte[] headerOnly = new byte[] { (byte) 0x1F, (byte) 0x8B };
        assertTrue(ByteUtilities.isGzipped(headerOnly));
    }

    @Test
    public void testEncodeNullArrayThrowsNPE() {
        // The encode method does not guard against null; it will throw NPE.
        try {
            ByteUtilities.encode(null);
            fail("Expected NullPointerException");
        } catch (NullPointerException ignored) {
            // expected
        }
    }

    @Test
    public void testIsGzippedNullArrayHandledGracefully() {
        // ArrayUtilities.size(null) returns 0 (implementation not shown), so method should return false.
        assertFalse(ByteUtilities.isGzipped(null));
    }
}
