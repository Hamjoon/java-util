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

        // 3661 seconds = 1 hour, 1 minute, 1 second
        BigInteger seconds = BigInteger.valueOf(3661);
        LocalTime expected = LocalTime.of(1, 1, 1);
        LocalTime actual = BigIntegerConversions.toLocalTime(seconds, null);
        assertEquals(expected, actual);
    }
}
