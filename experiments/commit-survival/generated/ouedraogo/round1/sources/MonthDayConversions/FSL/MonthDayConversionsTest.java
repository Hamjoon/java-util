package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.MonthDayConversions;
import com.cedarsoftware.util.CompactLinkedMap;
import java.time.MonthDay;
import java.util.Map;
import org.junit.Test;
import static org.junit.Assert.*;

public class MonthDayConversionsTest {

    /**
     * Verify that a normal MonthDay (December 25) is converted into a map
     * containing the correct "month" and "day" entries.
     */
    @Test
    public void testToMapTypicalDate() {
        MonthDay md = MonthDay.of(12, 25); // December 25
        Map<String, Object> result = MonthDayConversions.toMap(md, null);

        // The implementation returns a CompactLinkedMap instance
        assertTrue("Result should be a CompactLinkedMap", result instanceof CompactLinkedMap);

        // Verify expected keys are present
        assertEquals("Map should contain exactly two entries", 2, result.size());
        assertTrue("Map should contain key 'month'", result.containsKey("month"));
        assertTrue("Map should contain key 'day'", result.containsKey("day"));

        // Verify the values match the MonthDay
        assertEquals("Month value should be 12", 12, result.get("month"));
        assertEquals("Day value should be 25", 25, result.get("day"));
    }

    /**
     * Verify conversion of a leap‑day (February 29).  The method does not
     * perform any validation beyond extracting the month and day, so
     * February 29 should be handled exactly like any other date.
     */
    @Test
    public void testToMapLeapDay() {
        MonthDay md = MonthDay.of(2, 29); // February 29 (leap year day)
        Map<String, Object> result = MonthDayConversions.toMap(md, null);

        assertEquals("Month should be 2 for February", 2, result.get("month"));
        assertEquals("Day should be 29 for leap day", 29, result.get("day"));
    }

    /**
     * Passing a null reference for the source object should result in a
     * NullPointerException because the implementation casts the argument
     * to {@code MonthDay} and immediately dereferences it.
     */
    @Test(expected = NullPointerException.class)
    public void testToMapNullSource() {
        MonthDayConversions.toMap(null, null);
    }

    /**
     * If an object that is not a {@code MonthDay} is supplied, the cast
     * inside the method will fail, resulting in a {@code ClassCastException}.
     */
    @Test(expected = ClassCastException.class)
    public void testToMapInvalidSourceType() {
        // Using a plain String as an invalid source type
        MonthDayConversions.toMap("not a MonthDay", null);
    }

    /**
     * The returned map should be mutable – adding a new entry should not
     * throw an exception and the entry should be present afterwards.
     */
    @Test
    public void testReturnedMapIsMutable() {
        MonthDay md = MonthDay.of(7, 4); // July 4
        Map<String, Object> result = MonthDayConversions.toMap(md, null);

        result.put("extra", "value");
        assertEquals("Extra entry should be stored", "value", result.get("extra"));
    }
}
