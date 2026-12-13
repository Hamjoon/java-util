package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.TimestampConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.math.BigInteger;
import java.util.Date;
import java.sql.Timestamp;

/**
 * Tests for {@link TimestampConversions#toBigInteger(Object, Converter)}.
 */
public class TimestampConversions_toBigInteger_3_STest {

    @Test
    public void testToBigInteger() {
        // Create a mock Converter – the method under test does not rely on it for the
        // types we are exercising, but the signature requires a non‑null argument.
        Converter converter = Mockito.mock(Converter.class);

        // 1. java.util.Date → BigInteger (epoch milliseconds)
        Date date = new Date(123_456_789L);
        BigInteger expectedFromDate = BigInteger.valueOf(123_456_789L);
        assertEquals("Date should convert to its epoch milliseconds as BigInteger",
                expectedFromDate,
                TimestampConversions.toBigInteger(date, converter));

        // 2. java.sql.Timestamp → BigInteger (epoch milliseconds)
        Timestamp timestamp = new Timestamp(987_654_321L);
        BigInteger expectedFromTimestamp = BigInteger.valueOf(987_654_321L);
        assertEquals("Timestamp should convert to its epoch milliseconds as BigInteger",
                expectedFromTimestamp,
                TimestampConversions.toBigInteger(timestamp, converter));

        // 3. Long value → BigInteger (direct conversion)
        Long longValue = 555L;
        BigInteger expectedFromLong = BigInteger.valueOf(555L);
        assertEquals("Long should convert directly to BigInteger",
                expectedFromLong,
                TimestampConversions.toBigInteger(longValue, converter));

        // 4. Null input → null result
        assertNull("Null input should return null",
                TimestampConversions.toBigInteger(null, converter));
    }
}
