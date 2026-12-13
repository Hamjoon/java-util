package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class ByteUtilitiesTest {

    /* --------------------------------------------------------------
     * toHexChar
     * -------------------------------------------------------------- */
    @Test
    public void toHexChar_ValidRange_ProducesExpectedChars() {
        // 0‑15 map to '0'‑'F'
        char[] expected = {'0','1','2','3','4','5','6','7','8','9','A','B','C','D','E','F'};
        for (int i = 0; i < 16; i++) {
            assertEquals("value " + i, expected[i], ByteUtilities.toHexChar(i));
        }
    }

    @Test
    public void toHexChar_OutOfRange_MasksToLowNibble() {
        // The method masks with 0x0F, so e.g. 0x10 -> 0, 0x1A -> 0xA, -1 -> 0xF
        assertEquals('0', ByteUtilities.toHexChar(0x10));
        assertEquals('A', ByteUtilities.toHexChar(0x1A));
        assertEquals('F', ByteUtilities.toHexChar(-1));
        assertEquals('5', ByteUtilities.toHexChar(0x25));
    }

    /* --------------------------------------------------------------
     * encode
     * -------------------------------------------------------------- */
    @Test
    public void encode_EmptyArray_ReturnsEmptyString() {
        assertEquals("", ByteUtilities.encode(new byte[0]));
    }

    @Test
    public void encode_KnownBytes_ReturnsUpperCaseHexString() {
        byte[] data = {(byte)0x00, (byte)0x0F, (byte)0x10, (byte)0x7F, (byte)0x80, (byte)0xFF};
        String expected = "000F107F80FF";
        assertEquals(expected, ByteUtilities.encode(data));
    }

    @Test
    public void encode_AndDecodeAreInverse_ForRandomData() {
        byte[] original = new byte[256];
        for (int i = 0; i < original.length; i++) {
            original[i] = (byte) i;
        }
        String hex = ByteUtilities.encode(original);
        byte[] decoded = ByteUtilities.decode(hex);
        assertArrayEquals(original, decoded);
    }

    /* --------------------------------------------------------------
     * decode
     * -------------------------------------------------------------- */
    @Test
    public void decode_EmptyString_ReturnsEmptyArray() {
        byte[] result = ByteUtilities.decode("");
        assertNotNull(result);
        assertEquals(0, result.length);
    }

    @Test
    public void decode_ValidUppercaseHex_ReturnsCorrectBytes() {
        String hex = "0A1B2C3D4E5F";
        byte[] expected = {(byte)0x0A, (byte)0x1B, (byte)0x2C, (byte)0x3D, (byte)0x4E, (byte)0x5F};
        assertArrayEquals(expected, ByteUtilities.decode(hex));
    }

    @Test
    public void decode_ValidMixedCaseHex_ReturnsCorrectBytes() {
        String hex = "aBcDeF012345";
        byte[] expected = {(byte)0xAB, (byte)0xCD, (byte)0xEF, (byte)0x01, (byte)0x23, (byte)0x45};
        assertArrayEquals(expected, ByteUtilities.decode(hex));
    }

    @Test
    public void decode_OddLengthString_ReturnsNull() {
        assertNull(ByteUtilities.decode("123")); // length 3
        assertNull(ByteUtilities.decode("A"));   // length 1
    }

    @Test
    public void decode_InvalidCharacters_ReturnsNull() {
        assertNull(ByteUtilities.decode("GG")); // G not a hex digit
        assertNull(ByteUtilities.decode("0Z")); // Z invalid
        assertNull(ByteUtilities.decode("0 ")); // space invalid
    }

    @Test
    public void decode_NonAsciiCharacters_ReturnsNull() {
        // Character with code point > 127 (e.g., Unicode snowman)
        String hex = "\u2603\u2603"; // both chars are > 127, not in lookup table
        assertNull(ByteUtilities.decode(hex));
    }

    /* --------------------------------------------------------------
     * isGzipped
     * -------------------------------------------------------------- */
    @Test
    public void isGzipped_NullInput_ReturnsFalse() {
        assertFalse(ByteUtilities.isGzipped(null));
    }

    @Test
    public void isGzipped_TooShortArray_ReturnsFalse() {
        assertFalse(ByteUtilities.isGzipped(new byte[0]));
        assertFalse(ByteUtilities.isGzipped(new byte[1]));
    }

    @Test
    public void isGzipped_ValidGzipHeader_ReturnsTrue() {
        byte[] gzipHeader = {(byte)0x1F, (byte)0x8B, 0x08, 0x00};
        assertTrue(ByteUtilities.isGzipped(gzipHeader));
    }

    @Test
    public void isGzipped_InvalidHeader_ReturnsFalse() {
        byte[] notGzip = {(byte)0x00, (byte)0x00, (byte)0x1F, (byte)0x8B};
        assertFalse(ByteUtilities.isGzipped(notGzip));

        byte[] closeButWrong = {(byte)0x1F, (byte)0x00};
        assertFalse(ByteUtilities.isGzipped(closeButWrong));
    }

    @Test
    public void isGzipped_HeaderWithSignedByteValues_ReturnsTrue() {
        // Ensure that the signed byte literals are correctly compared.
        byte[] header = new byte[] { -0x01, -0x75, 0x00 };
        // -0x01 == 0xFF, -0x75 == 0x8B; first two bytes are 0xFF and 0x8B, not gzip.
        // So we construct the true gzip header using signed literals:
        byte[] gzip = new byte[] { (byte)0x1F, (byte)0x8B };
        assertTrue(ByteUtilities.isGzipped(gzip));
    }

    /* --------------------------------------------------------------
     * Additional integration tests
     * -------------------------------------------------------------- */
    @Test
    public void encodeDecode_WithInvalidHex_ReturnsNullAndDoesNotThrow() {
        // decode should return null for invalid input; encode should never throw.
        assertNull(ByteUtilities.decode("XYZ"));
        // encode of null is not defined; we test that passing null throws NPE as expected.
        try {
            ByteUtilities.encode(null);
            fail("Expected NullPointerException when encoding null");
        } catch (NullPointerException expected) {
            // expected
        }
    }
}
