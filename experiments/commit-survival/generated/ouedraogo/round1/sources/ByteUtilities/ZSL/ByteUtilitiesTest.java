package com.cedarsoftware.util;

// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import com.cedarsoftware.util.ByteUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

/**
 * Unit tests for {@link ByteUtilities}.
 */
public class ByteUtilitiesTest {

    /* -------------------------------------------------------------
     *  Tests for {@link ByteUtilities#decode(String)}
     * ------------------------------------------------------------- */

    @Test
    public void decode_EvenLengthHexString_ReturnsCorrectBytes() {
        // "0F A1 5C" -> {0x0F, (byte)0xA1, 0x5C}
        String hex = "0FA15C";
        byte[] expected = new byte[] { 0x0F, (byte) 0xA1, 0x5C };
        byte[] actual = ByteUtilities.decode(hex);
        assertArrayEquals("Decoded bytes should match expected values", expected, actual);
    }

    @Test
    public void decode_LowercaseHexString_IsCaseInsensitive() {
        String hex = "deadbeef";
        byte[] expected = new byte[] { (byte)0xDE, (byte)0xAD, (byte)0xBE, (byte)0xEF };
        byte[] actual = ByteUtilities.decode(hex);
        assertArrayEquals(expected, actual);
    }

    @Test
    public void decode_OddLengthString_ReturnsNull() {
        String odd = "ABC"; // length 3
        assertNull("decode should return null for odd-length strings", ByteUtilities.decode(odd));
    }

    @Test
    public void decode_InvalidHexCharacters_ProducesNegativeValues() {
        // 'G' and 'Z' are not valid hex digits, Character.digit returns -1
        String hex = "GZ";
        byte[] result = ByteUtilities.decode(hex);
        // hi = -1, lo = -1 => (-1 * 16 + -1) = -17 = (byte)0xEF
        byte[] expected = new byte[] { (byte)0xEF };
        assertArrayEquals("Invalid hex chars should be treated as -1 producing 0xEF", expected, result);
    }

    @Test
    public void decode_EmptyString_ReturnsEmptyArray() {
        String empty = "";
        byte[] result = ByteUtilities.decode(empty);
        assertNotNull("Result should not be null for empty string", result);
        assertEquals("Result length should be zero for empty string", 0, result.length);
    }

    /* -------------------------------------------------------------
     *  Tests for {@link ByteUtilities#encode(byte[])}
     * ------------------------------------------------------------- */

    @Test
    public void encode_EmptyByteArray_ReturnsEmptyString() {
        byte[] empty = new byte[0];
        String encoded = ByteUtilities.encode(empty);
        assertEquals("Encoding an empty array should produce an empty string", "", encoded);
    }

    @Test
    public void encode_KnownBytes_ReturnsCorrectHexString() {
        byte[] data = new byte[] { 0x00, 0x0F, (byte)0xA1, (byte)0xFF };
        // Expected: "000FA1FF"
        String expected = "000FA1FF";
        String actual = ByteUtilities.encode(data);
        assertEquals("Hex string should match expected value", expected, actual);
    }

    @Test
    public void encode_RoundTrip_DecodeEncodeAreInverse() {
        byte[] original = new byte[] { (byte)0x12, (byte)0x34, (byte)0xAB, (byte)0xCD, (byte)0x00 };
        String encoded = ByteUtilities.encode(original);
        byte[] decoded = ByteUtilities.decode(encoded);
        assertArrayEquals("Decoded bytes should equal original after encode-decode round‑trip", original, decoded);
    }

    @Test
    public void encode_HandlesNegativeByteValuesCorrectly() {
        byte[] data = new byte[] { (byte)-1, (byte)-128, (byte)-64 };
        // -1 = 0xFF, -128 = 0x80, -64 = 0xC0
        String expected = "FF80C0";
        assertEquals(expected, ByteUtilities.encode(data));
    }

    /* -------------------------------------------------------------
     *  Tests for {@link ByteUtilities#isGzipped(byte[])}
     * ------------------------------------------------------------- */

    @Test
    public void isGzipped_ValidGzipHeader_ReturnsTrue() {
        byte[] gzipped = new byte[] { (byte)0x1F, (byte)0x8B, 0x08, 0x00 };
        assertTrue("Byte array starting with 0x1F 0x8B should be identified as gzipped", ByteUtilities.isGzipped(gzipped));
    }

    @Test
    public void isGzipped_InvalidHeader_ReturnsFalse() {
        byte[] notGzipped = new byte[] { 0x00, 0x00, 0x1F, (byte)0x8B };
        assertFalse("Byte array not starting with gzip magic numbers should return false", ByteUtilities.isGzipped(notGzipped));
    }

    @Test(expected = ArrayIndexOutOfBoundsException.class)
    public void isGzipped_ArrayTooShort_ThrowsException() {
        // The method accesses bytes[0] and bytes[1] without length check.
        byte[] tooShort = new byte[] { (byte)0x1F };
        ByteUtilities.isGzipped(tooShort);
    }

    /* -------------------------------------------------------------
     *  Additional sanity checks that indirectly cover private convertDigit
     * ------------------------------------------------------------- */

    @Test
    public void encode_UsesUppercaseHexDigits() {
        byte[] data = new byte[] { 0x0A, 0x0B, 0x0C, 0x0D };
        String encoded = ByteUtilities.encode(data);
        // Should be "0A0B0C0D" (uppercase)
        assertThat(encoded, Matchers.matchesPattern("[0-9A-F]+"));
        assertEquals("0A0B0C0D", encoded);
    }
}
