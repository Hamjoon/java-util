package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.TimestampConversions;
import org.junit.Test;
import static org.junit.Assert.*;

import java.math.BigInteger;
import java.time.Duration;
import java.util.Date;

/**
 * Tests for {@link TimestampConversions#toBigInteger(Object, Converter)}.
 */
public class TimestampConversions_toBigInteger_3_SBTest {

    @Test
    public void testToBigInteger() {
        // ----- Test with a java.time.Duration instance -----
        Duration duration = Duration.ofSeconds(5, 123_456_789); // 5 seconds + 123,456,789 ns
        // Expected value: total nanoseconds as a BigInteger
        BigInteger expectedFromDuration = BigInteger.valueOf(duration.getSeconds())
                .multiply(BigInteger.valueOf(1_000_000_000L))
                .add(BigInteger.valueOf(duration.getNano()));

        BigInteger actualFromDuration = TimestampConversions.toBigInteger(duration, null);
        assertEquals("Conversion from Duration should yield total nanoseconds",
                expectedFromDuration, actualFromDuration);

        // ----- Test with a java.util.Date instance -----
        // Date representing 2021‑01‑01T00:00:00.123Z (epoch millis = 1609459200123)
        Date date = new Date(1_609_459_200_123L);
        // Expected value: epoch milliseconds converted to nanoseconds
        BigInteger expectedFromDate = BigInteger.valueOf(date.getTime())
                .multiply(BigInteger.valueOf(1_000_000L));

        BigInteger actualFromDate = TimestampConversions.toBigInteger(date, null);
        assertEquals("Conversion from Date should yield epoch nanoseconds",
                expectedFromDate, actualFromDate);
    }
}
