package com.cedarsoftware.util.convert;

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
        assertEquals("Map should contain exactly one entry", 1, result.size());

        // Verify the expected key/value pair
        assertTrue("Map should contain the key 'value'", result.containsKey("value"));
        assertEquals("The 'value' entry should be the original LocalDate",
                date, result.get("value"));
    }
}
