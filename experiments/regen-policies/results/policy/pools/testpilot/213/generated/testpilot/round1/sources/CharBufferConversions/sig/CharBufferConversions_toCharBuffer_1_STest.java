package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.CharBufferConversions;
import com.cedarsoftware.util.convert.Converter;
import java.nio.CharBuffer;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link CharBufferConversions#toCharBuffer(Object, Converter)}.
 */
public class CharBufferConversions_toCharBuffer_1_STest {

    @Test
    public void testToCharBuffer() {
        // 1. Convert a simple String – should produce a CharBuffer with the same content.
        CharBuffer fromString = CharBufferConversions.toCharBuffer("hello", null);
        assertNotNull("Resulting CharBuffer should not be null for a String input", fromString);
        assertEquals("CharBuffer content should match the original String", "hello", fromString.toString());

        // 2. Convert a char[] – should produce a CharBuffer with the same characters.
        CharBuffer fromCharArray = CharBufferConversions.toCharBuffer(new char[]{'J', 'U', 'N', 'I', 'T'}, null);
        assertNotNull("Resulting CharBuffer should not be null for a char[] input", fromCharArray);
        assertEquals("CharBuffer content should match the original char[]", "JUNIT", fromCharArray.toString());

        // 3. When a non‑standard type is supplied, the provided Converter must be invoked.
        Object customObject = new Object();
        Converter mockConverter = Mockito.mock(Converter.class);
        CharBuffer mockedResult = CharBuffer.wrap("mocked");
        // Define the mock behaviour: when asked to convert the custom object to CharBuffer,
        // return the predefined mockedResult.
        Mockito.when(mockConverter.convert(customObject, CharBuffer.class)).thenReturn(mockedResult);

        CharBuffer fromCustom = CharBufferConversions.toCharBuffer(customObject, mockConverter);
        assertSame("The CharBuffer returned should be exactly the one supplied by the mock Converter",
                mockedResult, fromCustom);
        // Verify that the mock Converter was called once with the expected arguments.
        Mockito.verify(mockConverter, Mockito.times(1)).convert(customObject, CharBuffer.class);
    }
}
