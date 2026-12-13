package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.CompactLinkedMap;
import org.junit.Test;
import org.mockito.Mockito;

import java.time.YearMonth;
import java.util.Map;

import static org.junit.Assert.*;

public class YearMonthConversions_toMap_1_SBTest {

    @Test
    public void testToMap() {
        // Arrange: create a YearMonth instance and a mock Converter (not used by the method)
        YearMonth yearMonth = YearMonth.of(2023, 5);
        Converter mockConverter = Mockito.mock(Converter.class);

        // Act: invoke the static toMap method
        Map<String, Object> result = YearMonthConversions.toMap(yearMonth, mockConverter);

        // Assert: result is a non‑null CompactLinkedMap with the expected entries
        assertNotNull("Resulting map should not be null", result);
        assertTrue("Resulting map should be an instance of CompactLinkedMap",
                result instanceof CompactLinkedMap);
        assertEquals("Map should contain exactly two entries", 2, result.size());
        assertEquals("Year entry should match the YearMonth's year", 2023, result.get("year"));
        assertEquals("Month entry should match the YearMonth's month value", 5, result.get("month"));
    }
}
