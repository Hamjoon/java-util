package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.MapConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;

public class MapConversions_toShort_3_STest {

    @Test
    public void testToShort() {
        // Mock Converter – it will only be used for the non‑convertible case.
        Converter mockConverter = Mockito.mock(Converter.class);

        // Prepare a map that will hold the test values.
        Map<String, Object> map = new HashMap<>();

        // -----------------------------------------------------------------
        // 1. Null value should return null (converter not invoked)
        // -----------------------------------------------------------------
        map.put("nullValue", null);
        assertNull(MapConversions.toShort(map, "nullValue", mockConverter));
        // No interaction with the mock for a null entry.
        Mockito.verifyNoInteractions(mockConverter);

        // -----------------------------------------------------------------
        // 2. Input already a Short should be returned unchanged
        // -----------------------------------------------------------------
        Short shortValue = 123;
        map.put("shortValue", shortValue);
        assertEquals(shortValue, MapConversions.toShort(map, "shortValue", mockConverter));

        // -----------------------------------------------------------------
        // 3. Numeric types (e.g., Integer) should be converted via shortValue()
        // -----------------------------------------------------------------
        Integer intValue = 456;
        Short expectedFromInt = intValue.shortValue();
        map.put("intValue", intValue);
        assertEquals(expectedFromInt, MapConversions.toShort(map, "intValue", mockConverter));

        // -----------------------------------------------------------------
        // 4. String containing a valid short literal should be parsed
        // -----------------------------------------------------------------
        String numericString = "789";
        Short expectedFromString = Short.valueOf((short) 789);
        map.put("stringValue", numericString);
        assertEquals(expectedFromString, MapConversions.toShort(map, "stringValue", mockConverter));

        // -----------------------------------------------------------------
        // 5. Non‑convertible object should delegate to the supplied Converter
        // -----------------------------------------------------------------
        Object unknown = new Object();
        map.put("unknownValue", unknown);
        Short delegatedResult = 321;
        Mockito.when(mockConverter.convert(unknown, Short.class)).thenReturn(delegatedResult);

        assertEquals(delegatedResult, MapConversions.toShort(map, "unknownValue", mockConverter));
        Mockito.verify(mockConverter).convert(unknown, Short.class);
    }
}
