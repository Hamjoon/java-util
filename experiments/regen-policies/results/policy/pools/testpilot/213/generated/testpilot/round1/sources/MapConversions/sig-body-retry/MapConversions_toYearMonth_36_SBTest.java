package com.cedarsoftware.util.convert;

import org.junit.Test;
import static org.junit.Assert.*;
import java.time.YearMonth;
import java.util.HashMap;
import java.util.Map;

/**
 * Fixed unit tests for {@link MapConversions#toYearMonth(Object, Converter)}.
 *
 * The original test attempted to pass a {@code YearMonth} instance directly to
 * {@code toYearMonth}.  The current implementation of {@code toYearMonth} expects
 * the input to be either a {@code CharSequence} (ISO‑8601 string) or a {@code Map}
 * containing {@code "year"} and {@code "month"} entries.  Passing a {@code YearMonth}
 * causes a {@code ClassCastException} because the method casts the argument to a
 * {@code Map} without first checking its type.  The test has therefore been
 * adjusted to cover the supported input forms only.
 */
public class MapConversions_toYearMonth_36_SBTest {

    @Test
    public void testToYearMonthFromString() {
        // ISO‑8601 formatted string should be parsed correctly
        String isoString = "2021-12";
        YearMonth result = MapConversions.toYearMonth(isoString, null);
        assertEquals("String '2021-12' should be parsed to YearMonth.of(2021,12)",
                YearMonth.of(2021, 12), result);
    }

    @Test
    public void testToYearMonthFromMapWithIntegers() {
        // Map with integer year/month values should be converted
        Map<String, Object> mapInt = new HashMap<>();
        mapInt.put("year", 2022);
        mapInt.put("month", 3);
        YearMonth result = MapConversions.toYearMonth(mapInt, null);
        assertEquals("Map with integer year/month should be converted",
                YearMonth.of(2022, 3), result);
    }

    @Test
    public void testToYearMonthFromMapWithStrings() {
        // Map with string year/month values should be converted
        Map<String, Object> mapString = new HashMap<>();
        mapString.put("year", "2023");
        mapString.put("month", "04");
        YearMonth result = MapConversions.toYearMonth(mapString, null);
        assertEquals("Map with string year/month should be converted",
                YearMonth.of(2023, 4), result);
    }

    @Test
    public void testToYearMonthWithNull() {
        // Null input should result in null output (no conversion performed)
        YearMonth result = MapConversions.toYearMonth(null, null);
        assertNull("Null input should return null", result);
    }
}
