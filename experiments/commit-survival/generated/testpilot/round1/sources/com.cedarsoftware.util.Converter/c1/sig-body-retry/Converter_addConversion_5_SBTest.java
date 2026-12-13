package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import com.cedarsoftware.util.convert.Convert;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests the {@code Converter#addConversion(Class<?>, Class<?>, Convert<?>)} method.
 */
public class Converter_addConversion_5_SBTest {

    @Test
    public void testAddConversion() {
        // Arrange – obtain a Converter instance via the public API
        Converter converter = Converter.getInstance();

        // Create a mock Convert that pretends to convert any String into the Integer 42.
        // The Convert interface defines: T convert(Object source, Converter converter)
        @SuppressWarnings("unchecked")
        Convert<Integer> mockConvert = (Convert<Integer>) Mockito.mock(Convert.class);
        Mockito.when(mockConvert.convert(Mockito.any(), Mockito.any()))
               .thenReturn(42);

        // Act – add the conversion to the Converter
        Convert<?> returned = converter.addConversion(String.class, Integer.class, mockConvert);

        // Assert – the method should return the same Convert instance that was supplied
        assertSame("addConversion should return the supplied Convert instance", mockConvert, returned);

        // Use the newly‑registered conversion and verify the result
        Integer result = converter.convert("any string", Integer.class);
        assertEquals("The conversion should produce the mocked value 42",
                     Integer.valueOf(42), result);

        // Verify that the mock Convert was actually invoked with the original source value
        // and the same Converter instance that performed the conversion.
        Mockito.verify(mockConvert).convert("any string", converter);
    }
}
