package com.cedarsoftware.util.convert;

import org.junit.Test;
import java.time.LocalTime;
import java.util.concurrent.atomic.AtomicLong;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class AtomicLongConversionsTest {

    /* ----------------------------------------------------------------------
     * Helper to create a minimal, functional Converter instance.
     * ---------------------------------------------------------------------- */
    private static Converter createConverter() {
        // ConverterOptions has a public no‑arg constructor (as per the API spec).
        return new Converter(new ConverterOptions());
    }

    /* ----------------------------------------------------------------------
     * 1. toAtomicLong – normal conversion
     * ---------------------------------------------------------------------- */
    @Test
    public void testToAtomicLongCopiesValue() {
        AtomicLong source = new AtomicLong(12345L);
        Converter converter = createConverter();   // not used by the method but required by signature

        AtomicLong result = AtomicLongConversions.toAtomicLong(source, converter);

        // Same numeric value?
        assertEquals("Returned AtomicLong should contain the same value as the source",
                     source.get(), result.get());

        // Different object (the method creates a new instance)?
        assertNotSame("Returned AtomicLong must be a new instance, not the original",
                      source, result);
    }

    /* ----------------------------------------------------------------------
     * 2. toAtomicLong – null input (expect NPE)
     * ---------------------------------------------------------------------- */
    @Test
    public void testToAtomicLongNullInput() {
        Converter converter = createConverter();
        try {
            AtomicLongConversions.toAtomicLong(null, converter);
            fail("Expected NullPointerException when source is null");
        } catch (NullPointerException expected) {
            // success
        }
    }

    /* ----------------------------------------------------------------------
     * 3. toAtomicLong – wrong type (expect ClassCastException)
     * ---------------------------------------------------------------------- */
    @Test
    public void testToAtomicLongWrongType() {
        Converter converter = createConverter();
        Object notAnAtomicLong = "I am not an AtomicLong";

        try {
            AtomicLongConversions.toAtomicLong(notAnAtomicLong, converter);
            fail("Expected ClassCastException when source is not an AtomicLong");
        } catch (ClassCastException expected) {
            // success
        }
    }

    /* ----------------------------------------------------------------------
     * 4. toLocalTime – positive epoch seconds (happy path)
     * ---------------------------------------------------------------------- */
    @Test
    public void testToLocalTimePositiveEpoch() {
        long epochSeconds = 12_345L;               // arbitrary positive number of seconds
        AtomicLong source = new AtomicLong(epochSeconds);
        Converter converter = createConverter();

        LocalTime result = AtomicLongConversions.toLocalTime(source, converter);
        LocalTime expected = LongConversions.toLocalTime(epochSeconds, converter);

        assertThat("LocalTime result should match LongConversions conversion",
                   result, is(equalTo(expected)));
    }

    /* ----------------------------------------------------------------------
     * 5. toLocalTime – negative epoch seconds (edge case)
     * ---------------------------------------------------------------------- */
    @Test
    public void testToLocalTimeNegativeEpoch() {
        long epochSeconds = -7_200L;               // -2 hours (i.e., 22:00 of the previous day)
        AtomicLong source = new AtomicLong(epochSeconds);
        Converter converter = createConverter();

        LocalTime result = AtomicLongConversions.toLocalTime(source, converter);
        LocalTime expected = LongConversions.toLocalTime(epochSeconds, converter);

        assertThat("LocalTime conversion must handle negative epoch seconds correctly",
                   result, is(equalTo(expected)));
    }

    /* ----------------------------------------------------------------------
     * 6. toLocalTime – null input (expect NPE)
     * ---------------------------------------------------------------------- */
    @Test
    public void testToLocalTimeNullInput() {
        Converter converter = createConverter();

        try {
            AtomicLongConversions.toLocalTime(null, converter);
            fail("Expected NullPointerException when source is null");
        } catch (NullPointerException expected) {
            // success
        }
    }

    /* ----------------------------------------------------------------------
     * 7. toLocalTime – wrong type (expect ClassCastException)
     * ---------------------------------------------------------------------- */
    @Test
    public void testToLocalTimeWrongType() {
        Converter converter = createConverter();
        Object notAnAtomicLong = Integer.valueOf(42);

        try {
            AtomicLongConversions.toLocalTime(notAnAtomicLong, converter);
            fail("Expected ClassCastException when source is not an AtomicLong");
        } catch (ClassCastException expected) {
            // success
        }
    }
}
