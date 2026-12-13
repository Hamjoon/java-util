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
        // The AtomicInteger value represents the number of **milliseconds** since midnight,
        // because {@link AtomicIntegerConversions#toLocalTime(Object, Converter)} interprets
        // the integer as milliseconds. 3661 ms = 3 seconds and 661 milliseconds.
        AtomicInteger atomicInt = new AtomicInteger(3661);

        // Expected LocalTime is 00:00:03.661
        LocalTime expected = LocalTime.of(0, 0, 3, 661_000_000);
        LocalTime actual = AtomicIntegerConversions.toLocalTime(atomicInt, null);

        assertEquals("AtomicInteger value 3661 should be converted to LocalTime 00:00:03.661",
                     expected, actual);
    }
}
