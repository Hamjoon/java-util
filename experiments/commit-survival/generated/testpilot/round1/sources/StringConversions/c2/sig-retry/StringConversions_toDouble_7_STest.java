package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.StringConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import static org.mockito.ArgumentMatchers.eq;

/**
 * Tests for {@link StringConversions#toDouble(Object, Converter)}.
 */
public class StringConversions_toDouble_7_STest {

    @Test
    public void testToDouble() {
        // 1. Null input should return null (no conversion attempted)
        assertNull(StringConversions.toDouble(null, null));

        // 2. Passing a Double should return the same instance (no conversion)
        Double originalDouble = 5.5;
        assertSame("When the source is already a Double it should be returned unchanged",
                originalDouble, StringConversions.toDouble(originalDouble, null));

        // 3. Passing an Integer should be converted to a Double with the same numeric value
        Integer intValue = 10;
        Double expectedFromInt = Double.valueOf(10.0);
        assertEquals("Integer should be converted to Double preserving the numeric value",
                expectedFromInt, StringConversions.toDouble(intValue, null));

        // 4. Passing a String that cannot be parsed directly should be delegated to the Converter
        Converter mockConverter = Mockito.mock(Converter.class);
        // The actual method in Converter is `convert(Object, Class<T>)`
        Mockito.when(mockConverter.convert(eq("abc"), eq(Double.class))).thenReturn(99.9);

        Double fromString = StringConversions.toDouble("abc", mockConverter);
        assertEquals("String that is not a direct numeric representation should be handled by the Converter",
                Double.valueOf(99.9), fromString);

        // Verify that the mock Converter was used exactly once with the expected arguments
        Mockito.verify(mockConverter).convert(eq("abc"), eq(Double.class));
        Mockito.verifyNoMoreInteractions(mockConverter);
    }
}
