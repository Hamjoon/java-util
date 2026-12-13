package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.MapConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import org.mockito.Mockito;

import java.time.Year;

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

        // 1. Null input should return null.
        assertNull("Null input must produce null", MapConversions.toYear(null, converter));

        // 2. Input already a Year should be returned unchanged.
        Year year2025 = Year.of(2025);
        assertSame("Year instance should be returned as‑is", year2025, MapConversions.toYear(year2025, converter));

        // 3. Integer input should be converted to a Year via its int value.
        Integer int2024 = 2024;
        Year fromInt = MapConversions.toYear(int2024, converter);
        assertEquals("Integer 2024 should become Year.of(2024)", Year.of(2024), fromInt);

        // 4. String input should be parsed into a Year.
        String str2023 = "2023";
        Year fromString = MapConversions.toYear(str2023, converter);
        assertEquals("String \"2023\" should parse to Year.of(2023)", Year.of(2023), fromString);

        // 5. An arbitrary object should be delegated to the Converter.
        Year fromCustom = MapConversions.toYear(customObj, converter);
        assertSame("Custom object should be converted via the mock Converter", customYear, fromCustom);
    }
}
