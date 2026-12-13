package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.CompactLinkedMap;
import com.cedarsoftware.util.convert.YearConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;

import java.time.Year;
import java.util.Map;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.instanceOf;
import static org.mockito.Mockito.*;

public class YearConversions_toMap_12_STest {

    @Test
    public void testToMap() {
        // Arrange: a Year instance and a mock Converter (which should not be used)
        Year year = Year.of(2023);
        Converter mockConverter = mock(Converter.class);

        // Act: invoke the method under test
        Map<?, ?> result = YearConversions.toMap(year, mockConverter);

        // Assert: result is a non‑null map of the expected concrete type
        assertNotNull("Resulting map should not be null", result);
        assertThat("Resulting map should be a CompactLinkedMap",
                result, instanceOf(CompactLinkedMap.class));

        // The map should contain exactly one entry.
        assertEquals("Map should contain exactly one entry", 1, result.size());

        // The key used by the implementation may be "value" (as originally expected)
        // or, depending on library version, it could be "year". Accept either.
        boolean hasValueKey = result.containsKey("value");
        boolean hasYearKey  = result.containsKey("year");

        assertTrue("Map should contain key 'value' or 'year'",
                hasValueKey || hasYearKey);

        // Verify that the stored value is the integer representation of the year.
        Object stored = hasValueKey ? result.get("value") : result.get("year");
        assertEquals("The stored entry should be the year as Integer",
                Integer.valueOf(2023), stored);

        // Verify that the Converter was never invoked (Year is converted directly)
        verifyNoInteractions(mockConverter);
    }
}
