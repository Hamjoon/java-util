package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.AtomicLongConversions;
import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.ConverterOptions;
import org.junit.Test;
import java.time.LocalTime;
import java.util.concurrent.atomic.AtomicLong;
import static org.junit.Assert.*;

public class AtomicLongConversionsTest {

    private final Converter dummyConverter = new Converter(new ConverterOptions());

    /* *********************************************
     * Tests for toAtomicLong
     * ********************************************* */

    @Test
    public void testToAtomicLongCreatesNewInstanceWithSameValue() {
        AtomicLong source = new AtomicLong(12345L);
        AtomicLong result = AtomicLongConversions.toAtomicLong(source, dummyConverter);

        // Ensure a new instance is created (not the same reference)
        assertNotSame("Result should be a new AtomicLong instance", source, result);
        // Ensure the value is identical
        assertEquals("Result should contain the same long value as the source", source.get(), result.get());
    }

    @Test
    public void testToAtomicLongWithZeroValue() {
        AtomicLong source = new AtomicLong(0L);
        AtomicLong result = AtomicLongConversions.toAtomicLong(source, dummyConverter);
        assertEquals(0L, result.get());
    }

    @Test(expected = NullPointerException.class)
    public void testToAtomicLongNullSourceThrowsNPE() {
        AtomicLongConversions.toAtomicLong(null, dummyConverter);
    }

    @Test(expected = ClassCastException.class)
    public void testToAtomicLongInvalidSourceThrowsClassCastException() {
        // Passing an object that is not an AtomicLong should cause a ClassCastException
        AtomicLongConversions.toAtomicLong("not an atomic long", dummyConverter);
    }

    /* *********************************************
     * Tests for toLocalTime
     * ********************************************* */

    @Test
    public void testToLocalTimeReturnsLocalTimeForZero() {
        // When the atomic long holds 0, the conversion should yield MIDNIGHT (or the library's definition).
        AtomicLong source = new AtomicLong(0L);
        LocalTime time = AtomicLongConversions.toLocalTime(source, dummyConverter);
        assertNotNull("Conversion should not return null", time);
        // Most conversion implementations map 0 to midnight; verify this expectation.
        assertEquals("0 should convert to midnight", LocalTime.MIDNIGHT, time);
    }

    @Test
    public void testToLocalTimeWithPositiveValue() {
        // Use a known value that maps cleanly to a LocalTime (e.g., 1 hour = 3_600_000 milliseconds).
        // The exact conversion logic of LongConversions is not exposed, but we can at least
        // verify that the result is a LocalTime instance and that the hour/minute/second fields
        // correspond to the supplied long when interpreted as milliseconds since midnight.
        long oneHourInMillis = 60L * 60 * 1000; // 3,600,000 ms
        AtomicLong source = new AtomicLong(oneHourInMillis);
        LocalTime time = AtomicLongConversions.toLocalTime(source, dummyConverter);
        assertNotNull("Result should not be null", time);
        // Expect the hour component to be 1 (if the conversion treats the long as milliseconds)
        assertEquals("Hour component should be 1", 1, time.getHour());
        // Minutes and seconds should be zero for an exact hour value
        assertEquals("Minute component should be 0", 0, time.getMinute());
        assertEquals("Second component should be 0", 0, time.getSecond());
    }

    @Test(expected = NullPointerException.class)
    public void testToLocalTimeNullSourceThrowsNPE() {
        AtomicLongConversions.toLocalTime(null, dummyConverter);
    }

    @Test(expected = ClassCastException.class)
    public void testToLocalTimeInvalidSourceThrowsClassCastException() {
        // Passing a non‑AtomicLong object should result in a ClassCastException
        AtomicLongConversions.toLocalTime(Integer.valueOf(42), dummyConverter);
    }
}
