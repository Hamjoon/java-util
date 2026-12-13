package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.ByteArrayConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;

import java.nio.CharBuffer;

import static org.junit.Assert.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

public class ByteArrayConversions_toCharBuffer_3_SBTest {

    @Test
    public void testToCharBuffer() {
        // Arrange: create a mock Converter that returns a known string for any input
        Converter mockConverter = mock(Converter.class);
        byte[] dummyInput = new byte[]{0x01, 0x02, 0x03}; // content is irrelevant for the mock

        when(mockConverter.convert(eq(dummyInput), eq(String.class)))
                .thenReturn("mockedString");

        // Act: invoke the method under test
        CharBuffer result = ByteArrayConversions.toCharBuffer(dummyInput, mockConverter);

        // Assert: the CharBuffer should contain the string returned by the mock converter
        assertNotNull("Resulting CharBuffer should not be null", result);
        assertEquals("CharBuffer content should match the mocked string",
                "mockedString", result.toString());

        // Verify that the converter was called exactly once with the expected arguments
        verify(mockConverter, times(1)).convert(eq(dummyInput), eq(String.class));

        // -----------------------------------------------------------------
        // Additional scenario: passing null as the source object
        // Reset the mock to avoid interference with previous verification
        reset(mockConverter);
        when(mockConverter.convert(isNull(), eq(String.class)))
                .thenReturn("nullHandled");

        CharBuffer nullResult = ByteArrayConversions.toCharBuffer(null, mockConverter);
        assertNotNull("Resulting CharBuffer for null input should not be null", nullResult);
        assertEquals("CharBuffer content should match the mocked handling of null",
                "nullHandled", nullResult.toString());

        // Verify that the converter was called exactly once for the null case
        verify(mockConverter, times(1)).convert(isNull(), eq(String.class));
    }
}
