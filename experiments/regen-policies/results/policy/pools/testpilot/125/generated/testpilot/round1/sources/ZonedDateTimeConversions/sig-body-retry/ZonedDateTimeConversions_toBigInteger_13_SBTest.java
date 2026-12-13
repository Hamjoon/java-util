package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.ZonedDateTimeConversions;
import org.junit.Test;
import java.time.ZonedDateTime;
import java.time.ZoneOffset;
import java.time.Instant;
import java.math.BigInteger;
import static org.junit.Assert.*;

public class ZonedDateTimeConversions_toBigInteger_13_SBTest {

    @Test
    public void testToBigInteger() {
        // Arrange: a known ZonedDateTime in UTC
        ZonedDateTime zdt = ZonedDateTime.of(2020, 5, 4, 12, 34, 56, 0, ZoneOffset.UTC);
        Instant instant = zdt.toInstant();

        // Expected BigInteger is the epoch‑nanosecond representation of the instant
        // (epoch milliseconds multiplied by 1_000_000)
        BigInteger expected = BigInteger.valueOf(instant.toEpochMilli()).multiply(BigInteger.valueOf(1_000_000L));

        // Act: invoke the method under test (converter argument is not used for this path)
        BigInteger actual = ZonedDateTimeConversions.toBigInteger(zdt, null);

        // Assert: the conversion yields the expected BigInteger
        assertEquals("BigInteger conversion of ZonedDateTime should match epoch nanoseconds",
                     expected, actual);
    }
}
