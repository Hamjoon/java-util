package com.cedarsoftware.util;

import com.cedarsoftware.util.ByteUtilities;
import org.junit.Test;

import java.lang.reflect.Method;

import static org.junit.Assert.*;

public class ByteUtilitiesTest {

    /* ---------- decode(String) ---------- */

    @Test
    public void decode_evenLengthHexString_returnsCorrectBytes() {
        // "00FF7A" -> {0x00, (byte)0xFF, 0x7A}
        byte[] expected = new byte[] {0x00, (byte) 0xFF, 0x7A};
        assertArrayEquals(expected, ByteUtilities.decode("00FF7A"));
    }

    @Test
    public void decode_lowercaseHexString_isCaseInsensitive() {
        // "a1b2c3" -> {0xA1, 0xB2, 0xC3}
        byte[] expected = new byte[] {(byte) 0xA1, (byte) 0xB2, (byte) 0xC3};
        assertArrayEquals(expected, ByteUtilities.decode("a1b2c3"));
    }

    @Test
    public void decode_stringWithInvalidHexChars_producesMinusOneDigits() {
        // 'G' and 'Z' are not valid hex; Character.digit returns -1
        // "GZ" -> hi = -1, lo = -1 => (-1 * 16 + -1) = -17 => (byte)-17
        byte[] expected = new byte[] {(byte) -17};
        assertArrayEquals(expected, ByteUtilities.decode("GZ"));
    }

    @Test
    public void decode_oddLengthString_returnsNull() {
        assertNull(ByteUtilities.decode("ABC")); // length 3
        assertNull(ByteUtilities.decode("1"));   // length 1
    }

    @Test(expected = NullPointerException.class)
    public void decode_nullInput_throwsNPE() {
        ByteUtilities.decode(null);
    }

    /* ---------- encode(byte[]) ---------- */

    @Test
    public void encode_emptyArray_returnsEmptyString() {
        assertEquals("", ByteUtilities.encode(new byte[0]));
    }

    @Test
    public void encode_singleByteValues() {
        assertEquals("00", ByteUtilities.encode(new byte[] {0x00}));
        assertEquals("0F", ByteUtilities.encode(new byte[] {0x0F}));
        assertEquals("F0", ByteUtilities.encode(new byte[] {(byte) 0xF0}));
        assertEquals("FF", ByteUtilities.encode(new byte[] {(byte) 0xFF}));
    }

    @Test
    public void encode_multipleBytes_correctHexString() {
        byte[] input = new byte[] {0x12, (byte) 0xAB, 0x00, (byte) 0xFF};
        // Expected: "12AB00FF"
        assertEquals("12AB00FF", ByteUtilities.encode(input));
    }

    @Test(expected = NullPointerException.class)
    public void encode_nullArray_throwsNPE() {
        ByteUtilities.encode(null);
    }

    /* ---------- isGzipped(byte[]) ---------- */

    @Test
    public void isGzipped_trueWhenMagicNumbersPresent() {
        byte[] gzipHeader = new byte[] {(byte) 0x1F, (byte) 0x8B, 0x08, 0x00};
        assertTrue(ByteUtilities.isGzipped(gzipHeader));
    }

    @Test
    public void isGzipped_falseWhenHeaderDiffers() {
        byte[] notGzip = new byte[] {0x00, 0x00, 0x1F, (byte) 0x8B};
        assertFalse(ByteUtilities.isGzipped(notGzip));
    }

    @Test(expected = NullPointerException.class)
    public void isGzipped_nullArray_throwsNPE() {
        ByteUtilities.isGzipped(null);
    }

    @Test(expected = ArrayIndexOutOfBoundsException.class)
    public void isGzipped_tooShortArray_throwsException() {
        ByteUtilities.isGzipped(new byte[] {0x1F}); // only one byte
    }

    /* ---------- private convertDigit(int) via reflection ---------- */

    @Test
    public void convertDigit_allValidValues_matchHexCharacters() throws Exception {
        Method method = ByteUtilities.class.getDeclaredMethod("convertDigit", int.class);
        method.setAccessible(true);
        char[] expected = {
                '0','1','2','3','4','5','6','7',
                '8','9','A','B','C','D','E','F'
        };
        for (int i = 0; i < 16; i++) {
            char result = (char) method.invoke(null, i);
            assertEquals("Value " + i + " should map to " + expected[i], expected[i], result);
        }
    }

    @Test
    public void convertDigit_outOfRangeValues_areMaskedToLowFourBits() throws Exception {
        Method method = ByteUtilities.class.getDeclaredMethod("convertDigit", int.class);
        method.setAccessible(true);
        // 16 -> 0x10 & 0x0F = 0 -> '0'
        assertEquals('0', method.invoke(null, 16));
        // -1 -> 0xFFFFFFFF & 0x0F = 0x0F -> 'F'
        assertEquals('F', method.invoke(null, -1));
        // 31 -> 0x1F & 0x0F = 0x0F -> 'F'
        assertEquals('F', method.invoke(null, 31));
    }
}
