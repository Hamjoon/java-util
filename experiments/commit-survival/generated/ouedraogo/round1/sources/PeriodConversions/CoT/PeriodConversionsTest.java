package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.CompactLinkedMap;
import java.time.Period;
import java.util.Map;
import org.junit.Test;
import static org.junit.Assert.*;

/**
 * Test suite for {@link PeriodConversions}.
 *
 * <p>Extracted public (or package‑visible) methods:</p>
 * <ul>
 *   <li>
 *     <code>static Map&lt;String, Object&gt; toMap(Object from, Converter converter)</code>
 *   </li>
 * </ul>
 *
 * <p>The tests cover normal behaviour, edge cases and expected exception
 * handling.</p>
 */
public class PeriodConversionsTest {

    /**
     * Helper to create a minimal {@link Converter} instance.
     * The {@code Converter} is not used by {@code PeriodConversions.toMap},
     * but the method signature requires it.
     */
    private static Converter createConverter() {
        // ConverterOptions has a public no‑arg constructor in the library.
        return new Converter(new ConverterOptions());
    }

    @Test
    public void testToMapBasicPeriod() {
        Period period = Period.of(1, 2, 3);
        Map<String, Object> result = PeriodConversions.toMap(period, createConverter());

        // Verify map type
        assertTrue("Result should be a CompactLinkedMap",
                result instanceof CompactLinkedMap);

        // Verify expected keys and values
        assertEquals("Years should be 1", 1, result.get(MapConversions.YEARS));
        assertEquals("Months should be 2", 2, result.get(MapConversions.MONTHS));
        assertEquals("Days should be 3", 3, result.get(MapConversions.DAYS));
    }

    @Test
    public void testToMapZeroPeriod() {
        Period period = Period.ZERO;
        Map<String, Object> result = PeriodConversions.toMap(period, createConverter());

        assertEquals("Years should be 0", 0, result.get(MapConversions.YEARS));
        assertEquals("Months should be 0", 0, result.get(MapConversions.MONTHS));
        assertEquals("Days should be 0", 0, result.get(MapConversions.DAYS));
    }

    @Test
    public void testToMapNegativeValues() {
        Period period = Period.of(-5, -10, -15);
        Map<String, Object> result = PeriodConversions.toMap(period, createConverter());

        assertEquals("Years should be -5", -5, result.get(MapConversions.YEARS));
        assertEquals("Months should be -10", -10, result.get(MapConversions.MONTHS));
        assertEquals("Days should be -15", -15, result.get(MapConversions.DAYS));
    }

    @Test
    public void testToMapWithNullConverter() {
        // The converter argument is not used internally, so null should be accepted.
        Period period = Period.of(0, 1, 0);
        Map<String, Object> result = PeriodConversions.toMap(period, null);

        assertEquals("Months should be 1", 1, result.get(MapConversions.MONTHS));
    }

    @Test(expected = NullPointerException.class)
    public void testToMapWithNullPeriod() {
        // Casting null to Period yields null; subsequent call on it throws NPE.
        PeriodConversions.toMap(null, createConverter());
    }

    @Test(expected = ClassCastException.class)
    public void testToMapWithInvalidSourceType() {
        // Passing a non‑Period object should cause a ClassCastException.
        PeriodConversions.toMap("not a period", createConverter());
    }

    @Test
    public void testMapContainsOnlyExpectedKeys() {
        Period period = Period.of(9, 8, 7);
        Map<String, Object> result = PeriodConversions.toMap(period, createConverter());

        // The map should contain exactly three entries.
        assertEquals("Map should contain exactly three entries", 3, result.size());

        // Ensure no unexpected keys are present.
        assertTrue("Map should contain YEARS key", result.containsKey(MapConversions.YEARS));
        assertTrue("Map should contain MONTHS key", result.containsKey(MapConversions.MONTHS));
        assertTrue("Map should contain DAYS key", result.containsKey(MapConversions.DAYS));
    }
}
