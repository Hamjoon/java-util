package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class ByteUtilitiesTest {

    /* ----------------------------------------------------------------------
     *  Tests for decode(String)
     * ---------------------------------------------------------------------- */

    @Test
    public void decode_ShouldReturnByteArray_ForEvenLengthHexString() {
        // Typical case: mixed upper‑case hex digits
        String hex = "0A1b2C3d4E5f";
        byte[] expected = new byte[] {
                (byte)0x0A, (byte)0x1B, (byte)0x2C, (byte)0x3D, (byte)0x4E, (byte)0x5F
        };
        assertArrayEquals(expected, ByteUtilities.decode(hex));
    }

    @Test
    public void decode_ShouldReturnNull_ForOddLengthString() {
        // Edge case: odd number of characters cannot be parsed
        String odd = "ABC";
        assertNull(ByteUtilities.decode(odd));
    }

    @Test
    public void decode_ShouldHandleInvalidHexDigits_AsMinusOneValues() {
        // Error scenario: characters not valid in base‑16 produce -1 from Character.digit
        // The method does not guard against this, so the resulting bytes contain -1 values.
        String invalid = "ZZ";   // both chars are invalid hex digits
        byte[] result = ByteUtilities.decode(invalid);
        assertNotNull(result);
        // Character.digit returns -1, so hi = lo = -1; byte value = (-1 * 16) + (-1) = -17
        // In two's complement, -17 == (byte)0xEF
        assertEquals(1, result.length);
        assertEquals((byte)0xEF, result[0]);
    }

    @Test
    public void decode_ShouldReturnEmptyArray_ForEmptyString() {
        // Edge case: empty string – length 0, which is even, should yield a zero‑length array
        assertArrayEquals(new byte[0], ByteUtilities.decode(""));
    }

    /* ----------------------------------------------------------------------
     *  Tests for encode(byte[])
     * ---------------------------------------------------------------------- */

    @Test
    public void encode_ShouldReturnHexString_ForTypicalByteArray() {
        byte[] bytes = new byte[] { (byte)0x00, (byte)0x7F, (byte)0x80, (byte)0xFF };
        // Expected hex: 00 7F 80 FF → "007F80FF"
        assertEquals("007F80FF", ByteUtilities.encode(bytes));
    }

    @Test
    public void encode_ShouldReturnEmptyString_ForEmptyArray() {
        assertEquals("", ByteUtilities.encode(new byte[0]));
    }

    @Test
    public void encode_ShouldCorrectlyEncodeNegativeBytes() {
        // Negative bytes are represented using two's complement; encode must handle them.
        byte[] bytes = new byte[] { (byte)-1, (byte)-128 };
        // -1 == 0xFF, -128 == 0x80 → "FF80"
        assertEquals("FF80", ByteUtilities.encode(bytes));
    }

    @Test
    public void encode_ShouldBeInverseOfDecode_ForRandomData() {
        // Round‑trip test: encode → decode should reproduce the original array.
        byte[] original = new byte[256];
        for (int i = 0; i < 256; i++) {
            original[i] = (byte) i;
        }
        String hex = ByteUtilities.encode(original);
        byte[] decoded = ByteUtilities.decode(hex);
        assertArrayEquals(original, decoded);
    }

    /* ----------------------------------------------------------------------
     *  Tests for isGzipped(byte[])
     * ---------------------------------------------------------------------- */

    @Test
    public void isGzipped_ShouldReturnTrue_ForValidGzipHeader() {
        byte[] gzipped = new byte[] { (byte)0x1F, (byte)0x8B, 0x00, 0x00 };
        assertTrue(ByteUtilities.isGzipped(gzipped));
    }

    @Test
    public void isGzipped_ShouldReturnFalse_ForNonGzipHeader() {
        byte[] notGzipped = new byte[] { (byte)0x00, (byte)0x00 };
        assertFalse(ByteUtilities.isGzipped(notGzipped));
    }

    @Test(expected = ArrayIndexOutOfBoundsException.class)
    public void isGzipped_ShouldThrowException_WhenArrayTooShort() {
        // Defensive test: method assumes at least two bytes; passing a shorter array
        // will trigger an ArrayIndexOutOfBoundsException.
        ByteUtilities.isGzipped(new byte[1]);
    }

    /* ----------------------------------------------------------------------
     *  Indirect test for private convertDigit via encode/decode
     * ---------------------------------------------------------------------- */

    @Test
    public void convertDigit_IndirectlyVerified_ByEncodeAllPossibleNibbles() {
        // Build a byte array containing every possible nibble (0x0 – 0xF) twice:
        // high nibble = low nibble = i, so each byte = i<<4 | i = i*17.
        byte[] allNibbles = new byte[16];
        for (int i = 0; i < 16; i++) {
            allNibbles[i] = (byte) (i * 0x11);
        }
        String hex = ByteUtilities.encode(allNibbles);
        // Expected hex string: "00112233445566778899AABBCCDDEEFF"
        assertEquals("00112233445566778899AABBCCDDEEFF", hex);
        // Decode back and verify we get the same bytes
        assertArrayEquals(allNibbles, ByteUtilities.decode(hex));
    }
}
