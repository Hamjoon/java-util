package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.ByteBufferConversions;
import com.cedarsoftware.util.ArrayUtilities;
import org.junit.Test;

import java.nio.ByteBuffer;
import java.nio.CharBuffer;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;

import static org.junit.Assert.*;

public class ByteBufferConversionsTest {

    /** Helper that creates a Converter with default options (UTF‑8 charset). */
    private static Converter defaultConverter() {
        // The Converter class has a public constructor that accepts a ConverterOptions instance.
        // The default ConverterOptions uses UTF‑8 as its charset, which is sufficient for our tests.
        return new Converter(new ConverterOptions());
    }

    @Test
    public void testToByteBufferCreatesReadOnlyCopy() {
        // Prepare a mutable buffer with known content and a non‑zero position/limit.
        ByteBuffer original = ByteBuffer.allocate(10);
        original.put(new byte[]{0, 1, 2, 3, 4, 5, 6, 7, 8, 9});
        original.position(2);
        original.limit(8);
        original.mark(); // mark at position 2

        // Convert
        ByteBuffer copy = ByteBufferConversions.toByteBuffer(original, defaultConverter());

        // The copy must be read‑only.
        assertTrue("Resulting buffer should be read‑only", copy.isReadOnly());

        // The copy must have the same remaining bytes as the original at the moment of conversion.
        assertEquals("Remaining bytes must match", original.remaining(), copy.remaining());

        // Changing the original's position must NOT affect the copy.
        original.position(4);
        assertEquals("Copy's position should stay unchanged", 2, copy.position());

        // Changing the original's limit must NOT affect the copy.
        original.limit(9);
        assertEquals("Copy's limit should stay unchanged", 8, copy.limit());

        // Verify the bytes are identical.
        byte[] expected = new byte[copy.remaining()];
        for (int i = 0; i < expected.length; i++) {
            expected[i] = original.get(original.position() + i);
        }
        byte[] actual = new byte[copy.remaining()];
        copy.get(actual);
        assertArrayEquals("Byte content must be identical", expected, actual);
    }

    @Test
    public void testToByteArrayEmptyBufferReturnsConstant() {
        ByteBuffer empty = ByteBuffer.allocate(0); // no remaining bytes
        byte[] result = ByteBufferConversions.toByteArray(empty, defaultConverter());
        assertSame("Empty buffer should return the shared EMPTY_BYTE_ARRAY constant",
                ArrayUtilities.EMPTY_BYTE_ARRAY, result);
    }

    @Test
    public void testToByteArrayWithRemainingBytes() {
        byte[] payload = "Cedar".getBytes(StandardCharsets.UTF_8);
        ByteBuffer buffer = ByteBuffer.wrap(payload);
        // Move position to simulate partial consumption.
        buffer.position(2); // remaining should be "dar"
        byte[] result = ByteBufferConversions.toByteArray(buffer, defaultConverter());

        byte[] expected = new byte[]{'d', 'a', 'r'};
        assertArrayEquals("Only the remaining bytes should be returned", expected, result);
    }

    @Test
    public void testToCharBufferDecodesUtf8Correctly() {
        String source = "προγραμματισμός"; // contains non‑ASCII characters
        ByteBuffer byteBuf = ByteBuffer.wrap(source.getBytes(StandardCharsets.UTF_8));

        CharBuffer charBuf = ByteBufferConversions.toCharBuffer(byteBuf, defaultConverter());

        assertNotNull("CharBuffer must not be null", charBuf);
        assertEquals("Decoded characters must match original string", source, charBuf.toString());
    }

    @Test
    public void testToStringIsEquivalentToCharBufferToString() {
        String source = "JUnit‑Test";
        ByteBuffer byteBuf = ByteBuffer.wrap(source.getBytes(StandardCharsets.UTF_8));

        String result = ByteBufferConversions.toString(byteBuf, defaultConverter());

        assertEquals("toString should produce the same text as CharBuffer.toString()", source, result);
    }

    @Test
    public void testToCharArrayMatchesStringCharArray() {
        String source = "charArray";
        ByteBuffer byteBuf = ByteBuffer.wrap(source.getBytes(StandardCharsets.UTF_8));

        char[] chars = ByteBufferConversions.toCharArray(byteBuf, defaultConverter());

        assertArrayEquals("Char array must equal source.toCharArray()", source.toCharArray(), chars);
    }

    @Test
    public void testToStringBufferAndStringBuilderContent() {
        String source = "StringBuilder‑Buffer";
        ByteBuffer byteBuf = ByteBuffer.wrap(source.getBytes(StandardCharsets.UTF_8));

        StringBuffer sbuf = ByteBufferConversions.toStringBuffer(byteBuf, defaultConverter());
        StringBuilder sbld = ByteBufferConversions.toStringBuilder(byteBuf, defaultConverter());

        assertEquals("StringBuffer content must equal source", source, sbuf.toString());
        assertEquals("StringBuilder content must equal source", source, sbld.toString());

        // Ensure mutability – modify and verify the change is reflected only in the mutable instance.
        sbuf.append("-extra");
        assertEquals("StringBuffer should reflect appended text", source + "-extra", sbuf.toString());
        assertEquals("StringBuilder should remain unchanged", source, sbld.toString());
    }

    @Test
    public void testToByteArrayWhenBufferHasNoRemainingReturnsConstantEvenIfPositionEqualsLimit() {
        byte[] data = "data".getBytes(StandardCharsets.UTF_8);
        ByteBuffer buffer = ByteBuffer.wrap(data);
        // Consume all bytes
        buffer.position(buffer.limit());

        byte[] result = ByteBufferConversions.toByteArray(buffer, defaultConverter());

        assertSame("When buffer has no remaining bytes, EMPTY_BYTE_ARRAY must be returned",
                ArrayUtilities.EMPTY_BYTE_ARRAY, result);
    }

    @Test
    public void testToByteBufferDoesNotThrowWhenInputIsReadOnly() {
        ByteBuffer readOnly = ByteBuffer.wrap("readonly".getBytes(StandardCharsets.UTF_8)).asReadOnlyBuffer();

        ByteBuffer result = ByteBufferConversions.toByteBuffer(readOnly, defaultConverter());

        assertTrue("Result should also be read‑only", result.isReadOnly());
        assertEquals("Content must be preserved", "readonly", ByteBufferConversions.toString(result, defaultConverter()));
    }

    @Test
    public void testAllConversionsYieldConsistentResults() {
        String source = "Consistent";
        ByteBuffer buffer = ByteBuffer.wrap(source.getBytes(StandardCharsets.UTF_8));

        // CharBuffer
        CharBuffer cb = ByteBufferConversions.toCharBuffer(buffer, defaultConverter());
        // Byte array
        byte[] bytes = ByteBufferConversions.toByteArray(buffer, defaultConverter());
        // String
        String str = ByteBufferConversions.toString(buffer, defaultConverter());
        // Char array
        char[] charArray = ByteBufferConversions.toCharArray(buffer, defaultConverter());
        // StringBuffer & StringBuilder
        StringBuffer sbuf = ByteBufferConversions.toStringBuffer(buffer, defaultConverter());
        StringBuilder sbl = ByteBufferConversions.toStringBuilder(buffer, defaultConverter());

        // Verify all representations are equivalent to the original string.
        assertEquals("CharBuffer string must match original", source, cb.toString());
        assertArrayEquals("Byte array must decode back to original string",
                source.getBytes(StandardCharsets.UTF_8), bytes);
        assertEquals("String must match original", source, str);
        assertArrayEquals("Char array must match original", source.toCharArray(), charArray);
        assertEquals("StringBuffer must match original", source, sbuf.toString());
        assertEquals("StringBuilder must match original", source, sbl.toString());
    }
}
