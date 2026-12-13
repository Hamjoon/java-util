package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.CompactLinkedMap;
import java.time.YearMonth;
import java.util.Map;
import org.junit.Test;
import static org.junit.Assert.*;

public class YearMonthConversionsTest {

    /**
     * Verify that a normal YearMonth instance is converted to a map containing the correct
     * "year" and "month" entries and that the returned map is a CompactLinkedMap.
     */
    @Test
    public void testToMapWithValidYearMonth() {
        YearMonth ym = YearMonth.of(2023, 5);
        Map<String, Object> result = YearMonthConversions.toMap(ym, null);

        // The implementation uses CompactLinkedMap – verify the concrete type
        assertTrue("Result should be a CompactLinkedMap", result instanceof CompactLinkedMap);

        // Verify map size and content
        assertEquals("Map should contain exactly two entries", 2, result.size());
        assertTrue("Map should contain key 'year'", result.containsKey("year"));
        assertTrue("Map should contain key 'month'", result.containsKey("month"));
        assertEquals("Year value should match", Integer.valueOf(2023), result.get("year"));
        assertEquals("Month value should match", Integer.valueOf(5), result.get("month"));
    }

    /**
     * Verify conversion works for the minimum and maximum supported YearMonth values.
     */
    @Test
    public void testToMapWithExtremeYearMonthValues() {
        // Minimum supported year
        YearMonth min = YearMonth.of(-999_999_999, 1);
        Map<String, Object> minMap = YearMonthConversions.toMap(min, null);
        assertEquals(Integer.valueOf(-999_999_999), minMap.get("year"));
        assertEquals(Integer.valueOf(1), minMap.get("month"));

        // Maximum supported year
        YearMonth max = YearMonth.of(999_999_999, 12);
        Map<String, Object> maxMap = YearMonthConversions.toMap(max, null);
        assertEquals(Integer.valueOf(999_999_999), maxMap.get("year"));
        assertEquals(Integer.valueOf(12), maxMap.get("month"));
    }

    /**
     * Passing a null source should result in a NullPointerException because the method
     * attempts to invoke getYear() on a null reference.
     */
    @Test(expected = NullPointerException.class)
    public void testToMapWithNullSource() {
        YearMonthConversions.toMap(null, null);
    }

    /**
     * Passing an object that is not a YearMonth should cause a ClassCastException
     * during the cast to YearMonth.
     */
    @Test
    public void testToMapWithInvalidSourceType() {
        String notAYearMonth = "2023-05";
        try {
            YearMonthConversions.toMap(notAYearMonth, null);
            fail("Expected ClassCastException was not thrown");
        } catch (ClassCastException e) {
            // Expected exception – test passes
        }
    }

    /**
     * Ensure that modifications to the returned map do not affect any other map
     * instances (i.e., the map is a fresh instance for each call).
     */
    @Test
    public void testReturnedMapIsIndependent() {
        YearMonth ym = YearMonth.of(2021, 12);
        Map<String, Object> first = YearMonthConversions.toMap(ym, null);
        Map<String, Object> second = YearMonthConversions.toMap(ym, null);

        // Mutate first map
        first.put("extra", "value");

        // Verify second map is unaffected
        assertFalse("Second map should not contain the extra entry", second.containsKey("extra"));
        assertEquals("Second map should still have exactly two entries", 2, second.size());
    }
}
