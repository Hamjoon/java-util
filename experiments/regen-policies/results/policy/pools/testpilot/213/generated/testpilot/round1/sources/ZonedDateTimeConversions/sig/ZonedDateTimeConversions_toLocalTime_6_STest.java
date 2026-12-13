package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.ZonedDateTimeConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.time.LocalTime;
import java.time.ZonedDateTime;
import java.time.ZoneId;

/**
 * Tests for {@link ZonedDateTimeConversions#toLocalTime(Object, Converter)}.
 */
public class ZonedDateTimeConversions_toLocalTime_6_STest {

    @Test
    public void testToLocalTime() {
        // A mock Converter – the method under test does not need any conversion
        // for the supplied types, but the signature requires a non‑null argument.
        Converter converter = Mockito.mock(Converter.class);

        // 1. Passing a LocalTime should return the same value (or an equal one).
        LocalTime originalLocalTime = LocalTime.of(10, 20, 30);
        LocalTime fromLocalTime = ZonedDateTimeConversions.toLocalTime(originalLocalTime, converter);
        assertEquals("LocalTime should be returned unchanged", originalLocalTime, fromLocalTime);

        // 2. Passing a ZonedDateTime should yield its LocalTime component.
        ZonedDateTime zonedDateTime = ZonedDateTime.of(
                2023, 5, 10, 15, 30, 45, 0,
                ZoneId.of("America/New_York")
        );
        LocalTime expectedLocalTime = zonedDateTime.toLocalTime();
        LocalTime fromZonedDateTime = ZonedDateTimeConversions.toLocalTime(zonedDateTime, converter);
        assertEquals("ZonedDateTime should be converted to its LocalTime part", expectedLocalTime, fromZonedDateTime);
    }
}
