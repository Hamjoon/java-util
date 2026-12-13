package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.CharBufferConversions;
import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.ConverterOptions;
import org.junit.Test;

import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class CharBufferConversions_toByteBuffer_3_STest {

    @Test
    public void testToByteBuffer() {
        // Arrange: create a mock Converter and define its behaviour
        String input = "hello";
        Converter converter = mock(Converter.class);

        // Mock the ConverterOptions that the conversion code expects
        ConverterOptions options = mock(ConverterOptions.class);
        when(options.getCharset()).thenReturn(StandardCharsets.UTF_8);
        when(converter.getOptions()).thenReturn(options);

        // The expected ByteBuffer that the mock Converter will return
        ByteBuffer expected = ByteBuffer.wrap(new byte[]{10, 20, 30});
        when(converter.convert(input, ByteBuffer.class)).thenReturn(expected);

        // Act: invoke the method under test
        ByteBuffer result = CharBufferConversions.toByteBuffer(input, converter);

        // Assert: the result should be exactly the ByteBuffer supplied by the mock
        assertSame("Returned ByteBuffer should be the one provided by the converter", expected, result);

        // Verify that the converter was called once with the correct arguments
        verify(converter, times(1)).convert(input, ByteBuffer.class);
        // Also verify that the options were accessed (helps ensure the NPE fix is exercised)
        verify(converter, times(1)).getOptions();
        verify(options, times(1)).getCharset();
    }
}
