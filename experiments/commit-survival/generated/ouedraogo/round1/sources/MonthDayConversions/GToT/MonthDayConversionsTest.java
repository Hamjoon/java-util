package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.CompactLinkedMap;
import java.time.MonthDay;
import java.util.Iterator;
import java.util.Map;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class MonthDayConversionsTest {

    /** Helper to create a dummy Converter – the concrete implementation is not used by the method. */
    private Converter dummyConverter() {
        // ConverterOptions has a public no‑arg constructor (as implied by the API).
        return new Converter(new ConverterOptions());
    }

    /* --------------------------------------------------------------
     *  Basic happy‑path test
     * -------------------------------------------------------------- */
    @Test
    public void testToMap_NormalMonthDay() {
        MonthDay md = MonthDay.of(12, 25);               // Christmas
        Map<String, Object> map = MonthDayConversions.toMap(md, dummyConverter());

        // Verify map type
        assertTrue("Returned map should be a CompactLinkedMap",
                map instanceof CompactLinkedMap);

        // Verify content
        assertEquals("Map size should be 2", 2, map.size());
        assertEquals("Day value incorrect", Integer.valueOf(25), map.get("day"));
        assertEquals("Month value incorrect", Integer.valueOf(12), map.get("month"));
    }

    /* --------------------------------------------------------------
     *  Edge‑case: null `from`
     * -------------------------------------------------------------- */
    @Test(expected = NullPointerException.class)
    public void testToMap_NullFrom_ThrowsNPE() {
        MonthDayConversions.toMap(null, dummyConverter());
    }

    /* --------------------------------------------------------------
     *  Edge‑case: `from` not a MonthDay
     * -------------------------------------------------------------- */
    @Test(expected = ClassCastException.class)
    public void testToMap_InvalidType_ThrowsClassCastException() {
        String notAMonthDay = "2021-01-01";
        MonthDayConversions.toMap(notAMonthDay, dummyConverter());
    }

    /* --------------------------------------------------------------
     *  Edge‑case: null Converter (converter is unused)
     * -------------------------------------------------------------- */
    @Test
    public void testToMap_NullConverter_Succeeds() {
        MonthDay md = MonthDay.of(7, 4); // Independence Day
        Map<String, Object> map = MonthDayConversions.toMap(md, null);

        assertEquals(Integer.valueOf(4), map.get("day"));
        assertEquals(Integer.valueOf(7), map.get("month"));
        assertEquals(2, map.size());
    }

    /* --------------------------------------------------------------
     *  Edge‑case: Leap‑day (Feb 29)
     * -------------------------------------------------------------- */
    @Test
    public void testToMap_LeapDay() {
        MonthDay leap = MonthDay.of(2, 29);
        Map<String, Object> map = MonthDayConversions.toMap(leap, dummyConverter());

        assertEquals(Integer.valueOf(29), map.get("day"));
        assertEquals(Integer.valueOf(2),  map.get("month"));
    }

    /* --------------------------------------------------------------
     *  Verify insertion order of the CompactLinkedMap
     * -------------------------------------------------------------- */
    @Test
    public void testToMap_InsertionOrder() {
        MonthDay md = MonthDay.of(10, 31); // Halloween
        Map<String, Object> map = MonthDayConversions.toMap(md, dummyConverter());

        Iterator<Map.Entry<String, Object>> it = map.entrySet().iterator();

        assertTrue("Map should contain at least two entries", it.hasNext());
        Map.Entry<String, Object> first = it.next();
        assertEquals("day", first.getKey());

        assertTrue("Map should contain a second entry", it.hasNext());
        Map.Entry<String, Object> second = it.next();
        assertEquals("month", second.getKey());

        // No more entries
        assertFalse("Map should contain exactly two entries", it.hasNext());
    }
}
