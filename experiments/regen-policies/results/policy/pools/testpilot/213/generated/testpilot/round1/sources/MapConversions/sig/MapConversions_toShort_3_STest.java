package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.MapConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

public class MapConversions_toShort_3_STest {

    @Test
    public void testToShort() {
        // Create a mock Converter – it will only be used for the non‑convertible case.
        Converter mockConverter = Mockito.mock(Converter.class);

        // 1. null input should return null (converter not invoked)
        assertNull(MapConversions.toShort(null, mockConverter));

        // 2. Input already a Short should be returned unchanged
        Short shortValue = 123;
        assertEquals(shortValue, MapConversions.toShort(shortValue, mockConverter));

        // 3. Numeric types (e.g., Integer) should be converted via shortValue()
        Integer intValue = 456;
        Short expectedFromInt = intValue.shortValue();
        assertEquals(expectedFromInt, MapConversions.toShort(intValue, mockConverter));

        // 4. String containing a valid short literal should be parsed
        String numericString = "789";
        Short expectedFromString = Short.valueOf((short) 789);
        assertEquals(expectedFromString, MapConversions.toShort(numericString, mockConverter));

        // 5. Non‑convertible object should delegate to the supplied Converter
        Object unknown = new Object();
        Short delegatedResult = 321;
        Mockito.when(mockConverter.convert(unknown, Short.class)).thenReturn(delegatedResult);

        assertEquals(delegatedResult, MapConversions.toShort(unknown, mockConverter));
        Mockito.verify(mockConverter).convert(unknown, Short.class);
    }
}
