package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.CompactMap;
import com.cedarsoftware.util.convert.PeriodConversions;
import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.ConverterOptions;
import com.cedarsoftware.util.convert.MapConversions;
import org.junit.Test;

import java.time.Period;
import java.util.Iterator;
import java.util.Map;

import static org.junit.Assert.*;

public class PeriodConversionsTest {

    /**
     * Verify that a normal Period (positive years, months, days) is converted
     * into a map with the expected keys and values.
     */
    @Test
    public void testToMapBasicPeriod() {
        Period period = Period.of(5, 3, 12);
        Converter converter = new Converter(new ConverterOptions());

        Map<String, Object> map = PeriodConversions.toMap(period, converter);

        assertNotNull(map);
        assertTrue(map instanceof CompactMap);
        assertEquals(5, map.get(MapConversions.YEARS));
        assertEquals(3, map.get(MapConversions.MONTHS));
        assertEquals(12, map.get(MapConversions.DAYS));
        assertEquals(3, map.size());
    }

    /**
     * Verify that a Period with negative components is handled correctly.
     */
    @Test
    public void testToMapNegativePeriod() {
        Period period = Period.of(-2, -4, -7);
        Map<String, Object> map = PeriodConversions.toMap(period, null); // converter not used

        assertEquals(-2, map.get(MapConversions.YEARS));
        assertEquals(-4, map.get(MapConversions.MONTHS));
        assertEquals(-7, map.get(MapConversions.DAYS));
    }

    /**
     * Verify that a zero-valued Period results in a map containing zeros.
     */
    @Test
    public void testToMapZeroPeriod() {
        Period period = Period.of(0, 0, 0);
        Map<String, Object> map = PeriodConversions.toMap(period, new Converter(new ConverterOptions()));

        assertEquals(0, map.get(MapConversions.YEARS));
        assertEquals(0, map.get(MapConversions.MONTHS));
        assertEquals(0, map.get(MapConversions.DAYS));
    }

    /**
     * Verify that very large values are preserved accurately.
     */
    @Test
    public void testToMapLargeValues() {
        Period period = Period.of(Integer.MAX_VALUE, 11, 31);
        Map<String, Object> map = PeriodConversions.toMap(period, null);

        assertEquals(Integer.MAX_VALUE, map.get(MapConversions.YEARS));
        assertEquals(11, map.get(MapConversions.MONTHS));
        assertEquals(31, map.get(MapConversions.DAYS));
    }

    /**
     * The CompactMap builder used inside PeriodConversions creates an insertion‑ordered map.
     * This test checks that the iteration order of the returned map matches the order
     * YEARS → MONTHS → DAYS.
     */
    @Test
    public void testToMapOrderPreservation() {
        Period period = Period.of(1, 2, 3);
        Map<String, Object> map = PeriodConversions.toMap(period, null);

        Iterator<String> keyIter = map.keySet().iterator();
        assertTrue(keyIter.hasNext());
        assertEquals(MapConversions.YEARS, keyIter.next());
        assertTrue(keyIter.hasNext());
        assertEquals(MapConversions.MONTHS, keyIter.next());
        assertTrue(keyIter.hasNext());
        assertEquals(MapConversions.DAYS, keyIter.next());
        assertFalse(keyIter.hasNext());
    }

    /**
     * Ensure that the returned map is independent of the original Period.
     * Mutating the map must not affect the Period instance.
     */
    @Test
    public void testReturnedMapIsIndependent() {
        Period period = Period.of(4, 5, 6);
        Map<String, Object> map = PeriodConversions.toMap(period, null);

        // Change the map entries
        map.put(MapConversions.YEARS, 99);
        map.put(MapConversions.MONTHS, 88);
        map.put(MapConversions.DAYS, 77);

        // The original Period should stay unchanged
        assertEquals(4, period.getYears());
        assertEquals(5, period.getMonths());
        assertEquals(6, period.getDays());
    }

    /**
     * Passing a non‑Period object should result in a ClassCastException,
     * because the method casts the argument to Period without checking.
     */
    @Test(expected = ClassCastException.class)
    public void testToMapInvalidInputThrowsClassCastException() {
        String notAPeriod = "I am not a Period";
        PeriodConversions.toMap(notAPeriod, null);
    }

    /**
     * Passing a null source should also cause a NullPointerException during the cast.
     */
    @Test(expected = NullPointerException.class)
    public void testToMapNullSourceThrowsNullPointerException() {
        PeriodConversions.toMap(null, null);
    }
}
