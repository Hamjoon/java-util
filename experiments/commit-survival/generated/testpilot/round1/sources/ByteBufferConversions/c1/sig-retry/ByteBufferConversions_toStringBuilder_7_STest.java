package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.ConverterOptions;
import com.cedarsoftware.util.convert.ByteBufferConversions;
import org.junit.Test;
import org.mockito.Mockito;

import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;

import static org.junit.Assert.*;

public class ByteBufferConversions_toStringBuilder_7_STest {

    @Test
    public void testToStringBuilder() {
        // Arrange: a ByteBuffer containing the UTF‑8 bytes for "Hello World"
        byte[] data = "Hello World".getBytes(StandardCharsets.UTF_8);
        ByteBuffer buffer = ByteBuffer.wrap(data);

        // Mock a Converter that returns a non‑null ConverterOptions with UTF‑8 charset.
        Converter mockConverter = Mockito.mock(Converter.class);
        ConverterOptions mockOptions = Mockito.mock(ConverterOptions.class);
        Mockito.when(mockConverter.getOptions()).thenReturn(mockOptions);
        Mockito.when(mockOptions.getCharset()).thenReturn(StandardCharsets.UTF_8);

        // Act: invoke the method under test
        StringBuilder result = ByteBufferConversions.toStringBuilder(buffer, mockConverter);

        // Assert: the result must be a non‑null StringBuilder with the expected content
        assertNotNull("Resulting StringBuilder should not be null", result);
        assertEquals("StringBuilder content should match the original bytes",
                "Hello World", result.toString());

        // Verify that the mock Converter was never used for any conversion work.
        // Only getOptions()/getCharset() may be called, which we have already stubbed.
        Mockito.verifyNoMoreInteractions(mockConverter);
    }
}
