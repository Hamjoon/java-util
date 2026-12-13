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

    /**
     * Verify that a {@link ZonedDateTime} is correctly converted to its {@link LocalTime} component.
     */
    @Test
    public void testToLocalTime_WithZonedDateTime() {
        // a mock Converter – the method under test does not need any conversion
        // for the supplied types, but the signature requires a non‑null argument.
        Converter converter = Mockito.mock(Converter.class);

        ZonedDateTime zonedDateTime = ZonedDateTime.of(
                2023, 5, 10, 15, 30, 45, 0,
                ZoneId.of("America/New_York")
        );
        LocalTime expectedLocalTime = zonedDateTime.toLocalTime();

        LocalTime actual = ZonedDateTimeConversions.toLocalTime(zonedDateTime, converter);
        assertEquals("ZonedDateTime should be converted to its LocalTime part", expectedLocalTime, actual);
    }

    /**
     * Verify that passing a {@link LocalTime} (which the conversion method does not support)
     * results in a {@link ClassCastException}.
     */
    @Test(expected = ClassCastException.class)
    public void testToLocalTime_WithLocalTime_ThrowsClassCastException() {
        Converter converter = Mockito.mock(Converter.class);
        LocalTime originalLocalTime = LocalTime.of(10, 20, 30);
        // This call is expected to fail because the implementation casts the input to ZonedDateTime.
        ZonedDateTimeConversions.toLocalTime(originalLocalTime, converter);
    }
}
