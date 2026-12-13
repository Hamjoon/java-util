package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.StringUtilities;
import java.nio.ByteBuffer;
import java.nio.CharBuffer;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import org.junit.Test;
import static org.junit.Assert.*;

public class ByteArrayConversionsTest {

    /** Helper to create a Converter that uses the supplied charset. */
    private static Converter createConverter(Charset charset) {
        // ConverterOptions is not documented, but it has a public no‑arg constructor.
        // The default options use the platform charset; we replace it via reflection
        // because the test must not rely on undocumented setters.
        ConverterOptions options = new ConverterOptions();
        try {
            java.lang.reflect.Field f = ConverterOptions.class.getDeclaredField("charset");
            f.setAccessible(true);
            f.set(options, charset);
        } catch (Exception e) {
            throw new RuntimeException("Unable to set charset on ConverterOptions", e);
        }
        return new Converter(options);
    }

    @Test
    public void testToString_NullBytes_ReturnsEmptyString() {
        Converter conv = createConverter(StandardCharsets.UTF_8);
        assertEquals(StringUtilities.EMPTY, ByteArrayConversions.toString(null, conv));
    }

    @Test
    public void testToString_NonEmptyBytes_UsesProvidedCharset() {
        String original = "Café";
        Charset charset = StandardCharsets.UTF_8;
        byte[] bytes = original.getBytes(charset);
        Converter conv = createConverter(charset);
        String result = ByteArrayConversions.toString(bytes, conv);
        assertEquals(original, result);
    }

    @Test
    public void testToString_EmptyByteArray_ReturnsEmptyString() {
        byte[] empty = new byte[0];
        Converter conv = createConverter(StandardCharsets.UTF_8);
        assertEquals("", ByteArrayConversions.toString(empty, conv));
    }

    @Test
    public void testToByteBuffer_WrapsArrayCorrectly() {
        byte[] data = new byte[] {1, 2, 3, 4, 5};
        Converter conv = createConverter(StandardCharsets.UTF_8);
        ByteBuffer buffer = ByteArrayConversions.toByteBuffer(data, conv);
        assertNotNull(buffer);
        assertEquals(data.length, buffer.remaining());
        // The buffer should be backed by the same array
        byte[] backing = new byte[data.length];
        buffer.get(backing);
        assertArrayEquals(data, backing);
    }

    @Test(expected = NullPointerException.class)
    public void testToByteBuffer_NullInput_ThrowsNPE() {
        Converter conv = createConverter(StandardCharsets.UTF_8);
        ByteArrayConversions.toByteBuffer(null, conv);
    }

    @Test
    public void testToCharBuffer_ContentMatchesString() {
        String text = "Hello, 世界";
        byte[] bytes = text.getBytes(StandardCharsets.UTF_8);
        Converter conv = createConverter(StandardCharsets.UTF_8);
        CharBuffer cb = ByteArrayConversions.toCharBuffer(bytes, conv);
        assertNotNull(cb);
        assertEquals(text.length(), cb.length());
        assertEquals(text, cb.toString());
    }

    @Test(expected = NullPointerException.class)
    public void testToCharBuffer_NullInput_ThrowsNPE() {
        Converter conv = createConverter(StandardCharsets.UTF_8);
        ByteArrayConversions.toCharBuffer(null, conv);
    }

    @Test
    public void testToCharArray_ReturnsCorrectArray() {
        String text = "JUnit";
        byte[] bytes = text.getBytes(StandardCharsets.UTF_8);
        Converter conv = createConverter(StandardCharsets.UTF_8);
        char[] chars = ByteArrayConversions.toCharArray(bytes, conv);
        assertArrayEquals(text.toCharArray(), chars);
    }

    @Test(expected = NullPointerException.class)
    public void testToCharArray_NullInput_ThrowsNPE() {
        Converter conv = createConverter(StandardCharsets.UTF_8);
        ByteArrayConversions.toCharArray(null, conv);
    }

    @Test
    public void testToStringBuffer_BuildsCorrectBuffer() {
        String text = "StringBufferTest";
        byte[] bytes = text.getBytes(StandardCharsets.UTF_8);
        Converter conv = createConverter(StandardCharsets.UTF_8);
        StringBuffer sbuf = ByteArrayConversions.toStringBuffer(bytes, conv);
        assertNotNull(sbuf);
        assertEquals(text, sbuf.toString());
        // Mutate to ensure it is a distinct object
        sbuf.append("X");
        assertEquals(text + "X", sbuf.toString());
    }

    @Test
    public void testToStringBuilder_BuildsCorrectBuilder() {
        String text = "Builder✓";
        byte[] bytes = text.getBytes(StandardCharsets.UTF_8);
        Converter conv = createConverter(StandardCharsets.UTF_8);
        StringBuilder sb = ByteArrayConversions.toStringBuilder(bytes, conv);
        assertNotNull(sb);
        assertEquals(text, sb.toString());
        sb.reverse();
        assertEquals(new StringBuilder(text).reverse().toString(), sb.toString());
    }

    @Test(expected = NullPointerException.class)
    public void testToStringBuffer_NullInput_ThrowsNPE() {
        Converter conv = createConverter(StandardCharsets.UTF_8);
        ByteArrayConversions.toStringBuffer(null, conv);
    }

    @Test(expected = NullPointerException.class)
    public void testToStringBuilder_NullInput_ThrowsNPE() {
        Converter conv = createConverter(StandardCharsets.UTF_8);
        ByteArrayConversions.toStringBuilder(null, conv);
    }
}
