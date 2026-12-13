package com.cedarsoftware.util;

import org.junit.Test;
import org.junit.Before;
import org.junit.After;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class ByteUtilitiesTest {

    // ----------------------------------------------------------------------
    //  Helper methods
    // ----------------------------------------------------------------------
    private static char invokeConvertDigit(int value) throws Exception {
        Method m = ByteUtilities.class.getDeclaredMethod("convertDigit", int.class);
        assertTrue("convertDigit should be private", Modifier.isPrivate(m.getModifiers()));
        m.setAccessible(true);
        return (char) m.invoke(null, value);
    }

    // ----------------------------------------------------------------------
    //  Tests for decode(String)
    // ----------------------------------------------------------------------
    @Test
    public void testDecodeValidHexString() {
        byte[] expected = new byte[] {(byte)0x1F, (byte)0x8B, (byte)0x3C};
        byte[] actual = ByteUtilities.decode("1F8B3C");
        assertArrayEquals("Decoding a standard hex string failed", expected, actual);
    }

    @Test
    public void testDecodeEmptyStringReturnsEmptyArray() {
        byte[] actual = ByteUtilities.decode("");
        assertNotNull("Result should not be null for empty input", actual);
        assertEquals("Empty input should produce empty array", 0, actual.length);
    }

    @Test
    public void testDecodeOddLengthReturnsNull() {
        assertNull("Odd length input should return null", ByteUtilities.decode("1"));
        assertNull("Odd length input should return null", ByteUtilities.decode("ABC"));
    }

    @Test
    public void testDecodeInvalidCharacters() {
        // According to the implementation, invalid chars become -1 via Character.digit,
        // which leads to a byte value of (byte)(-17) == 0xEF.
        byte[] result = ByteUtilities.decode("GZ");
        assertNotNull("Result should not be null for non‑hex characters", result);
        assertEquals("Result length should be 1", 1, result.length);
        assertEquals("Invalid chars should produce 0xEF", (byte)0xEF, result[0]);
    }

    @Test(expected = NullPointerException.class)
    public void testDecodeNullInputThrowsNPE() {
        ByteUtilities.decode(null);
    }

    // ----------------------------------------------------------------------
    //  Tests for encode(byte[])
    // ----------------------------------------------------------------------
    @Test
    public void testEncodeTypicalBytes() {
        byte[] input = new byte[] {(byte)0x00, (byte)0x0F, (byte)0x10, (byte)0xFF};
        String expected = "000F10FF";
        assertEquals("Encoding failed for typical byte values", expected, ByteUtilities.encode(input));
    }

    @Test
    public void testEncodeEmptyArrayReturnsEmptyString() {
        assertEquals("Encoding empty array should return empty string", "", ByteUtilities.encode(new byte[0]));
    }

    @Test
    public void testEncodeAllPossibleByteValues() {
        // Build an array with values 0..255 cast to byte
        byte[] all = new byte[256];
        for (int i = 0; i < 256; i++) {
            all[i] = (byte) i;
        }
        String encoded = ByteUtilities.encode(all);
        assertEquals("Encoded length should be twice the number of bytes", 512, encoded.length());

        // Verify first, middle and last entries
        assertThat(encoded.substring(0, 2), is("00"));
        assertThat(encoded.substring(2, 4), is("01"));
        assertThat(encoded.substring(254, 256), is("7F")); // 127
        assertThat(encoded.substring(256, 258), is("80")); // 128 (negative as byte)
        assertThat(encoded.substring(510, 512), is("FF"));
    }

    // ----------------------------------------------------------------------
    //  Tests for private convertDigit(int)
    // ----------------------------------------------------------------------
    @Test
    public void testConvertDigitWithinRange() throws Exception {
        for (int i = 0; i < 16; i++) {
            char expected = "0123456789ABCDEF".charAt(i);
            char actual = invokeConvertDigit(i);
            assertEquals("convertDigit failed for value " + i, expected, actual);
        }
    }

    @Test
    public void testConvertDigitOutOfRangeIsMasked() throws Exception {
        // Value 16 should be masked to 0
        assertEquals('0', invokeConvertDigit(16));
        // Value -1 (0xFFFFFFFF) masked to 0xF -> 'F'
        assertEquals('F', invokeConvertDigit(-1));
        // Value 31 (0x1F) masked to 0xF -> 'F'
        assertEquals('F', invokeConvertDigit(31));
    }

    // ----------------------------------------------------------------------
    //  Tests for isGzipped(byte[])
    // ----------------------------------------------------------------------
    @Test
    public void testIsGzippedTrueForValidHeader() {
        byte[] gzipHeader = new byte[] {(byte)0x1F, (byte)0x8B, 0x00, 0x01};
        assertTrue("Byte array starting with 0x1F8B should be detected as gzipped", ByteUtilities.isGzipped(gzipHeader));
    }

    @Test
    public void testIsGzippedFalseForNonHeader() {
        byte[] notGzip = new byte[] {(byte)0x00, (byte)0x00, (byte)0x1F};
        assertFalse("Array without gzip header should not be detected as gzipped", ByteUtilities.isGzipped(notGzip));
    }

    @Test
    public void testIsGzippedFalseForTooShortArray() {
        byte[] oneByte = new byte[] {(byte)0x1F};
        assertFalse("Array shorter than 2 bytes cannot be gzipped", ByteUtilities.isGzipped(oneByte));
    }

    @Test
    public void testIsGzippedHandlesNullGracefully() {
        // The implementation delegates size check to ArrayUtilities.size().
        // Assuming it returns 0 for null, the method should return false and not throw.
        assertFalse("Null input should be treated as non‑gzipped", ByteUtilities.isGzipped(null));
    }
}
