package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.ArrayUtilities;
import java.nio.ByteBuffer;
import java.nio.CharBuffer;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.mockito.Mockito.*;

public class CharBufferConversionsTest {

    /** Helper that creates a mocked Converter returning the supplied Charset */
    private static Converter mockConverter(Charset charset) {
        Converter converter = mock(Converter.class);
        ConverterOptions options = mock(ConverterOptions.class);
        when(converter.getOptions()).thenReturn(options);
        when(options.getCharset()).thenReturn(charset);
        return converter;
    }

    /* --------------------------------------------------------------
       1. toCharBuffer – basic functionality
       -------------------------------------------------------------- */
    @Test
    public void testToCharBufferReturnsReadOnlyBufferWithSameContent() {
        CharBuffer src = CharBuffer.wrap("Hello");
        Converter conv = mockConverter(StandardCharsets.UTF_8);

        CharBuffer result = CharBufferConversions.toCharBuffer(src, conv);

        // The returned buffer must be read‑only
        assertTrue(result.isReadOnly());

        // Content must be identical (ignore position/limit differences)
        result.rewind();
        assertEquals("Hello", result.toString());
    }

    @Test(expected = ClassCastException.class)
    public void testToCharBufferWithInvalidSourceThrows() {
        Converter conv = mockConverter(StandardCharsets.UTF_8);
        // Pass a String instead of a CharBuffer – the method casts directly
        CharBufferConversions.toCharBuffer("NotABuffer", conv);
    }

    @Test
    public void testToCharBufferWhenSourceIsAlreadyReadOnly() {
        CharBuffer src = CharBuffer.wrap("ReadOnly").asReadOnlyBuffer();
        Converter conv = mockConverter(StandardCharsets.UTF_8);

        CharBuffer result = CharBufferConversions.toCharBuffer(src, conv);
        assertTrue(result.isReadOnly());
        assertEquals("ReadOnly", result.toString());
    }

    /* --------------------------------------------------------------
       2. toByteArray – basic functionality & empty buffer
       -------------------------------------------------------------- */
    @Test
    public void testToByteArrayMatchesStringEncoding() {
        CharBuffer src = CharBuffer.wrap("Hello");
        Converter conv = mockConverter(StandardCharsets.UTF_8);

        byte[] bytes = CharBufferConversions.toByteArray(src, conv);
        assertArrayEquals("Hello".getBytes(StandardCharsets.UTF_8), bytes);
    }

    @Test
    public void testToByteArrayWithEmptyBufferReturnsEmptyArray() {
        CharBuffer src = CharBuffer.wrap("");
        Converter conv = mockConverter(StandardCharsets.UTF_8);

        byte[] bytes = CharBufferConversions.toByteArray(src, conv);
        assertThat(bytes, is(emptyArray()));
    }

    /* --------------------------------------------------------------
       3. toByteBuffer – basic functionality & empty buffer
       -------------------------------------------------------------- */
    @Test
    public void testToByteBufferEncodesCorrectly() {
        CharBuffer src = CharBuffer.wrap("ABC");
        Converter conv = mockConverter(StandardCharsets.UTF_8);

        ByteBuffer bb = CharBufferConversions.toByteBuffer(src, conv);
        byte[] expected = "ABC".getBytes(StandardCharsets.UTF_8);
        byte[] actual = new byte[bb.remaining()];
        bb.get(actual);
        assertArrayEquals(expected, actual);
    }

    @Test
    public void testToByteBufferWithEmptyCharBuffer() {
        CharBuffer src = CharBuffer.wrap("");
        Converter conv = mockConverter(StandardCharsets.UTF_8);

        ByteBuffer bb = CharBufferConversions.toByteBuffer(src, conv);
        assertEquals(0, bb.remaining());
    }

    /* --------------------------------------------------------------
       4. toString – basic functionality & empty buffer
       -------------------------------------------------------------- */
    @Test
    public void testToStringReturnsOriginalString() {
        CharBuffer src = CharBuffer.wrap("Sample");
        Converter conv = mockConverter(StandardCharsets.UTF_8);

        String result = CharBufferConversions.toString(src, conv);
        assertEquals("Sample", result);
    }

    @Test
    public void testToStringWithEmptyBufferReturnsEmptyString() {
        CharBuffer src = CharBuffer.wrap("");
        Converter conv = mockConverter(StandardCharsets.UTF_8);

        String result = CharBufferConversions.toString(src, conv);
        assertEquals("", result);
    }

    /* --------------------------------------------------------------
       5. toCharArray – normal, empty and positioned buffer
       -------------------------------------------------------------- */
    @Test
    public void testToCharArrayReturnsFullArray() {
        CharBuffer src = CharBuffer.wrap("XYZ");
        Converter conv = mockConverter(StandardCharsets.UTF_8);

        char[] chars = CharBufferConversions.toCharArray(src, conv);
        assertArrayEquals(new char[]{'X', 'Y', 'Z'}, chars);
    }

    @Test
    public void testToCharArrayEmptyBufferReturnsConstant() {
        CharBuffer src = CharBuffer.wrap("");
        Converter conv = mockConverter(StandardCharsets.UTF_8);

        char[] chars = CharBufferConversions.toCharArray(src, conv);
        assertSame(ArrayUtilities.EMPTY_CHAR_ARRAY, chars);
    }

    @Test
    public void testToCharArrayRespectsRemainingCharactersOnly() {
        CharBuffer src = CharBuffer.wrap("abcdef");
        src.position(2);               // skip 'a' and 'b'
        src.limit(5);                  // limit at 'e' (characters a‑e)
        Converter conv = mockConverter(StandardCharsets.UTF_8);

        char[] chars = CharBufferConversions.toCharArray(src, conv);
        // remaining characters are: c, d, e
        assertArrayEquals(new char[]{'c', 'd', 'e'}, chars);
    }

    /* --------------------------------------------------------------
       6. toStringBuffer – basic and empty
       -------------------------------------------------------------- */
    @Test
    public void testToStringBufferCreatesCorrectBuffer() {
        CharBuffer src = CharBuffer.wrap("Buff");
        Converter conv = mockConverter(StandardCharsets.UTF_8);

        StringBuffer sb = CharBufferConversions.toStringBuffer(src, conv);
        assertEquals("Buff", sb.toString());
    }

    @Test
    public void testToStringBufferWithEmptySource() {
        CharBuffer src = CharBuffer.wrap("");
        Converter conv = mockConverter(StandardCharsets.UTF_8);

        StringBuffer sb = CharBufferConversions.toStringBuffer(src, conv);
        assertEquals("", sb.toString());
    }

    /* --------------------------------------------------------------
       7. toStringBuilder – basic and empty
       -------------------------------------------------------------- */
    @Test
    public void testToStringBuilderCreatesCorrectBuilder() {
        CharBuffer src = CharBuffer.wrap("Build");
        Converter conv = mockConverter(StandardCharsets.UTF_8);

        StringBuilder sb = CharBufferConversions.toStringBuilder(src, conv);
        assertEquals("Build", sb.toString());
    }

    @Test
    public void testToStringBuilderWithEmptySource() {
        CharBuffer src = CharBuffer.wrap("");
        Converter conv = mockConverter(StandardCharsets.UTF_8);

        StringBuilder sb = CharBufferConversions.toStringBuilder(src, conv);
        assertEquals("", sb.toString());
    }

    /* --------------------------------------------------------------
       8. Null handling – most methods will throw NPE on null `from`
       -------------------------------------------------------------- */
    @Test(expected = NullPointerException.class)
    public void testToCharBufferNullArgumentThrowsNPE() {
        Converter conv = mockConverter(StandardCharsets.UTF_8);
        CharBufferConversions.toCharBuffer(null, conv);
    }

    @Test(expected = NullPointerException.class)
    public void testToStringNullArgumentThrowsNPE() {
        Converter conv = mockConverter(StandardCharsets.UTF_8);
        CharBufferConversions.toString(null, conv);
    }
}
