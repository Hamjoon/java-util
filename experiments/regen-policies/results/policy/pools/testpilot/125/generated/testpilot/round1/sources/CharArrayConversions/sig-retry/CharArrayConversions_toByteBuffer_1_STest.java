package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.CharArrayConversions;
import org.junit.Test;

import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class CharArrayConversions_toByteBuffer_1_STest {

    @Test
    public void testToByteBuffer() {
        // Arrange – a simple char array and the expected byte representation (UTF‑8)
        char[] source = new char[] { 'J', 'u', 'n', 'i', 't' };
        byte[] expectedBytes = new String(source).getBytes(StandardCharsets.UTF_8);

        // Mock a Converter that the CharArrayConversions class will delegate to.
        // The real implementation calls converter.convert(Object, Class<byte[]>)
        // and also accesses converter.getOptions().getCharset().
        Converter mockConverter = mock(Converter.class);
        ConverterOptions mockOptions = mock(ConverterOptions.class);

        // Stub the charset lookup used inside CharArrayConversions
        when(mockOptions.getCharset()).thenReturn(StandardCharsets.UTF_8);
        when(mockConverter.getOptions()).thenReturn(mockOptions);

        // Stub the conversion from char[] to byte[]
        when(mockConverter.convert(source, byte[].class)).thenReturn(expectedBytes);

        // Act – invoke the method under test
        ByteBuffer result = CharArrayConversions.toByteBuffer(source, mockConverter);

        // Assert – the ByteBuffer should contain exactly the expected bytes
        assertNotNull("Resulting ByteBuffer must not be null", result);
        assertEquals("ByteBuffer should have the same length as the expected byte array",
                     expectedBytes.length, result.remaining());

        byte[] actual = new byte[result.remaining()];
        result.get(actual);
        assertArrayEquals("ByteBuffer contents must match the expected UTF‑8 bytes",
                          expectedBytes, actual);

        // Verify that the mock was used exactly as we expect
        verify(mockConverter, times(1)).convert(source, byte[].class);
        verify(mockConverter, times(1)).getOptions();
        verify(mockOptions, times(1)).getCharset();
        verifyNoMoreInteractions(mockConverter, mockOptions);
    }
}
