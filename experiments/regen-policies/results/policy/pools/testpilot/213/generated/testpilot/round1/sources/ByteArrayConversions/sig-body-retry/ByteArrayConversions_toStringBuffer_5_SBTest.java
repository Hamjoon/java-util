package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.ByteArrayConversions;
import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.ConverterOptions;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.nio.charset.StandardCharsets;

/**
 * Tests the {@code ByteArrayConversions.toStringBuffer(Object, Converter)} method.
 */
public class ByteArrayConversions_toStringBuffer_5_SBTest {

    @Test
    public void testToStringBuffer() {
        // Arrange – create a mock Converter that will be asked to convert a byte array to a String
        Converter mockConverter = Mockito.mock(Converter.class);
        ConverterOptions mockOptions = Mockito.mock(ConverterOptions.class);

        // ByteArrayConversions uses converter.getOptions().getCharset(), so stub those calls
        Mockito.when(mockConverter.getOptions()).thenReturn(mockOptions);
        Mockito.when(mockOptions.getCharset()).thenReturn(StandardCharsets.UTF_8);

        byte[] source = new byte[] { 10, 20, 30 };
        String expectedString = "converted-byte-array";

        // The Converter contract used by ByteArrayConversions is: convert(Object, Class<T>)
        Mockito.when(mockConverter.convert(source, String.class)).thenReturn(expectedString);

        // Act – invoke the method under test
        StringBuffer result = ByteArrayConversions.toStringBuffer(source, mockConverter);

        // Assert – the returned StringBuffer must contain exactly the string supplied by the mock
        assertEquals(new StringBuffer(expectedString), result);

        // Verify – the mock Converter must have been called once with the correct arguments
        Mockito.verify(mockConverter, Mockito.times(1)).convert(source, String.class);
        // Also verify that the options were accessed (optional, but ensures no NPE)
        Mockito.verify(mockConverter, Mockito.times(1)).getOptions();
        Mockito.verify(mockOptions, Mockito.times(1)).getCharset();
    }
}
