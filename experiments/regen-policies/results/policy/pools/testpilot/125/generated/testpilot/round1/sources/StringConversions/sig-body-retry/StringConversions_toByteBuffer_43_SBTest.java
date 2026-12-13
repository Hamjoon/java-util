package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.StringConversions;
import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.ConverterOptions;
import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link StringConversions#toByteBuffer(Object, Converter)}.
 */
public class StringConversions_toByteBuffer_43_SBTest {

    @Test
    public void testToByteBuffer() {
        // Arrange – a sample source object and the byte[] we expect the converter to produce
        String source = "hello world";
        byte[] expectedBytes = new byte[] { 0x01, 0x02, 0x03, 0x04, 0x05 };

        // Create a mock Converter that returns the expected byte[] when asked to convert the source
        Converter mockConverter = Mockito.mock(Converter.class);
        Mockito.when(mockConverter.convert(source, byte[].class)).thenReturn(expectedBytes);

        // The StringConversions implementation also asks the converter for its options
        // (specifically the charset).  Provide a non‑null options object to avoid NPE.
        ConverterOptions mockOptions = Mockito.mock(ConverterOptions.class);
        Mockito.when(mockOptions.getCharset()).thenReturn(StandardCharsets.UTF_8);
        Mockito.when(mockConverter.getOptions()).thenReturn(mockOptions);

        // Act – invoke the method under test
        ByteBuffer result = StringConversions.toByteBuffer(source, mockConverter);

        // Assert – the ByteBuffer should wrap the exact byte[] returned by the converter
        assertNotNull("Resulting ByteBuffer must not be null", result);
        assertEquals("ByteBuffer should contain the same number of bytes as the expected array",
                     expectedBytes.length, result.remaining());

        byte[] actualBytes = new byte[result.remaining()];
        result.get(actualBytes);
        assertArrayEquals("ByteBuffer contents must match the bytes supplied by the Converter",
                          expectedBytes, actualBytes);
    }
}
