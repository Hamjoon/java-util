package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.MapConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import org.mockito.Mockito;

import java.time.Year;
import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;

public class MapConversions_toYear_40_STest {

    @Test
    public void testToYear() {
        // Create a mock Converter for the cases where MapConversions must delegate conversion.
        Converter converter = Mockito.mock(Converter.class);

        // Custom object that will be converted via the mock Converter.
        Object customObj = new Object();
        Year customYear = Year.of(1999);
        Mockito.when(converter.convert(customObj, Year.class)).thenReturn(customYear);

        // -----------------------------------------------------------------
        // 1. Null map should return null (the method guards against a null map).
        // -----------------------------------------------------------------
        assertNull("Null map must produce null", MapConversions.toYear(null, "anyKey", converter));

        // -----------------------------------------------------------------
        // 2. Input already a Year should be returned unchanged.
        // -----------------------------------------------------------------
        Map<String, Object> map = new HashMap<>();
        Year year2025 = Year.of(2025);
        map.put("yearKey", year2025);
        assertSame("Year instance should be returned as‑is",
                year2025,
                MapConversions.toYear(map, "yearKey", converter));

        // -----------------------------------------------------------------
        // 3. Integer input should be converted to a Year via its int value.
        // -----------------------------------------------------------------
        map.clear();
        Integer int2024 = 2024;
        map.put("intKey", int2024);
        Year fromInt = MapConversions.toYear(map, "intKey", converter);
        assertEquals("Integer 2024 should become Year.of(2024)",
                Year.of(2024),
                fromInt);

        // -----------------------------------------------------------------
        // 4. String input should be parsed into a Year.
        // -----------------------------------------------------------------
        map.clear();
        String str2023 = "2023";
        map.put("stringKey", str2023);
        Year fromString = MapConversions.toYear(map, "stringKey", converter);
        assertEquals("String \"2023\" should parse to Year.of(2023)",
                Year.of(2023),
                fromString);

        // -----------------------------------------------------------------
        // 5. An arbitrary object should be delegated to the Converter.
        // -----------------------------------------------------------------
        map.clear();
        map.put("customKey", customObj);
        Year fromCustom = MapConversions.toYear(map, "customKey", converter);
        assertSame("Custom object should be converted via the mock Converter",
                customYear,
                fromCustom);
    }
}
