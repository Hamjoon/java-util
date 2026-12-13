package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Method;

public class ByteUtilitiesTest {

    // ----------------------------------------------------------------------
    // decode(..) tests
    // ----------------------------------------------------------------------
    @Test
    public void testDecodeValidHexString() {
        byte[] expected = new byte[] { (byte)0x1F, (byte)0x8B, (byte)0x3C };
        assertArrayEquals(expected, ByteUtilities.decode("1F8B3C"));
        // lower‑case input must also be accepted
        assertArrayEquals(expected, ByteUtilities.decode("1f8b3c"));
    }

    @Test
    public void testDecodeEmptyStringReturnsEmptyArray() {
        assertArrayEquals(new byte[0], ByteUtilities.decode(""));
    }

    @Test
    public void testDecodeOddLengthReturnsNull() {
        assertNull(ByteUtilities.decode("A"));          // single char
        assertNull(ByteUtilities.decode("ABC"));        // three chars
    }

    @Test(expected = NullPointerException.class)
    public void testDecodeNullThrowsNPE() {
        ByteUtilities.decode(null);
    }

    @Test
    public void testDecodeInvalidCharacters() {
        // The implementation does NOT validate characters – it uses Character.digit,
        // which returns -1 for non‑hex characters. The resulting byte values are therefore
        // calculated with -1 for the offending digit.
        byte[] result = ByteUtilities.decode("ZZ");
        // Character.digit('Z',16) == -1, so hi = -1, lo = -1 => (-1*16)+(-1) = -17 => (byte)-17
        assertEquals(1, result.length);
        assertEquals((byte)-17, result[0]);
    }

    // ----------------------------------------------------------------------
    // encode(..) tests
    // ----------------------------------------------------------------------
    @Test
    public void testEncodeSimpleByteArray() {
        byte[] data = new byte[] { (byte)0x00, (byte)0x0F, (byte)0xA5, (byte)0xFF };
        String hex = ByteUtilities.encode(data);
        assertEquals("000FA5FF", hex);
    }

    @Test
    public void testEncodeEmptyArrayReturnsEmptyString() {
        assertEquals("", ByteUtilities.encode(new byte[0]));
    }

    @Test
    public void testEncodeDecodeRoundTrip() {
        byte[] original = new byte[256];
        for (int i = 0; i < 256; i++) {
            original[i] = (byte) i;
        }
        String encoded = ByteUtilities.encode(original);
        assertEquals(512, encoded.length()); // two chars per byte
        byte[] decoded = ByteUtilities.decode(encoded);
        assertArrayEquals(original, decoded);
    }

    // ----------------------------------------------------------------------
    // isGzipped(..) tests
    // ----------------------------------------------------------------------
    @Test
    public void testIsGzippedTrueForValidHeader() {
        byte[] gzipHeader = new byte[] { (byte)0x1F, (byte)0x8B, 0x08, 0x00 };
        assertTrue(ByteUtilities.isGzipped(gzipHeader));
    }

    @Test
    public void testIsGzippedFalseWhenHeaderMismatch() {
        // Different first two bytes
        byte[] notGzip = new byte[] { 0x00, 0x00, 0x01 };
        assertFalse(ByteUtilities.isGzipped(notGzip));
    }

    @Test
    public void testIsGzippedFalseWhenTooShort() {
        // Length < 2 cannot be a gzip stream
        assertFalse(ByteUtilities.isGzipped(new byte[0]));
        assertFalse(ByteUtilities.isGzipped(new byte[1]));
    }

    // ----------------------------------------------------------------------
    // convertDigit(..) private method tests (via reflection)
    // ----------------------------------------------------------------------
    @Test
    public void testConvertDigitAllValues() throws Exception {
        Method m = ByteUtilities.class.getDeclaredMethod("convertDigit", int.class);
        m.setAccessible(true);

        // Verify mapping 0‑15 -> '0'‑'F'
        char[] expected = {
                '0','1','2','3','4','5','6','7','8','9',
                'A','B','C','D','E','F'
        };
        for (int i = 0; i < 16; i++) {
            char actual = (char) m.invoke(null, i);
            assertEquals("Digit " + i + " conversion failed", expected[i], actual);
        }

        // Values outside 0‑15 should be masked with 0x0F
        assertEquals('F', m.invoke(null, 31)); // 31 & 0x0F == 15
        assertEquals('0', m.invoke(null, 16)); // 16 & 0x0F == 0
    }
}
