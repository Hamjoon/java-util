package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.CharBufferConversions;
import org.junit.Test;
import java.nio.CharBuffer;
import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class CharBufferConversions_toStringBuilder_7_SBTest {

    @Test
    public void testToStringBuilder() {
        // Arrange: create a mock Converter that knows how to convert a String into a CharBuffer
        Converter mockConverter = mock(Converter.class);
        String source = "Hello, World!";
        CharBuffer expectedCharBuffer = CharBuffer.wrap(source);
        // The real CharBufferConversions implementation calls converter.convert(from, CharBuffer.class)
        when(mockConverter.convert(source, CharBuffer.class)).thenReturn(expectedCharBuffer);

        // Act: invoke the method under test
        StringBuilder result = CharBufferConversions.toStringBuilder(source, mockConverter);

        // Assert: the result should contain the same characters as the source string
        assertNotNull("Resulting StringBuilder must not be null", result);
        assertEquals("StringBuilder content should match the source string", source, result.toString());

        // Verify that the converter was called exactly once with the expected arguments
        verify(mockConverter, times(1)).convert(source, CharBuffer.class);
        verifyNoMoreInteractions(mockConverter);
    }
}
