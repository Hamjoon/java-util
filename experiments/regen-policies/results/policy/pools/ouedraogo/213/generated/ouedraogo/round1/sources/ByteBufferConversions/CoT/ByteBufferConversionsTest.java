package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.ByteBufferConversions;
import org.junit.Test;

import java.nio.ByteBuffer;
import java.nio.CharBuffer;
import java.util.Base64;
import java.util.Map;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class ByteBufferConversionsTest {

    /** Helper to create a default Converter (options are not relevant for these tests). */
    private static Converter createConverter() {
        return new Converter(new ConverterOptions());
    }

    /* ---------------------------------------------------------------------- */
    /*  List of public (package‑private) static methods in ByteBufferConversions */
    /* ---------------------------------------------------------------------- */
    // static CharBuffer toCharBuffer(Object from, Converter converter)
    // static ByteBuffer toByteBuffer(Object from, Converter converter)
    // static byte[] toByteArray(Object from, Converter converter)
    // static String toString(Object from, Converter converter)
    // static char[] toCharArray(Object from, Converter converter)
    // static StringBuffer toStringBuffer(Object from, Converter converter)
    // static StringBuilder toStringBuilder(Object from, Converter converter)
    // static Map<?,?> toMap(Object from, Converter converter)

    /* ---------------------------------------------------------------------- */
    /*  Basic functionality tests                                            */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testToByteBufferReturnsReadOnlySlice() {
        Converter conv = createConverter();
        byte[] data = {1, 2, 3, 4, 5};
        ByteBuffer original = ByteBuffer.wrap(data);
        original.position(1).limit(4); // slice 2,3,4

        ByteBuffer result = ByteBufferConversions.toByteBuffer(original, conv);
        assertTrue("Result must be read‑only", result.isReadOnly());
        assertEquals("Remaining bytes must match slice length", 3, result.remaining());

        // Verify content
        byte[] expected = {2, 3, 4};
        byte[] actual = new byte[result.remaining()];
        result.get(actual);
        assertArrayEquals(expected, actual);
    }

    @Test(expected = ClassCastException.class)
    public void testToByteBufferClassCastException() {
        Converter conv = createConverter();
        // Passing a non‑ByteBuffer should cause a ClassCastException
        ByteBufferConversions.toByteBuffer("not a buffer", conv);
    }

    @Test
    public void testToByteArrayEmptyBuffer() {
        Converter conv = createConverter();
        ByteBuffer empty = ByteBuffer.allocate(0);
        byte[] result = ByteBufferConversions.toByteArray(empty, conv);
        assertNotNull(result);
        assertEquals("Empty buffer must produce empty byte array", 0, result.length);
    }

    @Test
    public void testToByteArrayNonEmpty() {
        Converter conv = createConverter();
        byte[] payload = {10, 20, 30, 40};
        ByteBuffer buf = ByteBuffer.wrap(payload);
        buf.position(1).limit(3); // slice {20,30}
        byte[] result = ByteBufferConversions.toByteArray(buf, conv);
        assertArrayEquals(new byte[]{20, 30}, result);
    }

    @Test(expected = NullPointerException.class)
    public void testToByteArrayNullInput() {
        Converter conv = createConverter();
        ByteBufferConversions.toByteArray(null, conv);
    }

    @Test
    public void testToCharBufferDecodesUtf8() {
        Converter conv = createConverter();
        String text = "Hello, 世界";
        byte[] bytes = text.getBytes(conv.getOptions().getCharset());
        ByteBuffer buf = ByteBuffer.wrap(bytes);
        CharBuffer cb = ByteBufferConversions.toCharBuffer(buf, conv);
        assertEquals(text, cb.toString());
    }

    @Test
    public void testToString() {
        Converter conv = createConverter();
        String original = "JUnit Test";
        ByteBuffer buf = ByteBuffer.wrap(original.getBytes(conv.getOptions().getCharset()));
        String result = ByteBufferConversions.toString(buf, conv);
        assertEquals(original, result);
    }

    @Test
    public void testToCharArray() {
        Converter conv = createConverter();
        String source = "CharArray";
        ByteBuffer buf = ByteBuffer.wrap(source.getBytes(conv.getOptions().getCharset()));
        char[] chars = ByteBufferConversions.toCharArray(buf, conv);
        assertArrayEquals(source.toCharArray(), chars);
    }

    @Test
    public void testToStringBuffer() {
        Converter conv = createConverter();
        String src = "StringBufferContent";
        ByteBuffer buf = ByteBuffer.wrap(src.getBytes(conv.getOptions().getCharset()));
        StringBuffer sb = ByteBufferConversions.toStringBuffer(buf, conv);
        assertEquals(src, sb.toString());
    }

    @Test
    public void testToStringBuilder() {
        Converter conv = createConverter();
        String src = "StringBuilderContent";
        ByteBuffer buf = ByteBuffer.wrap(src.getBytes(conv.getOptions().getCharset()));
        StringBuilder sb = ByteBufferConversions.toStringBuilder(buf, conv);
        assertEquals(src, sb.toString());
    }

    /* ---------------------------------------------------------------------- */
    /*  Edge‑case and exception tests for toMap                               */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testToMapArrayBackedExactSlice() {
        Converter conv = createConverter();
        byte[] data = "Base64Test".getBytes(conv.getOptions().getCharset());

        // Create a buffer with a non‑zero position to force the slice logic
        ByteBuffer buf = ByteBuffer.wrap(data);
        buf.position(4); // slice starting at "64Test"
        buf.limit(data.length); // keep the rest

        Map<?, ?> map = ByteBufferConversions.toMap(buf, conv);
        String expectedEncoded = Base64.getEncoder().encodeToString(
                new byte[]{data[4], data[5], data[6], data[7], data[8], data[9]});
        assertThat(map, hasKey(MapConversions.VALUE));
        assertEquals(expectedEncoded, map.get(MapConversions.VALUE));

        // Position must be unchanged after the call
        assertEquals(4, buf.position());
    }

    @Test
    public void testToMapDirectBufferRestoresPosition() {
        Converter conv = createConverter();
        byte[] payload = "DirectBuffer".getBytes(conv.getOptions().getCharset());

        ByteBuffer direct = ByteBuffer.allocateDirect(payload.length);
        direct.put(payload);
        direct.flip();          // position=0, limit=payload.length
        direct.position(3);    // set a non‑zero position

        int originalPos = direct.position();

        Map<?, ?> map = ByteBufferConversions.toMap(direct, conv);
        String expectedEncoded = Base64.getEncoder().encodeToString(
                java.util.Arrays.copyOfRange(payload, 3, payload.length));
        assertThat(map, hasKey(MapConversions.VALUE));
        assertEquals(expectedEncoded, map.get(MapConversions.VALUE));

        // Verify the original position is restored
        assertEquals("Position must be restored after toMap", originalPos, direct.position());
    }

    @Test
    public void testToMapEmptyBuffer() {
        Converter conv = createConverter();
        ByteBuffer empty = ByteBuffer.allocate(0);
        Map<?, ?> map = ByteBufferConversions.toMap(empty, conv);
        assertThat(map, hasKey(MapConversions.VALUE));
        assertEquals("", map.get(MapConversions.VALUE));
    }

    @Test(expected = ClassCastException.class)
    public void testToMapWithNonByteBuffer() {
        Converter conv = createConverter();
        ByteBufferConversions.toMap("not a buffer", conv);
    }

    @Test(expected = NullPointerException.class)
    public void testToMapNullInput() {
        Converter conv = createConverter();
        ByteBufferConversions.toMap(null, conv);
    }
}
