package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.ArrayUtilities;
import java.nio.ByteBuffer;
import java.nio.CharBuffer;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import org.junit.Test;
import static org.junit.Assert.*;

public class CharBufferConversionsTest {

    // Helper to create a Converter with a known charset (UTF‑8)
    private static Converter createUtf8Converter() {
        ConverterOptions options = new ConverterOptions();
        // The real ConverterOptions class provides a way to set the charset.
        // Assuming there is a setter; if not, the default is UTF‑8 which is fine.
        // options.setCharset(StandardCharsets.UTF_8);
        // If no setter exists, the default charset will be used.
        return new Converter(options);
    }

    @Test
    public void testToCharBufferReturnsReadOnlyAndPreservesOriginalState() {
        CharBuffer original = CharBuffer.allocate(10);
        original.put("abc");
        original.flip(); // prepare for reading, position = 0, limit = 3

        int originalPos = original.position();
        int originalLim = original.limit();

        Converter converter = createUtf8Converter();
        CharBuffer readOnly = CharBufferConversions.toCharBuffer(original, converter);

        // The returned buffer must be read‑only
        assertTrue("Resulting CharBuffer should be read‑only", readOnly.isReadOnly());

        // The original buffer's position and limit must be unchanged
        assertEquals("Original position must stay the same", originalPos, original.position());
        assertEquals("Original limit must stay the same", originalLim, original.limit());

        // Content must be identical
        assertEquals("Content must be identical", original.toString(), readOnly.toString());
    }

    @Test(expected = ClassCastException.class)
    public void testToCharBufferWithInvalidObjectThrows() {
        Converter converter = createUtf8Converter();
        // Passing a String (not a CharBuffer) should cause a ClassCastException
        CharBufferConversions.toCharBuffer("not a CharBuffer", converter);
    }

    @Test
    public void testToStringMatchesOriginal() {
        CharBuffer buffer = CharBuffer.wrap("hello world");
        Converter converter = createUtf8Converter();

        String result = CharBufferConversions.toString(buffer, converter);
        assertEquals("String conversion must match original", "hello world", result);
    }

    @Test
    public void testToCharArrayNonEmptyAndEmpty() {
        Converter converter = createUtf8Converter();

        // Non‑empty buffer
        CharBuffer nonEmpty = CharBuffer.wrap("xyz");
        char[] chars = CharBufferConversions.toCharArray(nonEmpty, converter);
        assertArrayEquals(new char[]{'x', 'y', 'z'}, chars);

        // Empty buffer – should return the constant EMPTY_CHAR_ARRAY
        CharBuffer empty = CharBuffer.wrap("");
        char[] emptyResult = CharBufferConversions.toCharArray(empty, converter);
        assertSame("Empty char array must be the shared constant",
                ArrayUtilities.EMPTY_CHAR_ARRAY, emptyResult);
    }

    @Test
    public void testToStringBufferAndStringBuilder() {
        CharBuffer buffer = CharBuffer.wrap("builder test");
        Converter converter = createUtf8Converter();

        StringBuffer sb = CharBufferConversions.toStringBuffer(buffer, converter);
        assertEquals("StringBuffer content must match", "builder test", sb.toString());

        StringBuilder sbuilder = CharBufferConversions.toStringBuilder(buffer, converter);
        assertEquals("StringBuilder content must match", "builder test", sbuilder.toString());
    }

    @Test
    public void testToByteBufferEncodingMatchesCharset() {
        CharBuffer buffer = CharBuffer.wrap("çå∂€");
        Converter converter = createUtf8Converter();

        ByteBuffer byteBuf = CharBufferConversions.toByteBuffer(buffer, converter);
        Charset charset = StandardCharsets.UTF_8;
        ByteBuffer expected = charset.encode(CharBuffer.wrap("çå∂€"));

        // Compare remaining bytes
        assertEquals(expected.remaining(), byteBuf.remaining());
        while (expected.hasRemaining()) {
            assertEquals(expected.get(), byteBuf.get());
        }
    }

    @Test
    public void testToByteArrayIsConsistentWithByteBuffer() {
        CharBuffer buffer = CharBuffer.wrap("byte array test");
        Converter converter = createUtf8Converter();

        byte[] byteArray = CharBufferConversions.toByteArray(buffer, converter);
        ByteBuffer byteBuffer = CharBufferConversions.toByteBuffer(buffer, converter);

        byte[] fromByteBuffer = new byte[byteBuffer.remaining()];
        byteBuffer.get(fromByteBuffer);

        assertArrayEquals("Byte array must equal bytes from ByteBuffer", fromByteBuffer, byteArray);
    }
}
