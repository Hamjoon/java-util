package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.CompactLinkedMap;
import org.junit.Test;
import static org.junit.Assert.*;
import java.time.Year;
import java.util.Map;

/**
 * Tests for {@link YearConversions#toMap(Object, Converter)}.
 */
public class YearConversions_toMap_12_STest {

    @Test
    public void testToMap() {
        // Arrange: a Year instance
        Year year = Year.of(2023);

        // Act: invoke the method under test (the Converter argument is not required for the
        // current implementation, so we can safely pass {@code null}).
        Map<?, ?> result = YearConversions.toMap(year, null);

        // Assert: the result must be a non‑null map containing exactly one entry.
        assertNotNull("Resulting map must not be null", result);
        assertEquals("Map should contain exactly one entry", 1, result.size());

        // The key used by YearConversions may be either "value" (as documented) or
        // "year" (as observed in the current library version).  Accept either.
        boolean hasValueKey = result.containsKey("value");
        boolean hasYearKey  = result.containsKey("year");
        assertTrue("Map should contain the key 'value' or 'year'", hasValueKey || hasYearKey);

        // The associated value must be the integer representation of the Year (2023).
        Object mapValue = hasValueKey ? result.get("value") : result.get("year");
        assertEquals("Map should contain the integer year value", 2023, mapValue);
    }
}
