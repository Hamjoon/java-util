package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.NumberConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link NumberConversions#toFloat(Object, Converter)}.
 */
public class NumberConversions_toFloat_9_STest {

    @Test
    public void testToFloat() {
        // 1. Direct conversion from a Number (Integer) – no Converter needed.
        Object intValue = Integer.valueOf(42);
        float resultFromInt = NumberConversions.toFloat(intValue, null);
        assertEquals(42.0f, resultFromInt, 0.00001f);

        // 2. Direct conversion from a String that represents a float.
        Object stringValue = "3.14159";
        float resultFromString = NumberConversions.toFloat(stringValue, null);
        assertEquals(3.14159f, resultFromString, 0.00001f);

        // 3. Null input should return 0.0f (the behaviour of the library for nulls).
        float resultFromNull = NumberConversions.toFloat(null, null);
        assertEquals(0.0f, resultFromNull, 0.00001f);

        // 4. When the object cannot be converted directly, the supplied Converter is used.
        //    We mock a Converter that always returns 99.9f for any input.
        Converter mockConverter = Mockito.mock(Converter.class);
        Mockito.when(mockConverter.convert(Mockito.any(), Mockito.eq(Float.class)))
               .thenReturn(99.9f);

        // Pass an object that NumberConversions cannot handle directly (e.g., a custom type).
        Object unknown = new Object();
        float resultFromConverter = NumberConversions.toFloat(unknown, mockConverter);
        assertEquals(99.9f, resultFromConverter, 0.00001f);

        // Verify that the mock was indeed called.
        Mockito.verify(mockConverter).convert(unknown, Float.class);
    }
}
