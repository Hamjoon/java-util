package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.CompactMap;
import org.junit.Test;

import java.time.Period;
import java.util.Iterator;
import java.util.Map;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class PeriodConversionsTest {

    /** Helper to create a minimal, functional Converter instance. */
    private static Converter newConverter() {
        // Converter requires a ConverterOptions instance; use the default constructor.
        return new Converter(new ConverterOptions());
    }

    @Test
    public void toMapReturnsMapWithCorrectKeysAndValues() {
        Period period = Period.of(2, 5, 12);
        Converter converter = newConverter();

        Map<String, Object> result = PeriodConversions.toMap(period, converter);

        // Verify map type – should be a CompactMap (or subclass thereof)
        assertTrue("Result should be an instance of CompactMap", result instanceof CompactMap);

        // Verify size and content
        assertEquals("Map should contain exactly three entries", 3, result.size());
        assertEquals("Years entry incorrect", period.getYears(), result.get(MapConversions.YEARS));
        assertEquals("Months entry incorrect", period.getMonths(), result.get(MapConversions.MONTHS));
        assertEquals("Days entry incorrect", period.getDays(), result.get(MapConversions.DAYS));
    }

    @Test
    public void toMapPreservesInsertionOrder() {
        Period period = Period.of(1, 2, 3);
        Converter converter = newConverter();

        Map<String, Object> result = PeriodConversions.toMap(period, converter);

        // The builder requests insertion order, so iteration order must be YEARS, MONTHS, DAYS
        Iterator<String> keyIter = result.keySet().iterator();

        assertTrue("Map should contain YEARS as first key", keyIter.hasNext());
        assertEquals("First key should be YEARS", MapConversions.YEARS, keyIter.next());

        assertTrue("Map should contain MONTHS as second key", keyIter.hasNext());
        assertEquals("Second key should be MONTHS", MapConversions.MONTHS, keyIter.next());

        assertTrue("Map should contain DAYS as third key", keyIter.hasNext());
        assertEquals("Third key should be DAYS", MapConversions.DAYS, keyIter.next());

        assertFalse("No more keys should be present", keyIter.hasNext());
    }

    @Test
    public void toMapHandlesNegativePeriodValues() {
        Period period = Period.of(-4, -7, -15);
        Converter converter = newConverter();

        Map<String, Object> result = PeriodConversions.toMap(period, converter);

        assertEquals(-4, result.get(MapConversions.YEARS));
        assertEquals(-7, result.get(MapConversions.MONTHS));
        assertEquals(-15, result.get(MapConversions.DAYS));
    }

    @Test
    public void toMapMapIsMutable() {
        Period period = Period.of(0, 0, 0);
        Converter converter = newConverter();

        Map<String, Object> result = PeriodConversions.toMap(period, converter);

        // The map should allow further put operations
        result.put("extra", 42);
        assertEquals("Map size should increase after adding a new entry", 4, result.size());
        assertEquals("Extra entry value mismatch", 42, result.get("extra"));
    }

    @Test(expected = NullPointerException.class)
    public void toMapThrowsNPEWhenFromIsNull() {
        Converter converter = newConverter();
        PeriodConversions.toMap(null, converter);
    }

    @Test(expected = ClassCastException.class)
    public void toMapThrowsClassCastExceptionWhenFromIsNotPeriod() {
        Converter converter = newConverter();
        PeriodConversions.toMap("not a period", converter);
    }
}
