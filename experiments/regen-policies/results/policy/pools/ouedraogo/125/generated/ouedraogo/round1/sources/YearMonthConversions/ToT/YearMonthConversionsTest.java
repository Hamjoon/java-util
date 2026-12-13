package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.CompactMap;
import org.junit.Test;

import java.time.YearMonth;
import java.util.Iterator;
import java.util.Map;
import java.util.Map.Entry;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class YearMonthConversionsTest {

    /**
     * Typical usage – a valid {@link YearMonth} is converted to a map that
     * contains the expected keys/values and preserves insertion order.
     */
    @Test
    public void testToMapTypical() {
        YearMonth ym = YearMonth.of(2023, 5); // May 2023
        Map<String, Object> result = YearMonthConversions.toMap(ym, null);

        // The result must be a CompactMap (builder creates that type)
        assertThat(result, instanceOf(CompactMap.class));

        // Size and content
        assertEquals(2, result.size());
        assertEquals(2023, result.get("year"));
        assertEquals(5, result.get("month"));

        // Verify insertion order – "year" first, then "month"
        Iterator<Entry<String, Object>> it = result.entrySet().iterator();
        assertTrue(it.hasNext());
        Entry<String, Object> first = it.next();
        assertEquals("year", first.getKey());
        assertEquals(2023, first.getValue());

        assertTrue(it.hasNext());
        Entry<String, Object> second = it.next();
        assertEquals("month", second.getKey());
        assertEquals(5, second.getValue());

        assertFalse(it.hasNext());

        // Mutability check – we can add/remove entries without exception
        result.put("day", 1);
        assertEquals(1, result.get("day"));
        assertEquals(3, result.size());

        result.remove("day");
        assertNull(result.get("day"));
        assertEquals(2, result.size());
    }

    /**
     * Passing {@code null} as the source object should result in a
     * {@link NullPointerException} because the implementation casts to
     * {@link YearMonth} and immediately dereferences it.
     */
    @Test
    public void testToMapNullSource() {
        try {
            YearMonthConversions.toMap(null, null);
            fail("Expected NullPointerException when source is null");
        } catch (NullPointerException expected) {
            // expected path
        }
    }

    /**
     * Passing an object that is not a {@link YearMonth} must cause a
     * {@link ClassCastException} due to the unchecked cast inside the method.
     */
    @Test
    public void testToMapInvalidType() {
        String notAYearMonth = "2023-05";
        try {
            YearMonthConversions.toMap(notAYearMonth, null);
            fail("Expected ClassCastException for non‑YearMonth input");
        } catch (ClassCastException expected) {
            // expected path
        }
    }

    /**
     * Verify that the method does not make any use of the {@link Converter}
     * argument – it can safely be {@code null} or a real instance without
     * affecting the result.
     */
    @Test
    public void testToMapIgnoresConverter() {
        YearMonth ym = YearMonth.of(1999, 12);
        Converter dummyConverter = new Converter(new ConverterOptions()); // real instance, never used

        Map<String, Object> result = YearMonthConversions.toMap(ym, dummyConverter);
        assertEquals(1999, result.get("year"));
        assertEquals(12, result.get("month"));
    }
}
