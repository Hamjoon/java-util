package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.YearMonthConversions;
import com.cedarsoftware.util.CompactMap;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.time.YearMonth;
import java.util.Map;

/**
 * Tests for {@link YearMonthConversions#toMap(Object, Converter)}.
 */
public class YearMonthConversions_toMap_1_STest {

    @Test
    public void testToMap() {
        // Arrange: a YearMonth instance to be converted
        YearMonth ym = YearMonth.of(2023, 5); // May 2023

        // Act: invoke the static conversion method (converter is not needed for this simple conversion)
        Map<String, Object> result = YearMonthConversions.toMap(ym, null);

        // Assert: result is a non‑null map, of the expected implementation type
        assertNotNull("Resulting map should not be null", result);
        assertThat("Result should be a CompactMap", result, instanceOf(CompactMap.class));

        // Assert: map contains exactly the expected entries
        assertThat("Map should contain exactly two entries", result.entrySet(), hasSize(2));
        assertThat("Year entry should be present and correct", result, hasEntry("year", 2023));
        assertThat("Month entry should be present and correct", result, hasEntry("month", 5));
    }
}
