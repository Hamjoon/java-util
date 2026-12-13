package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.ByteBufferConversions;
import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.ConverterOptions;
import org.junit.Test;

import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class ByteBufferConversions_toCharArray_5_SBTest {

    @Test
    public void testToCharArray() {
        // Prepare a ByteBuffer containing the ASCII bytes for "ABC"
        byte[] bytes = new byte[] {65, 66, 67}; // 'A', 'B', 'C'
        ByteBuffer buffer = ByteBuffer.wrap(bytes);

        // Mock a Converter that converts a Byte (or Number) to a Character by casting the byte value
        Converter converter = mock(Converter.class);
        // Mock the ConverterOptions so that getCharset() does not return null
        ConverterOptions options = mock(ConverterOptions.class);
        when(options.getCharset()).thenReturn(StandardCharsets.UTF_8);
        when(converter.getOptions()).thenReturn(options);

        // Define the conversion behaviour
        when(converter.convert(any(), eq(Character.class))).thenAnswer(invocation -> {
            Object src = invocation.getArgument(0);
            if (src instanceof Byte) {
                return (char) ((Byte) src).byteValue();
            }
            if (src instanceof Number) {
                return (char) ((Number) src).intValue();
            }
            // fallback – not expected in this test
            return null;
        });

        // Call the method under test
        char[] result = ByteBufferConversions.toCharArray(buffer, converter);

        // Verify the result is the expected char array
        char[] expected = new char[] {'A', 'B', 'C'};
        assertArrayEquals("The char array should match the converted bytes", expected, result);

        // Verify that the converter was invoked exactly three times (once per byte)
        verify(converter, times(3)).convert(any(), eq(Character.class));
    }
}
