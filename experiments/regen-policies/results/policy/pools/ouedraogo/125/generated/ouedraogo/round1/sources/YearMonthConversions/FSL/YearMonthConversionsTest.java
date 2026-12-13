package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.CompactMap;
import org.junit.Test;

import java.time.YearMonth;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import static org.junit.Assert.*;

public class YearMonthConversionsTest {

    /**
     * Helper method to create a simple {@link Converter} instance.
     */
    private static Converter newConverter() {
        // ConverterOptions has a public no‑arg constructor (as per the public API).
        return new Converter(new ConverterOptions());
    }

    @Test
    public void toMapProducesCorrectEntriesAndInsertionOrder() {
        YearMonth ym = YearMonth.of(2023, 5);
        Converter converter = newConverter();

        Map<String, Object> result = YearMonthConversions.toMap(ym, converter);

        // Basic sanity checks
        assertNotNull("Result map must not be null", result);
        assertTrue("Result map should be a CompactMap", result instanceof CompactMap);
        assertEquals("Map must contain exactly two entries", 2, result.size());

        // Verify values
        assertEquals("Year entry is incorrect", 2023, result.get("year"));
        assertEquals("Month entry is incorrect", 5, result.get("month"));

        // Verify insertion order – CompactMap.builder().insertionOrder() guarantees it
        List<String> keysInOrder = new ArrayList<>(result.keySet());
        assertEquals("First key should be 'year'", "year", keysInOrder.get(0));
        assertEquals("Second key should be 'month'", "month", keysInOrder.get(1));
    }

    @Test
    public void toMapHandlesEdgeYearValues() {
        // YearMonth supports year zero and negative years
        YearMonth ymZero = YearMonth.of(0, 12);
        YearMonth ymNegative = YearMonth.of(-42, 1);
        Converter converter = newConverter();

        Map<String, Object> mapZero = YearMonthConversions.toMap(ymZero, converter);
        assertEquals("Year zero not handled correctly", 0, mapZero.get("year"));
        assertEquals("Month for year zero not handled correctly", 12, mapZero.get("month"));

        Map<String, Object> mapNeg = YearMonthConversions.toMap(ymNegative, converter);
        assertEquals("Negative year not handled correctly", -42, mapNeg.get("year"));
        assertEquals("Month for negative year not handled correctly", 1, mapNeg.get("month"));
    }

    @Test
    public void toMapIgnoresNullConverterParameter() {
        YearMonth ym = YearMonth.of(2022, 1);
        // Pass null for the Converter – the implementation does not use it.
        Map<String, Object> result = YearMonthConversions.toMap(ym, null);

        assertNotNull("Result map must not be null when converter is null", result);
        assertEquals(2022, result.get("year"));
        assertEquals(1, result.get("month"));
    }

    @Test
    public void toMapReturnsMutableMap() {
        YearMonth ym = YearMonth.of(2021, 7);
        Converter converter = newConverter();

        Map<String, Object> result = YearMonthConversions.toMap(ym, converter);
        // The map should be mutable – we can add a new entry.
        result.put("extra", "value");
        assertEquals("Mutable map should contain the new entry", "value", result.get("extra"));
        assertEquals("Map size should reflect the added entry", 3, result.size());
    }

    @Test(expected = NullPointerException.class)
    public void toMapThrowsNPEWhenFromIsNull() {
        Converter converter = newConverter();
        // This should throw NPE because the method casts null to YearMonth and then calls a method on it.
        YearMonthConversions.toMap(null, converter);
    }
}
