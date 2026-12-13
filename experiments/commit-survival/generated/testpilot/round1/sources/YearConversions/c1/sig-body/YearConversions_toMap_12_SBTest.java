package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.CompactLinkedMap;
import com.cedarsoftware.util.convert.YearConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import java.time.Year;
import java.util.Map;
import static org.junit.Assert.*;

public class YearConversions_toMap_12_SBTest {

    @Test
    public void testToMap() {
        // Arrange: create a Year instance and a dummy Converter (not used by the method)
        Year year = Year.of(2023);
        Converter dummyConverter = null; // the implementation does not use the converter

        // Act: invoke the method under test
        Map<?, ?> result = YearConversions.toMap(year, dummyConverter);

        // Assert: result should be a non‑null map with exactly one entry
        assertNotNull("Resulting map must not be null", result);
        assertEquals("Map should contain exactly one entry", 1, result.size());

        // The key used by YearConversions is the constant YEAR (value "year")
        // Since the constant is package‑private, we verify by checking the entry value
        Object value = result.values().iterator().next();
        assertTrue("Map value should be an Integer", value instanceof Integer);
        assertEquals("Map should contain the correct year value", Integer.valueOf(2023), value);

        // Additionally, verify that the map implementation is CompactLinkedMap
        assertTrue("Map implementation should be CompactLinkedMap",
                result instanceof CompactLinkedMap);
    }
}
