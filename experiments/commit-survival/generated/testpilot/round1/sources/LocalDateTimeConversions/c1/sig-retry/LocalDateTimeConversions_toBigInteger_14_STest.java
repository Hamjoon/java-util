package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.LocalDateTimeConversions;
import org.junit.Test;

import java.math.BigInteger;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.Collections;
import java.util.Map;

import static org.junit.Assert.*;

public class LocalDateTimeConversions_toBigInteger_14_STest {

    /**
     * Minimal stub of {@link Converter} that supplies a non‑null options map.
     * The conversion logic in {@link LocalDateTimeConversions#toBigInteger}
     * only needs the {@code getOptions()} method; all other behaviour is
     * irrelevant for this test.
     */
    private static class DummyConverter extends Converter {
        @Override
        public Map<String, Object> getOptions() {
            return Collections.emptyMap();
        }
    }

    @Test
    public void testToBigInteger() {
        // Arrange: a known LocalDateTime instance
        LocalDateTime ldt = LocalDateTime.of(2020, 1, 2, 3, 4, 5);
        // Expected BigInteger is the epoch‑second value (UTC) of the LocalDateTime
        BigInteger expected = BigInteger.valueOf(ldt.toEpochSecond(ZoneOffset.UTC));

        // Act: convert using the method under test with a non‑null Converter
        Converter dummy = new DummyConverter();
        BigInteger actual = LocalDateTimeConversions.toBigInteger(ldt, dummy);

        // Assert: the conversion matches the expected epoch‑second value
        assertEquals("Conversion of LocalDateTime to BigInteger should match epoch seconds",
                     expected, actual);

        // Additional sanity check: non‑LocalDateTime input should yield null
        assertNull("Non‑LocalDateTime input should return null",
                   LocalDateTimeConversions.toBigInteger("not a date", dummy));
    }
}
