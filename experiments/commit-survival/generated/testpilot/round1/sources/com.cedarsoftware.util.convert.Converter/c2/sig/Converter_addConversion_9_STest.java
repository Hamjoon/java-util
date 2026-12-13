package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.Convert;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link Converter#addConversion(Class, Class, Convert)}.
 */
public class Converter_addConversion_9_STest {

    @Test
    public void testAddConversion() {
        // Create a fresh Converter instance
        Converter converter = new Converter();

        // --------------------------------------------------------------------
        // 1) Add a first conversion (String -> Integer) and verify that the
        //    method returns null (no previous conversion existed).
        // --------------------------------------------------------------------
        @SuppressWarnings("unchecked")
        Convert<String> firstConvert = (Convert<String>) Mockito.mock(Convert.class);
        Mockito.when(firstConvert.convert(Mockito.anyString(), Mockito.eq(Integer.class)))
               .thenReturn(42);

        Convert<?> previous = converter.addConversion(String.class, Integer.class, firstConvert);
        assertNull("First addition should return null because no previous conversion existed", previous);

        // Verify that the converter now uses the supplied conversion function
        Object firstResult = converter.convert("any string", Integer.class);
        assertEquals("Converter should return the value supplied by the mock conversion", 42, firstResult);
        Mockito.verify(firstConvert).convert("any string", Integer.class);

        // --------------------------------------------------------------------
        // 2) Add a second conversion for the same source/target pair.
        //    The method should return the previously registered conversion.
        // --------------------------------------------------------------------
        @SuppressWarnings("unchecked")
        Convert<String> secondConvert = (Convert<String>) Mockito.mock(Convert.class);
        Mockito.when(secondConvert.convert(Mockito.anyString(), Mockito.eq(Integer.class)))
               .thenReturn(99);

        Convert<?> previousSecond = converter.addConversion(String.class, Integer.class, secondConvert);
        assertSame("Second addition should return the first conversion as the previous one", firstConvert, previousSecond);

        // Verify that the new conversion now takes precedence
        Object secondResult = converter.convert("another string", Integer.class);
        assertEquals("Converter should now use the second conversion function", 99, secondResult);
        Mockito.verify(secondConvert).convert("another string", Integer.class);
    }
}
