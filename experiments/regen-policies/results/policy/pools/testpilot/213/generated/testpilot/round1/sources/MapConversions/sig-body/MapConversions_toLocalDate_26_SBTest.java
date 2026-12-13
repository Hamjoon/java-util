package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.MapConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import org.mockito.Mockito;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;

public class MapConversions_toLocalDate_26_SBTest {

    @Test
    public void testToLocalDate() {
        // Arrange – a mock Converter (the implementation under test does not invoke any
        // Converter methods for the simple inputs we are exercising)
        Converter mockConverter = Mockito.mock(Converter.class);

        // 1) Convert from an ISO‑8601 string
        String isoDate = "2023-08-15";
        LocalDate fromString = MapConversions.toLocalDate(isoDate, mockConverter);
        assertNotNull("Result should not be null for a valid ISO date string", fromString);
        assertEquals("Year parsed incorrectly from string", 2023, fromString.getYear());
        assertEquals("Month parsed incorrectly from string", 8, fromString.getMonthValue());
        assertEquals("Day parsed incorrectly from string", 15, fromString.getDayOfMonth());

        // 2) Convert from a map containing year, month and day entries
        Map<String, Object> dateMap = new HashMap<>();
        dateMap.put("year", 2023);
        dateMap.put("month", 8);
        dateMap.put("day", 15);

        LocalDate fromMap = MapConversions.toLocalDate(dateMap, mockConverter);
        assertNotNull("Result should not be null for a valid map", fromMap);
        assertEquals("Year parsed incorrectly from map", 2023, fromMap.getYear());
        assertEquals("Month parsed incorrectly from map", 8, fromMap.getMonthValue());
        assertEquals("Day parsed incorrectly from map", 15, fromMap.getDayOfMonth());

        // Verify that the mock Converter was never interacted with – the method should
        // perform the conversion without delegating to the Converter for these cases.
        Mockito.verifyZeroInteractions(mockConverter);
    }
}
