package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.StringUtilities;
import java.nio.ByteBuffer;
import java.nio.CharBuffer;
import java.nio.charset.Charset;
import org.junit.Test;
import static org.junit.Assert.*;

/**
 * Test suite for {@link ByteArrayConversions}.
 *
 * <p>Public (actually package‑private static) methods extracted from the class:</p>
 * <ul>
 *   <li>static String toString(Object from, Converter converter)</li>
 *   <li>static ByteBuffer toByteBuffer(Object from, Converter converter)</li>
 *   <li>static CharBuffer toCharBuffer(Object from, Converter converter)</li>
 *   <li>static char[] toCharArray(Object from, Converter converter)</li>
 *   <li>static StringBuffer toStringBuffer(Object from, Converter converter)</li>
 *   <li>static StringBuilder toStringBuilder(Object from, Converter converter)</li>
 * </ul>
 *
 * <p>The tests cover normal operation, edge cases (null / empty input, non‑byte objects),
 * and the expected {@link NullPointerException} or {@link ClassCastException}
 * when the contract is violated.</p>
 */
public class ByteArrayConversionsTest {

    /** Helper to create a default {@link Converter} instance. */
    private Converter defaultConverter() {
        // The library provides a public constructor Converter(ConverterOptions).
        // Using the default options (which include the platform default charset).
        return new Converter(new ConverterOptions());
    }

    /* ---------------------------------------------------------------------- */
    /*                         toString tests                                 */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testToString_NullByteArray_ReturnsEmptyString() {
        Converter conv = defaultConverter();
        String result = ByteArrayConversions.toString(null, conv);
        assertEquals(StringUtilities.EMPTY, result);
    }

    @Test
    public void testToString_EmptyByteArray_ReturnsEmptyString() {
        Converter conv = defaultConverter();
        byte[] empty = new byte[0];
        String result = ByteArrayConversions.toString(empty, conv);
        assertEquals("", result);
    }

    @Test
    public void testToString_AsciiBytes_ReturnsCorrectString() {
        Converter conv = defaultConverter();
        byte[] data = "Hello World".getBytes(Charset.forName("UTF-8"));
        String result = ByteArrayConversions.toString(data, conv);
        assertEquals("Hello World", result);
    }

    @Test
    public void testToString_NonAsciiBytes_Utf8Charset() {
        Converter conv = defaultConverter(); // default charset is UTF‑8 in the library
        String original = "Café ßΩ"; // contains non‑ASCII characters
        byte[] data = original.getBytes(Charset.forName("UTF-8"));
        String result = ByteArrayConversions.toString(data, conv);
        assertEquals(original, result);
    }

    @Test(expected = ClassCastException.class)
    public void testToString_WrongObjectType_ThrowsClassCastException() {
        Converter conv = defaultConverter();
        // Passing an object that is not a byte[] should cause a ClassCastException.
        ByteArrayConversions.toString("not a byte array", conv);
    }

    /* ---------------------------------------------------------------------- */
    /*                         toByteBuffer tests                              */
    /* ---------------------------------------------------------------------- */

    @Test(expected = NullPointerException.class)
    public void testToByteBuffer_NullInput_ThrowsNullPointerException() {
        Converter conv = defaultConverter();
        ByteArrayConversions.toByteBuffer(null, conv);
    }

    @Test
    public void testToByteBuffer_ValidInput_ReturnsCorrectBuffer() {
        Converter conv = defaultConverter();
        byte[] payload = {1, 2, 3, 4, 5};
        ByteBuffer buffer = ByteArrayConversions.toByteBuffer(payload, conv);
        assertNotNull(buffer);
        assertEquals(payload.length, buffer.remaining());
        for (byte b : payload) {
            assertEquals(b, buffer.get());
        }
    }

    /* ---------------------------------------------------------------------- */
    /*                         toCharBuffer tests                               */
    /* ---------------------------------------------------------------------- */

    @Test(expected = NullPointerException.class)
    public void testToCharBuffer_NullInput_ThrowsNullPointerException() {
        Converter conv = defaultConverter();
        ByteArrayConversions.toCharBuffer(null, conv);
    }

    @Test
    public void testToCharBuffer_ValidInput_WrapsString() {
        Converter conv = defaultConverter();
        byte[] data = "abcXYZ".getBytes(Charset.forName("UTF-8"));
        CharBuffer cb = ByteArrayConversions.toCharBuffer(data, conv);
        assertNotNull(cb);
        assertEquals("abcXYZ", cb.toString());
    }

    /* ---------------------------------------------------------------------- */
    /*                         toCharArray tests                                */
    /* ---------------------------------------------------------------------- */

    @Test(expected = NullPointerException.class)
    public void testToCharArray_NullInput_ThrowsNullPointerException() {
        Converter conv = defaultConverter();
        ByteArrayConversions.toCharArray(null, conv);
    }

    @Test
    public void testToCharArray_ValidInput_ReturnsMatchingCharArray() {
        Converter conv = defaultConverter();
        String original = "JUnit4";
        byte[] data = original.getBytes(Charset.forName("UTF-8"));
        char[] chars = ByteArrayConversions.toCharArray(data, conv);
        assertArrayEquals(original.toCharArray(), chars);
    }

    /* ---------------------------------------------------------------------- */
    /*                         toStringBuffer tests                              */
    /* ---------------------------------------------------------------------- */

    @Test(expected = NullPointerException.class)
    public void testToStringBuffer_NullInput_ThrowsNullPointerException() {
        Converter conv = defaultConverter();
        ByteArrayConversions.toStringBuffer(null, conv);
    }

    @Test
    public void testToStringBuffer_ValidInput_ReturnsCorrectContent() {
        Converter conv = defaultConverter();
        String original = "StringBufferTest";
        byte[] data = original.getBytes(Charset.forName("UTF-8"));
        StringBuffer sb = ByteArrayConversions.toStringBuffer(data, conv);
        assertNotNull(sb);
        assertEquals(original, sb.toString());
    }

    /* ---------------------------------------------------------------------- */
    /*                         toStringBuilder tests                             */
    /* ---------------------------------------------------------------------- */

    @Test(expected = NullPointerException.class)
    public void testToStringBuilder_NullInput_ThrowsNullPointerException() {
        Converter conv = defaultConverter();
        ByteArrayConversions.toStringBuilder(null, conv);
    }

    @Test
    public void testToStringBuilder_ValidInput_ReturnsCorrectContent() {
        Converter conv = defaultConverter();
        String original = "StringBuilderTest";
        byte[] data = original.getBytes(Charset.forName("UTF-8"));
        StringBuilder sb = ByteArrayConversions.toStringBuilder(data, conv);
        assertNotNull(sb);
        assertEquals(original, sb.toString());
    }

    /* ---------------------------------------------------------------------- */
    /*                         Additional edge cases                           */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testAllConversions_EmptyByteArrayConsistency() {
        Converter conv = defaultConverter();
        byte[] empty = new byte[0];

        assertEquals("", ByteArrayConversions.toString(empty, conv));
        assertEquals(0, ByteArrayConversions.toByteBuffer(empty, conv).remaining());
        assertEquals("", ByteArrayConversions.toCharBuffer(empty, conv).toString());
        assertArrayEquals(new char[0], ByteArrayConversions.toCharArray(empty, conv));
        assertEquals("", ByteArrayConversions.toStringBuffer(empty, conv).toString());
        assertEquals("", ByteArrayConversions.toStringBuilder(empty, conv).toString());
    }

    @Test
    public void testAllConversions_NonAsciiConsistency() {
        Converter conv = defaultConverter();
        String original = "Привет 🌍"; // Cyrillic + emoji
        byte[] data = original.getBytes(Charset.forName("UTF-8"));

        assertEquals(original, ByteArrayConversions.toString(data, conv));
        assertEquals(original, ByteArrayConversions.toCharBuffer(data, conv).toString());
        assertArrayEquals(original.toCharArray(), ByteArrayConversions.toCharArray(data, conv));
        assertEquals(original, ByteArrayConversions.toStringBuffer(data, conv).toString());
        assertEquals(original, ByteArrayConversions.toStringBuilder(data, conv).toString());
    }
}
