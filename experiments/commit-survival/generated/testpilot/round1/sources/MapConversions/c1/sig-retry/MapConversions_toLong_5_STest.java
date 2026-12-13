package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.MapConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.util.Collections;

/**
 * Tests for {@link MapConversions#toLong(Object, Converter)}.
 */
public class MapConversions_toLong_5_STest {

    @Test
    public void testToLong() {
        // 1. Empty map source should return null (the implementation treats a map without a "value" key as null)
        assertNull("Empty map source must produce null",
                MapConversions.toLong(Collections.emptyMap(), null));

        // 2. Numeric source (Integer) should be converted to its long value
        Integer intVal = 42;
        Long expectedFromInt = 42L;
        assertEquals("Integer should be converted to Long",
                expectedFromInt, MapConversions.toLong(intVal, null));

        // 3. Numeric source (Long) should be returned unchanged
        Long longVal = 1234567890123L;
        assertEquals("Long should be returned unchanged",
                longVal, MapConversions.toLong(longVal, null));

        // 4. String containing a valid long should be parsed
        String numericString = "9876543210";
        Long expectedFromString = 9876543210L;
        assertEquals("Numeric String should be parsed to Long",
                expectedFromString, MapConversions.toLong(numericString, null));

        // 5. String that cannot be parsed should return null
        String badString = "not-a-number";
        assertNull("Non‑numeric String should produce null",
                MapConversions.toLong(badString, null));

        // 6. Custom object conversion via supplied Converter
        Object customObj = new Object();
        Converter mockConverter = Mockito.mock(Converter.class);
        // Stub the converter to return a specific Long when asked to convert the custom object
        Mockito.when(mockConverter.convert(customObj, Long.class)).thenReturn(555L);
        // The MapConversions implementation should delegate to the converter for unknown types
        assertEquals("Converter should be used for unknown types",
                Long.valueOf(555L),
                MapConversions.toLong(customObj, mockConverter));

        // Verify that the mock was indeed called once with the expected arguments
        Mockito.verify(mockConverter, Mockito.times(1)).convert(customObj, Long.class);
    }
}
