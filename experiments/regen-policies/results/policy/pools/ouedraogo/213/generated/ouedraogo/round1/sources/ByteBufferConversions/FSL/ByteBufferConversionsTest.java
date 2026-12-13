package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.ByteBufferConversions;
import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.ConverterOptions;
import com.cedarsoftware.util.convert.MapConversions;
import org.junit.Test;

import java.nio.ByteBuffer;
import java.nio.CharBuffer;
import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.Map;

import static com.cedarsoftware.util.ArrayUtilities.EMPTY_BYTE_ARRAY;
import static com.cedarsoftware.util.convert.MapConversions.VALUE;
import static org.junit.Assert.*;

public class ByteBufferConversionsTest {

    /** Helper to create a Converter with the default UTF‑8 charset. */
    private static Converter defaultConverter() {
        // ConverterOptions is assumed to have a default constructor that sets UTF‑8 as charset.
        // The concrete implementation is not required for the tests – we only need a non‑null instance.
        return new Converter(new ConverterOptions());
    }

    @Test
    public void testToByteBufferReturnsReadOnlyAndPreservesContent() {
        ByteBuffer mutable = ByteBuffer.allocate(10);
        mutable.put((byte) 1).put((byte) 2).flip(); // position = 0, limit = 2
        mutable.position(1); // set position to 1

        ByteBuffer readOnly = ByteBufferConversions.toByteBuffer(mutable, defaultConverter());

        // The returned buffer must be read‑only
        assertTrue("Resulting buffer should be read‑only", readOnly.isReadOnly());

        // The content visible from the read‑only buffer must match the slice of the original
        assertEquals("Remaining bytes should be 1", 1, readOnly.remaining());
        assertEquals("Byte at current position should be 2", (byte) 2, readOnly.get());

        // Changing the original buffer's position after the conversion must NOT affect the read‑only buffer
        mutable.position(0);
        assertEquals("Read‑only buffer's position should stay unchanged", 1, readOnly.position());
    }

    @Test
    public void testToByteArrayWhenBufferHasData() {
        byte[] data = "hello".getBytes(StandardCharsets.UTF_8);
        ByteBuffer buffer = ByteBuffer.wrap(data);
        // leave position at 0, limit = length
        byte[] result = ByteBufferConversions.toByteArray(buffer, defaultConverter());

        assertArrayEquals("Byte array should contain the same bytes as the buffer", data, result);
    }

    @Test
    public void testToByteArrayWhenBufferIsEmpty() {
        ByteBuffer empty = ByteBuffer.allocate(0);
        byte[] result = ByteBufferConversions.toByteArray(empty, defaultConverter());

        assertSame("Empty buffer should yield the shared EMPTY_BYTE_ARRAY", EMPTY_BYTE_ARRAY, result);
    }

    @Test
    public void testToCharBufferAndToString() {
        String original = "Café ☕";
        ByteBuffer buffer = ByteBuffer.wrap(original.getBytes(StandardCharsets.UTF_8));

        CharBuffer charBuf = ByteBufferConversions.toCharBuffer(buffer, defaultConverter());
        assertEquals("Decoded CharBuffer should equal original string", original, charBuf.toString());

        String asString = ByteBufferConversions.toString(buffer, defaultConverter());
        assertEquals("toString should produce the original string", original, asString);
    }

    @Test
    public void testToCharArray() {
        String text = "JUnit";
        ByteBuffer buffer = ByteBuffer.wrap(text.getBytes(StandardCharsets.UTF_8));

        char[] chars = ByteBufferConversions.toCharArray(buffer, defaultConverter());
        assertArrayEquals("Char array should match the characters of the original string",
                text.toCharArray(), chars);
    }

    @Test
    public void testToStringBufferAndStringBuilder() {
        String payload = "BuilderTest";
        ByteBuffer buffer = ByteBuffer.wrap(payload.getBytes(StandardCharsets.UTF_8));

        StringBuffer sbuf = ByteBufferConversions.toStringBuffer(buffer, defaultConverter());
        assertEquals("StringBuffer content should match original", payload, sbuf.toString());

        StringBuilder sbld = ByteBufferConversions.toStringBuilder(buffer, defaultConverter());
        assertEquals("StringBuilder content should match original", payload, sbld.toString());
    }

    @Test
    public void testToMapWithArrayBackedBuffer() {
        byte[] data = "base64".getBytes(StandardCharsets.UTF_8);
        ByteBuffer buffer = ByteBuffer.wrap(data);
        // Move position so that the slice starts at index 2 ("se64")
        buffer.position(2);
        buffer.limit(data.length); // keep full limit

        Map<?, ?> map = ByteBufferConversions.toMap(buffer, defaultConverter());

        // Expected slice length = remaining = data.length - 2 = 4
        byte[] expectedSlice = new byte[]{data[2], data[3], data[4], data[5]};
        String expectedBase64 = Base64.getEncoder().encodeToString(expectedSlice);

        assertNotNull("Map result must not be null", map);
        assertEquals("Map should contain exactly one entry", 1, map.size());
        assertEquals("Encoded value must match Base64 of the sliced bytes", expectedBase64, map.get(VALUE));
        // Original buffer position must be unchanged
        assertEquals("Original buffer position must be restored", 2, buffer.position());
    }

    @Test
    public void testToMapWithDirectBuffer() {
        byte[] data = "direct".getBytes(StandardCharsets.UTF_8);
        ByteBuffer buffer = ByteBuffer.allocateDirect(data.length);
        buffer.put(data);
        buffer.flip(); // position = 0, limit = length

        // Change position to create a slice (skip first 2 bytes)
        buffer.position(2);
        int originalPos = buffer.position();

        Map<?, ?> map = ByteBufferConversions.toMap(buffer, defaultConverter());

        // Expected slice = bytes 2..end ("rect")
        byte[] expectedSlice = new byte[data.length - 2];
        System.arraycopy(data, 2, expectedSlice, 0, expectedSlice.length);
        String expectedBase64 = Base64.getEncoder().encodeToString(expectedSlice);

        assertNotNull("Map result must not be null", map);
        assertEquals("Map should contain exactly one entry", 1, map.size());
        assertEquals("Encoded value must match Base64 of the sliced bytes", expectedBase64, map.get(VALUE));

        // Verify that the original buffer's position has been restored
        assertEquals("Original buffer position should be restored after toMap", originalPos, buffer.position());
    }
}
