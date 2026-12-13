package com.cedarsoftware.util.convert;

import org.junit.Test;
import org.mockito.Mockito;

import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;

/**
 * Tests for {@link MapConversions#toShort(java.util.Map, Converter)}.
 */
public class MapConversions_toShort_3_SBTest {

    @Test
    public void testToShort() {
        // a mock Converter – the implementation of toShort does not use it directly,
        // but the method signature requires a non‑null argument for some code paths.
        Converter mockConverter = Mockito.mock(Converter.class);

        // 1. Direct Short instance – should be returned unchanged.
        Short fromShort = 7;
        Map<String, Object> mapShort = new HashMap<>();
        mapShort.put("value", fromShort);
        Short resultShort = MapConversions.toShort(mapShort, mockConverter);
        assertEquals("Short value should be unchanged", fromShort, resultShort);

        // 2. Integer – should be converted to Short (truncating if necessary).
        Integer fromInt = 12345;
        Map<String, Object> mapInt = new HashMap<>();
        mapInt.put("value", fromInt);
        Short expectedFromInt = fromInt.shortValue();
        Short resultInt = MapConversions.toShort(mapInt, mockConverter);
        assertEquals("Integer should be converted to Short", expectedFromInt, resultInt);

        // 3. String containing a numeric value – should be parsed to Short.
        String fromString = "321";
        Map<String, Object> mapString = new HashMap<>();
        mapString.put("value", fromString);
        Short expectedFromString = Short.valueOf(fromString);
        Short resultString = MapConversions.toShort(mapString, mockConverter);
        assertEquals("String numeric value should be parsed to Short", expectedFromString, resultString);

        // 4. Null input – should return null rather than throwing NPE.
        Short resultNull = MapConversions.toShort(null, mockConverter);
        assertNull("Null input should produce null output", resultNull);
    }
}
