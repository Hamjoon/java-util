package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.CompactLinkedMap;
import java.time.MonthDay;
import java.util.Iterator;
import java.util.Map;
import org.junit.Test;
import static org.junit.Assert.*;

public class MonthDayConversionsTest {

    /**
     * Typical conversion: March 15th should produce a map with month=3, day=15.
     */
    @Test
    public void testToMapTypical() {
        MonthDay md = MonthDay.of(3, 15);
        Map<String, Object> result = MonthDayConversions.toMap(md, null);

        // Verify map type
        assertTrue("Result should be a CompactLinkedMap", result instanceof CompactLinkedMap);

        // Verify content
        assertEquals("Map should contain exactly two entries", 2, result.size());
        assertEquals("Month value should be 3", Integer.valueOf(3), result.get("month"));
        assertEquals("Day value should be 15", Integer.valueOf(15), result.get("day"));
    }

    /**
     * Edge case: Leap day (February 29) is a valid MonthDay.
     */
    @Test
    public void testToMapLeapDay() {
        MonthDay md = MonthDay.of(2, 29);
        Map<String, Object> result = MonthDayConversions.toMap(md, null);

        assertEquals("Month value should be 2 for leap day", Integer.valueOf(2), result.get("month"));
        assertEquals("Day value should be 29 for leap day", Integer.valueOf(29), result.get("day"));
    }

    /**
     * The method does not use the Converter argument, but it must be supplied.
     * Passing a non‑null dummy Converter should behave exactly the same.
     */
    @Test
    public void testToMapWithNonNullConverter() {
        ConverterOptions options = new ConverterOptions(); // default options
        Converter converter = new Converter(options);
        MonthDay md = MonthDay.of(12, 31);
        Map<String, Object> result = MonthDayConversions.toMap(md, converter);

        assertEquals(Integer.valueOf(12), result.get("month"));
        assertEquals(Integer.valueOf(31), result.get("day"));
    }

    /**
     * Passing null as the source object should result in a NullPointerException
     * because the method attempts to call methods on the casted value.
     */
    @Test(expected = NullPointerException.class)
    public void testToMapNullSourceThrowsNPE() {
        MonthDayConversions.toMap(null, null);
    }

    /**
     * Passing an object that is not a MonthDay should cause a ClassCastException
     * at the cast site.
     */
    @Test(expected = ClassCastException.class)
    public void testToMapInvalidSourceThrowsClassCastException() {
        String notMonthDay = "2021-04-01";
        MonthDayConversions.toMap(notMonthDay, null);
    }

    /**
     * Verify that the returned map preserves insertion order (day first, then month).
     * CompactLinkedMap is expected to keep the order of put calls.
     */
    @Test
    public void testReturnedMapOrderPreserved() {
        MonthDay md = MonthDay.of(7, 4);
        Map<String, Object> result = MonthDayConversions.toMap(md, null);

        Iterator<String> keyIter = result.keySet().iterator();
        assertTrue("Map should contain at least one key", keyIter.hasNext());
        assertEquals("First key should be 'day'", "day", keyIter.next());
        assertTrue("Map should contain a second key", keyIter.hasNext());
        assertEquals("Second key should be 'month'", "month", keyIter.next());
        assertFalse("No more keys should be present", keyIter.hasNext());
    }

    /**
     * Ensure that the map returned is mutable and modifications do not affect
     * any internal state of MonthDayConversions (which has none, but we assert
     * mutability anyway).
     */
    @Test
    public void testReturnedMapIsMutable() {
        MonthDay md = MonthDay.of(1, 1);
        Map<String, Object> result = MonthDayConversions.toMap(md, null);

        // Modify the map
        result.put("extra", "value");
        assertEquals("Map size should now be 3 after adding an entry", 3, result.size());
        assertEquals("Extra entry should be present", "value", result.get("extra"));
    }
}
