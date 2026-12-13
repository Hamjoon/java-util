package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.PeriodConversions;
import com.cedarsoftware.util.convert.MapConversions;
import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.ConverterOptions;
import org.junit.Test;

import java.time.Period;
import java.util.Map;

import static com.cedarsoftware.util.convert.MapConversions.PERIOD;
import static org.junit.Assert.*;

public class PeriodConversionsTest {

    /**
     * Verify that a normal {@link Period} instance is converted to a map containing
     * exactly one entry: the {@code PERIOD} key mapped to the ISO‑8601 string representation
     * of the period.
     */
    @Test
    public void testToMapWithTypicalPeriod() {
        Period period = Period.of(2, 5, 10); // P2Y5M10D
        // The Converter argument is not used by the implementation, but we still provide a non‑null instance.
        Converter dummyConverter = new Converter(new ConverterOptions());

        Map<String, Object> result = PeriodConversions.toMap(period, dummyConverter);

        // The map must be a LinkedHashMap with a single entry.
        assertNotNull("Resulting map must not be null", result);
        assertEquals("Map should contain exactly one entry", 1, result.size());

        // Verify the key is the constant from MapConversions.
        assertTrue("Map should contain the PERIOD key", result.containsKey(PERIOD));

        // Verify the value is the period's ISO‑8601 string.
        assertEquals("Value should be the period's toString()", period.toString(), result.get(PERIOD));
    }

    /**
     * Verify that {@link Period#ZERO} is handled correctly. Its ISO‑8601 representation is {@code P0D}.
     */
    @Test
    public void testToMapWithZeroPeriod() {
        Period zero = Period.ZERO; // P0D
        Map<String, Object> map = PeriodConversions.toMap(zero, null); // passing null for converter is allowed

        assertEquals("Map should contain exactly one entry", 1, map.size());
        assertEquals("Value for PERIOD key must be P0D", "P0D", map.get(PERIOD));
    }

    /**
     * The implementation casts the input object to {@link Period} without a null check.
     * Supplying {@code null} should therefore result in a {@link NullPointerException}.
     */
    @Test(expected = NullPointerException.class)
    public void testToMapWithNullPeriodThrowsNPE() {
        PeriodConversions.toMap(null, null);
    }

    /**
     * Supplying an object that is not a {@link Period} should cause a {@link ClassCastException}
     * because of the unchecked cast inside the method.
     */
    @Test(expected = ClassCastException.class)
    public void testToMapWithInvalidTypeThrowsClassCastException() {
        String notAPeriod = "not a period";
        PeriodConversions.toMap(notAPeriod, null);
    }

    /**
     * Verify that the returned map preserves insertion order (LinkedHashMap behavior).
     * Even though the current implementation only adds a single entry, this test guards
     * against future changes that might add more entries.
     */
    @Test
    public void testMapPreservesInsertionOrder() {
        Period period = Period.ofDays(15);
        Map<String, Object> map = PeriodConversions.toMap(period, null);

        // The only key should be the PERIOD constant and it should be the first (and only) entry.
        assertEquals("First key should be PERIOD", PERIOD, map.keySet().iterator().next());
    }

    /**
     * Confirm that the method does not depend on the {@link Converter} instance.
     * Passing a mock or a real instance should not affect the outcome.
     */
    @Test
    public void testToMapIgnoresConverterArgument() {
        Period period = Period.ofMonths(3);
        Converter realConverter = new Converter(new ConverterOptions());

        Map<String, Object> withReal = PeriodConversions.toMap(period, realConverter);
        Map<String, Object> withNull = PeriodConversions.toMap(period, null);

        assertEquals("Result should be identical regardless of converter argument", withReal, withNull);
    }
}
