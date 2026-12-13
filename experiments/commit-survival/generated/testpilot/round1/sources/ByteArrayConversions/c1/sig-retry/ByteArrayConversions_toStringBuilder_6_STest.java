package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import org.mockito.Mockito;

import java.nio.charset.StandardCharsets;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class ByteArrayConversions_toStringBuilder_6_STest {

    @Test
    public void testToStringBuilder() {
        // Arrange: a byte array that represents a simple ASCII string
        byte[] data = "Hello World".getBytes(StandardCharsets.UTF_8);

        // Mock the Converter and its options so that getCharset() returns UTF‑8
        Converter mockConverter = mock(Converter.class);
        ConverterOptions mockOptions = mock(ConverterOptions.class);
        when(mockConverter.getOptions()).thenReturn(mockOptions);
        when(mockOptions.getCharset()).thenReturn(StandardCharsets.UTF_8);

        // Act: invoke the method under test
        StringBuilder result = ByteArrayConversions.toStringBuilder(data, mockConverter);

        // Assert: the returned StringBuilder contains the expected text
        assertNotNull("Result should not be null for non‑null input", result);
        assertEquals("Hello World", result.toString());

        // Verify: only the charset lookup should have been performed – no actual conversion logic
        verify(mockConverter, times(1)).getOptions();
        verify(mockOptions, times(1)).getCharset();
        verifyNoMoreInteractions(mockConverter, mockOptions);

        // Additional check: a null source should yield null without touching the converter
        assertNull("Result should be null when source is null",
                ByteArrayConversions.toStringBuilder(null, mockConverter));

        // The converter must not be consulted again for the null case
        verifyNoMoreInteractions(mockConverter, mockOptions);
    }
}
