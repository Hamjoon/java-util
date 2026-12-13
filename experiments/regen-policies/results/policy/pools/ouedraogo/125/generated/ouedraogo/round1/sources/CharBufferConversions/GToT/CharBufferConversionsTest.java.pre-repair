package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.ArrayUtilities;
import org.junit.Test;

import java.nio.ByteBuffer;
import java.nio.CharBuffer;
import java.nio.ReadOnlyBufferException;
import java.nio.charset.Charset;
import java.util.Arrays;

import static org.junit.Assert.*;

public class CharBufferConversionsTest {

    /** Helper to create a Converter with default options (UTF‑8 charset). */
    private static Converter createDefaultConverter() {
        // ConverterOptions has a public no‑arg constructor (as implied by the API).
        // Its default charset is UTF‑8, which is suitable for our tests.
        return new Converter(new ConverterOptions());
    }

    /* ---------------------------------------------------------------------- */
    /*  toCharBuffer                                                          */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testToCharBuffer_Basic() {
        CharBuffer original = CharBuffer.wrap("hello world");
        Converter converter = createDefaultConverter();

        CharBuffer result = CharBufferConversions.toCharBuffer(original, converter);

        // The content must be identical
        assertEquals("hello world", result.toString());

        // The returned buffer must be read‑only
        assertTrue(result.isReadOnly());

        // Verify that modifying the original does not affect the result
        original.put(0, 'H');
        assertEquals("hello world", result.toString());
    }

    @Test(expected = ReadOnlyBufferException.class)
    public void testToCharBuffer_ReadOnlyModificationThrows() {
        CharBuffer original = CharBuffer.wrap("immutable");
        Converter converter = createDefaultConverter();

        CharBuffer result = CharBufferConversions.toCharBuffer(original, converter);
        // Attempt to write into the read‑only buffer – should throw
        result.put('X');
    }

    @Test(expected = ClassCastException.class)
    public void testToCharBuffer_WrongTypeThrows() {
        // Passing an object that is not a CharBuffer must cause a ClassCastException
        CharBufferConversions.toCharBuffer("not a CharBuffer", createDefaultConverter());
    }

    @Test(expected = NullPointerException.class)
    public void testToCharBuffer_NullFromThrows() {
        CharBufferConversions.toCharBuffer(null, createDefaultConverter());
    }

    /* ---------------------------------------------------------------------- */
    /*  toByteBuffer                                                          */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testToByteBuffer_Basic() {
        CharBuffer source = CharBuffer.wrap("abc");
        Converter converter = createDefaultConverter();

        ByteBuffer byteBuffer = CharBufferConversions.toByteBuffer(source, converter);
        Charset charset = converter.getOptions().getCharset();

        byte[] expected = "abc".getBytes(charset);
        byte[] actual = new byte[byteBuffer.remaining()];
        byteBuffer.get(actual);

        assertArrayEquals(expected, actual);
    }

    @Test(expected = ClassCastException.class)
    public void testToByteBuffer_WrongTypeThrows() {
        CharBufferConversions.toByteBuffer(12345, createDefaultConverter());
    }

    @Test(expected = NullPointerException.class)
    public void testToByteBuffer_NullFromThrows() {
        CharBufferConversions.toByteBuffer(null, createDefaultConverter());
    }

    /* ---------------------------------------------------------------------- */
    /*  toByteArray                                                          */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testToByteArray_Basic() {
        CharBuffer source = CharBuffer.wrap("xyz");
        Converter converter = createDefaultConverter();

        byte[] result = CharBufferConversions.toByteArray(source, converter);
        byte[] expected = "xyz".getBytes(converter.getOptions().getCharset());

        assertArrayEquals(expected, result);
    }

    @Test(expected = ClassCastException.class)
    public void testToByteArray_WrongTypeThrows() {
        CharBufferConversions.toByteArray(Boolean.TRUE, createDefaultConverter());
    }

    @Test(expected = NullPointerException.class)
    public void testToByteArray_NullFromThrows() {
        CharBufferConversions.toByteArray(null, createDefaultConverter());
    }

    /* ---------------------------------------------------------------------- */
    /*  toString                                                              */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testToString_NonEmpty() {
        CharBuffer source = CharBuffer.wrap("convert me");
        Converter converter = createDefaultConverter();

        String result = CharBufferConversions.toString(source, converter);
        assertEquals("convert me", result);
    }

    @Test
    public void testToString_Empty() {
        CharBuffer source = CharBuffer.wrap("");
        Converter converter = createDefaultConverter();

        String result = CharBufferConversions.toString(source, converter);
        assertEquals("", result);
    }

    @Test(expected = ClassCastException.class)
    public void testToString_WrongTypeThrows() {
        CharBufferConversions.toString(new Object(), createDefaultConverter());
    }

    @Test(expected = NullPointerException.class)
    public void testToString_NullFromThrows() {
        CharBufferConversions.toString(null, createDefaultConverter());
    }

    /* ---------------------------------------------------------------------- */
    /*  toCharArray                                                            */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testToCharArray_NonEmpty() {
        CharBuffer source = CharBuffer.wrap("array");
        Converter converter = createDefaultConverter();

        char[] result = CharBufferConversions.toCharArray(source, converter);
        assertArrayEquals("array".toCharArray(), result);
    }

    @Test
    public void testToCharArray_EmptyBufferReturnsConstant() {
        CharBuffer source = CharBuffer.wrap("");
        Converter converter = createDefaultConverter();

        char[] result = CharBufferConversions.toCharArray(source, converter);
        // The implementation returns ArrayUtilities.EMPTY_CHAR_ARRAY
        assertSame(ArrayUtilities.EMPTY_CHAR_ARRAY, result);
    }

    @Test
    public void testToCharArray_BufferWithNoRemainingReturnsConstant() {
        CharBuffer source = CharBuffer.wrap("ignore");
        // Move position to limit – no remaining characters
        source.position(source.limit());

        Converter converter = createDefaultConverter();

        char[] result = CharBufferConversions.toCharArray(source, converter);
        assertSame(ArrayUtilities.EMPTY_CHAR_ARRAY, result);
    }

    @Test(expected = ClassCastException.class)
    public void testToCharArray_WrongTypeThrows() {
        CharBufferConversions.toCharArray(42, createDefaultConverter());
    }

    @Test(expected = NullPointerException.class)
    public void testToCharArray_NullFromThrows() {
        CharBufferConversions.toCharArray(null, createDefaultConverter());
    }

    /* ---------------------------------------------------------------------- */
    /*  toStringBuffer                                                         */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testToStringBuffer_Basic() {
        CharBuffer source = CharBuffer.wrap("buffer");
        Converter converter = createDefaultConverter();

        StringBuffer sb = CharBufferConversions.toStringBuffer(source, converter);
        assertEquals(new StringBuffer("buffer").toString(), sb.toString());
        // Ensure the returned buffer is mutable
        sb.append(" appended");
        assertEquals("buffer appended", sb.toString());
    }

    @Test(expected = ClassCastException.class)
    public void testToStringBuffer_WrongTypeThrows() {
        CharBufferConversions.toStringBuffer(new Object(), createDefaultConverter());
    }

    @Test(expected = NullPointerException.class)
    public void testToStringBuffer_NullFromThrows() {
        CharBufferConversions.toStringBuffer(null, createDefaultConverter());
    }

    /* ---------------------------------------------------------------------- */
    /*  toStringBuilder                                                         */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testToStringBuilder_Basic() {
        CharBuffer source = CharBuffer.wrap("builder");
        Converter converter = createDefaultConverter();

        StringBuilder sb = CharBufferConversions.toStringBuilder(source, converter);
        assertEquals(new StringBuilder("builder").toString(), sb.toString());

        // Verify mutability
        sb.append("-more");
        assertEquals("builder-more", sb.toString());
    }

    @Test(expected = ClassCastException.class)
    public void testToStringBuilder_WrongTypeThrows() {
        CharBufferConversions.toStringBuilder(Boolean.FALSE, createDefaultConverter());
    }

    @Test(expected = NullPointerException.class)
    public void testToStringBuilder_NullFromThrows() {
        CharBufferConversions.toStringBuilder(null, createDefaultConverter());
    }
}
