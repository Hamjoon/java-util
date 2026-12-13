package com.cedarsoftware.util.convert;

import org.junit.Test;
import static org.junit.Assert.*;
import java.time.LocalTime;
import java.util.TimeZone;

/**
 * Fixed test for {@link LongConversions#toLocalTime(Object, Converter)}.
 *
 * The original test tried to mock a {@code getZoneId()} method that does not exist on
 * {@link Converter}, causing a compilation error.  This version removes the invalid mock
 * and instead relies on the JVM default time‑zone, which is set to UTC for the duration
 * of the test.  The behaviour of {@code LongConversions.toLocalTime} is verified for:
 * <ul>
 *   <li>Conversion from an epoch‑millisecond {@code long} to {@link LocalTime} respecting UTC.</li>
 *   <li>Idempotence when the input is already a {@link LocalTime} instance.</li>
 * </ul>
 */
public class LongConversions_toLocalTime_1_STest {

    @Test
    public void testToLocalTime() {
        // Arrange – force the JVM default zone to UTC so the conversion is deterministic
        TimeZone originalZone = TimeZone.getDefault();
        try {
            TimeZone.setDefault(TimeZone.getTimeZone("UTC"));

            // 2021‑01‑01T12:34:56Z expressed as epoch milliseconds
            long epochMillis = 1_609_504_496_000L; // 2021-01-01 12:34:56 UTC

            // Act – convert the long value to a LocalTime (no Converter needed)
            LocalTime resultFromLong = LongConversions.toLocalTime(epochMillis, null);

            // Assert – the conversion should respect the UTC zone and yield the correct time‑of‑day
            assertEquals(LocalTime.of(12, 34, 56), resultFromLong);

            // Act – also verify that passing a LocalTime through the method returns the same instance/value
            LocalTime original = LocalTime.of(1, 2, 3);
            LocalTime resultFromLocalTime = LongConversions.toLocalTime(original, null);

            // Assert – the method should be idempotent for LocalTime inputs
            assertSame(original, resultFromLocalTime);
        } finally {
            // Restore the original default zone to avoid side‑effects on other tests
            TimeZone.setDefault(originalZone);
        }
    }
}
