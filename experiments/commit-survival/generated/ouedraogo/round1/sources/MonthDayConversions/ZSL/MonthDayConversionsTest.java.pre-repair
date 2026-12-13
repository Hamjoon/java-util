package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.CompactLinkedMap;
import com.cedarsoftware.util.convert.MonthDayConversions;
import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.ConverterOptions;
import org.junit.Test;

import java.time.MonthDay;
import java.util.Map;

import static org.junit.Assert.*;

public class MonthDayConversionsTest {

    /**
     * Helper to create a dummy {@link Converter}. The {@code toMap} method does not use the
     * converter, but we provide a real instance to prove that the method works with a
     * non‑null argument.
     */
    private Converter createDummyConverter() {
        return new Converter(new ConverterOptions());
    }

    @Test
    public void testToMapReturnsCorrectEntries() {
        MonthDay monthDay = MonthDay.of(12, 25); // Christmas
        Converter converter = createDummyConverter();

        Map<String, Object> result = MonthDayConversions.toMap(monthDay, converter);

        // Verify the concrete implementation
        assertTrue("Result should be a CompactLinkedMap", result instanceof CompactLinkedMap);

        // Verify map size and contents
        assertEquals("Map should contain exactly two entries", 2, result.size());
        assertEquals("Day value should be 25", 25, result.get("day"));
        assertEquals("Month value should be 12", 12, result.get("month"));
    }

    @Test
    public void testToMapHandlesLeapDay() {
        MonthDay monthDay = MonthDay.of(2, 29); // Leap day
        Converter converter = createDummyConverter();

        Map<String, Object> result = MonthDayConversions.toMap(monthDay, converter);

        assertEquals("Day value should be 29 for leap day", 29, result.get("day"));
        assertEquals("Month value should be 2 for leap day", 2, result.get("month"));
    }

    @Test
    public void testToMapWithNullConverter() {
        MonthDay monthDay = MonthDay.of(7, 4); // Independence Day
        // Pass a null converter – the method does not depend on it
        Map<String, Object> result = MonthDayConversions.toMap(monthDay, null);

        assertEquals("Day value should be 4", 4, result.get("day"));
        assertEquals("Month value should be 7", 7, result.get("month"));
    }

    @Test(expected = NullPointerException.class)
    public void testToMapWithNullFromThrowsNPE() {
        // The method casts the object to MonthDay and then dereferences it,
        // so a null argument must result in NPE.
        MonthDayConversions.toMap(null, createDummyConverter());
    }

    @Test
    public void testReturnedMapIsMutable() {
        MonthDay monthDay = MonthDay.of(1, 1);
        Map<String, Object> result = MonthDayConversions.toMap(monthDay, null);

        // The map should allow mutation (put a new entry)
        result.put("extra", "value");
        assertEquals("Extra entry should be present", "value", result.get("extra"));
        assertEquals("Map size should now be 3", 3, result.size());
    }
}
