package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.LongConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import java.time.LocalTime;
import java.time.ZoneId;
import static org.mockito.Mockito.*;

public class LongConversions_toLocalTime_1_STest {

    @Test
    public void testToLocalTime() {
        // Arrange – a mock Converter that supplies a known ZoneId (UTC)
        Converter mockConverter = mock(Converter.class);
        when(mockConverter.getZoneId()).thenReturn(ZoneId.of("UTC"));

        // 2021‑01‑01T12:34:56Z expressed as epoch milliseconds
        long epochMillis = 1_609_504_496_000L; // 2021-01-01 12:34:56 UTC

        // Act – convert the long value to a LocalTime
        LocalTime resultFromLong = LongConversions.toLocalTime(epochMillis, mockConverter);

        // Assert – the conversion should respect the UTC zone and yield the correct time-of‑day
        assertEquals(LocalTime.of(12, 34, 56), resultFromLong);

        // Act – also verify that passing a LocalTime through the method returns the same instance/value
        LocalTime original = LocalTime.of(1, 2, 3);
        LocalTime resultFromLocalTime = LongConversions.toLocalTime(original, mockConverter);

        // Assert – the method should be idempotent for LocalTime inputs
        assertSame(original, resultFromLocalTime);
    }
}
