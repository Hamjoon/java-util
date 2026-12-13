package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.ByteBufferConversions;
import com.cedarsoftware.util.convert.MapConversions;
import org.junit.Test;

import java.nio.ByteBuffer;
import java.nio.CharBuffer;
import java.nio.charset.Charset;
import java.util.Base64;
import java.util.Map;

import static com.cedarsoftware.util.convert.MapConversions.VALUE;
import static org.junit.Assert.*;

public class ByteBufferConversionsTest {

    /** Helper that creates a Converter with UTF‑8 charset (the default used by the library). */
    private static Converter createUtf8Converter() {
        // The library’s ConverterOptions class provides a default charset (UTF‑8) when constructed
        // with the no‑arg constructor.  If a charset‑setter exists we would use it, but the default
        // is sufficient for the decoding/encoding performed in ByteBufferConversions.
        ConverterOptions options = new ConverterOptions();          // assume public no‑arg ctor
        return new Converter(options);
    }

    @Test
    public void testToByteBufferReturnsReadOnlySlice() {
        byte[] data = {0, 1, 2, 3, 4};
        ByteBuffer original = ByteBuffer.wrap(data);
        original.position(1).limit(4); // slice will contain {1,2,3}
        Converter conv = createUtf8Converter();

        ByteBuffer result = ByteBufferConversions.toByteBuffer(original, conv);

        // The returned buffer must be a read‑only view
        assertTrue("Result must be read‑only", result.isReadOnly());

        // It must represent the same slice of the original buffer
        assertEquals("Remaining bytes should match slice length", 3, result.remaining());
        assertEquals("First byte of slice should be 1", (byte)1, result.get());

        // Original buffer must stay unchanged
        assertEquals("Original position must stay unchanged", 1, original.position());
    }

    @Test
    public void testToCharBufferDecodesUtf8Correctly() {
        String text = "Hello, 世界";
        byte[] utf8 = text.getBytes(Charset.forName("UTF-8"));
        ByteBuffer buf = ByteBuffer.wrap(utf8);
        Converter conv = createUtf8Converter();

        CharBuffer cb = ByteBufferConversions.toCharBuffer(buf, conv);

        assertEquals("Decoded CharBuffer should equal original text", text, cb.toString());

        // Ensure original ByteBuffer position is untouched
        assertEquals("Original position must remain at 0", 0, buf.position());
    }

    @Test
    public void testToCharBufferEmptyBuffer() {
        ByteBuffer empty = ByteBuffer.allocate(0);
        Converter conv = createUtf8Converter();

        CharBuffer cb = ByteBufferConversions.toCharBuffer(empty, conv);
        assertEquals("Empty buffer should produce empty CharBuffer", 0, cb.length());
    }

    @Test
    public void testToByteArrayCopiesRemainingBytes() {
        byte[] src = {10, 20, 30, 40, 50};
        ByteBuffer buf = ByteBuffer.wrap(src);
        buf.position(2); // remaining = {30,40,50}
        Converter conv = createUtf8Converter();

        byte[] result = ByteBufferConversions.toByteArray(buf, conv);
        assertArrayEquals("Result should contain only remaining bytes", new byte[]{30, 40, 50}, result);

        // Original buffer position must stay the same
        assertEquals("Original position must stay unchanged", 2, buf.position());
    }

    @Test
    public void testToByteArrayEmptyBufferReturnsEmptyConstant() {
        ByteBuffer empty = ByteBuffer.allocate(0);
        Converter conv = createUtf8Converter();

        byte[] result = ByteBufferConversions.toByteArray(empty, conv);
        assertSame("Empty buffer should return the shared EMPTY_BYTE_ARRAY constant",
                ArrayUtilities.EMPTY_BYTE_ARRAY, result);
    }

    @Test
    public void testToStringProducesCorrectString() {
        String expected = "JUnit‑Test";
        ByteBuffer buf = ByteBuffer.wrap(expected.getBytes(Charset.forName("UTF-8")));
        Converter conv = createUtf8Converter();

        String actual = ByteBufferConversions.toString(buf, conv);
        assertEquals("String conversion must match original", expected, actual);
    }

    @Test
    public void testToCharArrayMatchesCharBuffer() {
        String src = "CharArray";
        ByteBuffer buf = ByteBuffer.wrap(src.getBytes(Charset.forName("UTF-8")));
        Converter conv = createUtf8Converter();

        char[] chars = ByteBufferConversions.toCharArray(buf, conv);
        assertArrayEquals("Char array must equal source characters", src.toCharArray(), chars);
    }

    @Test
    public void testToStringBufferCreatesEquivalentBuffer() {
        String src = "StringBufferContent";
        ByteBuffer buf = ByteBuffer.wrap(src.getBytes(Charset.forName("UTF-8")));
        Converter conv = createUtf8Converter();

        StringBuffer sb = ByteBufferConversions.toStringBuffer(buf, conv);
        assertEquals("StringBuffer content must equal source string", src, sb.toString());
    }

    @Test
    public void testToStringBuilderCreatesEquivalentBuilder() {
        String src = "StringBuilderContent";
        ByteBuffer buf = ByteBuffer.wrap(src.getBytes(Charset.forName("UTF-8")));
        Converter conv = createUtf8Converter();

        StringBuilder sb = ByteBufferConversions.toStringBuilder(buf, conv);
        assertEquals("StringBuilder content must equal source string", src, sb.toString());
    }

    @Test
    public void testToMapArrayBackedBufferBase64Encoding() {
        byte[] data = {0x01, 0x02, 0x03, 0x04};
        ByteBuffer buf = ByteBuffer.wrap(data);
        buf.position(1).limit(3); // slice {0x02,0x03}
        Converter conv = createUtf8Converter();

        Map<?, ?> map = ByteBufferConversions.toMap(buf, conv);
        assertNotNull("Map must not be null", map);
        assertTrue("Map must contain the VALUE key", map.containsKey(VALUE));

        String expectedBase64 = Base64.getEncoder().encodeToString(new byte[]{0x02, 0x03});
        assertEquals("Base64 value must match slice", expectedBase64, map.get(VALUE));

        // Original buffer position must be unchanged
        assertEquals("Original buffer position must be restored", 1, buf.position());
    }

    @Test
    public void testToMapDirectBufferBase64EncodingAndPositionRestoration() {
        byte[] data = {10, 20, 30, 40, 50};
        ByteBuffer direct = ByteBuffer.allocateDirect(data.length);
        direct.put(data);
        direct.flip();               // position=0, limit=data.length
        direct.position(2);          // remaining = {30,40,50}
        Converter conv = createUtf8Converter();

        Map<?, ?> map = ByteBufferConversions.toMap(direct, conv);
        assertNotNull(map);
        assertTrue(map.containsKey(VALUE));

        String expectedBase64 = Base64.getEncoder().encodeToString(new byte[]{30, 40, 50});
        assertEquals(expectedBase64, map.get(VALUE));

        // Verify that the direct buffer’s position is exactly as it was before the call
        assertEquals("Direct buffer position must be restored after toMap", 2, direct.position());
    }

    @Test
    public void testToMapEmptyBufferProducesEmptyStringValue() {
        ByteBuffer empty = ByteBuffer.allocate(0);
        Converter conv = createUtf8Converter();

        Map<?, ?> map = ByteBufferConversions.toMap(empty, conv);
        assertEquals("Empty buffer should produce empty Base64 string", "", map.get(VALUE));
    }
}
