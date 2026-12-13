package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.ArrayUtilities;
import java.nio.ByteBuffer;
import java.nio.CharBuffer;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import org.junit.Test;
import static org.junit.Assert.*;

public class ByteBufferConversionsTest {

    /** Helper to create a Converter with a known charset (UTF‑8). */
    private static Converter createUtf8Converter() {
        // ConverterOptions is assumed to have a no‑arg constructor that defaults to UTF‑8.
        // If it provides a setter for charset we use it; otherwise the default is used.
        ConverterOptions options = new ConverterOptions();
        // Attempt to set charset if the method exists; ignore otherwise.
        try {
            options.getClass()
                   .getMethod("setCharset", Charset.class)
                   .invoke(options, StandardCharsets.UTF_8);
        } catch (Exception ignored) {
            // No setter – rely on the default charset (which is UTF‑8 on the CI platform).
        }
        return new Converter(options);
    }

    @Test
    public void testToByteBufferReturnsReadOnlyCopy() {
        ByteBuffer original = ByteBuffer.allocate(10);
        original.put((byte) 0x41); // 'A'
        original.flip(); // position = 0, limit = 1

        Converter converter = createUtf8Converter();

        ByteBuffer result = ByteBufferConversions.toByteBuffer(original, converter);

        // The result must be a different instance (read‑only wrapper)
        assertNotSame("Result should not be the same instance as the original", original, result);
        assertTrue("Resulting buffer must be read‑only", result.isReadOnly());

        // Content must be identical
        assertEquals("Remaining bytes should be equal", original.remaining(), result.remaining());
        assertEquals("Byte value should be equal", original.get(), result.get());

        // Original buffer's position must remain unchanged
        assertEquals("Original buffer position should stay at 0 after conversion", 0, original.position());
    }

    @Test
    public void testToByteArrayWithData() {
        byte[] data = "hello".getBytes(StandardCharsets.UTF_8);
        ByteBuffer buffer = ByteBuffer.wrap(data);
        Converter converter = createUtf8Converter();

        byte[] result = ByteBufferConversions.toByteArray(buffer, converter);
        assertArrayEquals("Byte array should match original bytes", data, result);
    }

    @Test
    public void testToByteArrayEmptyBufferReturnsSharedConstant() {
        ByteBuffer empty = ByteBuffer.allocate(0);
        Converter converter = createUtf8Converter();

        byte[] result = ByteBufferConversions.toByteArray(empty, converter);
        assertSame("Empty buffer should return the shared EMPTY_BYTE_ARRAY constant",
                ArrayUtilities.EMPTY_BYTE_ARRAY, result);
    }

    @Test
    public void testToByteArrayNoRemainingReturnsSharedConstant() {
        ByteBuffer buffer = ByteBuffer.wrap(new byte[]{1, 2, 3});
        // Exhaust the buffer
        while (buffer.hasRemaining()) {
            buffer.get();
        }
        Converter converter = createUtf8Converter();

        byte[] result = ByteBufferConversions.toByteArray(buffer, converter);
        assertSame("Buffer with no remaining bytes should return EMPTY_BYTE_ARRAY",
                ArrayUtilities.EMPTY_BYTE_ARRAY, result);
    }

    @Test
    public void testToCharBufferAndToStringSimpleAscii() {
        String original = "SimpleASCII";
        ByteBuffer byteBuffer = ByteBuffer.wrap(original.getBytes(StandardCharsets.UTF_8));
        Converter converter = createUtf8Converter();

        CharBuffer charBuffer = ByteBufferConversions.toCharBuffer(byteBuffer, converter);
        assertEquals("CharBuffer content should equal original string", original, charBuffer.toString());

        String resultString = ByteBufferConversions.toString(byteBuffer, converter);
        assertEquals("toString should produce the same string", original, resultString);
    }

    @Test
    public void testToCharBufferAndToStringWithMultibyteCharacters() {
        String original = "Café 🚀"; // contains 'é' (2‑byte UTF‑8) and rocket emoji (4‑byte UTF‑8)
        ByteBuffer byteBuffer = ByteBuffer.wrap(original.getBytes(StandardCharsets.UTF_8));
        Converter converter = createUtf8Converter();

        CharBuffer charBuffer = ByteBufferConversions.toCharBuffer(byteBuffer, converter);
        assertEquals("CharBuffer must correctly decode multibyte characters", original, charBuffer.toString());

        String resultString = ByteBufferConversions.toString(byteBuffer, converter);
        assertEquals("toString must correctly decode multibyte characters", original, resultString);
    }

    @Test
    public void testToCharArrayMatchesStringCharacters() {
        String original = "charArrayTest";
        ByteBuffer byteBuffer = ByteBuffer.wrap(original.getBytes(StandardCharsets.UTF_8));
        Converter converter = createUtf8Converter();

        char[] chars = ByteBufferConversions.toCharArray(byteBuffer, converter);
        assertArrayEquals("char[] must contain the same characters as the original string",
                original.toCharArray(), chars);
    }

    @Test
    public void testToStringBufferContent() {
        String original = "StringBufferContent";
        ByteBuffer byteBuffer = ByteBuffer.wrap(original.getBytes(StandardCharsets.UTF_8));
        Converter converter = createUtf8Converter();

        StringBuffer sb = ByteBufferConversions.toStringBuffer(byteBuffer, converter);
        assertEquals("StringBuffer should contain the original string", original, sb.toString());
    }

    @Test
    public void testToStringBuilderContent() {
        String original = "StringBuilderContent";
        ByteBuffer byteBuffer = ByteBuffer.wrap(original.getBytes(StandardCharsets.UTF_8));
        Converter converter = createUtf8Converter();

        StringBuilder sb = ByteBufferConversions.toStringBuilder(byteBuffer, converter);
        assertEquals("StringBuilder should contain the original string", original, sb.toString());
    }

    @Test
    public void testToByteBufferPreservesReadOnlyStateAndPosition() {
        ByteBuffer mutable = ByteBuffer.allocate(4);
        mutable.putInt(0x01020304);
        mutable.flip(); // position = 0, limit = 4

        Converter converter = createUtf8Converter();

        ByteBuffer readOnly = ByteBufferConversions.toByteBuffer(mutable, converter);
        assertTrue("Result should be read‑only", readOnly.isReadOnly());

        // Ensure the original mutable buffer's position is still at 0
        assertEquals("Original buffer position must stay unchanged", 0, mutable.position());

        // Verify the content is identical
        assertEquals("Byte value at index 0 must match", mutable.get(0), readOnly.get(0));
        assertEquals("Byte value at index 3 must match", mutable.get(3), readOnly.get(3));
    }
}
