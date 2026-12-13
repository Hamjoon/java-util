package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.CompactLinkedMap;
import org.junit.Test;
import org.mockito.Mockito;

import java.time.MonthDay;
import java.util.Map;

import static org.junit.Assert.*;

public class MonthDayConversions_toMap_1_SBTest {

    @Test
    public void testToMap() {
        // Arrange: create a MonthDay instance and a mock Converter (the method does not use it)
        MonthDay monthDay = MonthDay.of(12, 25); // December 25th
        Converter converter = Mockito.mock(Converter.class);

        // Act: invoke the static conversion method
        Map<String, Object> result = MonthDayConversions.toMap(monthDay, converter);

        // Assert: result is a non‑null map with the expected contents
        assertNotNull("Resulting map should not be null", result);
        assertTrue("Result should be an instance of CompactLinkedMap",
                result instanceof CompactLinkedMap);
        assertEquals("Map should contain exactly two entries", 2, result.size());

        // Verify the individual entries
        assertEquals("Day value should match the MonthDay's day of month",
                25, result.get("day"));
        assertEquals("Month value should match the MonthDay's month value",
                12, result.get("month"));
    }
}
