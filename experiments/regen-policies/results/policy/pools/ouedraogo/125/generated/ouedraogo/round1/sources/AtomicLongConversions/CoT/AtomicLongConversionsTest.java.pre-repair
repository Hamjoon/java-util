package com.cedarsoftware.util.convert;

import java.time.LocalTime;
import java.util.concurrent.atomic.AtomicLong;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class AtomicLongConversionsTest {

    // Helper to create a minimal Converter instance (options are not used by the methods under test)
    private Converter createConverter() {
        return new Converter(new ConverterOptions());
    }

    /* -----------------------------------------------------------
     *  Public method signatures extracted from AtomicLongConversions
     * -----------------------------------------------------------
     *
     * static AtomicLong toAtomicLong(Object from, Converter converter)
     * static LocalTime toLocalTime(Object from, Converter converter)
     *
     */

    // -----------------------------------------------------------------
    // Basic functional tests for toAtomicLong
    // -----------------------------------------------------------------
    @Test
    public void toAtomicLongCopiesValue() {
        AtomicLong source = new AtomicLong(12345L);
        Converter converter = createConverter();

        AtomicLong result = AtomicLongConversions.toAtomicLong(source, converter);

        // The result must be a different instance but hold the same primitive value
        assertNotSame("Result should be a new AtomicLong instance", source, result);
        assertEquals("Result should contain the same long value as the source", source.get(), result.get());
    }

    @Test
    public void toAtomicLongHandlesZero() {
        AtomicLong source = new AtomicLong(0L);
        Converter converter = createConverter();

        AtomicLong result = AtomicLongConversions.toAtomicLong(source, converter);
        assertEquals(0L, result.get());
    }

    @Test
    public void toAtomicLongHandlesLongMinAndMax() {
        Converter converter = createConverter();

        AtomicLong maxSource = new AtomicLong(Long.MAX_VALUE);
        AtomicLong maxResult = AtomicLongConversions.toAtomicLong(maxSource, converter);
        assertEquals(Long.MAX_VALUE, maxResult.get());

        AtomicLong minSource = new AtomicLong(Long.MIN_VALUE);
        AtomicLong minResult = AtomicLongConversions.toAtomicLong(minSource, converter);
        assertEquals(Long.MIN_VALUE, minResult.get());
    }

    @Test(expected = NullPointerException.class)
    public void toAtomicLongNullFromThrowsNPE() {
        Converter converter = createConverter();
        AtomicLongConversions.toAtomicLong(null, converter);
    }

    @Test(expected = ClassCastException.class)
    public void toAtomicLongInvalidTypeThrowsClassCastException() {
        Converter converter = createConverter();
        // Pass an object that is not an AtomicLong
        AtomicLongConversions.toAtomicLong("not an atomic long", converter);
    }

    @Test
    public void toAtomicLongIgnoresNullConverter() {
        AtomicLong source = new AtomicLong(777L);
        // The converter argument is not used inside the method, so null should be acceptable
        AtomicLong result = AtomicLongConversions.toAtomicLong(source, null);
        assertEquals(777L, result.get());
    }

    // -----------------------------------------------------------------
    // Basic functional tests for toLocalTime
    // -----------------------------------------------------------------
    @Test
    public void toLocalTimeDelegatesToLongConversions() {
        Converter converter = createConverter();
        AtomicLong source = new AtomicLong(0L); // epoch‑millis 0 corresponds to 00:00

        LocalTime expected = LongConversions.toLocalTime(source.get(), converter);
        LocalTime actual = AtomicLongConversions.toLocalTime(source, converter);

        assertEquals("toLocalTime should delegate to LongConversions with the same value",
                     expected, actual);
    }

    @Test
    public void toLocalTimeVariousValues() {
        Converter converter = createConverter();

        // 12:34:56.789 represented as nanoseconds since midnight
        long nanos = 12L * 60 * 60 * 1_000_000_000L   // hours
                   + 34L * 60 * 1_000_000_000L         // minutes
                   + 56L * 1_000_000_000L             // seconds
                   + 789_000_000L;                     // milliseconds

        AtomicLong source = new AtomicLong(nanos);
        LocalTime expected = LongConversions.toLocalTime(nanos, converter);
        LocalTime actual = AtomicLongConversions.toLocalTime(source, converter);

        assertEquals(expected, actual);
    }

    @Test(expected = NullPointerException.class)
    public void toLocalTimeNullFromThrowsNPE() {
        Converter converter = createConverter();
        AtomicLongConversions.toLocalTime(null, converter);
    }

    @Test(expected = ClassCastException.class)
    public void toLocalTimeInvalidTypeThrowsClassCastException() {
        Converter converter = createConverter();
        // Pass an object that is not an AtomicLong
        AtomicLongConversions.toLocalTime(12345, converter);
    }

    @Test
    public void toLocalTimeIgnoresNullConverter() {
        // The converter argument is not used inside the method, so null should be acceptable
        AtomicLong source = new AtomicLong(0L);
        LocalTime result = AtomicLongConversions.toLocalTime(source, null);
        // For a value of 0, the expected LocalTime is midnight
        assertThat(result, is(LocalTime.MIDNIGHT));
    }
}
