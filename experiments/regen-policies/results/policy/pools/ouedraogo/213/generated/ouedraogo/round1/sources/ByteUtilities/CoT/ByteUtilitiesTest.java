package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;

public class ByteUtilitiesTest {

    /* -----------------------------------------------------------------
     *  Basic functionality tests
     * ----------------------------------------------------------------- */

    @Test
    public void testToHexCharBasic() {
        assertEquals('0', ByteUtilities.toHexChar(0));
        assertEquals('9', ByteUtilities.toHexChar(9));
        assertEquals('A', ByteUtilities.toHexChar(10));
        assertEquals('F', ByteUtilities.toHexChar(15));
    }

    @Test
    public void testEncodeEmptyArray() {
        assertEquals("", ByteUtilities.encode(new byte[0]));
    }

    @Test
    public void testEncodeTypicalBytes() {
        byte[] data = { (byte)0x00, (byte)0x1F, (byte)0xA5, (byte)0xFF };
        assertEquals("001FA5FF", ByteUtilities.encode(data));
    }

    @Test
    public void testDecodeValidString() {
        String hex = "001FA5FF";
        byte[] expected = { 0x00, 0x1F, (byte)0xA5, (byte)0xFF };
        assertArrayEquals(expected, ByteUtilities.decode(hex));
    }

    @Test
    public void testIsGzippedValidHeader() {
        byte[] gz = { (byte)0x1F, (byte)0x8B, 0x00 };
        assertTrue(ByteUtilities.isGzipped(gz));
    }

    /* -----------------------------------------------------------------
     *  Edge‑case / exception tests
     * ----------------------------------------------------------------- */

    @Test
    public void testToHexCharMasking() {
        // values outside 0‑15 are masked with 0x0F
        assertEquals('0', ByteUtilities.toHexChar(-16));   // -16 & 0x0F == 0
        assertEquals('F', ByteUtilities.toHexChar(31));    // 31 & 0x0F == 15
        assertEquals('5', ByteUtilities.toHexChar(0x105)); // 0x105 & 0x0F == 5
    }

    @Test(expected = NullPointerException.class)
    public void testDecodeNullThrowsNPE() {
        ByteUtilities.decode(null);
    }

    @Test
    public void testDecodeOddLengthReturnsNull() {
        assertNull(ByteUtilities.decode("ABC")); // odd length (3)
    }

    @Test
    public void testDecodeInvalidCharactersReturnsNull() {
        assertNull(ByteUtilities.decode("01GZ")); // 'G' and 'Z' are not hex digits
    }

    @Test
    public void testDecodeNonAsciiCharacterReturnsNull() {
        // '\u00A9' (©) has code point 169, which is >= 128
        assertNull(ByteUtilities.decode("00\u00A9"));
    }

    @Test(expected = NullPointerException.class)
    public void testEncodeNullThrowsNPE() {
        ByteUtilities.encode(null);
    }

    @Test
    public void testIsGzippedNull() {
        assertFalse(ByteUtilities.isGzipped(null));
    }

    @Test
    public void testIsGzippedTooShort() {
        assertFalse(ByteUtilities.isGzipped(new byte[] { (byte)0x1F }));
        assertFalse(ByteUtilities.isGzipped(new byte[0]));
    }

    @Test
    public void testIsGzippedInvalidHeader() {
        byte[] notGzip = { (byte)0x1F, (byte)0x00 };
        assertFalse(ByteUtilities.isGzipped(notGzip));
    }

    @Test
    public void testIsGzippedCorrectHeaderWithExtraData() {
        byte[] data = { (byte)0x1F, (byte)0x8B, 0x55, 0x66, 0x77 };
        assertTrue(ByteUtilities.isGzipped(data));
    }
}
