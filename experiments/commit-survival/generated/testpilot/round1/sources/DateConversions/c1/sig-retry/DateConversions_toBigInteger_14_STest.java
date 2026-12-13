package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.DateConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;

import java.math.BigInteger;
import java.util.Date;

import static org.junit.Assert.*;

public class DateConversions_toBigInteger_14_STest {

    @Test
    public void testToBigInteger() {
        // 1. Convert a java.util.Date – should become the epoch nanoseconds as a BigInteger
        // (DateConversions currently returns nanoseconds, i.e., milliseconds * 1_000_000)
        Date fixedDate = new Date(1622548800000L); // 2021‑06‑01T12:00:00Z
        BigInteger fromDate = DateConversions.toBigInteger(fixedDate, null);
        BigInteger expectedFromDate = BigInteger.valueOf(fixedDate.getTime() * 1_000_000L);
        assertEquals(expectedFromDate, fromDate);

        // 2. Convert a Long – should be wrapped directly into a BigInteger
        Long longValue = 123456789L;
        BigInteger fromLong = DateConversions.toBigInteger(longValue, null);
        assertEquals(BigInteger.valueOf(longValue), fromLong);

        // 3. Convert a numeric String – should be parsed as a BigInteger
        String numericString = "9876543210";
        BigInteger fromString = DateConversions.toBigInteger(numericString, null);
        assertEquals(new BigInteger(numericString), fromString);

        // 4. Convert null – the method should return null rather than throwing
        assertNull(DateConversions.toBigInteger(null, null));
    }
}
