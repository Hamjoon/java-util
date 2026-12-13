package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.ArrayUtilities;
import org.junit.Test;
import java.nio.ByteBuffer;
import java.nio.CharBuffer;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;

import static org.junit.Assert.*;

public class ByteBufferConversionsTest {

    /**
     * Helper creates a mock {@link Converter} whose {@link Converter#getOptions()}
     * returns a stubbed {@link ConverterOptions} that supplies the given charset.
     */
    private static Converter createConverterWithCharset(final Charset charset) {
        // Since the real ConverterOptions class is not visible, we use a simple anonymous
        // implementation that only provides getCharset(). This is sufficient for the
        // ByteBufferConversions code, which only calls getCharset().
        ConverterOptions options = new ConverterOptions() {
            @Override
            public Charset getCharset() {
                return charset;
            }
            // All other methods (if any) are not used by ByteBufferConversions,
            // therefore we leave them with default (or empty) implementations.
        };
        return new Converter(options);
    }

    @Test
    public void testToByteBufferCreatesReadOnlyCopyAndPreservesPosition() {
        // Arrange: a mutable ByteBuffer with known content and a non‑zero position
        byte[] data = new byte[] {10, 20, 30, 40, 50};
        ByteBuffer original = ByteBuffer.wrap(data);
        original.position(2); // set position to 2, remaining should be 3 bytes
        Converter converter = createConverterWithCharset(StandardCharsets.UTF_8);

        // Act
        ByteBuffer result = ByteBufferConversions.toByteBuffer(original, converter);

        // Assert: result is read‑only
        assertTrue("Resulting ByteBuffer should be read‑only", result.isReadOnly());

        // Assert: content is identical
        byte[] expected = new byte[original.remaining()];
        original.slice().get(expected); // get remaining bytes from original
        byte[] actual = new byte[result.remaining()];
        result.slice().get(actual);
        assertArrayEquals("ByteBuffer content should match the original's remaining bytes", expected, actual);

        // Assert: original buffer's position unchanged
        assertEquals("Original buffer's position must remain unchanged", 2, original.position());
    }

    @Test
    public void testToByteArrayWithNonEmptyBuffer() {
        // Arrange
        byte[] source = new byte[] {1, 2, 3, 4};
        ByteBuffer buffer = ByteBuffer.wrap(source);
        Converter converter = createConverterWithCharset(StandardCharsets.UTF_8);

        // Act
        byte[] result = ByteBufferConversions.toByteArray(buffer, converter);

        // Assert
        assertArrayEquals("Byte array should contain the same bytes as the original buffer", source, result);
    }

    @Test
    public void testToByteArrayWithEmptyBufferReturnsEmptyConstant() {
        // Arrange: an empty ByteBuffer (no remaining bytes)
        ByteBuffer empty = ByteBuffer.allocate(0);
        Converter converter = createConverterWithCharset(StandardCharsets.UTF_8);

        // Act
        byte[] result = ByteBufferConversions.toByteArray(empty, converter);

        // Assert
        assertSame("Empty buffer should return the shared EMPTY_BYTE_ARRAY constant",
                ArrayUtilities.EMPTY_BYTE_ARRAY, result);
    }

    @Test
    public void testToCharBufferDecodesUtf8Correctly() {
        // Arrange: UTF‑8 encoded string "Hello"
        String originalString = "Hello";
        byte[] utf8Bytes = originalString.getBytes(StandardCharsets.UTF_8);
        ByteBuffer buffer = ByteBuffer.wrap(utf8Bytes);
        Converter converter = createConverterWithCharset(StandardCharsets.UTF_8);

        // Act
        CharBuffer charBuffer = ByteBufferConversions.toCharBuffer(buffer, converter);

        // Assert
        assertEquals("CharBuffer should decode to the original string", originalString, charBuffer.toString());
    }

    @Test
    public void testToStringUsesCharBufferDecoding() {
        // Arrange
        String expected = "ČŽŠčžš";
        byte[] bytes = expected.getBytes(StandardCharsets.UTF_8);
        ByteBuffer buffer = ByteBuffer.wrap(bytes);
        Converter converter = createConverterWithCharset(StandardCharsets.UTF_8);

        // Act
        String result = ByteBufferConversions.toString(buffer, converter);

        // Assert
        assertEquals("toString should return the correctly decoded string", expected, result);
    }

    @Test
    public void testToCharArrayMatchesStringCharacters() {
        // Arrange
        String original = "JUnit4";
        byte[] bytes = original.getBytes(StandardCharsets.UTF_8);
        ByteBuffer buffer = ByteBuffer.wrap(bytes);
        Converter converter = createConverterWithCharset(StandardCharsets.UTF_8);

        // Act
        char[] chars = ByteBufferConversions.toCharArray(buffer, converter);

        // Assert
        assertArrayEquals("Char array should equal the string's char array", original.toCharArray(), chars);
    }

    @Test
    public void testToStringBufferContent() {
        // Arrange
        String text = "StringBufferTest";
        ByteBuffer buffer = ByteBuffer.wrap(text.getBytes(StandardCharsets.UTF_8));
        Converter converter = createConverterWithCharset(StandardCharsets.UTF_8);

        // Act
        StringBuffer sb = ByteBufferConversions.toStringBuffer(buffer, converter);

        // Assert
        assertEquals("StringBuffer should contain the decoded text", text, sb.toString());
    }

    @Test
    public void testToStringBuilderContent() {
        // Arrange
        String text = "StringBuilderTest";
        ByteBuffer buffer = ByteBuffer.wrap(text.getBytes(StandardCharsets.UTF_8));
        Converter converter = createConverterWithCharset(StandardCharsets.UTF_8);

        // Act
        StringBuilder sb = ByteBufferConversions.toStringBuilder(buffer, converter);

        // Assert
        assertEquals("StringBuilder should contain the decoded text", text, sb.toString());
    }

    @Test(expected = ClassCastException.class)
    public void testToByteBufferThrowsWhenObjectIsNotByteBuffer() {
        // Arrange: pass an incompatible type (e.g., a String)
        String notABuffer = "not a buffer";
        Converter converter = createConverterWithCharset(StandardCharsets.UTF_8);

        // Act: this should cause a ClassCastException inside the method
        ByteBufferConversions.toByteBuffer(notABuffer, converter);
    }
}
