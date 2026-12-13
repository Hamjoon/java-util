package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.DateConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import java.math.BigInteger;
import java.util.Date;
import java.time.Instant;

/**
 * Tests for {@link DateConversions#toBigInteger(Object, Converter)}.
 *
 * The {@code DateConversions.toBigInteger} implementation returns the number of
 * nanoseconds since the epoch.  Therefore, when converting a {@code Date} or
 * {@code Instant} (which provide milliseconds), the expected value must be
 * multiplied by {@code 1_000_000}.
 */
public class DateConversions_toBigInteger_14_STest {

    private static final BigInteger ONE_MILLION = BigInteger.valueOf(1_000_000L);

    @Test
    public void testToBigInteger() {
        // 1. Convert a java.util.Date – the result should be epoch‑nanoseconds as a BigInteger
        Date date = new Date(123_456_789L);
        BigInteger fromDate = DateConversions.toBigInteger(date, null);
        BigInteger expectedDate = BigInteger.valueOf(date.getTime()).multiply(ONE_MILLION);
        assertEquals("Date conversion failed", expectedDate, fromDate);

        // 2. Convert a java.time.Instant – should behave the same as Date (nanoseconds)
        Instant instant = Instant.ofEpochMilli(987_654_321L);
        BigInteger fromInstant = DateConversions.toBigInteger(instant, null);
        BigInteger expectedInstant = BigInteger.valueOf(instant.toEpochMilli()).multiply(ONE_MILLION);
        assertEquals("Instant conversion failed", expectedInstant, fromInstant);

        // 3. Convert a plain Long – treated as epoch‑millis, so also multiplied by 1_000_000
        Long longValue = 555L;
        BigInteger fromLong = DateConversions.toBigInteger(longValue, null);
        BigInteger expectedLong = BigInteger.valueOf(longValue).multiply(ONE_MILLION);
        assertEquals("Long conversion failed", expectedLong, fromLong);

        // 4. Convert a numeric String – parsed as a long (epoch‑millis) then scaled to nanoseconds
        String numericString = "42";
        BigInteger fromString = DateConversions.toBigInteger(numericString, null);
        BigInteger expectedString = BigInteger.valueOf(42L).multiply(ONE_MILLION);
        assertEquals("String conversion failed", expectedString, fromString);

        // 5. Null input should yield null (no conversion possible)
        assertNull("Null input should return null", DateConversions.toBigInteger(null, null));
    }
}
