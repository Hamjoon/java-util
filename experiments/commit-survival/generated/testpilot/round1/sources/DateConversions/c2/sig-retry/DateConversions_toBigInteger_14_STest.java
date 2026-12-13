package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.DateConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import org.mockito.Mockito;

import java.math.BigInteger;
import java.time.Instant;
import java.util.Date;

import static org.junit.Assert.*;

public class DateConversions_toBigInteger_14_STest {

    @Test
    public void testToBigInteger() {
        // 1. Convert a java.util.Date – should yield the epoch‑nanoseconds as a BigInteger
        Date date = new Date(12345L);
        BigInteger fromDate = DateConversions.toBigInteger(date, null);
        // Date.getTime() returns milliseconds; DateConversions converts to nanoseconds
        BigInteger expectedFromDate = BigInteger.valueOf(date.getTime()).multiply(BigInteger.valueOf(1_000_000L));
        assertEquals(expectedFromDate, fromDate);

        // 2. Convert a java.time.Instant – should also yield the epoch‑nanoseconds as a BigInteger
        Instant instant = Instant.ofEpochMilli(67890L);
        BigInteger fromInstant = DateConversions.toBigInteger(instant, null);
        // Instant.toEpochMilli() returns milliseconds; conversion should be to nanoseconds
        BigInteger expectedFromInstant = BigInteger.valueOf(instant.toEpochMilli()).multiply(BigInteger.valueOf(1_000_000L));
        assertEquals(expectedFromInstant, fromInstant);

        // 3. Null input should return null
        assertNull(DateConversions.toBigInteger(null, null));

        // 4. For a type that DateConversions does not handle, it should delegate to the supplied Converter
        Converter mockConverter = Mockito.mock(Converter.class);
        String numericString = "42";
        Mockito.when(mockConverter.convert(numericString, BigInteger.class)).thenReturn(BigInteger.valueOf(42L));

        BigInteger fromString = DateConversions.toBigInteger(numericString, mockConverter);
        assertEquals(BigInteger.valueOf(42L), fromString);
        Mockito.verify(mockConverter).convert(numericString, BigInteger.class);
    }
}
