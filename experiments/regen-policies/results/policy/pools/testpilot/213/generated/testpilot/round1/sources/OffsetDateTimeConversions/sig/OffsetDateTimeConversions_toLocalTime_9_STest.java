package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.OffsetDateTimeConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import java.time.LocalTime;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;

public class OffsetDateTimeConversions_toLocalTime_9_STest {

    @Test
    public void testToLocalTime() {
        // 1. Convert from a well‑formed ISO‑8601 time string
        String timeString = "10:15:30";
        LocalTime expectedFromString = LocalTime.of(10, 15, 30);
        LocalTime actualFromString = OffsetDateTimeConversions.toLocalTime(timeString, null);
        assertEquals("String should be parsed to the correct LocalTime", expectedFromString, actualFromString);

        // 2. Pass an existing LocalTime – the method should return an equal LocalTime
        LocalTime originalLocalTime = LocalTime.of(23, 45, 12);
        LocalTime actualFromLocalTime = OffsetDateTimeConversions.toLocalTime(originalLocalTime, null);
        assertEquals("Existing LocalTime should be returned unchanged", originalLocalTime, actualFromLocalTime);

        // 3. Convert from an OffsetDateTime – the local time component should be extracted
        OffsetDateTime offsetDateTime = OffsetDateTime.of(2023, 5, 10, 14, 30, 45, 0, ZoneOffset.UTC);
        LocalTime expectedFromOffset = offsetDateTime.toLocalTime();
        LocalTime actualFromOffset = OffsetDateTimeConversions.toLocalTime(offsetDateTime, null);
        assertEquals("OffsetDateTime should be converted to its LocalTime part", expectedFromOffset, actualFromOffset);
    }
}
