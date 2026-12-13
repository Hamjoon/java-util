package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.IntegerConversions;
import java.time.LocalTime;
import org.junit.Test;
import static org.junit.Assert.*;

public class IntegerConversions_toLocalTime_1_STest {

    @Test
    public void testToLocalTime() {
        // 0 milliseconds -> 00:00
        LocalTime midnight = IntegerConversions.toLocalTime(Integer.valueOf(0), null);
        assertEquals(LocalTime.MIDNIGHT, midnight);

        // 3,661,000 milliseconds -> 01:01:01
        LocalTime oneHourOneMinuteOneSecond = IntegerConversions.toLocalTime(Integer.valueOf(3_661_000), null);
        assertEquals(LocalTime.of(1, 1, 1), oneHourOneMinuteOneSecond);

        // 86,399,000 milliseconds -> 23:59:59 (using a Long to ensure overload works)
        LocalTime almostMidnight = IntegerConversions.toLocalTime(Long.valueOf(86_399_000L), null);
        assertEquals(LocalTime.of(23, 59, 59), almostMidnight);
    }
}
