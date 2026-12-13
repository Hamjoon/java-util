package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.CharBufferConversions;
import com.cedarsoftware.util.ArrayUtilities;
import org.junit.Test;

import java.nio.ByteBuffer;
import java.nio.CharBuffer;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;

import static org.junit.Assert.*;

public class CharBufferConversionsTest {

    /**
     * Helper that builds a {@link Converter} whose {@link ConverterOptions}
     * use the supplied {@link Charset}.  The real library provides a way
     * to set the charset – for the purpose of these tests we rely on the
     * default constructor of {@code ConverterOptions} which uses UTF‑8.
     */
    private Converter createDefaultConverter() {
        // The real ConverterOptions class has a default charset (UTF‑8).
        // If a setter existed we would use it, but the default is sufficient
        // for the assertions performed in this test suite.
        ConverterOptions options = new ConverterOptions();
        return new Converter(options);
    }

    @Test
    public void toCharBuffer_ReturnsReadOnlyCopyWithSameContent() {
        Converter converter = createDefaultConverter();

        CharBuffer original = CharBuffer.wrap("ReadOnlyTest");
        // Change position/limit to ensure the method does not leak those
        original.position(2);
        original.limit(original.capacity() - 1);

        CharBuffer result = CharBufferConversions.toCharBuffer(original, converter);

        // The returned buffer must be read‑only
        assertTrue("Resulting CharBuffer should be read‑only", result.isReadOnly());

        // Content must be identical
        assertEquals("Content must match original", original.toString(), result.toString());

        // The position/limit of the returned buffer must be independent of the original
        assertEquals("Result position should start at 0", 0, result.position());
        assertEquals("Result limit should equal capacity", result.capacity(), result.limit());

        // Modifying the original's position must not affect the result's position
        original.position(0);
        assertEquals("Result position must remain unchanged after original is modified", 0, result.position());
    }

    @Test
    public void toString_ReturnsExactStringRepresentation() {
        Converter converter = createDefaultConverter();
        String source = "StringConversion";
        CharBuffer buffer = CharBuffer.wrap(source);

        String result = CharBufferConversions.toString(buffer, converter);
        assertEquals("toString must return the original string", source, result);
    }

    @Test
    public void toCharArray_NonEmptyBuffer_ReturnsCorrectArray() {
        Converter converter = createDefaultConverter();
        String source = "CharArrayTest";
        CharBuffer buffer = CharBuffer.wrap(source);

        char[] result = CharBufferConversions.toCharArray(buffer, converter);
        assertArrayEquals("Char array must match source characters", source.toCharArray(), result);
    }

    @Test
    public void toCharArray_EmptyBuffer_ReturnsEmptyConstantArray() {
        Converter converter = createDefaultConverter();
        CharBuffer empty = CharBuffer.allocate(0);

        char[] result = CharBufferConversions.toCharArray(empty, converter);
        // The implementation returns EMPTY_CHAR_ARRAY, which is a zero‑length array.
        assertSame("Empty char array should be the shared constant", ArrayUtilities.EMPTY_CHAR_ARRAY, result);
        assertEquals("Length of empty char array must be 0", 0, result.length);
    }

    @Test
    public void toStringBuffer_ProducesEquivalentStringBuffer() {
        Converter converter = createDefaultConverter();
        String source = "StringBufferContent";
        CharBuffer buffer = CharBuffer.wrap(source);

        StringBuffer sb = CharBufferConversions.toStringBuffer(buffer, converter);
        assertEquals("StringBuffer content must match source", source, sb.toString());
    }

    @Test
    public void toStringBuilder_ProducesEquivalentStringBuilder() {
        Converter converter = createDefaultConverter();
        String source = "StringBuilderContent";
        CharBuffer buffer = CharBuffer.wrap(source);

        StringBuilder sb = CharBufferConversions.toStringBuilder(buffer, converter);
        assertEquals("StringBuilder content must match source", source, sb.toString());
    }

    @Test
    public void toByteBuffer_EncodesUsingConverterCharset() {
        Converter converter = createDefaultConverter();

        // Use a string with characters that have multi‑byte representations in UTF‑8
        String source = "ÄÖÜßé";
        CharBuffer buffer = CharBuffer.wrap(source);

        ByteBuffer result = CharBufferConversions.toByteBuffer(buffer, converter);
        Charset charset = converter.getOptions().getCharset();

        ByteBuffer expected = charset.encode(CharBuffer.wrap(source));

        // Compare remaining bytes regardless of buffer position
        byte[] actualBytes = new byte[result.remaining()];
        result.duplicate().get(actualBytes);

        byte[] expectedBytes = new byte[expected.remaining()];
        expected.duplicate().get(expectedBytes);

        assertArrayEquals("ByteBuffer must contain UTF‑8 encoded bytes", expectedBytes, actualBytes);
    }

    @Test
    public void toByteArray_DelegatesToByteBufferConversions() {
        Converter converter = createDefaultConverter();

        String source = "ByteArrayTest";
        CharBuffer buffer = CharBuffer.wrap(source);

        byte[] result = CharBufferConversions.toByteArray(buffer, converter);
        Charset charset = converter.getOptions().getCharset();

        ByteBuffer expectedBuffer = charset.encode(CharBuffer.wrap(source));
        byte[] expected = new byte[expectedBuffer.remaining()];
        expectedBuffer.duplicate().get(expected);

        assertArrayEquals("toByteArray must return the same bytes as direct charset encoding", expected, result);
    }
}
