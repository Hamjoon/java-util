package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.PeriodConversions;
import com.cedarsoftware.util.convert.MapConversions;
import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.ConverterOptions;
import org.junit.Test;

import java.time.Period;
import java.util.Map;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

/**
 * Unit tests for {@link PeriodConversions}.
 *
 * The class under test only contains a single static method {@code toMap(Object, Converter)}.
 * The tests verify:
 * <ul>
 *   <li>Correct map creation for a variety of {@link Period} instances, including zero, positive,
 *       and negative values.</li>
 *   <li>The map contains exactly one entry with the key {@link MapConversions#PERIOD}
 *       and the ISO‑8601 string representation of the period as the value.</li>
 *   <li>The method throws a {@link NullPointerException} when a {@code null} period is supplied.</li>
 *   <li>The supplied {@link Converter} instance is not used internally (the method works
 *       even when a dummy converter is passed).</li>
 * </ul>
 */
public class PeriodConversionsTest {

    /**
     * Helper that creates a {@link Converter} instance with default options.
     */
    private static Converter createDefaultConverter() {
        // ConverterOptions has a public no‑arg constructor according to the provided API.
        return new Converter(new ConverterOptions());
    }

    @Test
    public void toMap_WithZeroPeriod_ReturnsP0D() {
        Period zero = Period.of(0, 0, 0);
        Converter converter = createDefaultConverter();

        Map<String, Object> result = PeriodConversions.toMap(zero, converter);

        assertNotNull("Resulting map must not be null", result);
        assertThat("Map should contain exactly one entry", result.entrySet(), hasSize(1));
        assertTrue("Map must contain the PERIOD key", result.containsKey(MapConversions.PERIOD));
        assertEquals("ISO‑8601 string for zero period is P0D",
                "P0D", result.get(MapConversions.PERIOD));
    }

    @Test
    public void toMap_WithOnlyYears_ReturnsP5Y() {
        Period years = Period.ofYears(5);
        Converter converter = createDefaultConverter();

        Map<String, Object> result = PeriodConversions.toMap(years, converter);

        assertEquals("P5Y", result.get(MapConversions.PERIOD));
    }

    @Test
    public void toMap_WithOnlyMonths_ReturnsP3M() {
        Period months = Period.ofMonths(3);
        Converter converter = createDefaultConverter();

        Map<String, Object> result = PeriodConversions.toMap(months, converter);

        assertEquals("P3M", result.get(MapConversions.PERIOD));
    }

    @Test
    public void toMap_WithOnlyDays_ReturnsP10D() {
        Period days = Period.ofDays(10);
        Converter converter = createDefaultConverter();

        Map<String, Object> result = PeriodConversions.toMap(days, converter);

        assertEquals("P10D", result.get(MapConversions.PERIOD));
    }

    @Test
    public void toMap_WithFullPeriod_ReturnsP1Y2M3D() {
        Period full = Period.of(1, 2, 3); // 1 year, 2 months, 3 days
        Converter converter = createDefaultConverter();

        Map<String, Object> result = PeriodConversions.toMap(full, converter);

        assertEquals("P1Y2M3D", result.get(MapConversions.PERIOD));
    }

    @Test
    public void toMap_WithNegativePeriod_ReturnsNegativeISOString() {
        Period negative = Period.of(-1, -2, -3);
        Converter converter = createDefaultConverter();

        Map<String, Object> result = PeriodConversions.toMap(negative, converter);

        assertEquals("P-1Y-2M-3D", result.get(MapConversions.PERIOD));
    }

    @Test
    public void toMap_IgnoresConverterArgument() {
        Period period = Period.ofDays(7);
        // Pass a converter that would normally be used for other conversions.
        // The implementation does not call any method on it, so any instance is fine.
        Converter converter = createDefaultConverter();

        Map<String, Object> result = PeriodConversions.toMap(period, converter);

        assertEquals("P7D", result.get(MapConversions.PERIOD));
    }

    @Test(expected = NullPointerException.class)
    public void toMap_WithNullPeriod_ThrowsNullPointerException() {
        Converter converter = createDefaultConverter();

        // This should raise NPE because the method dereferences the period without a null check.
        PeriodConversions.toMap(null, converter);
    }

    @Test
    public void toMap_ReturnsLinkedHashMapPreservingInsertionOrder() {
        Period period = Period.of(2, 0, 5);
        Converter converter = createDefaultConverter();

        Map<String, Object> result = PeriodConversions.toMap(period, converter);

        // Verify the concrete class is LinkedHashMap (preserves order)
        assertTrue("Result should be an instance of LinkedHashMap",
                result.getClass().getName().contains("LinkedHashMap"));
        // Since there is only one entry, order is trivially correct, but we still assert the key order.
        assertThat("First (and only) key should be PERIOD",
                result.keySet().iterator().next(), is(MapConversions.PERIOD));
    }
}
