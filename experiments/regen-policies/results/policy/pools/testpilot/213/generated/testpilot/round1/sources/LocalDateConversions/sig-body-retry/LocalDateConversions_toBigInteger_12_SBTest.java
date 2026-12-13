package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.InstantConversions;
import org.junit.Test;

import java.math.BigInteger;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.Collections;
import java.util.Map;

import static org.junit.Assert.*;

public class LocalDateConversions_toBigInteger_12_SBTest {

    /**
     * Minimal stub of {@link Converter} that supplies an empty options map.
     * Only {@link Converter#getOptions()} is required for the conversion
     * methods used in this test.
     */
    private static final Converter DUMMY_CONVERTER = new Converter() {
        @Override
        public Map<String, Object> getOptions() {
            return Collections.emptyMap();
        }
    };

    @Test
    public void testToBigInteger() {
        // -------------------------------------------------
        // 1. Verify that a null source returns null result
        // -------------------------------------------------
        assertNull("Converting null should return null",
                LocalDateConversions.toBigInteger(null, null));

        // -------------------------------------------------
        // 2. Verify conversion of a concrete LocalDate
        // -------------------------------------------------
        // Choose a known date
        LocalDate date = LocalDate.of(2020, 1, 2); // 2020‑01‑02

        // Expected Instant: start of day at UTC
        java.time.Instant expectedInstant = date.atStartOfDay(ZoneOffset.UTC).toInstant();

        // Expected BigInteger using the same logic that LocalDateConversions delegates to
        BigInteger expected = InstantConversions.toBigInteger(expectedInstant, DUMMY_CONVERTER);

        // Actual conversion via LocalDateConversions
        BigInteger actual = LocalDateConversions.toBigInteger(date, DUMMY_CONVERTER);

        // Assert equality
        assertEquals("BigInteger conversion of LocalDate does not match expected value",
                expected, actual);
    }
}
