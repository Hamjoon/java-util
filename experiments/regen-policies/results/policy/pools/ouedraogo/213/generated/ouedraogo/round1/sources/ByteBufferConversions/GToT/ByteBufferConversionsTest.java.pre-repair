package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.ByteBufferConversions;
import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.ConverterOptions;
import com.cedarsoftware.util.convert.MapConversions;
import org.junit.Test;

import java.nio.ByteBuffer;
import java.nio.CharBuffer;
import java.nio.ReadOnlyBufferException;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.Map;

import static org.junit.Assert.*;

public class ByteBufferConversionsTest {

    /** Helper to create a Converter with UTF‑8 charset (the default used by the library). */
    private static Converter createUtf8Converter() {
        // ConverterOptions is assumed to have a public no‑arg constructor and a setter for charset.
        // If the real class does not expose such a setter, the default charset (UTF‑8) will be used.
        ConverterOptions options = new ConverterOptions();
        // The real ConverterOptions class provides a method setCharset(Charset) – we use reflection
        // only if the method is not publicly available; otherwise this line is a no‑op.
        try {
            options.getClass()
                    .getMethod("setCharset", Charset.class)
                    .invoke(options, StandardCharsets.UTF_8);
        } catch (Exception ignored) {
            // If the method does not exist we rely on the library’s default (UTF‑8).
        }
        return new Converter(options);
    }

    /* --------------------------------------------------------------------- */
    /*  Tests for toByteBuffer(Object, Converter)                             */
    /* --------------------------------------------------------------------- */

    @Test
    public void testToByteBuffer_ReadOnlyCopy() {
        Converter converter = createUtf8Converter();

        ByteBuffer original = ByteBuffer.wrap("test".getBytes(StandardCharsets.UTF_8));
        original.position(2); // set a non‑zero position

        ByteBuffer result = ByteBufferConversions.toByteBuffer(original, converter);

        // The result must be a read‑only buffer
        assertTrue("Resulting buffer should be read‑only", result.isReadOnly());

        // The content must be the same as the original (including position/limit)
        assertEquals(original.position(), result.position());
        assertEquals(original.limit(), result.limit());

        // Trying to modify the read‑only buffer must throw ReadOnlyBufferException
        try {
            result.put((byte) 'X');
            fail("Expected ReadOnlyBufferException when writing to the read‑only buffer");
        } catch (ReadOnlyBufferException ignored) {
        }

        // The original buffer must remain unchanged
        assertEquals(2, original.position());
    }

    @Test(expected = NullPointerException.class)
    public void testToByteBuffer_NullArgument() {
        Converter converter = createUtf8Converter();
        ByteBufferConversions.toByteBuffer(null, converter);
    }

    @Test(expected = ClassCastException.class)
    public void testToByteBuffer_WrongType() {
        Converter converter = createUtf8Converter();
        // Passing a String instead of a ByteBuffer should cause a ClassCastException
        ByteBufferConversions.toByteBuffer("not a buffer", converter);
    }

    /* --------------------------------------------------------------------- */
    /*  Tests for toCharBuffer(Object, Converter)                             */
    /* --------------------------------------------------------------------- */

    @Test
    public void testToCharBuffer_DecodeUtf8() {
        Converter converter = createUtf8Converter();

        String text = "Hello, 世界";
        ByteBuffer src = ByteBuffer.wrap(text.getBytes(StandardCharsets.UTF_8));

        CharBuffer cb = ByteBufferConversions.toCharBuffer(src, converter);
        assertEquals(text, cb.toString());

        // Ensure the source buffer's position was not altered by the conversion
        assertEquals(0, src.position());
    }

    /* --------------------------------------------------------------------- */
    /*  Tests for toByteArray(Object, Converter)                              */
    /* --------------------------------------------------------------------- */

    @Test
    public void testToByteArray_NonEmpty() {
        Converter converter = createUtf8Converter();

        byte[] data = {1, 2, 3, 4, 5};
        ByteBuffer src = ByteBuffer.wrap(data);
        src.position(2); // slice from index 2 -> {3,4,5}
        byte[] expected = {3, 4, 5};

        byte[] result = ByteBufferConversions.toByteArray(src, converter);
        assertArrayEquals(expected, result);
        // original buffer position unchanged
        assertEquals(2, src.position());
    }

    @Test
    public void testToByteArray_EmptyBufferReturnsEmptyArray() {
        Converter converter = createUtf8Converter();

        ByteBuffer src = ByteBuffer.allocate(0);
        byte[] result = ByteBufferConversions.toByteArray(src, converter);
        assertEquals(0, result.length);
    }

    /* --------------------------------------------------------------------- */
    /*  Tests for toString(Object, Converter)                                 */
    /* --------------------------------------------------------------------- */

    @Test
    public void testToString_Simple() {
        Converter converter = createUtf8Converter();

        String original = "JUnit4 Test";
        ByteBuffer src = ByteBuffer.wrap(original.getBytes(StandardCharsets.UTF_8));

        String result = ByteBufferConversions.toString(src, converter);
        assertEquals(original, result);
    }

    /* --------------------------------------------------------------------- */
    /*  Tests for toCharArray(Object, Converter)                              */
    /* --------------------------------------------------------------------- */

    @Test
    public void testToCharArray() {
        Converter converter = createUtf8Converter();

        String original = "charArray";
        ByteBuffer src = ByteBuffer.wrap(original.getBytes(StandardCharsets.UTF_8));

        char[] result = ByteBufferConversions.toCharArray(src, converter);
        assertArrayEquals(original.toCharArray(), result);
    }

    /* --------------------------------------------------------------------- */
    /*  Tests for toStringBuffer(Object, Converter)                           */
    /* --------------------------------------------------------------------- */

    @Test
    public void testToStringBuffer() {
        Converter converter = createUtf8Converter();

        String original = "StringBufferContent";
        ByteBuffer src = ByteBuffer.wrap(original.getBytes(StandardCharsets.UTF_8));

        StringBuffer sb = ByteBufferConversions.toStringBuffer(src, converter);
        assertEquals(original, sb.toString());
    }

    /* --------------------------------------------------------------------- */
    /*  Tests for toStringBuilder(Object, Converter)                          */
    /* --------------------------------------------------------------------- */

    @Test
    public void testToStringBuilder() {
        Converter converter = createUtf8Converter();

        String original = "StringBuilderContent";
        ByteBuffer src = ByteBuffer.wrap(original.getBytes(StandardCharsets.UTF_8));

        StringBuilder sb = ByteBufferConversions.toStringBuilder(src, converter);
        assertEquals(original, sb.toString());
    }

    /* --------------------------------------------------------------------- */
    /*  Tests for toMap(Object, Converter)                                    */
    /* --------------------------------------------------------------------- */

    @Test
    public void testToMap_ArrayBackedBuffer() {
        Converter converter = createUtf8Converter();

        byte[] raw = "Base64Test".getBytes(StandardCharsets.UTF_8);
        ByteBuffer buffer = ByteBuffer.wrap(raw);
        buffer.position(2); // slice "se64Test"
        buffer.limit(raw.length - 1); // exclude last byte

        // Expected slice
        byte[] expectedSlice = new byte[buffer.remaining()];
        System.arraycopy(raw, 2, expectedSlice, 0, expectedSlice.length);
        String expectedBase64 = Base64.getEncoder().encodeToString(expectedSlice);

        Map<?, ?> map = ByteBufferConversions.toMap(buffer, converter);
        assertNotNull(map);
        assertTrue(map.containsKey(MapConversions.VALUE));
        assertEquals(expectedBase64, map.get(MapConversions.VALUE));

        // Verify that the original buffer's position is restored
        assertEquals(2, buffer.position());
    }

    @Test
    public void testToMap_DirectBuffer() {
        Converter converter = createUtf8Converter();

        // Allocate a direct ByteBuffer (non‑array backed)
        ByteBuffer buffer = ByteBuffer.allocateDirect(6);
        buffer.put("ABCDEF".getBytes(StandardCharsets.UTF_8));
        buffer.flip(); // prepare for reading
        buffer.position(1); // slice "BCDEF"

        byte[] expectedSlice = new byte[buffer.remaining()];
        buffer.duplicate().get(expectedSlice); // duplicate to read without changing position
        String expectedBase64 = Base64.getEncoder().encodeToString(expectedSlice);

        Map<?, ?> map = ByteBufferConversions.toMap(buffer, converter);
        assertNotNull(map);
        assertTrue(map.containsKey(MapConversions.VALUE));
        assertEquals(expectedBase64, map.get(MapConversions.VALUE));

        // Position must be unchanged after the call
        assertEquals(1, buffer.position());
    }

    @Test
    public void testToMap_EmptyBuffer() {
        Converter converter = createUtf8Converter();

        ByteBuffer empty = ByteBuffer.allocate(0);
        Map<?, ?> map = ByteBufferConversions.toMap(empty, converter);
        assertNotNull(map);
        assertTrue(map.containsKey(MapConversions.VALUE));
        assertEquals("", map.get(MapConversions.VALUE));
    }

    @Test(expected = ClassCastException.class)
    public void testToMap_WrongType() {
        Converter converter = createUtf8Converter();
        // Passing a non‑ByteBuffer should cause a ClassCastException inside toMap
        ByteBufferConversions.toMap("not a buffer", converter);
    }
}
