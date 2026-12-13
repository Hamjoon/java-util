package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import com.cedarsoftware.util.convert.Convert;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;

/**
 * Tests for {@link Converter#addConversion(Class, Class, Convert)}.
 */
public class Converter_addConversion_5_SDTest {

    @Test
    public void testAddConversion() {
        // Arrange – obtain a Converter instance (the constructor is private)
        Converter converter = Converter.getInstance();

        // First mock conversion: String -> Integer (returns 123)
        @SuppressWarnings("unchecked")
        Convert<String> firstConversion = (Convert<String>) Mockito.mock(Convert.class);
        Mockito.when(firstConversion.convert(anyString(), eq(Integer.class))).thenReturn(123);

        // Act – add the first conversion
        Convert<?> priorFirst = converter.addConversion(String.class, Integer.class, firstConversion);

        // Assert – there was no previous conversion
        assertNull("The first addition should return null because no prior conversion existed", priorFirst);

        // Verify that the conversion is actually used by the Converter
        Object result1 = converter.convert("any string", Integer.class);
        assertEquals("Converter should use the newly added conversion and return 123", 123, result1);

        // Second mock conversion: String -> Integer (returns 456)
        @SuppressWarnings("unchecked")
        Convert<String> secondConversion = (Convert<String>) Mockito.mock(Convert.class);
        Mockito.when(secondConversion.convert(anyString(), eq(Integer.class))).thenReturn(456);

        // Act – add a second conversion for the same source/target pair
        Convert<?> priorSecond = converter.addConversion(String.class, Integer.class, secondConversion);

        // Assert – the prior conversion returned should be the first one we added
        assertSame("Adding a conversion for an existing pair should return the previous conversion",
                firstConversion, priorSecond);

        // Verify that the new conversion now takes precedence
        Object result2 = converter.convert("any other string", Integer.class);
        assertEquals("Converter should now use the second conversion and return 456", 456, result2);
    }
}
