package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.CharBufferConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import java.nio.CharBuffer;
import static org.junit.Assert.*;
import org.mockito.Mockito;

public class CharBufferConversions_toStringBuffer_6_SBTest {

    @Test
    public void testToStringBuffer() {
        // Arrange: create a dummy input object and a mock Converter that returns a known CharBuffer
        Object input = new Object();
        Converter mockConverter = Mockito.mock(Converter.class);
        CharBuffer mockCharBuffer = CharBuffer.wrap("mocked-content");
        Mockito.when(mockConverter.convert(Mockito.eq(input), Mockito.eq(CharBuffer.class)))
               .thenReturn(mockCharBuffer);

        // Act: invoke the method under test
        StringBuffer result = CharBufferConversions.toStringBuffer(input, mockConverter);

        // Assert: the result should be a non‑null StringBuffer containing the expected text
        assertNotNull("Resulting StringBuffer should not be null", result);
        assertEquals("StringBuffer content should match the CharBuffer content",
                     "mocked-content", result.toString());

        // Verify: the converter's convert method was called exactly once with the correct arguments
        Mockito.verify(mockConverter, Mockito.times(1))
               .convert(input, CharBuffer.class);
    }
}
