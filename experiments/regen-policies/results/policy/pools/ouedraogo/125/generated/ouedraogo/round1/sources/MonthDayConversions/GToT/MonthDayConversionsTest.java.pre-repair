package com.cedarsoftware.util.convert;

import java.time.MonthDay;
import java.util.Map;

import com.cedarsoftware.util.CompactMap;
import org.junit.Test;

import static org.junit.Assert.*;

public class MonthDayConversionsTest {

    /** Helper to create a dummy Converter – the implementation is not used by MonthDayConversions. */
    private static Converter dummyConverter() {
        // ConverterOptions is assumed to have a public no‑arg constructor.
        return new Converter(new ConverterOptions());
    }

    /** 
     * Basic happy‑path test: a normal MonthDay is converted to a map with
     * the correct "day" and "month" entries.
     */
    @Test
    public void testToMapBasic() {
        MonthDay md = MonthDay.of(5, 15);               // May 15th
        Map<String, Object> map = MonthDayConversions.toMap(md, dummyConverter());

        assertNotNull("Resulting map should not be null", map);
        assertEquals("Map should contain exactly two entries", 2, map.size());
        assertTrue("Map should contain key \"day\"", map.containsKey("day"));
        assertTrue("Map should contain key \"month\"", map.containsKey("month"));
        assertEquals("Day value should match", 15, map.get("day"));
        assertEquals("Month value should match", 5, map.get("month"));

        // Verify the concrete implementation is a CompactMap (insertion‑order builder)
        assertTrue("Returned map should be an instance of CompactMap",
                map instanceof CompactMap);
    }

    /**
     * Edge case: February 29 (leap day). Ensure the day and month are reported correctly.
     */
    @Test
    public void testToMapLeapDay() {
        MonthDay leap = MonthDay.of(2, 29);            // Feb 29th (leap year)
        Map<String, Object> map = MonthDayConversions.toMap(leap, dummyConverter());

        assertEquals("Day should be 29 for leap day", 29, map.get("day"));
        assertEquals("Month should be 2 for leap day", 2, map.get("month"));
    }

    /**
     * The method does not use the Converter argument, so passing {@code null}
     * should still succeed as long as the {@code from} argument is valid.
     */
    @Test
    public void testToMapNullConverter() {
        MonthDay md = MonthDay.of(12, 31);
        Map<String, Object> map = MonthDayConversions.toMap(md, null);

        assertEquals(31, map.get("day"));
        assertEquals(12, map.get("month"));
    }

    /**
     * Passing {@code null} as the source object should result in a
     * {@link NullPointerException} because the method immediately dereferences it.
     */
    @Test(expected = NullPointerException.class)
    public void testToMapNullFrom() {
        MonthDayConversions.toMap(null, dummyConverter());
    }

    /**
     * Passing an object that is not a {@link MonthDay} should cause a
     * {@link ClassCastException} due to the unchecked cast in the implementation.
     */
    @Test(expected = ClassCastException.class)
    public void testToMapInvalidSourceType() {
        String notMonthDay = "2021-04-01";
        MonthDayConversions.toMap(notMonthDay, dummyConverter());
    }

    /**
     * Verify that the returned map is mutable – callers can add additional entries
     * without affecting the original conversion logic.
     */
    @Test
    public void testReturnedMapIsMutable() {
        MonthDay md = MonthDay.of(7, 4);
        Map<String, Object> map = MonthDayConversions.toMap(md, dummyConverter());

        map.put("extra", "value");
        assertEquals("Map should now contain three entries", 3, map.size());
        assertEquals("Extra entry should be stored correctly", "value", map.get("extra"));
    }
}
