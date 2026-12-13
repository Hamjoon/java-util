package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.CompactLinkedMap;
import com.cedarsoftware.util.convert.MapConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;

import java.time.LocalDateTime;
import java.util.Map;

import static org.junit.Assert.*;

public class LocalDateTimeConversions_toMap_17_SBTest {

    @Test
    public void testToMap() {
        // Arrange: create a known LocalDateTime instance
        LocalDateTime ldt = LocalDateTime.of(2023, 5, 17, 13, 45, 30);

        // Act: invoke the method under test (converter argument is not used)
        Map<?, ?> result = LocalDateTimeConversions.toMap(ldt, (Converter) null);

        // Assert: result is a non‑null map with exactly two entries
        assertNotNull("Resulting map should not be null", result);
        assertEquals("Map should contain exactly two entries", 2, result.size());

        // Verify DATE key/value
        Object dateKey = MapConversions.DATE;
        Object timeKey = MapConversions.TIME;

        assertTrue("Map should contain DATE key", result.containsKey(dateKey));
        assertTrue("Map should contain TIME key", result.containsKey(timeKey));

        assertEquals("Date string should match LocalDate part of LocalDateTime",
                ldt.toLocalDate().toString(),
                result.get(dateKey));

        assertEquals("Time string should match LocalTime part of LocalDateTime",
                ldt.toLocalTime().toString(),
                result.get(timeKey));

        // Additionally, ensure the map implementation is CompactLinkedMap (optional sanity check)
        assertTrue("Map implementation should be CompactLinkedMap",
                result instanceof CompactLinkedMap);
    }
}
