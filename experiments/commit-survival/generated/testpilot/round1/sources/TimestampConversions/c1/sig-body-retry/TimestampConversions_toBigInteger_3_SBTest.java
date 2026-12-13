package com.cedarsoftware.util.convert;

import org.junit.Test;
import static org.junit.Assert.*;

import java.math.BigInteger;
import java.sql.Timestamp;
import java.util.Date;

/**
 * Tests for {@link TimestampConversions#toBigInteger(Object, Converter)}.
 *
 * The original test attempted to convert a {@link java.time.Duration},
 * which the current implementation of {@code TimestampConversions.toBigInteger}
 * does not support and results in a {@code ClassCastException}.  This fixed
 * version tests the types that are actually handled: {@link java.sql.Timestamp}
 * and {@link java.util.Date}.
 */
public class TimestampConversions_toBigInteger_3_SBTest {

    @Test
    public void testToBigIntegerFromTimestamp() {
        // Create a Timestamp representing 2021‑01‑01T00:00:00.123456789Z
        // Epoch milliseconds = 1609459200123
        Timestamp ts = new Timestamp(1_609_459_200_123L);
        // setNanos sets the nanosecond fraction of the second (0‑999,999,999)
        ts.setNanos(123_456_789);

        // Expected total nanoseconds:
        //   (epoch millis * 1_000_000) + (nanoseconds % 1_000_000)
        // The % part adds the sub‑millisecond nanoseconds that are not represented
        // in the millisecond value returned by getTime().
        BigInteger expected = BigInteger.valueOf(ts.getTime())
                .multiply(BigInteger.valueOf(1_000_000L))
                .add(BigInteger.valueOf(ts.getNanos() % 1_000_000));

        BigInteger actual = TimestampConversions.toBigInteger(ts, null);
        assertEquals("Conversion from Timestamp should yield total nanoseconds",
                expected, actual);
    }

    @Test
    public void testToBigIntegerFromDate() {
        // Date representing 2021‑01‑01T00:00:00.123Z (epoch millis = 1609459200123)
        Date date = new Date(1_609_459_200_123L);

        // Expected value: epoch milliseconds converted to nanoseconds
        BigInteger expected = BigInteger.valueOf(date.getTime())
                .multiply(BigInteger.valueOf(1_000_000L));

        BigInteger actual = TimestampConversions.toBigInteger(date, null);
        assertEquals("Conversion from Date should yield epoch nanoseconds",
                expected, actual);
    }
}
