package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.AtomicIntegerConversions;
import org.junit.Test;
import static org.junit.Assert.*;

import java.time.LocalTime;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Tests for {@link AtomicIntegerConversions#toLocalTime(Object, Converter)}.
 */
public class AtomicIntegerConversions_toLocalTime_2_STest {

    @Test
    public void testToLocalTime() {
        // The AtomicInteger value represents the number of seconds since midnight.
        // 1 hour = 3600 seconds, 1 minute = 60 seconds, plus 1 second = 3661 seconds.
        AtomicInteger atomicInt = new AtomicInteger(3661);

        // The method under test should convert the integer to a LocalTime of 01:01:01.
        LocalTime expected = LocalTime.of(1, 1, 1);
        LocalTime actual = AtomicIntegerConversions.toLocalTime(atomicInt, null);

        assertEquals("AtomicInteger value 3661 should be converted to LocalTime 01:01:01",
                     expected, actual);
    }
}
