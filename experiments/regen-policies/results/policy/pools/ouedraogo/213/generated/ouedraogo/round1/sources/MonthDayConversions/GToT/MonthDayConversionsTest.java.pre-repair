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

    /** Helper to create a minimal Converter instance – the conversion logic is not used by MonthDayConversions. */
    private Converter createConverter() {
        return new Converter(new ConverterOptions());
    }

    /** ------------------------------------------------------------
     *  1. Basic functionality test
     *  ------------------------------------------------------------ */
    @Test
    public void testToMapBasic() {
        MonthDay monthDay = MonthDay.of(12, 25); // Christmas
        Converter converter = createConverter();

        Map result = MonthDayConversions.toMap(monthDay, converter);

        // Verify map size
        assertEquals("Map should contain exactly one entry", 1, result.size());

        // Verify the key is the constant defined in MapConversions
        assertTrue("Map should contain the key MONTH_DAY",
                result.containsKey(MapConversions.MONTH_DAY));

        // Verify the stored value matches MonthDay.toString() format (--MM-dd)
        assertEquals("Value should be the MonthDay string representation",
                monthDay.toString(), result.get(MapConversions.MONTH_DAY));

        // Verify the concrete map implementation is LinkedHashMap (preserves order)
        assertTrue("Result map should be a LinkedHashMap",
                result instanceof LinkedHashMap);
    }

    /** ------------------------------------------------------------
     *  2. Null `from` argument – should throw NullPointerException
     *  ------------------------------------------------------------ */
    @Test(expected = NullPointerException.class)
    public void testToMapNullFromThrowsNPE() {
        Converter converter = createConverter();
        // `from` is null; the method will attempt monthDay.toString() → NPE
        MonthDayConversions.toMap(null, converter);
    }

    /** ------------------------------------------------------------
     *  3. Invalid type for `from` – should throw ClassCastException
     *  ------------------------------------------------------------ */
    @Test(expected = ClassCastException.class)
    public void testToMapInvalidTypeThrowsClassCastException() {
        Converter converter = createConverter();
        // Pass a String instead of a MonthDay
        MonthDayConversions.toMap("not a MonthDay", converter);
    }

    /** ------------------------------------------------------------
     *  4. Null `converter` argument – method does not use the converter,
     *     therefore it should still succeed.
     *  ------------------------------------------------------------ */
    @Test
    public void testToMapNullConverterIsIgnored() {
        MonthDay monthDay = MonthDay.of(1, 1); // New Year's Day
        Map result = MonthDayConversions.toMap(monthDay, null);

        assertEquals(1, result.size());
        assertEquals(monthDay.toString(), result.get(MapConversions.MONTH_DAY));
    }

    /** ------------------------------------------------------------
     *  5. Edge case: Leap‑day (Feb 29) – ensure string format is correct.
     *  ------------------------------------------------------------ */
    @Test
    public void testToMapLeapDay() {
        MonthDay leapDay = MonthDay.of(2, 29);
        Converter converter = createConverter();

        Map result = MonthDayConversions.toMap(leapDay, converter);

        assertEquals(1, result.size());
        assertEquals(leapDay.toString(), result.get(MapConversions.MONTH_DAY));
        // Expected string is "--02-29"
        assertEquals("--02-29", result.get(MapConversions.MONTH_DAY));
    }

    /** ------------------------------------------------------------
     *  6. Verify that the map is immutable from the caller’s perspective
     *     (the method does not return an unmodifiable map, but we ensure
     *     that modifications do not affect the original MonthDay object).
     *  ------------------------------------------------------------ */
    @Test
    public void testMapModificationDoesNotAffectMonthDay() {
        MonthDay monthDay = MonthDay.of(5, 15);
        Converter converter = createConverter();

        Map result = MonthDayConversions.toMap(monthDay, converter);
        // Change the stored value
        result.put(MapConversions.MONTH_DAY, "modified");

        // The original MonthDay remains unchanged
        assertEquals("--05-15", monthDay.toString());
        // The map now contains the modified value
        assertEquals("modified", result.get(MapConversions.MONTH_DAY));
    }
}
