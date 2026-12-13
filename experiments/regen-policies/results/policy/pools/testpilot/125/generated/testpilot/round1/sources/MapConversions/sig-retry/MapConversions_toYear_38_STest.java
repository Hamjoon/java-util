package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.MapConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.time.Year;
import java.util.HashMap;
import java.util.Map;

/**
 * Fixed test for {@link MapConversions#toYear(Object, Converter)}.
 *
 * The original test passed raw values (String, Integer, Date, etc.) directly to {@code toYear},
 * but the current implementation of {@code MapConversions.toYear} expects a {@code Map}
 * containing a {@code "year"} entry (or a nested map that can be resolved recursively).
 * Passing a raw value caused a {@code ClassCastException} because the method tried to cast
 * the argument to {@code Map} without checking its type.
 *
 * This test now supplies the appropriate map structures and verifies the conversion
 * logic, as well as the fallback to a supplied {@link Converter} for unknown types.
 */
public class MapConversions_toYear_38_STest {

    @Test
    public void testToYear() {
        // Create a mock Converter – it will be used only for the fallback case.
        Converter mockConverter = Mockito.mock(Converter.class);

        // 1. Conversion from a Map containing a String year value
        Map<String, Object> mapFromString = new HashMap<>();
        mapFromString.put("year", "2020");
        assertEquals(Year.of(2020), MapConversions.toYear(mapFromString, mockConverter));

        // 2. Conversion from a Map containing a Number year value
        Map<String, Object> mapFromNumber = new HashMap<>();
        mapFromNumber.put("year", 2021);
        assertEquals(Year.of(2021), MapConversions.toYear(mapFromNumber, mockConverter));

        // 3. When the object is already a Year, the same instance should be returned
        Year alreadyYear = Year.of(2025);
        assertSame(alreadyYear, MapConversions.toYear(alreadyYear, mockConverter));

        // 4. Fallback to the provided Converter for an unknown type
        Year expectedFromConverter = Year.of(1999);
        Mockito.when(mockConverter.convert(Mockito.any(), Mockito.eq(Year.class)))
               .thenReturn(expectedFromConverter);

        Object unknown = new Object();
        Year result = MapConversions.toYear(unknown, mockConverter);
        assertEquals(expectedFromConverter, result);
        Mockito.verify(mockConverter, Mockito.times(1)).convert(unknown, Year.class);
    }
}
