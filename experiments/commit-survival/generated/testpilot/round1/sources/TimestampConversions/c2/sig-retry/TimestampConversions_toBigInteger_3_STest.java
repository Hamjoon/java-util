package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.TimestampConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.math.BigInteger;
import java.sql.Timestamp;

/**
 * Tests for {@link TimestampConversions#toBigInteger(Object, Converter)}.
 *
 * The {@code TimestampConversions.toBigInteger} implementation only supports
 * {@link java.sql.Timestamp} and {@link java.lang.Number} inputs.  Passing a
 * {@link java.util.Date} results in a {@code ClassCastException} because the
 * method casts the argument directly to {@code Timestamp}.  Therefore this
 * test exercises the supported input types and verifies the expected
 * behaviour for {@code null} as well.
 */
public class TimestampConversions_toBigInteger_3_STest {

    @Test
    public void testToBigInteger() {
        // Create a mock Converter – the method under test does not rely on it for the
        // types we are exercising, but the signature requires a non‑null argument.
        Converter converter = Mockito.mock(Converter.class);

        // 1. java.sql.Timestamp → BigInteger (epoch milliseconds)
        Timestamp timestamp = new Timestamp(987_654_321L);
        BigInteger expectedFromTimestamp = BigInteger.valueOf(987_654_321L);
        assertEquals("Timestamp should convert to its epoch milliseconds as BigInteger",
                expectedFromTimestamp,
                TimestampConversions.toBigInteger(timestamp, converter));

        // 2. Long value → BigInteger (direct conversion)
        Long longValue = 555L;
        BigInteger expectedFromLong = BigInteger.valueOf(555L);
        assertEquals("Long should convert directly to BigInteger",
                expectedFromLong,
                TimestampConversions.toBigInteger(longValue, converter));

        // 3. Null input → null result
        assertNull("Null input should return null",
                TimestampConversions.toBigInteger(null, converter));
    }

    @Test(expected = ClassCastException.class)
    public void testDateThrowsClassCastException() {
        // java.util.Date is not a supported type for this conversion method.
        // The implementation casts the argument to java.sql.Timestamp, so a
        // ClassCastException is expected.
        Converter converter = Mockito.mock(Converter.class);
        java.util.Date date = new java.util.Date(123_456_789L);
        TimestampConversions.toBigInteger(date, converter);
    }
}
