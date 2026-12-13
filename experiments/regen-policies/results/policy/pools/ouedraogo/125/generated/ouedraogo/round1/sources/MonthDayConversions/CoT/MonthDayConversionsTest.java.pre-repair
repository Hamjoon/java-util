package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.CompactMap;
import org.junit.Test;

import java.time.MonthDay;
import java.util.Map;

import static org.junit.Assert.*;

public class MonthDayConversionsTest {

    /**
     * List of public (or package‑visible) methods in {@link MonthDayConversions}
     *
     * <pre>
     * static Map toMap(Object from, Converter converter)
     * </pre>
     */

    /**
     * Basic happy‑path test – verifies that a normal {@link MonthDay} is converted
     * into a map containing the expected “day” and “month” entries.
     */
    @Test
    public void testToMapBasic() {
        MonthDay monthDay = MonthDay.of(5, 15);               // May 15th
        Converter converter = new Converter(new ConverterOptions());

        Map result = MonthDayConversions.toMap(monthDay, converter);

        assertNotNull("Resulting map must not be null", result);
        assertEquals("Map must contain exactly two entries", 2, result.size());
        assertEquals("Day value must match", 15, result.get("day"));
        assertEquals("Month value must match", 5, result.get("month"));
        // The concrete implementation should be a CompactMap (implementation detail, but useful sanity check)
        assertTrue("Result should be an instance of CompactMap", result instanceof CompactMap);
    }

    /**
     * Edge‑case test – verifies handling of a leap‑day (February 29).  {@link MonthDay}
     * allows this value even though no year is attached, and the conversion must keep it.
     */
    @Test
    public void testToMapLeapDay() {
        MonthDay leapDay = MonthDay.of(2, 29);               // Feb 29
        Converter converter = new Converter(new ConverterOptions());

        Map result = MonthDayConversions.toMap(leapDay, converter);

        assertEquals("Day for leap day must be 29", 29, result.get("day"));
        assertEquals("Month for leap day must be 2", 2, result.get("month"));
    }

    /**
     * Negative test – passing {@code null} as the source object should result in a
     * {@link NullPointerException} because the method dereferences the cast value.
     */
    @Test(expected = NullPointerException.class)
    public void testToMapNullFrom() {
        Converter converter = new Converter(new ConverterOptions());
        MonthDayConversions.toMap(null, converter);
    }

    /**
     * Negative test – passing an object of an incompatible type should cause a
     * {@link ClassCastException} due to the unchecked cast inside the method.
     */
    @Test(expected = ClassCastException.class)
    public void testToMapInvalidFromType() {
        Converter converter = new Converter(new ConverterOptions());
        MonthDayConversions.toMap("Not a MonthDay", converter);
    }

    /**
     * Verifies that the supplied {@link Converter} argument is *not* used by the
     * implementation.  The method should work even when the converter is {@code null}.
     */
    @Test
    public void testToMapWithNullConverter() {
        MonthDay monthDay = MonthDay.of(12, 31);
        Map result = MonthDayConversions.toMap(monthDay, null); // converter is ignored

        assertEquals("Day must be 31", 31, result.get("day"));
        assertEquals("Month must be 12", 12, result.get("month"));
    }
}
