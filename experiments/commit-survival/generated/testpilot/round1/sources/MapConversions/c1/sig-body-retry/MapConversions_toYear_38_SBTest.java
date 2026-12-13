package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.CompactLinkedMap;
import java.time.Year;
import java.util.Map;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link MapConversions#toYear(Object, Converter)}.
 */
public class MapConversions_toYear_38_SBTest {

    @Test
    public void testToYearWithValidKeys() {
        // Arrange – a mock Converter that simply returns a Year based on the supplied value
        Converter converter = Mockito.mock(Converter.class);
        Mockito.when(converter.convert(Mockito.eq(2020), Mockito.eq(Year.class)))
               .thenReturn(Year.of(2020));
        Mockito.when(converter.convert(Mockito.eq("2021"), Mockito.eq(Year.class)))
               .thenReturn(Year.of(2021));

        // 1️⃣ Map containing an Integer year value
        Map<String, Object> intMap = new CompactLinkedMap<>();
        intMap.put("year", 2020);
        Year resultFromInt = MapConversions.toYear(intMap, converter);
        assertEquals("Year should be converted from integer value", Year.of(2020), resultFromInt);

        // 2️⃣ Map containing a String year value
        Map<String, Object> strMap = new CompactLinkedMap<>();
        strMap.put("year", "2021");
        Year resultFromStr = MapConversions.toYear(strMap, converter);
        assertEquals("Year should be converted from string value", Year.of(2021), resultFromStr);
    }

    @Test
    public void testToYearMissingKeyThrowsException() {
        // Arrange – a mock Converter (won't be used because the map is invalid)
        Converter converter = Mockito.mock(Converter.class);

        // 3️⃣ Map without the expected key – should throw IllegalArgumentException
        Map<String, Object> emptyMap = new CompactLinkedMap<>();
        try {
            MapConversions.toYear(emptyMap, converter);
            fail("Expected IllegalArgumentException when map does not contain a required key");
        } catch (IllegalArgumentException e) {
            // Verify that the exception message mentions the required keys
            assertTrue(e.getMessage().contains("[year]"));
            assertTrue(e.getMessage().contains("[value]"));
            assertTrue(e.getMessage().contains("[_v]"));
        }
    }
}
