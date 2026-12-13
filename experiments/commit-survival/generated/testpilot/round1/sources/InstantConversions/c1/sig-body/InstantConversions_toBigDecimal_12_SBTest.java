package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.InstantConversions;
import com.cedarsoftware.util.convert.BigDecimalConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;

import java.math.BigDecimal;
import java.time.Instant;

import static org.junit.Assert.*;

public class InstantConversions_toBigDecimal_12_SBTest {

    @Test
    public void testToBigDecimal() {
        // ----- happy path ----------------------------------------------------
        // Create an Instant with known epoch seconds and nanos
        long epochSeconds = 1_234_567L;
        int nanos = 890_123_456; // 0.890123456 seconds
        Instant instant = Instant.ofEpochSecond(epochSeconds, nanos);

        // Expected value using the same utility that the method under test delegates to
        BigDecimal expected = BigDecimalConversions.secondsAndNanosToDouble(epochSeconds, nanos);

        // The converter argument is not used by the implementation, so we can pass null
        BigDecimal actual = InstantConversions.toBigDecimal(instant, null);

        assertEquals("Converted BigDecimal does not match expected value", expected, actual);

        // ----- error handling ------------------------------------------------
        // The method casts the input to Instant, so a non‑Instant should cause
        // a ClassCastException.
        Object notAnInstant = "2023-01-01T00:00:00Z";
        try {
            InstantConversions.toBigDecimal(notAnInstant, null);
            fail("Expected ClassCastException when passing a non‑Instant object");
        } catch (ClassCastException e) {
            // expected – test passes
        }

        // ----- null handling -------------------------------------------------
        // Passing a null Instant should also result in a NullPointerException
        // because the implementation attempts to call methods on the casted value.
        try {
            InstantConversions.toBigDecimal(null, null);
            fail("Expected NullPointerException when passing null as the source object");
        } catch (NullPointerException e) {
            // expected – test passes
        }
    }
}
