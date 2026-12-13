package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.CompactMap;
import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.ConverterOptions;
import java.time.YearMonth;
import java.util.Iterator;
import java.util.Map;
import org.junit.Test;
import static org.junit.Assert.*;

public class YearMonthConversionsTest {

    /**
     * Helper to create a simple Converter instance.  The YearMonthConversions.toMap
     * method does not actually use the Converter, but the signature requires it.
     */
    private Converter createConverter() {
        return new Converter(new ConverterOptions());
    }

    /**
     * Typical usage – a valid YearMonth instance should be converted to a map
     * containing the keys “year” and “month” with the correct values.
     */
    @Test
    public void testToMapTypical() {
        YearMonth ym = YearMonth.of(2023, 5);
        Map<String, Object> result = YearMonthConversions.toMap(ym, createConverter());

        assertNotNull("Result map must not be null", result);
        assertEquals("Map should contain exactly two entries", 2, result.size());
        assertTrue("Map should contain key \"year\"", result.containsKey("year"));
        assertTrue("Map should contain key \"month\"", result.containsKey("month"));
        assertEquals("Year value should match", 2023, result.get("year"));
        assertEquals("Month value should match", 5, result.get("month"));
    }

    /**
     * The Converter argument is not used inside the method, therefore passing
     * {@code null} must not affect the outcome.
     */
    @Test
    public void testToMapNullConverter() {
        YearMonth ym = YearMonth.of(1999, 12);
        Map<String, Object> result = YearMonthConversions.toMap(ym, null);

        assertNotNull("Result map must not be null when converter is null", result);
        assertEquals("Year must be 1999", 1999, result.get("year"));
        assertEquals("Month must be 12", 12, result.get("month"));
    }

    /**
     * Passing {@code null} as the source object should result in a
     * {@link NullPointerException} because the implementation immediately
     * dereferences the casted value.
     */
    @Test(expected = NullPointerException.class)
    public void testToMapNullFrom() {
        YearMonthConversions.toMap(null, createConverter());
    }

    /**
     * Passing an object that is not a {@link YearMonth} should cause a
     * {@link ClassCastException} at the cast site.
     */
    @Test(expected = ClassCastException.class)
    public void testToMapInvalidFromType() {
        String notAYearMonth = "2023-05";
        YearMonthConversions.toMap(notAYearMonth, createConverter());
    }

    /**
     * Verify that the map returned respects the insertion order requested
     * by {@code CompactMap.builder().insertionOrder()} – the “year” entry must
     * appear before the “month” entry when iterated.
     */
    @Test
    public void testToMapInsertionOrder() {
        YearMonth ym = YearMonth.of(2025, 1);
        Map<String, Object> result = YearMonthConversions.toMap(ym, createConverter());

        Iterator<Map.Entry<String, Object>> it = result.entrySet().iterator();

        assertTrue("Map should have at least one entry", it.hasNext());
        Map.Entry<String, Object> first = it.next();
        assertEquals("First entry key should be \"year\"", "year", first.getKey());
        assertEquals("First entry value should be the year", 2025, first.getValue());

        assertTrue("Map should have a second entry", it.hasNext());
        Map.Entry<String, Object> second = it.next();
        assertEquals("Second entry key should be \"month\"", "month", second.getKey());
        assertEquals("Second entry value should be the month", 1, second.getValue());

        assertFalse("Map should contain exactly two entries", it.hasNext());
    }

    /**
     * Test conversion of extreme but legal values (minimum and maximum supported
     * years) to ensure no overflow or unexpected behavior.
     */
    @Test
    public void testToMapExtremeValues() {
        // Minimum year supported by YearMonth (Year.MIN_VALUE)
        YearMonth min = YearMonth.of(YearMonth.of(-999_999_999, 1).getYear(), 1);
        Map<String, Object> minMap = YearMonthConversions.toMap(min, createConverter());
        assertEquals("Minimum year should be stored correctly", -999_999_999, minMap.get("year"));
        assertEquals("Month should be 1", 1, minMap.get("month"));

        // Maximum year supported by YearMonth (Year.MAX_VALUE)
        YearMonth max = YearMonth.of(YearMonth.of(999_999_999, 12).getYear(), 12);
        Map<String, Object> maxMap = YearMonthConversions.toMap(max, createConverter());
        assertEquals("Maximum year should be stored correctly", 999_999_999, maxMap.get("year"));
        assertEquals("Month should be 12", 12, maxMap.get("month"));
    }
}
