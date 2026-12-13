package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.ArrayUtilities;
import java.nio.ByteBuffer;
import java.nio.CharBuffer;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class ByteBufferConversionsTest {

    /** Helper to create a Converter with default options (UTF‑8 charset). */
    private Converter createDefaultConverter() {
        // ConverterOptions has a no‑arg constructor in the library; it defaults to UTF‑8.
        ConverterOptions options = new ConverterOptions();
        return new Converter(options);
    }

    /* --------------------------------------------------------------------- */
    /*  List of methods under test (all package‑private static methods)      */
    /* --------------------------------------------------------------------- */
    // static CharBuffer toCharBuffer(Object from, Converter converter)
    // static ByteBuffer toByteBuffer(Object from, Converter converter)
    // static byte[]     toByteArray(Object from, Converter converter)
    // static String     toString(Object from, Converter converter)
    // static char[]     toCharArray(Object from, Converter converter)
    // static StringBuffer toStringBuffer(Object from, Converter converter)
    // static StringBuilder toStringBuilder(Object from, Converter converter)

    /* --------------------------------------------------------------------- */
    /*  Basic functionality tests                                            */
    /* --------------------------------------------------------------------- */

    @Test
    public void testToByteBufferCreatesReadOnlyCopy() {
        byte[] data = {1, 2, 3, 4};
        ByteBuffer original = ByteBuffer.wrap(data);   // mutable buffer
        original.position(1);                         // change position to verify it is not altered

        Converter converter = createDefaultConverter();
        ByteBuffer result = ByteBufferConversions.toByteBuffer(original, converter);

        // Result must be a read‑only buffer
        assertTrue("Resulting buffer should be read‑only", result.isReadOnly());

        // Content must be identical
        byte[] expected = new byte[data.length - original.position()];
        original.slice().get(expected);
        byte[] actual = new byte[result.remaining()];
        result.get(actual);
        assertArrayEquals("Content of the read‑only buffer must match the original remaining bytes",
                expected, actual);

        // Original buffer's position must stay unchanged
        assertEquals("Original buffer position must remain unchanged", 1, original.position());
    }

    @Test(expected = NullPointerException.class)
    public void testToByteBuffer_NullArgument() {
        Converter converter = createDefaultConverter();
        ByteBufferConversions.toByteBuffer(null, converter);
    }

    @Test(expected = ClassCastException.class)
    public void testToByteBuffer_WrongTypeArgument() {
        Converter converter = createDefaultConverter();
        ByteBufferConversions.toByteBuffer("not a ByteBuffer", converter);
    }

    @Test
    public void testToByteArray_NonEmptyBuffer() {
        byte[] data = "Test".getBytes(StandardCharsets.UTF_8);
        ByteBuffer buf = ByteBuffer.wrap(data);
        Converter converter = createDefaultConverter();

        byte[] result = ByteBufferConversions.toByteArray(buf, converter);
        assertArrayEquals("toByteArray should return the same bytes as the buffer", data, result);
    }

    @Test
    public void testToByteArray_EmptyBufferReturnsConstant() {
        ByteBuffer empty = ByteBuffer.allocate(0);
        Converter converter = createDefaultConverter();

        byte[] result = ByteBufferConversions.toByteArray(empty, converter);
        assertSame("Empty buffer should return the library's EMPTY_BYTE_ARRAY constant",
                ArrayUtilities.EMPTY_BYTE_ARRAY, result);
    }

    @Test(expected = NullPointerException.class)
    public void testToByteArray_NullArgument() {
        Converter converter = createDefaultConverter();
        ByteBufferConversions.toByteArray(null, converter);
    }

    @Test
    public void testToCharBuffer_DecodesUtf8Correctly() {
        String original = "héllo ☃";
        byte[] bytes = original.getBytes(StandardCharsets.UTF_8);
        ByteBuffer buf = ByteBuffer.wrap(bytes);
        Converter converter = createDefaultConverter();

        CharBuffer cb = ByteBufferConversions.toCharBuffer(buf, converter);
        assertEquals("Decoded CharBuffer should contain the original string", original, cb.toString());
    }

    @Test(expected = NullPointerException.class)
    public void testToCharBuffer_NullArgument() {
        Converter converter = createDefaultConverter();
        ByteBufferConversions.toCharBuffer(null, converter);
    }

    @Test
    public void testToString_UsesCharBufferConversion() {
        String original = "JUnit Test";
        ByteBuffer buf = ByteBuffer.wrap(original.getBytes(StandardCharsets.UTF_8));
        Converter converter = createDefaultConverter();

        String result = ByteBufferConversions.toString(buf, converter);
        assertEquals("toString should produce the same string as the original bytes", original, result);
    }

    @Test
    public void testToCharArray_ReturnsCorrectCharacters() {
        String original = "charArray";
        ByteBuffer buf = ByteBuffer.wrap(original.getBytes(StandardCharsets.UTF_8));
        Converter converter = createDefaultConverter();

        char[] chars = ByteBufferConversions.toCharArray(buf, converter);
        assertArrayEquals("char[] result must match original characters",
                original.toCharArray(), chars);
    }

    @Test
    public void testToStringBuffer_ProducesEquivalentContent() {
        String original = "StringBufferContent";
        ByteBuffer buf = ByteBuffer.wrap(original.getBytes(StandardCharsets.UTF_8));
        Converter converter = createDefaultConverter();

        StringBuffer sb = ByteBufferConversions.toStringBuffer(buf, converter);
        assertEquals("StringBuffer content must equal original string", original, sb.toString());
    }

    @Test
    public void testToStringBuilder_ProducesEquivalentContent() {
        String original = "StringBuilderContent";
        ByteBuffer buf = ByteBuffer.wrap(original.getBytes(StandardCharsets.UTF_8));
        Converter converter = createDefaultConverter();

        StringBuilder sb = ByteBufferConversions.toStringBuilder(buf, converter);
        assertEquals("StringBuilder content must equal original string", original, sb.toString());
    }

    /* --------------------------------------------------------------------- */
    /*  Edge‑case & exception propagation tests                              */
    /* --------------------------------------------------------------------- */

    @Test
    public void testToCharArray_PropagatesExceptionFromToCharBuffer() {
        Converter converter = createDefaultConverter();
        try {
            ByteBufferConversions.toCharArray(null, converter);
            fail("Expected NullPointerException to be thrown");
        } catch (NullPointerException expected) {
            // Expected path
        }
    }

    @Test
    public void testToStringBuffer_PropagatesExceptionFromToCharBuffer() {
        Converter converter = createDefaultConverter();
        try {
            ByteBufferConversions.toStringBuffer("not a ByteBuffer", converter);
            fail("Expected ClassCastException to be thrown");
        } catch (ClassCastException expected) {
            // Expected path
        }
    }

    @Test
    public void testToStringBuilder_PropagatesExceptionFromToCharBuffer() {
        Converter converter = createDefaultConverter();
        try {
            ByteBufferConversions.toStringBuilder(null, converter);
            fail("Expected NullPointerException to be thrown");
        } catch (NullPointerException expected) {
            // Expected path
        }
    }
}
