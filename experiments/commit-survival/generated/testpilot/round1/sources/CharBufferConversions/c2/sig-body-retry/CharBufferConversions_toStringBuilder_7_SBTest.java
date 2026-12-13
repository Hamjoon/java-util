package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.CharBufferConversions;
import org.junit.Test;
import java.nio.CharBuffer;
import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class CharBufferConversions_toStringBuilder_7_SBTest {

    @Test
    public void testToStringBuilder_WithCharBufferSource() {
        // Arrange: create a mock Converter – it should NOT be used because the source is already a CharBuffer
        Converter mockConverter = mock(Converter.class);
        String sourceString = "Hello, World!";
        CharBuffer sourceCharBuffer = CharBuffer.wrap(sourceString);

        // Act: invoke the method under test with a CharBuffer source
        StringBuilder result = CharBufferConversions.toStringBuilder(sourceCharBuffer, mockConverter);

        // Assert: the result must contain the same characters as the original string
        assertNotNull("Resulting StringBuilder must not be null", result);
        assertEquals("StringBuilder content should match the source string", sourceString, result.toString());

        // Verify that the converter was never called because the source was already a CharBuffer
        verifyZeroInteractions(mockConverter);
    }
}
