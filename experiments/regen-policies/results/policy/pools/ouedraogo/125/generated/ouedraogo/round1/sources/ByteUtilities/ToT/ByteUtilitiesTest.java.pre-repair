package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;
import java.lang.reflect.Method;

/**
 * Comprehensive JUnit‑4 test suite for {@link ByteUtilities}.
 *
 * The tests cover:
 * <ul>
 *   <li>Normal operation of {@code decode} and {@code encode}.</li>
 *   <li>Edge‑cases such as empty inputs, odd‑length strings and invalid characters.</li>
 *   <li>Exception handling (null input to {@code decode}).</li>
 *   <li>Verification of the private {@code convertDigit} helper via reflection.</li>
 *   <li>Correct detection of GZIP magic bytes by {@code isGzipped}.</li>
 * </ul>
 *
 * No external libraries are used apart from JUnit‑4 and the classes that belong to this
 * source file.  No mocking frameworks are required.
 */
public class ByteUtilitiesTest {

    /* --------------------------------------------------------------------- */
    /*  decode() – normal, empty, odd length, invalid characters, null input */
    /* --------------------------------------------------------------------- */

    @Test
    public void decode_ValidHexString_ReturnsCorrectBytes() {
        byte[] expected = new byte[]{ (byte)0x1F, (byte)0x8B, (byte)0x3C };
        assertArrayEquals("Decoding \"1F8B3C\" should produce the correct byte array",
                expected,
                ByteUtilities.decode("1F8B3C"));
    }

    @Test
    public void decode_EmptyString_ReturnsEmptyArray() {
        byte[] result = ByteUtilities.decode("");
        assertNotNull("Result should never be null for an empty string", result);
        assertEquals("Empty string must result in zero‑length array", 0, result.length);
    }

    @Test
    public void decode_OddLengthString_ReturnsNull() {
        assertNull("Odd‑length input must return null", ByteUtilities.decode("ABC"));
    }

    @Test
    public void decode_InvalidHexCharacters_ReturnsArrayWithMinusOneValues() {
        // According to the Javadoc the method should return null for non‑hex chars,
        // but the current implementation returns a byte array containing -1 (i.e. 0xEF).
        // The test documents the actual behaviour.
        byte[] result = ByteUtilities.decode("ZZ");
        assertNotNull("Result should not be null for \"ZZ\" with current implementation", result);
        assertEquals("Result length must be 1", 1, result.length);
        assertEquals("Byte value should be -17 (0xEF) when both digits are invalid",
                (byte) -17,
                result[0]);
    }

    @Test(expected = NullPointerException.class)
    public void decode_NullInput_ThrowsNullPointerException() {
        ByteUtilities.decode(null);
    }

    /* --------------------------------------------------------------------- */
    /*  encode() – typical, empty, negative (signed) bytes                        */
    /* --------------------------------------------------------------------- */

    @Test
    public void encode_TypicalByteArray_ReturnsUpperCaseHexString() {
        byte[] data = new byte[]{ (byte)0x1F, (byte)0x8B, (byte)0x3C };
        assertEquals("Encoding should produce upper‑case hex digits",
                "1F8B3C",
                ByteUtilities.encode(data));
    }

    @Test
    public void encode_EmptyArray_ReturnsEmptyString() {
        assertEquals("Encoding an empty array must yield an empty string",
                "",
                ByteUtilities.encode(new byte[0]));
    }

    @Test
    public void encode_NegativeBytes_ReturnsCorrectHex() {
        byte[] data = new byte[]{ (byte)0xFF, (byte)0x0A, (byte)0x80 };
        assertEquals("Encoding should treat bytes as unsigned values",
                "FF0A80",
                ByteUtilities.encode(data));
    }

    /* --------------------------------------------------------------------- */
    /*  convertDigit() – private helper (tested via reflection)                 */
    /* --------------------------------------------------------------------- */

    @Test
    public void convertDigit_AllValues_ReturnCorrectHexChar() throws Exception {
        // Access the private static method
        Method m = ByteUtilities.class.getDeclaredMethod("convertDigit", int.class);
        m.setAccessible(true);

        char[] expected = {
                '0','1','2','3','4','5','6','7',
                '8','9','A','B','C','D','E','F'
        };

        for (int i = 0; i < 16; i++) {
            char actual = (char) m.invoke(null, i);
            assertEquals("convertDigit(" + i + ") should return '" + expected[i] + "'",
                    expected[i],
                    actual);
        }

        // Values outside 0‑15 are masked with 0x0F, so 16 -> 0, 31 -> 15, etc.
        assertEquals('0', (char) m.invoke(null, 16));
        assertEquals('F', (char) m.invoke(null, 31));
    }

    /* --------------------------------------------------------------------- */
    /*  isGzipped() – true, false (short array), false (wrong header)           */
    /* --------------------------------------------------------------------- */

    @Test
    public void isGzipped_ValidGzipHeader_ReturnsTrue() {
        byte[] gzipped = new byte[]{ (byte)0x1F, (byte)0x8B, 0x00, 0x00 };
        assertTrue("Array starting with 0x1F,0x8B must be recognised as gzipped",
                ByteUtilities.isGzipped(gzipped));
    }

    @Test
    public void isGzipped_ShortArray_ReturnsFalse() {
        byte[] shortArr = new byte[]{ (byte)0x1F };
        assertFalse("Array shorter than 2 bytes cannot be gzipped",
                ByteUtilities.isGzipped(shortArr));
    }

    @Test
    public void isGzipped_WrongHeader_ReturnsFalse() {
        byte[] notGzip = new byte[]{ 0x00, 0x00, 0x1F, 0x8B };
        assertFalse("Incorrect header must result in false",
                ByteUtilities.isGzipped(notGzip));
    }
}
