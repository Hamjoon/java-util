package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.ArrayUtilities;
import com.cedarsoftware.util.convert.CharBufferConversions;
import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.ConverterOptions;
import org.junit.Test;

import java.nio.ByteBuffer;
import java.nio.CharBuffer;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;

import static org.junit.Assert.*;

public class CharBufferConversionsTest {

    // Helper to create a Converter with a known charset (UTF‑8)
    private static Converter createUtf8Converter() {
        ConverterOptions options = new ConverterOptions();
        // The real ConverterOptions class in the library exposes a setter for the charset.
        // If it does not, the default charset is already UTF‑8, which is sufficient for the tests.
        try {
            // Try to set the charset via reflection to avoid compile‑time dependency on the setter name.
            java.lang.reflect.Method setCharset = ConverterOptions.class.getMethod("setCharset", Charset.class);
            setCharset.invoke(options, StandardCharsets.UTF_8);
        } catch (Exception ignored) {
            // If the method does not exist, we rely on the default charset.
        }
        return new Converter(options);
    }

    @Test
    public void testToCharBuffer_ReadOnlyAndContentPreserved() {
        CharBuffer original = CharBuffer.wrap(new char[]{'a', 'b', 'c'});
        // advance original position to ensure the read‑only copy starts at the same position
        original.position(1);
        Converter converter = createUtf8Converter();

        CharBuffer result = CharBufferConversions.toCharBuffer(original, converter);

        // result must be a read‑only buffer
        assertTrue("Resulting CharBuffer should be read‑only", result.isReadOnly());

        // content must match the remaining characters of the original buffer ("bc")
        assertEquals(2, result.remaining());
        assertEquals('b', result.get());
        assertEquals('c', result.get());

        // original buffer's position must be unchanged
        assertEquals(1, original.position());
    }

    @Test(expected = ClassCastException.class)
    public void testToCharBuffer_NonCharBufferThrows() {
        // Passing a non‑CharBuffer object should cause a ClassCastException
        Converter converter = createUtf8Converter();
        CharBufferConversions.toCharBuffer("not a CharBuffer", converter);
    }

    @Test
    public void testToString_MatchesOriginal() {
        CharBuffer buffer = CharBuffer.wrap("Hello World".toCharArray());
        Converter converter = createUtf8Converter();
        String result = CharBufferConversions.toString(buffer, converter);
        assertEquals("Hello World", result);
    }

    @Test
    public void testToCharArray_NonEmptyBuffer() {
        CharBuffer buffer = CharBuffer.wrap(new char[]{'x', 'y', 'z'});
        Converter converter = createUtf8Converter();
        char[] result = CharBufferConversions.toCharArray(buffer, converter);
        assertArrayEquals(new char[]{'x', 'y', 'z'}, result);
    }

    @Test
    public void testToCharArray_EmptyBufferReturnsSharedConstant() {
        CharBuffer buffer = CharBuffer.wrap(new char[0]);
        Converter converter = createUtf8Converter();
        char[] result = CharBufferConversions.toCharArray(buffer, converter);
        assertSame("Empty buffer should return the shared EMPTY_CHAR_ARRAY constant",
                ArrayUtilities.EMPTY_CHAR_ARRAY, result);
    }

    @Test
    public void testToStringBuffer_ContentMatches() {
        CharBuffer buffer = CharBuffer.wrap("buffer test".toCharArray());
        Converter converter = createUtf8Converter();
        StringBuffer sb = CharBufferConversions.toStringBuffer(buffer, converter);
        assertEquals("buffer test", sb.toString());
    }

    @Test
    public void testToStringBuilder_ContentMatches() {
        CharBuffer buffer = CharBuffer.wrap("builder test".toCharArray());
        Converter converter = createUtf8Converter();
        StringBuilder sb = CharBufferConversions.toStringBuilder(buffer, converter);
        assertEquals("builder test", sb.toString());
    }

    @Test
    public void testToByteBuffer_EncodingMatchesCharset() {
        CharBuffer buffer = CharBuffer.wrap("ñ".toCharArray()); // character that is multi‑byte in UTF‑8
        Converter converter = createUtf8Converter();

        ByteBuffer byteBuf = CharBufferConversions.toByteBuffer(buffer, converter);
        // Verify that the byte buffer contains the UTF‑8 encoding of "ñ"
        byte[] expected = "ñ".getBytes(StandardCharsets.UTF_8);
        byte[] actual = new byte[byteBuf.remaining()];
        byteBuf.get(actual);
        assertArrayEquals(expected, actual);
    }

    @Test
    public void testToByteArray_DelegatesToByteBufferConversions() {
        // The ByteBufferConversions class simply returns the underlying byte array of the
        // provided ByteBuffer. We can therefore verify that toByteArray produces the same
        // bytes as toByteBuffer().
        CharBuffer buffer = CharBuffer.wrap("abc".toCharArray());
        Converter converter = createUtf8Converter();

        byte[] viaByteArray = CharBufferConversions.toByteArray(buffer, converter);
        ByteBuffer viaByteBuffer = CharBufferConversions.toByteBuffer(buffer, converter);
        byte[] expected = new byte[viaByteBuffer.remaining()];
        viaByteBuffer.get(expected);

        assertArrayEquals(expected, viaByteArray);
    }

    @Test(expected = NullPointerException.class)
    public void testMethodsWithNullArgumentThrowNPE() {
        // All methods expect a non‑null source object; passing null should cause a
        // NullPointerException (or ClassCastException depending on the implementation).
        Converter converter = createUtf8Converter();
        CharBufferConversions.toCharBuffer(null, converter);
    }
}
