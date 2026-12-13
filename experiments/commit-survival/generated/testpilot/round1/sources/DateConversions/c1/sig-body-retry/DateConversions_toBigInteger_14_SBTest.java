package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.DateConversions;
import org.junit.Test;

import java.time.Instant;
import java.util.Date;
import java.math.BigInteger;

import static org.junit.Assert.*;

public class DateConversions_toBigInteger_14_SBTest {

    @Test
    public void testToBigInteger() {
        // Arrange: an Instant representing a known epoch‑millisecond value
        Instant instant = Instant.ofEpochMilli(12_345L);
        // DateConversions expects a java.util.Date, so convert the Instant to Date
        Date date = Date.from(instant);

        // Act: convert the Date to a BigInteger using DateConversions
        BigInteger result = DateConversions.toBigInteger(date, null);

        // Assert: the result should be the epoch‑millisecond value as a BigInteger
        assertEquals(BigInteger.valueOf(12_345L), result);
    }
}
