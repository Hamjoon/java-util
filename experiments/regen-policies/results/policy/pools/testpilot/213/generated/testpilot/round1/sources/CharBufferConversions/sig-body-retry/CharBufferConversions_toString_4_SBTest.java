package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.CharBufferConversions;
import com.cedarsoftware.util.convert.Converter;
import java.nio.CharBuffer;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link CharBufferConversions#toString(Object, Converter)}.
 *
 * The current implementation of {@code CharBufferConversions.toString} expects the
 * {@code source} argument to be a {@link CharBuffer}. Supplying any other type results
 * in a {@link ClassCastException}. This test class verifies the expected behaviour:
 *
 * <ul>
 *   <li>When a {@link CharBuffer} is supplied the method returns its string content
 *       and does not invoke the {@link Converter}.</li>
 *   <li>When a non‑{@code CharBuffer} object is supplied the method throws a
 *       {@code ClassCastException}.</li>
 * </ul>
 */
public class CharBufferConversions_toString_4_SBTest {

    @Test
    public void testToString_WithCharBuffer_ReturnsContent() {
        // Arrange – a mock Converter that should never be called
        Converter mockConverter = Mockito.mock(Converter.class);

        // Act – call toString with a CharBuffer instance
        CharBuffer directBuffer = CharBuffer.wrap("direct‑value");
        String result = CharBufferConversions.toString(directBuffer, mockConverter);

        // Assert – the returned string matches the buffer's content
        assertEquals("direct‑value", result);
        // Verify that the converter was never used
        Mockito.verifyZeroInteractions(mockConverter);
    }

    @Test
    public void testToString_WithNonCharBuffer_ThrowsClassCastException() {
        // Arrange – a mock Converter (its behavior is irrelevant because the method
        // will fail before it is consulted)
        Converter mockConverter = Mockito.mock(Converter.class);
        Object nonBuffer = new Object();

        // Act & Assert – invoking toString with a non‑CharBuffer should throw
        try {
            CharBufferConversions.toString(nonBuffer, mockConverter);
            fail("Expected ClassCastException to be thrown");
        } catch (ClassCastException e) {
            // Expected exception – optionally verify the message contains the class names
            assertTrue(e.getMessage().contains("java.lang.Object"));
            assertTrue(e.getMessage().contains("java.nio.CharBuffer"));
        }

        // Verify that the converter was never invoked
        Mockito.verifyZeroInteractions(mockConverter);
    }
}
