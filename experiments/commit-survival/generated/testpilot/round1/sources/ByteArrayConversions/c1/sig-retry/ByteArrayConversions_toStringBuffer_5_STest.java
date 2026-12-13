package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.ConverterOptions;
import org.junit.Test;
import org.mockito.Mockito;

import java.nio.charset.StandardCharsets;

import static org.junit.Assert.*;

/**
 * Tests the {@code ByteArrayConversions.toStringBuffer(Object, Converter)} method.
 */
public class ByteArrayConversions_toStringBuffer_5_STest {

    @Test
    public void testToStringBuffer() {
        // ----- Arrange -------------------------------------------------------
        // Input byte array that should be turned into the string "hello world".
        byte[] input = "hello world".getBytes();

        // Mock a Converter that will be asked to convert the byte[] to a String.
        Converter mockConverter = Mockito.mock(Converter.class);
        // Mock the ConverterOptions to avoid NPE when the implementation asks for charset.
        ConverterOptions mockOptions = Mockito.mock(ConverterOptions.class);
        Mockito.when(mockOptions.getCharset()).thenReturn(StandardCharsets.UTF_8);
        Mockito.when(mockConverter.getOptions()).thenReturn(mockOptions);

        // Stub the conversion of the byte[] to a String.
        Mockito.when(mockConverter.convert(Mockito.eq(input), Mockito.eq(String.class)))
               .thenReturn("hello world");

        // ----- Act -----------------------------------------------------------
        StringBuffer result = ByteArrayConversions.toStringBuffer(input, mockConverter);

        // ----- Assert --------------------------------------------------------
        // The method must return a non‑null StringBuffer containing the expected text.
        assertNotNull("Resulting StringBuffer should not be null", result);
        assertEquals("Resulting StringBuffer should contain the converted string",
                     "hello world", result.toString());

        // Verify that the converter was invoked exactly once with the expected arguments.
        Mockito.verify(mockConverter, Mockito.times(1))
               .convert(Mockito.eq(input), Mockito.eq(String.class));
        Mockito.verify(mockConverter, Mockito.times(1)).getOptions();
        Mockito.verifyNoMoreInteractions(mockConverter);
    }
}
