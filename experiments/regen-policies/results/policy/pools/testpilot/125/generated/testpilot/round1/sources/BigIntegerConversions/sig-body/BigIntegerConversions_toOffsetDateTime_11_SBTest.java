package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.BigIntegerConversions;
import org.junit.Test;
import static org.junit.Assert.*;

import java.math.BigInteger;
import java.time.Instant;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;

public class BigIntegerConversions_toOffsetDateTime_11_SBTest {

    @Test
    public void testToOffsetDateTime() {
        // Test a non‑zero epoch second value
        BigInteger epochSeconds = new BigInteger("1609459200"); // 2021‑01‑01T00:00:00Z
        OffsetDateTime result = BigIntegerConversions.toOffsetDateTime(epochSeconds, null);
        OffsetDateTime expected = OffsetDateTime.ofInstant(Instant.ofEpochSecond(1609459200L), ZoneOffset.UTC);
        assertEquals("OffsetDateTime conversion for 1609459200 seconds", expected, result);

        // Test the epoch (zero) value
        OffsetDateTime zeroResult = BigIntegerConversions.toOffsetDateTime(BigInteger.ZERO, null);
        OffsetDateTime zeroExpected = OffsetDateTime.ofInstant(Instant.EPOCH, ZoneOffset.UTC);
        assertEquals("OffsetDateTime conversion for epoch (0 seconds)", zeroExpected, zeroResult);
    }
}
