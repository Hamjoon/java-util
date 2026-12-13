package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.CharBufferConversions;
import com.cedarsoftware.util.ArrayUtilities;
import com.cedarsoftware.util.convert.MapConversions;
import org.junit.Test;

import java.nio.ByteBuffer;
import java.nio.CharBuffer;
import java.nio.charset.Charset;
import java.util.Map;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class CharBufferConversionsTest {

    /** Helper to create a default Converter instance. */
    private static Converter createDefaultConverter() {
        // ConverterOptions is expected to have a no‑arg constructor that sets a default Charset (UTF‑8).
        // The real library does this, so we can rely on it for the tests.
        return new Converter(new ConverterOptions());
    }

    @Test
    public void testToCharBufferReturnsReadOnlyAndIsIndependent() {
        CharBuffer original = CharBuffer.wrap("sample");
        original.position(2); // change original state
        Converter converter = createDefaultConverter();

        CharBuffer result = CharBufferConversions.toCharBuffer(original, converter);

        // The returned buffer must be read‑only
        assertTrue("Resulting CharBuffer should be read‑only", result.isReadOnly());

        // The returned buffer must start at position 0 regardless of the original buffer's position
        assertEquals("Resulting CharBuffer position should be 0", 0, result.position());

        // Content must be identical
        assertEquals("Content must match original", original.toString(), result.toString());
    }

    @Test
    public void testToStringReturnsExactString() {
        CharBuffer source = CharBuffer.wrap("hello world");
        Converter converter = createDefaultConverter();

        String result = CharBufferConversions.toString(source, converter);
        assertEquals("toString should return the original string", "hello world", result);
    }

    @Test
    public void testToCharArrayNonEmpty() {
        CharBuffer source = CharBuffer.wrap("abcde");
        Converter converter = createDefaultConverter();

        char[] result = CharBufferConversions.toCharArray(source, converter);
        assertArrayEquals("Char array should match source characters", new char[]{'a','b','c','d','e'}, result);
    }

    @Test
    public void testToCharArrayEmptyReturnsSingleton() {
        CharBuffer source = CharBuffer.wrap("");
        Converter converter = createDefaultConverter();

        char[] result = CharBufferConversions.toCharArray(source, converter);
        assertSame("Empty char array should be the constant EMPTY_CHAR_ARRAY",
                ArrayUtilities.EMPTY_CHAR_ARRAY, result);
    }

    @Test
    public void testToStringBuffer() {
        CharBuffer source = CharBuffer.wrap("buffer test");
        Converter converter = createDefaultConverter();

        StringBuffer sb = CharBufferConversions.toStringBuffer(source, converter);
        assertEquals("StringBuffer should contain the same characters", "buffer test", sb.toString());
    }

    @Test
    public void testToStringBuilder() {
        CharBuffer source = CharBuffer.wrap("builder test");
        Converter converter = createDefaultConverter();

        StringBuilder sb = CharBufferConversions.toStringBuilder(source, converter);
        assertEquals("StringBuilder should contain the same characters", "builder test", sb.toString());
    }

    @Test
    public void testToByteBufferEncodingMatchesCharset() {
        CharBuffer source = CharBuffer.wrap("µñçø∂é"); // contains non‑ASCII characters
        Converter converter = createDefaultConverter();
        Charset charset = converter.getOptions().getCharset();

        ByteBuffer byteBuffer = CharBufferConversions.toByteBuffer(source, converter);
        byte[] expected = source.toString().getBytes(charset);

        // Ensure the ByteBuffer holds exactly the expected bytes
        byte[] actual = new byte[byteBuffer.remaining()];
        byteBuffer.get(actual);
        assertArrayEquals("Encoded bytes must match the charset encoding", expected, actual);
    }

    @Test
    public void testToByteArrayIsConsistentWithByteBuffer() {
        CharBuffer source = CharBuffer.wrap("consistent");
        Converter converter = createDefaultConverter();

        byte[] fromByteArray = CharBufferConversions.toByteArray(source, converter);
        ByteBuffer fromByteBuffer = CharBufferConversions.toByteBuffer(source, converter);

        byte[] bufferBytes = new byte[fromByteBuffer.remaining()];
        fromByteBuffer.get(bufferBytes);

        assertArrayEquals("toByteArray should produce the same bytes as toByteBuffer", bufferBytes, fromByteArray);
    }

    @Test
    public void testToMapContainsValueKey() {
        CharBuffer source = CharBuffer.wrap("map value");
        Converter converter = createDefaultConverter();

        Map<?, ?> resultMap = CharBufferConversions.toMap(source, converter);
        assertNotNull("Resulting map should not be null", resultMap);
        assertThat("Map should contain exactly one entry", resultMap.entrySet(), hasSize(1));
        assertTrue("Map should contain the VALUE key", resultMap.containsKey(MapConversions.VALUE));
        assertEquals("Map VALUE should be the string representation of the CharBuffer",
                "map value", resultMap.get(MapConversions.VALUE));
    }

    @Test
    public void testEmptyCharBufferConversions() {
        CharBuffer empty = CharBuffer.wrap("");
        Converter converter = createDefaultConverter();

        // toString should be empty
        assertEquals("", CharBufferConversions.toString(empty, converter));

        // toCharArray should be EMPTY_CHAR_ARRAY
        assertSame(ArrayUtilities.EMPTY_CHAR_ARRAY,
                CharBufferConversions.toCharArray(empty, converter));

        // toByteArray should be empty
        assertEquals(0, CharBufferConversions.toByteArray(empty, converter).length);

        // toByteBuffer should have zero remaining
        assertEquals(0, CharBufferConversions.toByteBuffer(empty, converter).remaining());

        // toMap should contain empty string as value
        Map<?, ?> map = CharBufferConversions.toMap(empty, converter);
        assertEquals("", map.get(MapConversions.VALUE));
    }
}
