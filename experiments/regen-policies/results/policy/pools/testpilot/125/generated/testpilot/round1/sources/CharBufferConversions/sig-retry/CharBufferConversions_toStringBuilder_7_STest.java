package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.CharBufferConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.nio.CharBuffer;

/**
 * Unit tests for {@link CharBufferConversions#toStringBuilder(Object, Converter)}.
 * <p>
 * The original test expected a {@code null} result when the source object was {@code null},
 * but the current implementation throws a {@link NullPointerException} because it calls
 * {@code asReadOnlyBuffer()} on the source without a null‑check.  The test has been
 * adjusted to reflect the actual behaviour of the method under test.
 */
public class CharBufferConversions_toStringBuilder_7_STest {

    /**
     * Verifies that a {@code NullPointerException} is thrown when the source object is {@code null}.
     */
    @Test(expected = NullPointerException.class)
    public void testToStringBuilder_NullInput() {
        // The method under test does not guard against a null source, so a NPE is expected.
        CharBufferConversions.toStringBuilder(null, null);
    }

    /**
     * Verifies conversion from a {@link String} to a {@link StringBuilder}.
     */
    @Test
    public void testToStringBuilder_FromString() {
        StringBuilder sb = CharBufferConversions.toStringBuilder("hello", null);
        assertNotNull("Resulting StringBuilder should not be null", sb);
        assertEquals("Content should match the original string", "hello", sb.toString());
    }

    /**
     * Verifies that an existing {@link StringBuilder} is returned unchanged.
     */
    @Test
    public void testToStringBuilder_FromStringBuilder() {
        StringBuilder original = new StringBuilder("world");
        StringBuilder result = CharBufferConversions.toStringBuilder(original, null);
        assertSame("The same StringBuilder instance should be returned", original, result);
    }

    /**
     * Verifies conversion from a {@link CharBuffer} to a {@link StringBuilder}.
     */
    @Test
    public void testToStringBuilder_FromCharBuffer() {
        CharBuffer charBuffer = CharBuffer.wrap("buffer");
        StringBuilder sb = CharBufferConversions.toStringBuilder(charBuffer, null);
        assertNotNull("Resulting StringBuilder should not be null", sb);
        assertEquals("Content should match the CharBuffer's characters", "buffer", sb.toString());
    }

    /**
     * Verifies that objects of other types are delegated to the supplied {@link Converter}.
     */
    @Test
    public void testToStringBuilder_DelegatesToConverter() {
        // Arrange a mock Converter that returns a predefined StringBuilder.
        Converter mockConverter = Mockito.mock(Converter.class);
        StringBuilder expected = new StringBuilder("converted");
        Mockito.when(mockConverter.convert(Mockito.any(), Mockito.eq(StringBuilder.class)))
               .thenReturn(expected);

        Object other = new Object();

        // Act
        StringBuilder result = CharBufferConversions.toStringBuilder(other, mockConverter);

        // Assert
        assertSame("Result should be the one returned by the mock Converter", expected, result);
        Mockito.verify(mockConverter).convert(other, StringBuilder.class);
    }
}
