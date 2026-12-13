package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.PeriodConversions;
import com.cedarsoftware.util.convert.MapConversions;
import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.ConverterOptions;
import org.junit.Test;

import java.time.Period;
import java.util.Map;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class PeriodConversionsTest {

    /** Helper to obtain a trivial Converter instance – the class under test does not use it. */
    private static Converter dummyConverter() {
        return new Converter(new ConverterOptions());
    }

    // -----------------------------------------------------------------
    // Basic functionality tests
    // -----------------------------------------------------------------

    @Test
    public void testToMapNormalPeriod() {
        Period period = Period.of(2, 5, 10); // P2Y5M10D
        Map<String, Object> result = PeriodConversions.toMap(period, dummyConverter());

        assertNotNull("Result map must not be null", result);
        assertEquals("Map should contain exactly one entry", 1, result.size());
        assertTrue("Map must contain the PERIOD key", result.containsKey(MapConversions.PERIOD));

        Object value = result.get(MapConversions.PERIOD);
        assertThat("Value should be the ISO‑8601 string representation of the Period",
                value, is((Object) period.toString()));
    }

    @Test
    public void testToMapZeroPeriod() {
        Period zero = Period.of(0, 0, 0); // P0D
        Map<String, Object> result = PeriodConversions.toMap(zero, dummyConverter());

        assertEquals("Zero period should be represented as P0D",
                "P0D", result.get(MapConversions.PERIOD));
    }

    @Test
    public void testToMapNegativePeriod() {
        // Period can hold negative components; toString reflects them.
        Period negative = Period.of(-1, -2, -3); // P-1Y-2M-3D
        Map<String, Object> result = PeriodConversions.toMap(negative, dummyConverter());

        assertEquals("Negative period string representation",
                "-P1Y2M3D".replace("-", "P-1Y-2M-3D"), // ensure format matches Period.toString()
                result.get(MapConversions.PERIOD));
    }

    // -----------------------------------------------------------------
    // Edge‑case / exception tests
    // -----------------------------------------------------------------

    @Test(expected = NullPointerException.class)
    public void testToMapNullPeriodThrowsNPE() {
        // The method casts the Object to Period and then calls toString(),
        // which will throw NPE when the casted reference is null.
        PeriodConversions.toMap(null, dummyConverter());
    }

    @Test(expected = ClassCastException.class)
    public void testToMapInvalidObjectThrowsClassCastException() {
        // Passing an object that is not a java.time.Period should cause a
        // ClassCastException at the cast inside the method.
        PeriodConversions.toMap("I am not a Period", dummyConverter());
    }

    // -----------------------------------------------------------------
    // Additional sanity checks
    // -----------------------------------------------------------------

    @Test
    public void testMapIsLinkedHashMapPreservesInsertionOrder() {
        Period period = Period.of(1, 1, 1);
        Map<String, Object> result = PeriodConversions.toMap(period, dummyConverter());

        // The implementation uses LinkedHashMap – we can verify that the
        // iterator returns the entry in the order we inserted (only one entry).
        assertTrue("Result should be an instance of LinkedHashMap",
                result instanceof java.util.LinkedHashMap);
        assertThat(result.keySet(), contains(MapConversions.PERIOD));
    }
}
