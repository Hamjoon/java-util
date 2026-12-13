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
        // 1. Convert a java.util.Date – should yield the epoch‑millis as a BigInteger
        Date date = new Date(12345L);
        BigInteger fromDate = DateConversions.toBigInteger(date, null);
        assertEquals(BigInteger.valueOf(date.getTime()), fromDate);

        // 2. Convert a java.time.Instant – should also yield the epoch‑millis as a BigInteger
        Instant instant = Instant.ofEpochMilli(67890L);
        BigInteger fromInstant = DateConversions.toBigInteger(instant, null);
        assertEquals(BigInteger.valueOf(instant.toEpochMilli()), fromInstant);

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
