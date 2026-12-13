package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.ByteArrayConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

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
        Mockito.verifyNoMoreInteractions(mockConverter);
    }
}
