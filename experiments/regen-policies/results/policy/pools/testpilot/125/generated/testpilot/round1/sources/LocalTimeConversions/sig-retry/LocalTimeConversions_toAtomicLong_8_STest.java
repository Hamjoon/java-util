package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.LocalTimeConversions;
import com.cedarsoftware.util.convert.Converter;
import java.time.LocalTime;
import java.util.concurrent.atomic.AtomicLong;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

public class LocalTimeConversions_toAtomicLong_8_STest {

    @Test
    public void testToAtomicLong() {
        // Arrange – a LocalTime instance
        LocalTime lt = LocalTime.of(12, 34, 56, 789_000_000); // 12:34:56.789
        // LocalTimeConversions.toAtomicLong returns the number of **milliseconds** of the day,
        // not nanoseconds. Convert the expected value accordingly.
        long expectedMillis = lt.toNanoOfDay() / 1_000_000L;

        // A mock Converter (not used by the method for LocalTime, but required by signature)
        Converter mockConverter = Mockito.mock(Converter.class);

        // Act – convert the LocalTime to AtomicLong
        AtomicLong atomicFromLocalTime = LocalTimeConversions.toAtomicLong(lt, mockConverter);

        // Assert – the AtomicLong contains the correct millisecond value
        assertNotNull("Resulting AtomicLong should not be null", atomicFromLocalTime);
        assertEquals("AtomicLong value should match LocalTime milliseconds of day",
                     expectedMillis, atomicFromLocalTime.get());

        // -----------------------------------------------------------------
        // Additional scenario: converting a Number (Integer) to AtomicLong
        // -----------------------------------------------------------------
        Integer number = 12345;
        AtomicLong atomicFromNumber = LocalTimeConversions.toAtomicLong(number, mockConverter);

        assertNotNull("Resulting AtomicLong from Number should not be null", atomicFromNumber);
        assertEquals("AtomicLong value should match the integer value",
                     number.longValue(), atomicFromNumber.get());
    }
}
