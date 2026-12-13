package com.cedarsoftware.util.convert;

import org.junit.Test;

import java.math.BigInteger;
import java.time.LocalTime;
import java.time.OffsetTime;
import java.time.ZoneOffset;

import static org.junit.Assert.*;

public class BigIntegerConversions_toOffsetTime_11_STest {

    @Test
    public void testToOffsetTime() {
        // Arrange: a BigInteger representing 1 hour in **nanoseconds** of the day
        // (the conversion method expects a value suitable for LocalTime.ofNanoOfDay)
        BigInteger nanos = BigInteger.valueOf(3_600_000_000_000L); // 1 hour = 3,600,000,000,000 ns

        // Act: invoke the conversion method (converter argument is not needed for this path)
        OffsetTime actual = BigIntegerConversions.toOffsetTime(nanos, null);

        // Assert: the result should be the OffsetTime at UTC corresponding to 01:00:00
        OffsetTime expected = OffsetTime.of(LocalTime.of(1, 0), ZoneOffset.UTC);

        assertEquals("OffsetTime conversion from BigInteger nanoseconds failed", expected, actual);
    }
}
