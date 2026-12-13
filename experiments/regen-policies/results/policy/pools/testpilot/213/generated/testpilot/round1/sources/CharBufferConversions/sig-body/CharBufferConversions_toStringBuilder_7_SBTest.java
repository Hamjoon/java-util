package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.CharBufferConversions;
import com.cedarsoftware.util.convert.Converter;
import java.nio.CharBuffer;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class CharBufferConversions_toStringBuilder_7_SBTest {

    @Test
    public void testToStringBuilder() {
        // Arrange: create a mock Converter that will return a known CharBuffer
        @SuppressWarnings("unchecked")
        Converter<CharBuffer> mockConverter = mock(Converter.class);
        CharBuffer expectedBuffer = CharBuffer.wrap("hello world");
        when(mockConverter.convert(any(), eq(CharBuffer.class))).thenReturn(expectedBuffer);

        // Act: invoke the method under test
        StringBuilder result = CharBufferConversions.toStringBuilder("any input", mockConverter);

        // Assert: the result should contain the characters from the CharBuffer
        assertNotNull("Resulting StringBuilder should not be null", result);
        assertEquals("StringBuilder content should match the CharBuffer content",
                     "hello world", result.toString());

        // Verify that the converter was called exactly once with the supplied object and CharBuffer class
        verify(mockConverter, times(1)).convert("any input", CharBuffer.class);
        verifyNoMoreInteractions(mockConverter);
    }
}
