package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.CharBufferConversions;
import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.ConverterOptions;
import java.nio.CharBuffer;
import java.nio.charset.StandardCharsets;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link CharBufferConversions#toByteArray(Object, Converter)}.
 */
public class CharBufferConversions_toByteArray_2_STest {

    @Test
    public void testToByteArray() {
        // Arrange: a CharBuffer containing known characters
        CharBuffer buffer = CharBuffer.wrap("Test");

        // Expected byte array that the mock Converter will return
        byte[] expected = new byte[] { 84, 101, 115, 116 }; // ASCII for "Test"

        // Create a mock ConverterOptions that supplies a charset (required by the implementation)
        ConverterOptions mockOptions = Mockito.mock(ConverterOptions.class);
        Mockito.when(mockOptions.getCharset()).thenReturn(StandardCharsets.UTF_8);

        // Create a mock Converter that returns the expected byte[] when asked to convert the CharBuffer
        @SuppressWarnings("unchecked")
        Converter mockConverter = Mockito.mock(Converter.class);
        Mockito.when(mockConverter.getOptions()).thenReturn(mockOptions);
        Mockito.when(mockConverter.convert(buffer, byte[].class)).thenReturn(expected);

        // Act: invoke the method under test
        byte[] actual = CharBufferConversions.toByteArray(buffer, mockConverter);

        // Assert: the returned array is exactly the one supplied by the mock
        assertArrayEquals(
                "The byte array returned by toByteArray should match the mock's result",
                expected,
                actual
        );

        // Verify that the converter was called exactly once with the correct arguments
        Mockito.verify(mockConverter, Mockito.times(1)).convert(buffer, byte[].class);
        // Also verify that getOptions() was accessed (ensuring our stub is used)
        Mockito.verify(mockConverter, Mockito.times(1)).getOptions();
    }
}
