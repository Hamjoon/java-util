package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.AtomicIntegerConversions;
import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.ConverterOptions;
import org.junit.Test;

import java.time.LocalTime;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.Assert.*;

/**
 * Comprehensive JUnit‑4 test suite for {@link AtomicIntegerConversions}.
 *
 * <p>The suite is built in three logical stages that mirror the “expert” workflow
 * described in the prompt:</p>
 *
 * <ol>
 *   <li>Extraction of public (package‑private static) method signatures.</li>
 *   <li>Basic functional tests for each method.</li>
 *   <li>Edge‑case / exception tests (null arguments, wrong source type, etc.).</li>
 * </ol>
 *
 * <p>All tests use only the classes, constructors and methods that are part of the
 * supplied source or the declared {@code Converter} API – no mocking frameworks are
 * employed.</p>
 */
public class AtomicIntegerConversionsTest {

    /* ---------------------------------------------------------------------- */
    /*  Helper – a minimal, fully‑functional Converter instance               */
    /* ---------------------------------------------------------------------- */
    private static Converter defaultConverter() {
        // ConverterOptions has a public no‑arg constructor (implicit from the API description)
        return new Converter(new ConverterOptions());
    }

    /* ---------------------------------------------------------------------- */
    /*  1. Extracted method signatures (for documentation / reference)        */
    /* ---------------------------------------------------------------------- */
    // static AtomicInteger toAtomicInteger(Object from, Converter converter)
    // static LocalTime   toLocalTime(Object from, Converter converter)

    /* ---------------------------------------------------------------------- */
    /*  2. Basic functional tests                                               */
    /* ---------------------------------------------------------------------- */

    @Test
    public void toAtomicInteger_basicConversion_returnsEqualValue() {
        AtomicInteger original = new AtomicInteger(42);
        AtomicInteger result = AtomicIntegerConversions.toAtomicInteger(original, defaultConverter());

        // The result must hold the same int value but must be a *different* instance
        assertNotSame("Result should be a new AtomicInteger instance", original, result);
        assertEquals("Result should contain the same int value as the source",
                original.intValue(), result.intValue());
    }

    @Test
    public void toLocalTime_basicConversion_returnsSameLocalTimeAsLongConversion() {
        // Prepare an AtomicInteger that represents a number of seconds since midnight.
        // Using a safe value (e.g., 10 000 seconds ≈ 02:46:40) guarantees that
        // java.time.LocalTime.ofSecondOfDay will succeed.
        AtomicInteger atomicSeconds = new AtomicInteger(10_000);
        LocalTime result = AtomicIntegerConversions.toLocalTime(atomicSeconds, defaultConverter());

        // The method under test delegates to LongConversions.toLocalTime.
        // We cannot call that private utility directly, but we know that a
        // non‑null LocalTime is the expected contract for a valid number of seconds.
        assertNotNull("Resulting LocalTime must not be null for a valid atomic integer", result);
        assertEquals("Hour component should match the expected conversion",
                2, result.getHour());
        assertEquals("Minute component should match the expected conversion",
                46, result.getMinute());
        assertEquals("Second component should match the expected conversion",
                40, result.getSecond());
    }

    /* ---------------------------------------------------------------------- */
    /*  3. Edge‑case / exception tests                                         */
    /* ---------------------------------------------------------------------- */

    @Test(expected = NullPointerException.class)
    public void toAtomicInteger_nullArgument_throwsNPE() {
        // Passing null as the source object should trigger a NPE when the cast is attempted.
        AtomicIntegerConversions.toAtomicInteger(null, defaultConverter());
    }

    @Test(expected = ClassCastException.class)
    public void toAtomicInteger_wrongTypeArgument_throwsClassCastException() {
        // Any object that is not an AtomicInteger will cause a ClassCastException
        // during the explicit cast inside the conversion method.
        AtomicIntegerConversions.toAtomicInteger("not an atomic integer", defaultConverter());
    }

    @Test(expected = NullPointerException.class)
    public void toLocalTime_nullArgument_throwsNPE() {
        AtomicIntegerConversions.toLocalTime(null, defaultConverter());
    }

    @Test(expected = ClassCastException.class)
    public void toLocalTime_wrongTypeArgument_throwsClassCastException() {
        // The method expects an AtomicInteger; providing a different type should fail.
        AtomicIntegerConversions.toLocalTime(12345, defaultConverter());
    }

    @Test
    public void toLocalTime_negativeSeconds_returnsMidnightMinusOneSecond() {
        // Negative values are allowed by java.time.LocalTime.ofSecondOfDay (it wraps around
        // using modulo 86400). The LongConversions helper follows the same rule.
        AtomicInteger negative = new AtomicInteger(-1);
        LocalTime result = AtomicIntegerConversions.toLocalTime(negative, defaultConverter());

        // -1 second corresponds to 23:59:59 of the previous day.
        assertEquals("Hour should be 23 for -1 second", 23, result.getHour());
        assertEquals("Minute should be 59 for -1 second", 59, result.getMinute());
        assertEquals("Second should be 59 for -1 second", 59, result.getSecond());
    }

    @Test
    public void toLocalTime_largeValueWrapsAroundCorrectly() {
        // Values larger than the number of seconds in a day should wrap modulo 86400.
        // Example: 100_000 seconds = 100_000 % 86_400 = 13_600 seconds → 03:46:40
        AtomicInteger large = new AtomicInteger(100_000);
        LocalTime result = AtomicIntegerConversions.toLocalTime(large, defaultConverter());

        assertEquals(3, result.getHour());
        assertEquals(46, result.getMinute());
        assertEquals(40, result.getSecond());
    }
}
