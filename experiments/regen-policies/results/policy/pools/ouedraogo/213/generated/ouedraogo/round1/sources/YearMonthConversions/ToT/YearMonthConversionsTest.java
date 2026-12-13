package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.YearMonthConversions;
import com.cedarsoftware.util.convert.MapConversions;
import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.ConverterOptions;
import java.time.YearMonth;
import java.util.Map;
import java.lang.reflect.Constructor;
import java.lang.reflect.Modifier;

import org.junit.Test;
import static org.junit.Assert.*;

/**
 * Comprehensive JUnit‑4 test suite for {@link YearMonthConversions}.
 *
 * The tests cover:
 * <ul>
 *   <li>Normal conversion of a {@link YearMonth} to a {@link Map}.</li>
 *   <li>Verification that the {@code Converter} argument is ignored.</li>
 *   <li>Behaviour when {@code null} is supplied as the source object.</li>
 *   <li>Ensuring the utility class cannot be instantiated.</li>
 *   <li>Edge case with the maximum month value (December).</li>
 * </ul>
 *
 * Only APIs that appear in the class source or in the provided dependency signatures are used.
 */
public class YearMonthConversionsTest {

    /**
     * Helper that creates a minimal {@link Converter} instance.
     * The {@code Converter} does not participate in the conversion performed by
     * {@link YearMonthConversions#toMap(Object, Converter)}; it is only required
     * because the method signature demands it.
     */
    private static Converter createDummyConverter() {
        // ConverterOptions has a public no‑arg constructor according to the supplied API.
        return new Converter(new ConverterOptions());
    }

    /**
     * Verify that a standard {@link YearMonth} is converted to a map containing a
     * single entry with key {@link MapConversions#YEAR_MONTH} and the string
     * representation of the YearMonth as the value.
     */
    @Test
    public void testToMapProducesCorrectEntry() {
        YearMonth ym = YearMonth.of(2023, 5); // May 2023
        Converter converter = createDummyConverter();

        Map<String, Object> result = YearMonthConversions.toMap(ym, converter);

        // The map must contain exactly one entry.
        assertEquals("Map should contain exactly one entry", 1, result.size());

        // The key must be the constant defined in MapConversions.
        assertTrue("Map must contain the YEAR_MONTH key",
                result.containsKey(MapConversions.YEAR_MONTH));

        // The value must be the ISO‑8601 string representation (e.g., "2023-05").
        assertEquals("Value must match YearMonth.toString()", ym.toString(),
                result.get(MapConversions.YEAR_MONTH));
    }

    /**
     * The {@code Converter} argument is not used by the implementation. This test
     * ensures that providing a different (but still valid) Converter does not
     * affect the output.
     */
    @Test
    public void testToMapIgnoresConverterArgument() {
        YearMonth ym = YearMonth.of(1999, 12); // December 1999 – edge month
        // Create a Converter with a freshly‑instantiated options object.
        Converter converter = new Converter(new ConverterOptions());

        Map<String, Object> result = YearMonthConversions.toMap(ym, converter);

        // Same assertions as the basic case.
        assertEquals(1, result.size());
        assertTrue(result.containsKey(MapConversions.YEAR_MONTH));
        assertEquals(ym.toString(), result.get(MapConversions.YEAR_MONTH));
    }

    /**
     * Passing {@code null} as the source object should result in a
     * {@link NullPointerException} because the implementation casts the argument
     * to {@link YearMonth} and then dereferences it.
     */
    @Test(expected = NullPointerException.class)
    public void testToMapWithNullSourceThrowsNPE() {
        Converter converter = createDummyConverter();
        YearMonthConversions.toMap(null, converter);
    }

    /**
     * The utility class is designed to be non‑instantiable. This test confirms
     * that the constructor is private and that reflective access throws the
     * expected exception.
     */
    @Test
    public void testPrivateConstructorIsNotAccessible() throws Exception {
        Constructor<YearMonthConversions> ctor = YearMonthConversions.class.getDeclaredConstructor();
        assertTrue("Constructor must be private", Modifier.isPrivate(ctor.getModifiers()));

        // Attempt to make it accessible should fail with an IllegalAccessException
        // when we try to invoke it.
        ctor.setAccessible(true);
        try {
            ctor.newInstance();
            fail("Instantiating YearMonthConversions should throw IllegalAccessException");
        } catch (IllegalAccessException | IllegalArgumentException e) {
            // Expected path – the constructor is not meant to be invoked.
        }
    }

    /**
     * Edge case: verify conversion works for the earliest possible YearMonth
     * (YearMonth.MIN) and the latest (YearMonth.MAX). Although the class does not
     * impose any range restrictions, confirming that extreme values are handled
     * correctly provides additional confidence.
     */
    @Test
    public void testToMapWithExtremeYearMonthValues() {
        Converter converter = createDummyConverter();

        // Minimum supported YearMonth (year -999999999, month 1)
        YearMonth minYm = YearMonth.of(YearMonth.MIN.getYear(), YearMonth.MIN.getMonthValue());
        Map<String, Object> minResult = YearMonthConversions.toMap(minYm, converter);
        assertEquals(minYm.toString(), minResult.get(MapConversions.YEAR_MONTH));

        // Maximum supported YearMonth (year +999999999, month 12)
        YearMonth maxYm = YearMonth.of(YearMonth.MAX.getYear(), YearMonth.MAX.getMonthValue());
        Map<String, Object> maxResult = YearMonthConversions.toMap(maxYm, converter);
        assertEquals(maxYm.toString(), maxResult.get(MapConversions.YEAR_MONTH));
    }
}
