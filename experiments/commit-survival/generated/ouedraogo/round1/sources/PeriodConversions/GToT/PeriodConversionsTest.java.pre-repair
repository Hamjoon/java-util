package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.CompactLinkedMap;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.junit.MockitoJUnitRunner;

import java.time.Period;
import java.util.Map;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

/**
 * Unit tests for {@link PeriodConversions}.
 *
 * The tests cover:
 * 1. Typical usage with positive, zero and negative period values.
 * 2. Edge‑case handling when {@code null} is supplied for the source object or the {@code Converter}.
 * 3. Exception scenarios – a {@code ClassCastException} when the source is not a {@code Period}
 *    and a {@code NullPointerException} when the source is {@code null}.
 *
 * The {@code Converter} argument is not used by {@code PeriodConversions.toMap},
 * therefore a Mockito mock is sufficient for the tests that require a non‑null instance.
 */
@RunWith(MockitoJUnitRunner.class)
public class PeriodConversionsTest {

    /* ----------------------------------------------------------------------
     * Helper constants – the keys used by PeriodConversions are defined in
     * MapConversions.  They are static final Strings, so we reference them
     * directly.  The class is in the same package, therefore the fields are
     * accessible without an import.
     * ---------------------------------------------------------------------- */
    private static final String YEARS_KEY   = MapConversions.YEARS;
    private static final String MONTHS_KEY  = MapConversions.MONTHS;
    private static final String DAYS_KEY    = MapConversions.DAYS;

    /* ----------------------------------------------------------------------
     * 1. Typical (happy‑path) scenarios
     * ---------------------------------------------------------------------- */

    @Test
    public void toMap_WithPositivePeriod_ReturnsCorrectMap() {
        Period period = Period.of(5, 3, 12);               // 5 years, 3 months, 12 days
        Converter converter = Mockito.mock(Converter.class);

        Map<String, Object> result = PeriodConversions.toMap(period, converter);

        assertNotNull("Result map must not be null", result);
        assertThat(result, hasEntry(YEARS_KEY, 5));
        assertThat(result, hasEntry(MONTHS_KEY, 3));
        assertThat(result, hasEntry(DAYS_KEY, 12));
        assertEquals("Map should contain exactly three entries", 3, result.size());
        assertTrue("Result map must be an instance of CompactLinkedMap",
                result instanceof CompactLinkedMap);
    }

    @Test
    public void toMap_WithZeroPeriod_ReturnsZeroValues() {
        Period period = Period.of(0, 0, 0);
        Converter converter = Mockito.mock(Converter.class);

        Map<String, Object> result = PeriodConversions.toMap(period, converter);

        assertThat(result, allOf(
                hasEntry(YEARS_KEY, 0),
                hasEntry(MONTHS_KEY, 0),
                hasEntry(DAYS_KEY, 0)
        ));
    }

    @Test
    public void toMap_WithNegativePeriod_ReturnsNegativeValues() {
        Period period = Period.of(-2, -5, -10);
        Converter converter = Mockito.mock(Converter.class);

        Map<String, Object> result = PeriodConversions.toMap(period, converter);

        assertThat(result, allOf(
                hasEntry(YEARS_KEY, -2),
                hasEntry(MONTHS_KEY, -5),
                hasEntry(DAYS_KEY, -10)
        ));
    }

    /* ----------------------------------------------------------------------
     * 2. Edge cases related to the arguments
     * ---------------------------------------------------------------------- */

    @Test
    public void toMap_WithNullConverter_StillWorks() {
        Period period = Period.of(1, 2, 3);
        // Passing null is legal because the implementation never dereferences it.
        Map<String, Object> result = PeriodConversions.toMap(period, null);

        assertThat(result, allOf(
                hasEntry(YEARS_KEY, 1),
                hasEntry(MONTHS_KEY, 2),
                hasEntry(DAYS_KEY, 3)
        ));
    }

    @Test(expected = NullPointerException.class)
    public void toMap_WithNullPeriod_ThrowsNullPointerException() {
        // The cast succeeds (null -> null) but a subsequent call on the null reference
        // triggers NPE.
        PeriodConversions.toMap(null, Mockito.mock(Converter.class));
    }

    @Test(expected = ClassCastException.class)
    public void toMap_WithInvalidSourceObject_ThrowsClassCastException() {
        // Any object that is not a java.time.Period will cause the explicit cast to fail.
        String notAPeriod = "I am not a period";
        PeriodConversions.toMap(notAPeriod, Mockito.mock(Converter.class));
    }

    /* ----------------------------------------------------------------------
     * 3. Verify that the private constructor is not accidentally usable
     * ---------------------------------------------------------------------- */

    @Test
    public void privateConstructor_IsNotInstantiable() throws Exception {
        // Use reflection to assert that the constructor is private and throws an
        // IllegalAccessException when an attempt is made to invoke it.
        java.lang.reflect.Constructor<PeriodConversions> ctor =
                PeriodConversions.class.getDeclaredConstructor();
        assertTrue("Constructor must be private", java.lang.reflect.Modifier.isPrivate(ctor.getModifiers()));
        ctor.setAccessible(true);
        try {
            ctor.newInstance();
            fail("Instantiating PeriodConversions should throw an exception");
        } catch (java.lang.reflect.InvocationTargetException ite) {
            // The private constructor throws no explicit exception, so the reflection
            // wrapper will contain an IllegalAccessException or similar.
            assertThat(ite.getCause(), instanceOf(IllegalAccessException.class));
        }
    }
}
