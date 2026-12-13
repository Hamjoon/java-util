package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.DateConversions;
import com.cedarsoftware.util.convert.InstantConversions;
import org.junit.Test;

import java.math.BigInteger;
import java.time.Instant;
import java.util.Date;

import static org.junit.Assert.*;

public class DateConversions_toBigInteger_14_SBTest {

    @Test
    public void testToBigInteger() {
        // Prepare a deterministic Instant
        Instant instant = Instant.ofEpochSecond(1_600_000_000L, 123_456_789L); // 2020‑09‑13T12:26:40.123456789Z

        // Expected value using the direct Instant conversion path
        BigInteger expected = InstantConversions.toBigInteger(instant, null);

        // 1) Pass the Instant itself – should be delegated directly
        BigInteger fromInstant = DateConversions.toBigInteger(instant, null);
        assertEquals("BigInteger from Instant should match expected", expected, fromInstant);

        // 2) Pass a java.util.Date that wraps the same instant – should be converted to the same Instant first
        Date date = Date.from(instant);
        BigInteger fromDate = DateConversions.toBigInteger(date, null);
        assertEquals("BigInteger from Date should match expected", expected, fromDate);
    }
}
