package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.LocalDateConversions;
import com.cedarsoftware.util.CompactLinkedMap;
import org.junit.Test;
import static org.junit.Assert.*;
import java.time.LocalDate;
import java.util.Map;

public class LocalDateConversions_toMap_15_STest {

    @Test
    public void testToMap() {
        // Arrange – a known LocalDate instance
        LocalDate date = LocalDate.of(2021, 12, 31);

        // Act – convert the LocalDate to a Map using the static method
        Map<String, Object> result = LocalDateConversions.toMap(date, null);

        // Assert – the result is not null and has the expected structure
        assertNotNull("Resulting map should not be null", result);
        assertTrue("Resulting map should be a CompactLinkedMap",
                result instanceof CompactLinkedMap);
        assertEquals("Map should contain exactly three entries", 3, result.size());

        // Verify each expected key/value pair
        assertEquals("Year value should match", 2021, result.get("year"));
        assertEquals("Month value should match", 12, result.get("month"));
        assertEquals("Day value should match", 31, result.get("day"));
    }
}
