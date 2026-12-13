package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.ByteBufferConversions;
import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.ConverterOptions;
import org.junit.Test;
import static org.junit.Assert.assertArrayEquals;
import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import org.mockito.Mockito;

public class ByteBufferConversions_toCharArray_5_STest {

    @Test
    public void testToCharArray() {
        // Arrange: create a ByteBuffer containing the UTF‑8 bytes for the string "hello"
        String original = "hello";
        byte[] bytes = original.getBytes(StandardCharsets.UTF_8);
        ByteBuffer buffer = ByteBuffer.wrap(bytes);

        // A mock Converter is supplied – the conversion of a ByteBuffer should not delegate to it,
        // but the method under test reads the charset from the Converter's options, so we must
        // stub those calls.
        Converter mockConverter = Mockito.mock(Converter.class);
        ConverterOptions mockOptions = Mockito.mock(ConverterOptions.class);
        Mockito.when(mockConverter.getOptions()).thenReturn(mockOptions);
        Mockito.when(mockOptions.getCharset()).thenReturn(StandardCharsets.UTF_8);

        // Act: invoke the method under test
        char[] result = ByteBufferConversions.toCharArray(buffer, mockConverter);

        // Assert: the resulting char array matches the original characters
        char[] expected = original.toCharArray();
        assertArrayEquals(
                "The char array produced from the ByteBuffer does not match the expected characters",
                expected,
                result);

        // Verify that the mock Converter was never used for any conversion logic
        Mockito.verifyNoMoreInteractions(mockConverter, mockOptions);
    }
}
