package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.MonthDayConversions;
import com.cedarsoftware.util.convert.MapConversions;
import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.ConverterOptions;
import org.junit.Test;

import java.time.MonthDay;
import java.util.LinkedHashMap;
import java.util.Map;

import static org.junit.Assert.*;

public class MonthDayConversionsTest {

    /**
     * Verify that a normal MonthDay instance is converted to a map with the correct key
     * and the string representation produced by {@link MonthDay#toString()}.
     */
    @Test
    public void testToMapBasic() {
        MonthDay monthDay = MonthDay.of(12, 25);               // Christmas
        Converter converter = new Converter(new ConverterOptions());

        Map<String, Object> result = MonthDayConversions.toMap(monthDay, converter);

        // The method should return a LinkedHashMap with exactly one entry
        assertTrue("Result should be a LinkedHashMap", result instanceof LinkedHashMap);
        assertEquals("Map should contain exactly one entry", 1, result.size());

        // Verify key and value
        assertTrue("Map must contain the MONTH_DAY key",
                result.containsKey(MapConversions.MONTH_DAY));
        assertEquals("Value must be the ISO-8601 string of the MonthDay",
                monthDay.toString(),
                result.get(MapConversions.MONTH_DAY));
    }

    /**
     * Verify conversion of a leap‑day MonthDay (February 29). The string format must be
     * '--02-29' as defined by {@link MonthDay#toString()}.
     */
    @Test
    public void testToMapLeapDay() {
        MonthDay leapDay = MonthDay.of(2, 29);               // 29 February
        Converter converter = new Converter(new ConverterOptions());

        Map<String, Object> result = MonthDayConversions.toMap(leapDay, converter);

        assertEquals("Map must contain exactly one entry", 1, result.size());
        assertEquals("String representation for leap day is incorrect",
                leapDay.toString(),
                result.get(MapConversions.MONTH_DAY));
    }

    /**
     * The {@code Converter} argument is not used by the implementation, therefore a
     * {@code null} value should be accepted without throwing an exception.
     */
    @Test
    public void testToMapWithNullConverter() {
        MonthDay monthDay = MonthDay.of(1, 1);                // New Year's Day
        Map<String, Object> result = MonthDayConversions.toMap(monthDay, null);

        assertEquals("Map must contain exactly one entry", 1, result.size());
        assertEquals("Value must match MonthDay.toString()",
                monthDay.toString(),
                result.get(MapConversions.MONTH_DAY));
    }

    /**
     * Passing {@code null} as the source object should result in a {@code NullPointerException}
     * because the method casts the argument to {@link MonthDay} without a null‑check.
     */
    @Test(expected = NullPointerException.class)
    public void testToMapNullFrom() {
        Converter converter = new Converter(new ConverterOptions());
        MonthDayConversions.toMap(null, converter);
    }

    /**
     * Passing an object that is not a {@link MonthDay} must cause a {@link ClassCastException}
     * due to the unchecked cast performed inside the method.
     */
    @Test
    public void testToMapInvalidSourceType() {
        Converter converter = new Converter(new ConverterOptions());
        Object notAMonthDay = "2022-12-31";

        try {
            MonthDayConversions.toMap(notAMonthDay, converter);
            fail("Expected ClassCastException when source is not a MonthDay");
        } catch (ClassCastException e) {
            // Expected path – test passes
        }
    }

    /**
     * Ensure that an attempt to create an illegal {@link MonthDay} (e.g., February 30) fails
     * *before* the conversion method is invoked. This validates that the method relies on
     * a correctly constructed MonthDay instance.
     */
    @Test(expected = java.time.DateTimeException.class)
    public void testInvalidMonthDayConstruction() {
        // This line itself throws DateTimeException; the conversion method is never called.
        MonthDay.of(2, 30);
    }
}
