package com.cedarsoftware.util;

import com.cedarsoftware.util.ByteUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Comprehensive JUnit 4 test suite for {@link ByteUtilities}.
 */
public class ByteUtilitiesTest {

    /* -------------------------------------------------
     * Tests for toHexChar(int)
     * ------------------------------------------------- */

    @Test
    public void testToHexChar_AllValidValues() {
        // Verify mapping for 0‑15 inclusive
        char[] expected = {'0','1','2','3','4','5','6','7','8','9','A','B','C','D','E','F'};
        for (int i = 0; i < 16; i++) {
            assertEquals("Incorrect hex char for value " + i, expected[i], ByteUtilities.toHexChar(i));
        }
    }

    @Test
    public void testToHexChar_MaskHigherBits() {
        // Values larger than 15 should be masked to low 4 bits.
        assertEquals('A', ByteUtilities.toHexChar(0x0A)); // normal
        assertEquals('A', ByteUtilities.toHexChar(0x1A)); // 0x1A & 0x0F == 0x0A
        assertEquals('F', ByteUtilities.toHexChar(0xFF)); // 0xFF & 0x0F == 0x0F
        assertEquals('0', ByteUtilities.toHexChar(0x10)); // 0x10 & 0x0F == 0x00
        assertEquals('5', ByteUtilities.toHexChar(-11)); // -11 & 0x0F == 0x05
    }

    /* -------------------------------------------------
     * Tests for encode(byte[])
     * ------------------------------------------------- */

    @Test
    public void testEncode_EmptyArray() {
        assertEquals("", ByteUtilities.encode(new byte[0]));
    }

    @Test
    public void testEncode_SingleByteValues() {
        // Test a range of single-byte values, including signed bytes.
        assertEquals("00", ByteUtilities.encode(new byte[]{0x00}));
        assertEquals("7F", ByteUtilities.encode(new byte[]{0x7F}));
        assertEquals("80", ByteUtilities.encode(new byte[]{(byte)0x80}));
        assertEquals("FF", ByteUtilities.encode(new byte[]{(byte)0xFF}));
        assertEquals("0A", ByteUtilities.encode(new byte[]{0x0A}));
        assertEquals("A5", ByteUtilities.encode(new byte[]{(byte)0xA5}));
    }

    @Test
    public void testEncode_MultipleBytes_RoundTrip() {
        byte[] data = new byte[]{0x01, (byte)0xAB, 0x00, (byte)0xFF, 0x55};
        String hex = ByteUtilities.encode(data);
        assertEquals("01AB00FF55", hex);
        // Decode back and compare with original
        byte[] decoded = ByteUtilities.decode(hex);
        assertArrayEquals(data, decoded);
    }

    @Test
    public void testEncode_NegativeByteValues() {
        // Java bytes are signed; ensure they are treated as unsigned when encoding.
        byte[] bytes = new byte[]{(byte)-1, (byte)-128, (byte)-64};
        String hex = ByteUtilities.encode(bytes);
        assertEquals("FF80C0", hex);
    }

    /* -------------------------------------------------
     * Tests for decode(String)
     * ------------------------------------------------- */

    @Test
    public void testDecode_NullOrEmptyString() {
        // Empty string should decode to zero‑length array.
        assertArrayEquals(new byte[0], ByteUtilities.decode(""));
        // Null is not allowed by method signature (it would NPE), so we skip null test.
    }

    @Test
    public void testDecode_EvenLengthValidHex_UpperAndLowerCase() {
        String mixed = "aB0cD4eF";
        byte[] expected = new byte[]{
                (byte)0xAB, 0x0C, (byte)0xD4, (byte)0xEF
        };
        assertArrayEquals(expected, ByteUtilities.decode(mixed));
    }

    @Test
    public void testDecode_OddLengthReturnsNull() {
        assertNull(ByteUtilities.decode("ABC"));   // 3 chars
        assertNull(ByteUtilities.decode("1"));     // 1 char
    }

    @Test
    public void testDecode_InvalidCharactersReturnNull() {
        assertNull(ByteUtilities.decode("GG"));   // G is not a hex digit
        assertNull(ByteUtilities.decode("12Z4")); // Z is invalid
        assertNull(ByteUtilities.decode("12 34")); // space invalid
        // Characters beyond ASCII range (e.g., Unicode emoji) should also be rejected.
        assertNull(ByteUtilities.decode("\u2603\u2603")); // snowman chars
    }

    @Test
    public void testDecode_AllHexDigits() {
        // Build a string containing every hex digit twice (00 11 ... FF)
        StringBuilder sb = new StringBuilder();
        byte[] expected = new byte[256];
        int idx = 0;
        for (int hi = 0; hi <= 0xF; hi++) {
            for (int lo = 0; lo <= 0xF; lo++) {
                sb.append(ByteUtilities.toHexChar(hi));
                sb.append(ByteUtilities.toHexChar(lo));
                expected[idx++] = (byte) ((hi << 4) | lo);
            }
        }
        byte[] actual = ByteUtilities.decode(sb.toString());
        assertArrayEquals(expected, actual);
    }

    @Test
    public void testDecode_RoundTripWithEncode() {
        byte[] original = new byte[128];
        for (int i = 0; i < original.length; i++) {
            original[i] = (byte) i;
        }
        String hex = ByteUtilities.encode(original);
        byte[] decoded = ByteUtilities.decode(hex);
        assertArrayEquals(original, decoded);
    }

    /* -------------------------------------------------
     * Tests for isGzipped(byte[])
     * ------------------------------------------------- */

    @Test
    public void testIsGzipped_NullOrTooShort() {
        assertFalse(ByteUtilities.isGzipped(null));
        assertFalse(ByteUtilities.isGzipped(new byte[0]));
        assertFalse(ByteUtilities.isGzipped(new byte[1]));
    }

    @Test
    public void testIsGzipped_ValidGzipHeader() {
        byte[] gzipHeader = new byte[]{0x1f, (byte)0x8b, 0x08, 0x00};
        assertTrue(ByteUtilities.isGzipped(gzipHeader));
    }

    @Test
    public void testIsGzipped_InvalidHeader() {
        byte[] notGzip = new byte[]{0x1f, 0x00, 0x1f, (byte)0x8b};
        assertFalse(ByteUtilities.isGzipped(notGzip));

        byte[] different = new byte[]{0x00, 0x00};
        assertFalse(ByteUtilities.isGzipped(different));
    }

    @Test
    public void testIsGzipped_HeaderOnlyFirstTwoBytesMatter() {
        // Change bytes after the first two; should still be true.
        byte[] data = new byte[]{0x1f, (byte)0x8b, 0x55, 0x55, 0x55};
        assertTrue(ByteUtilities.isGzipped(data));
    }

    /* -------------------------------------------------
     * Additional sanity checks combining methods
     * ------------------------------------------------- */

    @Test
    public void testEncodeDecode_EmptyArrayConsistency() {
        byte[] empty = new byte[0];
        String hex = ByteUtilities.encode(empty);
        assertEquals("", hex);
        assertArrayEquals(empty, ByteUtilities.decode(hex));
    }

    @Test
    public void testEncodeDecode_RandomDataConsistency() {
        // Use a deterministic pseudo‑random sequence for reproducibility.
        java.util.Random rng = new java.util.Random(12345L);
        byte[] random = new byte[256];
        rng.nextBytes(random);

        String hex = ByteUtilities.encode(random);
        // Verify hex string length matches expectation (2 chars per byte)
        assertEquals(random.length * 2, hex.length());

        // Ensure hex string contains only valid characters A‑F0‑9
        assertThat(hex, Matchers.matchesPattern("^[0-9A-F]*$"));

        byte[] back = ByteUtilities.decode(hex);
        assertArrayEquals(random, back);
    }
}
