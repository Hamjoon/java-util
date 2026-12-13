package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.CompactMap;
import java.time.YearMonth;
import java.util.Map;

import org.junit.Test;
import static org.junit.Assert.*;

public class YearMonthConversionsTest {

    /**
     * List of public (exposed) methods in {@code YearMonthConversions}.
     * <p>
     * The class only contains one static package‑private method:
     * <pre>
     * static Map toMap(Object from, Converter converter)
     * </pre>
     * The method converts a {@link YearMonth} instance into a {@link Map}
     * with the keys {@code "year"} and {@code "month"}.
     */

    // ------------------------------------------------------------
    // Basic functionality tests
    // ------------------------------------------------------------

    @Test
    public void testToMapWithValidYearMonth() {
        YearMonth ym = YearMonth.of(2023, 5);
        // Converter is not used by the method; we can safely pass null
        Map<String, Object> result = YearMonthConversions.toMap(ym, null);

        assertNotNull("Result map must not be null", result);
        assertEquals("Map must contain exactly two entries", 2, result.size());
        assertTrue("Map must contain key 'year'", result.containsKey("year"));
        assertTrue("Map must contain key 'month'", result.containsKey("month"));
        assertEquals("Year value must match", 2023, result.get("year"));
        assertEquals("Month value must match", 5, result.get("month"));
    }

    @Test
    public void testToMapWithNullConverter() {
        YearMonth ym = YearMonth.of(1999, 12);
        Map<String, Object> result = YearMonthConversions.toMap(ym, null);

        assertNotNull(result);
        assertEquals(1999, result.get("year"));
        assertEquals(12, result.get("month"));
    }

    // ------------------------------------------------------------
    // Edge‑case / exception tests
    // ------------------------------------------------------------

    @Test(expected = NullPointerException.class)
    public void testToMapWithNullFromThrowsNPE() {
        // Casting null to YearMonth succeeds, but the subsequent call to
        // yearMonth.getYear() will throw NullPointerException.
        YearMonthConversions.toMap(null, null);
    }

    @Test(expected = ClassCastException.class)
    public void testToMapWithInvalidFromTypeThrowsClassCastException() {
        // Pass an object that is not a YearMonth – the cast inside the method
        // should fail with ClassCastException.
        YearMonthConversions.toMap("NotAYearMonth", null);
    }

    @Test
    public void testToMapResultIsCompactMapInsertionOrder() {
        // The implementation builds the map via CompactMap.builder().insertionOrder()
        // Verify that the map is an instance of CompactMap and that iteration order
        // follows insertion order (year first, month second).
        YearMonth ym = YearMonth.of(2021, 1);
        Map<String, Object> result = YearMonthConversions.toMap(ym, null);

        assertTrue("Result should be an instance of CompactMap", result instanceof CompactMap);
        // Check ordering by iterating over entrySet
        String[] expectedKeys = {"year", "month"};
        int index = 0;
        for (Map.Entry<String, Object> entry : result.entrySet()) {
            assertEquals("Key order should be insertion order", expectedKeys[index], entry.getKey());
            index++;
        }
        assertEquals("Exactly two entries should have been iterated", 2, index);
    }
}
