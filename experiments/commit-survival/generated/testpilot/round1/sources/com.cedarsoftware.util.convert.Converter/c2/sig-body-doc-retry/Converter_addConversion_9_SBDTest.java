package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.ConverterOptions;
import com.cedarsoftware.util.convert.Convert;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link Converter#addConversion(Class, Class, Convert)}.
 */
public class Converter_addConversion_9_SBDTest {

    @Test
    public void testAddConversion() {
        // Create a fresh Converter instance with default options
        ConverterOptions options = new ConverterOptions();
        Converter converter = new Converter(options);

        // First mock conversion (String -> Integer)
        @SuppressWarnings("unchecked")
        Convert<Object> mock1 = (Convert<Object>) Mockito.mock(Convert.class);
        // Second mock conversion (String -> Integer) – will replace the first
        @SuppressWarnings("unchecked")
        Convert<Object> mock2 = (Convert<Object>) Mockito.mock(Convert.class);

        // Adding the first conversion should return null (no prior conversion)
        Convert<?> prior1 = converter.addConversion(String.class, Integer.class, mock1);
        assertNull("First addition should return null", prior1);

        // Adding a second conversion for the same source/target pair should return the previous one
        Convert<?> prior2 = converter.addConversion(String.class, Integer.class, mock2);
        assertSame("Second addition should return the first mock", mock1, prior2);

        // Verify that the latest conversion is used by the Converter
        Mockito.when(mock2.convert(Mockito.eq("123"), Mockito.any(Converter.class))).thenReturn(123);
        Object result = converter.convert("123", Integer.class);
        assertEquals("Converter should use the latest conversion function", 123, result);

        // Test primitive handling: add conversion from int (primitive) to String
        @SuppressWarnings("unchecked")
        Convert<Object> mock3 = (Convert<Object>) Mockito.mock(Convert.class);
        Mockito.when(mock3.convert(Mockito.eq(7), Mockito.any(Converter.class))).thenReturn("seven");
        converter.addConversion(int.class, String.class, mock3);

        Object primResult = converter.convert(7, String.class);
        assertEquals("Converter should handle primitive source types", "seven", primResult);
    }
}
