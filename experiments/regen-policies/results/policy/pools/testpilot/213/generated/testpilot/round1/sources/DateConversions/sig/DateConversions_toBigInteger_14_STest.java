package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.DateConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import java.math.BigInteger;
import java.util.Date;
import java.time.Instant;

/**
 * Tests for {@link DateConversions#toBigInteger(Object, Converter)}.
 */
public class DateConversions_toBigInteger_14_STest {

    @Test
    public void testToBigInteger() {
        // 1. Convert a java.util.Date – the result should be the epoch‑millis as a BigInteger
        Date date = new Date(123_456_789L);
        BigInteger fromDate = DateConversions.toBigInteger(date, null);
        assertEquals("Date conversion failed", BigInteger.valueOf(date.getTime()), fromDate);

        // 2. Convert a java.time.Instant – should behave the same as Date
        Instant instant = Instant.ofEpochMilli(987_654_321L);
        BigInteger fromInstant = DateConversions.toBigInteger(instant, null);
        assertEquals("Instant conversion failed", BigInteger.valueOf(instant.toEpochMilli()), fromInstant);

        // 3. Convert a plain Long – should be wrapped directly into a BigInteger
        Long longValue = 555L;
        BigInteger fromLong = DateConversions.toBigInteger(longValue, null);
        assertEquals("Long conversion failed", BigInteger.valueOf(longValue), fromLong);

        // 4. Convert a numeric String – the method should parse the string to a number
        String numericString = "42";
        BigInteger fromString = DateConversions.toBigInteger(numericString, null);
        assertEquals("String conversion failed", BigInteger.valueOf(42L), fromString);

        // 5. Null input should yield null (no conversion possible)
        assertNull("Null input should return null", DateConversions.toBigInteger(null, null));
    }
}
