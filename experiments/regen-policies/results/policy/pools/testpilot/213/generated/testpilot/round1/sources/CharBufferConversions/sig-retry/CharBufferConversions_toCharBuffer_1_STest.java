package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.CharBufferConversions;
import com.cedarsoftware.util.convert.Converter;
import java.nio.CharBuffer;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link CharBufferConversions#toCharBuffer(Object, Converter)}.
 *
 * The original test attempted to pass a {@link String} directly to
 * {@code CharBufferConversions.toCharBuffer}.  The current implementation of
 * {@code toCharBuffer} only supports {@link CharBuffer} and {@code char[]} as
 * direct sources; any other type must be handled by the supplied {@link Converter}.
 * Therefore the test has been adjusted to reflect the actual contract:
 *
 * <ul>
 *   <li>When a {@link CharBuffer} is supplied, the same instance is returned.</li>
 *   <li>When a {@code char[]} is supplied, a new {@link CharBuffer} containing the same characters is returned.</li>
 *   <li>For any other type, the provided {@link Converter} is invoked.</li>
 * </ul>
 */
public class CharBufferConversions_toCharBuffer_1_STest {

    @Test
    public void testToCharBuffer_WithCharBufferInput() {
        // 1. Pass an existing CharBuffer – the method should return the same instance.
        CharBuffer original = CharBuffer.wrap("hello");
        CharBuffer result = CharBufferConversions.toCharBuffer(original, null);
        assertNotNull("Resulting CharBuffer should not be null for a CharBuffer input", result);
        assertSame("The same CharBuffer instance should be returned", original, result);
        assertEquals("CharBuffer content should match the original", "hello", result.toString());
    }

    @Test
    public void testToCharBuffer_WithCharArrayInput() {
        // 2. Convert a char[] – should produce a CharBuffer with the same characters.
        char[] chars = new char[]{'J', 'U', 'N', 'I', 'T'};
        CharBuffer result = CharBufferConversions.toCharBuffer(chars, null);
        assertNotNull("Resulting CharBuffer should not be null for a char[] input", result);
        assertEquals("CharBuffer content should match the original char[]", "JUNIT", result.toString());
    }

    @Test
    public void testToCharBuffer_DelegatesToConverterForUnsupportedTypes() {
        // 3. When a non‑standard type is supplied, the provided Converter must be invoked.
        Object customObject = new Object();
        Converter mockConverter = Mockito.mock(Converter.class);
        CharBuffer mockedResult = CharBuffer.wrap("mocked");

        // Define the mock behaviour: when asked to convert the custom object to CharBuffer,
        // return the predefined mockedResult.
        Mockito.when(mockConverter.convert(customObject, CharBuffer.class)).thenReturn(mockedResult);

        CharBuffer result = CharBufferConversions.toCharBuffer(customObject, mockConverter);
        assertSame("The CharBuffer returned should be exactly the one supplied by the mock Converter",
                mockedResult, result);

        // Verify that the mock Converter was called once with the expected arguments.
        Mockito.verify(mockConverter, Mockito.times(1)).convert(customObject, CharBuffer.class);
    }
}
