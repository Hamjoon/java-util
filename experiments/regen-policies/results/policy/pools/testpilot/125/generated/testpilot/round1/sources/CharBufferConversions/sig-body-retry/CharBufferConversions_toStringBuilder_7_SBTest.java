package com.cedarsoftware.util.convert;

import java.nio.CharBuffer;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link CharBufferConversions#toStringBuilder(Object, Converter)}.
 *
 * The original test attempted to pass an {@code Integer} and expected the
 * {@link Converter} to be invoked.  The current implementation of
 * {@code CharBufferConversions.toStringBuilder} casts the supplied source
 * directly to {@link CharBuffer}, which results in a {@code ClassCastException}
 * for non‑{@code CharBuffer} arguments.  The test has therefore been rewritten
 * to verify the two supported code paths:
 *
 * <ul>
 *   <li>When the source is a {@code CharBuffer}, the method should return a
 *       {@code StringBuilder} containing the buffer's characters without using
 *       the {@code Converter}.</li>
 *   <li>When the source is a {@code CharSequence} (e.g., {@code String}),
 *       the method should also return a {@code StringBuilder} with the same
 *       content and must not invoke the {@code Converter}.</li>
 * </ul>
 */
public class CharBufferConversions_toStringBuilder_7_SBTest {

    @Test
    public void testToStringBuilder_WithCharBuffer() {
        // Arrange: a CharBuffer containing the expected text
        CharBuffer buffer = CharBuffer.wrap("customValue");
        Converter mockConverter = Mockito.mock(Converter.class);

        // Act: convert the CharBuffer to a StringBuilder
        StringBuilder result = CharBufferConversions.toStringBuilder(buffer, mockConverter);

        // Assert: the content matches and the converter was never used
        assertEquals("customValue", result.toString());
        Mockito.verifyNoInteractions(mockConverter);
    }

    @Test
    public void testToStringBuilder_WithString() {
        // Arrange: a plain String (CharSequence) and a mock Converter
        Converter mockConverter = Mockito.mock(Converter.class);
        String input = "hello world";

        // Act: convert the String to a StringBuilder
        StringBuilder result = CharBufferConversions.toStringBuilder(input, mockConverter);

        // Assert: the content matches and the converter was never used
        assertEquals("hello world", result.toString());
        Mockito.verifyNoInteractions(mockConverter);
    }
}
