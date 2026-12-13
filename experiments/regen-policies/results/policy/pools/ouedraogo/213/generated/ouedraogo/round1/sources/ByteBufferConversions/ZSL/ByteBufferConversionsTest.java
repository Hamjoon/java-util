package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.ByteBufferConversions;
import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.ConverterOptions;
import com.cedarsoftware.util.convert.MapConversions;
import org.junit.Test;

import java.nio.ByteBuffer;
import java.nio.CharBuffer;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.Map;

import static com.cedarsoftware.util.ArrayUtilities.EMPTY_BYTE_ARRAY;
import static com.cedarsoftware.util.convert.MapConversions.VALUE;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;
import static org.mockito.Mockito.*;

public class ByteBufferConversionsTest {

    /** Helper creates a mock Converter that returns the supplied charset via its options. */
    private Converter mockConverterWithCharset(Charset charset) {
        ConverterOptions mockOptions = mock(ConverterOptions.class);
        when(mockOptions.getCharset()).thenReturn(charset);
        Converter mockConverter = mock(Converter.class);
        when(mockConverter.getOptions()).thenReturn(mockOptions);
        return mockConverter;
    }

    @Test
    public void testToByteBufferCreatesReadOnlySlice() {
        byte[] data = {1, 2, 3, 4, 5};
        ByteBuffer original = ByteBuffer.wrap(data);
        original.position(1);
        original.limit(4); // slice will contain {2,3,4}

        Converter converter = mockConverterWithCharset(StandardCharsets.UTF_8);
        ByteBuffer result = ByteBufferConversions.toByteBuffer(original, converter);

        // Result must be read‑only and contain the same remaining bytes
        assertTrue("Result buffer should be read‑only", result.isReadOnly());
        assertEquals("Remaining bytes should match slice length", 3, result.remaining());

        // Verify content
        byte[] expectedSlice = {2, 3, 4};
        byte[] actual = new byte[result.remaining()];
        result.get(actual);
        assertArrayEquals(expectedSlice, actual);

        // Original buffer's position must be unchanged
        assertEquals("Original position unchanged", 1, original.position());
        assertEquals("Original limit unchanged", 4, original.limit());
    }

    @Test
    public void testToByteArrayWithData() {
        byte[] data = {10, 20, 30};
        ByteBuffer buffer = ByteBuffer.wrap(data);
        Converter converter = mockConverterWithCharset(StandardCharsets.UTF_8);

        byte[] result = ByteBufferConversions.toByteArray(buffer, converter);
        assertArrayEquals(data, result);
    }

    @Test
    public void testToByteArrayEmptyBufferReturnsEmptyConstant() {
        ByteBuffer empty = ByteBuffer.allocate(0);
        Converter converter = mockConverterWithCharset(StandardCharsets.UTF_8);

        byte[] result = ByteBufferConversions.toByteArray(empty, converter);
        assertSame("Should return the EMPTY_BYTE_ARRAY constant", EMPTY_BYTE_ARRAY, result);
    }

    @Test
    public void testToCharBufferDecodesUsingCharset() {
        String original = "Hello, 世界";
        byte[] bytes = original.getBytes(StandardCharsets.UTF_8);
        ByteBuffer buffer = ByteBuffer.wrap(bytes);
        Converter converter = mockConverterWithCharset(StandardCharsets.UTF_8);

        CharBuffer charBuffer = ByteBufferConversions.toCharBuffer(buffer, converter);
        assertEquals(original, charBuffer.toString());
    }

    @Test
    public void testToStringUsesCharBuffer() {
        String text = "JUnit Test";
        ByteBuffer buffer = ByteBuffer.wrap(text.getBytes(StandardCharsets.UTF_8));
        Converter converter = mockConverterWithCharset(StandardCharsets.UTF_8);

        String result = ByteBufferConversions.toString(buffer, converter);
        assertEquals(text, result);
    }

    @Test
    public void testToCharArrayMatchesStringCharacters() {
        String text = "CharArray";
        ByteBuffer buffer = ByteBuffer.wrap(text.getBytes(StandardCharsets.UTF_8));
        Converter converter = mockConverterWithCharset(StandardCharsets.UTF_8);

        char[] chars = ByteBufferConversions.toCharArray(buffer, converter);
        assertArrayEquals(text.toCharArray(), chars);
    }

    @Test
    public void testToStringBufferCreatesEquivalentBuffer() {
        String text = "StringBufferContent";
        ByteBuffer buffer = ByteBuffer.wrap(text.getBytes(StandardCharsets.UTF_8));
        Converter converter = mockConverterWithCharset(StandardCharsets.UTF_8);

        StringBuffer sb = ByteBufferConversions.toStringBuffer(buffer, converter);
        assertEquals(text, sb.toString());
    }

    @Test
    public void testToStringBuilderCreatesEquivalentBuilder() {
        String text = "StringBuilderContent";
        ByteBuffer buffer = ByteBuffer.wrap(text.getBytes(StandardCharsets.UTF_8));
        Converter converter = mockConverterWithCharset(StandardCharsets.UTF_8);

        StringBuilder sb = ByteBufferConversions.toStringBuilder(buffer, converter);
        assertEquals(text, sb.toString());
    }

    @Test
    public void testToMapWithArrayBackedBuffer() {
        byte[] data = {9, 8, 7, 6};
        ByteBuffer buffer = ByteBuffer.wrap(data);
        buffer.position(1); // slice {8,7,6}
        Converter converter = mock(Converter.class); // not used inside toMap for array‑backed path

        @SuppressWarnings("unchecked")
        Map<String, Object> map = (Map<String, Object>) ByteBufferConversions.toMap(buffer, converter);
        assertNotNull(map);
        assertTrue(map.containsKey(VALUE));

        String expectedBase64 = Base64.getEncoder().encodeToString(new byte[]{8, 7, 6});
        assertEquals(expectedBase64, map.get(VALUE));

        // Ensure original buffer position is unchanged
        assertEquals(1, buffer.position());
    }

    @Test
    public void testToMapWithNonArrayBackedBuffer() {
        // Direct buffer does not have an accessible backing array
        ByteBuffer buffer = ByteBuffer.allocateDirect(5);
        buffer.put((byte) 1).put((byte) 2).put((byte) 3).put((byte) 4).put((byte) 5);
        buffer.flip();          // position 0, limit 5
        buffer.position(2);     // slice will be {3,4,5}
        Converter converter = mock(Converter.class); // not used inside toMap for non‑array path

        @SuppressWarnings("unchecked")
        Map<String, Object> map = (Map<String, Object>) ByteBufferConversions.toMap(buffer, converter);
        assertNotNull(map);
        assertTrue(map.containsKey(VALUE));

        String expectedBase64 = Base64.getEncoder().encodeToString(new byte[]{3, 4, 5});
        assertEquals(expectedBase64, map.get(VALUE));

        // Original position must be restored after conversion
        assertEquals(2, buffer.position());
    }
}
