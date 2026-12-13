package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.TimestampConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.math.BigInteger;
import java.util.Date;
import java.time.Instant;

public class TimestampConversions_toBigInteger_3_STest {

    @Test
    public void testToBigInteger() {
        // Arrange – a mock Converter (not used for the supported types)
        Converter mockConverter = Mockito.mock(Converter.class);

        // 1. java.util.Date → BigInteger (epoch milliseconds)
        Date date = new Date(123_456_789L);
        BigInteger fromDate = TimestampConversions.toBigInteger(date, mockConverter);
        assertEquals(BigInteger.valueOf(123_456_789L), fromDate);

        // 2. java.time.Instant → BigInteger (epoch milliseconds)
        Instant instant = Instant.ofEpochMilli(987_654_321L);
        BigInteger fromInstant = TimestampConversions.toBigInteger(instant, mockConverter);
        assertEquals(BigInteger.valueOf(987_654_321L), fromInstant);

        // 3. java.lang.Long (Number) → BigInteger (value unchanged)
        Long longValue = 555L;
        BigInteger fromLong = TimestampConversions.toBigInteger(longValue, mockConverter);
        assertEquals(BigInteger.valueOf(555L), fromLong);
    }
}
