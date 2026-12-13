package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.CompactMap;
import java.time.MonthDay;
import java.util.Iterator;
import java.util.Map;
import org.junit.Test;
import static org.junit.Assert.*;

public class MonthDayConversionsTest {

    @Test
    public void testToMapReturnsCorrectEntries() {
        // Arrange
        MonthDay monthDay = MonthDay.of(12, 25); // December 25th
        // The converter is not used by the method, so we can safely pass null
        Converter converter = null;

        // Act
        Map<String, Object> result = MonthDayConversions.toMap(monthDay, converter);

        // Assert
        assertNotNull("Resulting map should not be null", result);
        // Verify the map is a CompactMap (or at least implements Map)
        assertTrue("Result should be an instance of CompactMap",
                result instanceof CompactMap);

        // Verify size and content
        assertEquals("Map should contain exactly two entries", 2, result.size());
        assertTrue("Map should contain key 'day'", result.containsKey("day"));
        assertTrue("Map should contain key 'month'", result.containsKey("month"));
        assertEquals("Day value should match MonthDay", 25, result.get("day"));
        assertEquals("Month value should match MonthDay", 12, result.get("month"));
    }

    @Test
    public void testInsertionOrderIsPreserved() {
        MonthDay monthDay = MonthDay.of(1, 1); // January 1st
        Map<String, Object> result = MonthDayConversions.toMap(monthDay, null);

        // The CompactMap is built with insertionOrder(), so iteration order should be "day" then "month"
        Iterator<Map.Entry<String, Object>> iterator = result.entrySet().iterator();

        assertTrue("Map should have at least one entry", iterator.hasNext());
        Map.Entry<String, Object> first = iterator.next();
        assertEquals("First entry key should be 'day'", "day", first.getKey());
        assertEquals("First entry value should be day of month", 1, first.getValue());

        assertTrue("Map should have a second entry", iterator.hasNext());
        Map.Entry<String, Object> second = iterator.next();
        assertEquals("Second entry key should be 'month'", "month", second.getKey());
        assertEquals("Second entry value should be month value", 1, second.getValue());

        assertFalse("No more entries should be present", iterator.hasNext());
    }

    @Test(expected = NullPointerException.class)
    public void testToMapWithNullFromThrowsNPE() {
        // Passing null as the source object should cause a NullPointerException
        MonthDayConversions.toMap(null, null);
    }

    @Test(expected = ClassCastException.class)
    public void testToMapWithInvalidTypeThrowsClassCastException() {
        // Passing an object that is not a MonthDay should cause a ClassCastException
        String notAMonthDay = "2023-01-01";
        MonthDayConversions.toMap(notAMonthDay, null);
    }
}
