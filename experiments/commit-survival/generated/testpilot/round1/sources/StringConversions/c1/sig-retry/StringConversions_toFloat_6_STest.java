package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.StringConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link StringConversions#toFloat(Object, Converter)}.
 */
public class StringConversions_toFloat_6_STest {

    @Test
    public void testToFloat() {
        // 1. null input should return 0.0f (as per current implementation)
        assertEquals(Float.valueOf(0.0f), StringConversions.toFloat(null, null));

        // 2. String that represents a float should be parsed correctly
        assertEquals(Float.valueOf(12.34f), StringConversions.toFloat("12.34", null));

        // 3. Passing a Float instance should return an equal Float (instance identity is not guaranteed)
        Float originalFloat = 7.89f;
        assertEquals(originalFloat, StringConversions.toFloat(originalFloat, null));

        // 4. Passing a Double instance should be converted to Float
        Double doubleValue = 3.21;
        assertEquals(Float.valueOf(3.21f), StringConversions.toFloat(doubleValue, null));

        // 5. When the source object is not directly convertible, the supplied Converter must be used
        Object customObject = new Object();
        Converter mockConverter = Mockito.mock(Converter.class);
        // Simulate the converter returning a specific Float for the custom object
        Mockito.when(mockConverter.convert(customObject, Float.class)).thenReturn(9.99f);

        Float converted = StringConversions.toFloat(customObject, mockConverter);
        assertEquals(Float.valueOf(9.99f), converted);
        // Verify that the converter was indeed invoked with the expected arguments
        Mockito.verify(mockConverter).convert(customObject, Float.class);
    }
}
