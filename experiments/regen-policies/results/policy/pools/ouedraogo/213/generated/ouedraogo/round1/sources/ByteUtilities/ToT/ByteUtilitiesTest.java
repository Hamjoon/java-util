package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class ByteUtilitiesTest {

    /* ----------------------------------------------------------------------
     * toHexChar(int) – typical values (0‑15) and masking behaviour
     * ---------------------------------------------------------------------- */

    @Test
    public void testToHexCharTypicalValues() {
        char[] expected = {
                '0','1','2','3','4','5','6','7','8','9',
                'A','B','C','D','E','F'
        };
        for (int i = 0; i < 16; i++) {
            assertEquals("Hex char for " + i, expected[i], ByteUtilities.toHexChar(i));
        }
    }

    @Test
    public void testToHexCharMaskingBeyondRange() {
        // Values larger than 15 are masked with 0x0F
        assertEquals('0', ByteUtilities.toHexChar(0x10));   // 16 -> 0
        assertEquals('1', ByteUtilities.toHexChar(0x11));   // 17 -> 1
        assertEquals('F', ByteUtilities.toHexChar(0x1F));   // 31 -> 15
        // Negative values are also masked
        assertEquals('F', ByteUtilities.toHexChar(-1));     // 0xFFFFFFFF -> 0xF
        assertEquals('0', ByteUtilities.toHexChar(-16));    // 0xFFFFFFF0 -> 0x0
    }

    /* ----------------------------------------------------------------------
     * encode(byte[]) – normal, empty and single‑byte cases
     * ---------------------------------------------------------------------- */

    @Test
    public void testEncodeTypicalArray() {
        byte[] data = { (byte)0x1F, (byte)0x8B, (byte)0x3C, (byte)0x00, (byte)0xFF };
        String expected = "1F8B3C00FF";
        assertEquals(expected, ByteUtilities.encode(data));
    }

    @Test
    public void testEncodeEmptyArray() {
        byte[] empty = new byte[0];
        assertEquals("", ByteUtilities.encode(empty));
    }

    @Test
    public void testEncodeSingleByte() {
        assertEquals("00", ByteUtilities.encode(new byte[]{0x00}));
        assertEquals("7F", ByteUtilities.encode(new byte[]{0x7F}));
        assertEquals("80", ByteUtilities.encode(new byte[]{(byte)0x80}));
        assertEquals("FF", ByteUtilities.encode(new byte[]{(byte)0xFF}));
    }

    /* ----------------------------------------------------------------------
     * decode(String) – valid input, mixed case, empty, odd length, invalid chars
     * ---------------------------------------------------------------------- */

    @Test
    public void testDecodeTypicalString() {
        String hex = "1F8B3C00FF";
        byte[] expected = { (byte)0x1F, (byte)0x8B, (byte)0x3C, (byte)0x00, (byte)0xFF };
        assertArrayEquals(expected, ByteUtilities.decode(hex));
    }

    @Test
    public void testDecodeMixedCase() {
        String mixed = "aBcDeF0123456789";
        byte[] expected = {
                (byte)0xAB, (byte)0xCD, (byte)0xEF,
                (byte)0x01, (byte)0x23, (byte)0x45,
                (byte)0x67, (byte)0x89
        };
        assertArrayEquals(expected, ByteUtilities.decode(mixed));
    }

    @Test
    public void testDecodeEmptyString() {
        assertArrayEquals(new byte[0], ByteUtilities.decode(""));
    }

    @Test
    public void testDecodeOddLengthReturnsNull() {
        assertNull(ByteUtilities.decode("ABC"));      // 3 chars
        assertNull(ByteUtilities.decode("12345"));    // 5 chars
    }

    @Test
    public void testDecodeInvalidCharactersReturnNull() {
        assertNull(ByteUtilities.decode("ZZ"));       // not hex
        assertNull(ByteUtilities.decode("12G4"));     // 'G' is invalid
        assertNull(ByteUtilities.decode("0x1F"));     // 'x' is invalid
    }

    @Test
    public void testDecodeNonAsciiCharactersReturnNull() {
        // Characters beyond the 0‑127 range should be rejected
        String nonAscii = "\u00A9\u00B2"; // ©² – both > 127
        assertNull(ByteUtilities.decode(nonAscii));
    }

    /* ----------------------------------------------------------------------
     * isGzipped(byte[]) – true, false, null and edge lengths
     * ---------------------------------------------------------------------- */

    @Test
    public void testIsGzippedTrueSimple() {
        byte[] gzipHeader = { (byte)0x1F, (byte)0x8B };
        assertTrue(ByteUtilities.isGzipped(gzipHeader));
    }

    @Test
    public void testIsGzippedTrueWithAdditionalData() {
        byte[] data = { (byte)0x1F, (byte)0x8B, 0x00, 0x01, 0x02 };
        assertTrue(ByteUtilities.isGzipped(data));
    }

    @Test
    public void testIsGzippedFalseWhenNull() {
        assertFalse(ByteUtilities.isGzipped(null));
    }

    @Test
    public void testIsGzippedFalseWhenTooShort() {
        assertFalse(ByteUtilities.isGzipped(new byte[0]));
        assertFalse(ByteUtilities.isGzipped(new byte[]{ (byte)0x1F }));
    }

    @Test
    public void testIsGzippedFalseWhenHeaderDiffers() {
        byte[] notGzip1 = { (byte)0x1F, (byte)0x00 };
        byte[] notGzip2 = { (byte)0x00, (byte)0x8B };
        byte[] notGzip3 = { (byte)0x00, (byte)0x00 };
        assertFalse(ByteUtilities.isGzipped(notGzip1));
        assertFalse(ByteUtilities.isGzipped(notGzip2));
        assertFalse(ByteUtilities.isGzipped(notGzip3));
    }

    /* ----------------------------------------------------------------------
     * Integration style sanity check – encode → decode round‑trip
     * ---------------------------------------------------------------------- */

    @Test
    public void testEncodeDecodeRoundTrip() {
        byte[] original = {
                (byte)0x00, (byte)0x7F, (byte)0x80, (byte)0xFF,
                (byte)0x10, (byte)0x20, (byte)0x30, (byte)0x40
        };
        String hex = ByteUtilities.encode(original);
        byte[] decoded = ByteUtilities.decode(hex);
        assertArrayEquals("Round‑trip encode/decode must preserve data", original, decoded);
    }
}
