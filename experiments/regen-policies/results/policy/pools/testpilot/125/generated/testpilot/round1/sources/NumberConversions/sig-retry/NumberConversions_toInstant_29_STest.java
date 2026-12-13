package com.cedarsoftware.util.convert;

import org.junit.Test;
import static org.junit.Assert.*;

import java.time.Instant;
import java.util.Date;

/**
 * Tests for {@link NumberConversions#toInstant(Object, Converter)}.
 *
 * The {@code NumberConversions.toInstant} method only supports {@link java.util.Date}
 * and {@link java.lang.Number} (epoch‑millis) inputs. Supplying an {@link java.time.Instant}
 * directly results in a {@code ClassCastException}. This test class verifies the
 * supported conversions and also confirms the expected failure for an unsupported
 * type.
 */
public class NumberConversions_toInstant_29_STest {

    /**
     * Verify that passing an {@link java.time.Instant} (which is not a supported
     * source type) throws a {@code ClassCastException}.
     */
    @Test(expected = ClassCastException.class)
    public void testInstantNotSupported() {
        Instant now = Instant.now();
        // The method attempts to cast the input to {@link Number}, so this call
        // must throw a ClassCastException.
        NumberConversions.toInstant(now, null);
    }

    /**
     * Verify that a {@link java.util.Date} is correctly converted to an {@link Instant}
     * representing the same epoch‑millis.
     */
    @Test
    public void testDateConversion() {
        // 2021‑01‑01T00:00:00.123Z
        Date date = new Date(1_609_459_200_123L);
        Instant expected = Instant.ofEpochMilli(date.getTime());

        Instant result = NumberConversions.toInstant(date, null);
        assertEquals("Date should be converted to the correct Instant", expected, result);
    }

    /**
     * Verify that a {@link Long} containing epoch‑millis is correctly converted
     * to the corresponding {@link Instant}.
     */
    @Test
    public void testLongConversion() {
        // 2021‑01‑01T00:00:00.123Z
        Long epochMillis = 1_609_459_200_123L;
        Instant expected = Instant.ofEpochMilli(epochMillis);

        Instant result = NumberConversions.toInstant(epochMillis, null);
        assertEquals("Long epoch‑millis should be converted to the correct Instant", expected, result);
    }
}
