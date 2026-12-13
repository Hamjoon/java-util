package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.CompactMap;
import org.junit.Test;
import org.mockito.Mockito;

import java.time.MonthDay;
import java.util.Iterator;
import java.util.Map;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests the {@code MonthDayConversions#toMap(Object, Converter)} method.
 */
public class MonthDayConversions_toMap_1_SBTest {

    @Test
    public void testToMap() {
        // Arrange: create a MonthDay instance and a dummy Converter (not used by the method)
        MonthDay monthDay = MonthDay.of(12, 25); // month = 12, day = 25
        Converter dummyConverter = Mockito.mock(Converter.class);

        // Act: invoke the static conversion method
        Map<String, Object> result = MonthDayConversions.toMap(monthDay, dummyConverter);

        // Assert: the result is a non‑null map with the expected size
        assertNotNull("Resulting map should not be null", result);
        assertEquals("Map should contain exactly two entries", 2, result.size());

        // Verify the individual entries
        assertEquals("Day entry should match the MonthDay's day", 25, result.get("day"));
        assertEquals("Month entry should match the MonthDay's month", 12, result.get("month"));

        // Verify insertion order (day first, month second) – CompactMap is built with insertionOrder()
        Iterator<String> keyIter = result.keySet().iterator();
        assertThat("First key should be 'day'", keyIter.next(), is("day"));
        assertThat("Second key should be 'month'", keyIter.next(), is("month"));
        assertFalse("No more keys should be present", keyIter.hasNext());

        // Additionally, ensure the map is an instance of CompactMap (implementation detail)
        assertTrue("Result should be a CompactMap", result instanceof CompactMap);
    }
}
