package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.BigIntegerConversions;
import org.junit.Test;

import java.math.BigInteger;
import java.time.LocalTime;

import static org.junit.Assert.*;

public class BigIntegerConversions_toLocalTime_8_STest {

    @Test
    public void testToLocalTime() {
        // Zero should map to midnight
        assertEquals(LocalTime.MIDNIGHT,
                BigIntegerConversions.toLocalTime(BigInteger.ZERO, null));

        // The conversion treats the BigInteger value as nanoseconds.
        // 3 661 nanoseconds = 00:00:00.000003661
        BigInteger nanos = BigInteger.valueOf(3661);
        LocalTime expected = LocalTime.ofNanoOfDay(3661);
        LocalTime actual = BigIntegerConversions.toLocalTime(nanos, null);
        assertEquals(expected, actual);
    }
}
