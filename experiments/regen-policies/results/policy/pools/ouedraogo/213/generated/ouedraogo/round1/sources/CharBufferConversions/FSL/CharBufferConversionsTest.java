package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.ArrayUtilities;
import com.cedarsoftware.util.convert.CharBufferConversions;
import com.cedarsoftware.util.convert.MapConversions;
import org.junit.Test;

import java.nio.ByteBuffer;
import java.nio.CharBuffer;
import java.nio.charset.Charset;
import java.util.Map;

import static org.junit.Assert.*;

public class CharBufferConversionsTest {

    // Helper to create a Converter with a known charset (UTF-8 is the default in most implementations)
    private static Converter createDefaultConverter() {
        // The library provides a public constructor that accepts ConverterOptions.
        // We use the default options; they are expected to default to UTF-8.
        return new Converter(new ConverterOptions());
    }

    @Test
    public void testToCharBufferReturnsReadOnlyBufferWithSameContent() {
        CharBuffer original = CharBuffer.wrap("sample");
        Converter converter = createDefaultConverter();

        CharBuffer result = CharBufferConversions.toCharBuffer(original, converter);

        // The result must be a read‑only buffer
        assertTrue("Resulting CharBuffer should be read‑only", result.isReadOnly());

        // Content must be identical
        assertEquals("sample", result.toString());

        // Changing the original must not affect the result (read‑only copy)
        original.put(0, 'X');
        assertEquals("sample", result.toString());
    }

    @Test
    public void testToByteArrayMatchesUtf8Encoding() {
        CharBuffer original = CharBuffer.wrap("hello €"); // contains a non‑ASCII character
        Converter converter = createDefaultConverter();

        byte[] bytes = CharBufferConversions.toByteArray(original, converter);
        byte[] expected = original.toString().getBytes(Charset.forName("UTF-8"));

        assertArrayEquals(expected, bytes);
    }

    @Test
    public void testToByteBufferEncodingAndState() {
        CharBuffer original = CharBuffer.wrap("binary");
        Converter converter = createDefaultConverter();

        ByteBuffer buffer = CharBufferConversions.toByteBuffer(original, converter);
        byte[] expected = "binary".getBytes(Charset.forName("UTF-8"));

        // The buffer should be ready for reading from position 0
        assertEquals(0, buffer.position());
        assertEquals(expected.length, buffer.remaining());

        byte[] actual = new byte[buffer.remaining()];
        buffer.get(actual);
        assertArrayEquals(expected, actual);
    }

    @Test
    public void testToStringSimplyReturnsUnderlyingString() {
        CharBuffer original = CharBuffer.wrap("just a string");
        Converter converter = createDefaultConverter();

        String result = CharBufferConversions.toString(original, converter);
        assertEquals("just a string", result);
    }

    @Test
    public void testToCharArrayCopiesAllCharacters() {
        CharBuffer original = CharBuffer.wrap("abcXYZ");
        Converter converter = createDefaultConverter();

        char[] chars = CharBufferConversions.toCharArray(original, converter);
        assertArrayEquals(new char[]{'a','b','c','X','Y','Z'}, chars);
    }

    @Test
    public void testToCharArrayReturnsEmptyConstantForEmptyBuffer() {
        CharBuffer empty = CharBuffer.wrap("");
        Converter converter = createDefaultConverter();

        char[] result = CharBufferConversions.toCharArray(empty, converter);
        assertSame("Should return the shared EMPTY_CHAR_ARRAY constant",
                ArrayUtilities.EMPTY_CHAR_ARRAY, result);
    }

    @Test
    public void testToStringBufferCreatesEquivalentContent() {
        CharBuffer original = CharBuffer.wrap("buffer content");
        Converter converter = createDefaultConverter();

        StringBuffer sb = CharBufferConversions.toStringBuffer(original, converter);
        assertEquals("buffer content", sb.toString());
    }

    @Test
    public void testToStringBuilderCreatesEquivalentContent() {
        CharBuffer original = CharBuffer.wrap("builder content");
        Converter converter = createDefaultConverter();

        StringBuilder sb = CharBufferConversions.toStringBuilder(original, converter);
        assertEquals("builder content", sb.toString());
    }

    @Test
    public void testToMapWrapsStringUnderValueKey() {
        CharBuffer original = CharBuffer.wrap("map value");
        Converter converter = createDefaultConverter();

        @SuppressWarnings("unchecked")
        Map<String, Object> map = (Map<String, Object>) CharBufferConversions.toMap(original, converter);

        assertEquals(1, map.size());
        assertTrue(map.containsKey(MapConversions.VALUE));
        assertEquals("map value", map.get(MapConversions.VALUE));
    }

    @Test
    public void testRoundTripAllConversions() {
        // Verify that all conversion methods are consistent with each other.
        CharBuffer original = CharBuffer.wrap("roundtrip");
        Converter converter = createDefaultConverter();

        // CharBuffer -> String
        String asString = CharBufferConversions.toString(original, converter);
        assertEquals("roundtrip", asString);

        // CharBuffer -> CharArray
        char[] asArray = CharBufferConversions.toCharArray(original, converter);
        assertArrayEquals(asString.toCharArray(), asArray);

        // CharBuffer -> ByteArray -> ByteBuffer -> String
        byte[] asBytes = CharBufferConversions.toByteArray(original, converter);
        ByteBuffer byteBuf = CharBufferConversions.toByteBuffer(original, converter);
        byte[] fromByteBuf = new byte[byteBuf.remaining()];
        byteBuf.get(fromByteBuf);
        assertArrayEquals(asBytes, fromByteBuf);
        assertEquals(asString, new String(asBytes, Charset.forName("UTF-8")));
    }
}
