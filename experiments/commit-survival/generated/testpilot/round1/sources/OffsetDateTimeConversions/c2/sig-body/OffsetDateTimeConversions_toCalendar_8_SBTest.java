package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.OffsetDateTimeConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Calendar;
import java.util.TimeZone;
import org.mockito.Mockito;

/**
 * Tests the {@code OffsetDateTimeConversions.toCalendar(Object, Converter)} method.
 */
public class OffsetDateTimeConversions_toCalendar_8_SBTest {

    @Test
    public void testToCalendar() {
        // Arrange ------------------------------------------------------------
        // A known epoch‑millis value (2021‑01‑01T00:00:00Z)
        final long epochMillis = 1609459200000L;

        // Mock the Converter and its Options to return a specific TimeZone.
        Converter converterMock = Mockito.mock(Converter.class);
        Converter.Options optionsMock = Mockito.mock(Converter.Options.class);
        TimeZone expectedTimeZone = TimeZone.getTimeZone("UTC");

        Mockito.when(converterMock.getOptions()).thenReturn(optionsMock);
        Mockito.when(optionsMock.getTimeZone()).thenReturn(expectedTimeZone);

        // Act ----------------------------------------------------------------
        Calendar result = OffsetDateTimeConversions.toCalendar(epochMillis, converterMock);

        // Assert -------------------------------------------------------------
        // The Calendar should use the TimeZone supplied by the Converter's Options.
        assertEquals("Calendar should have the expected TimeZone", expectedTimeZone, result.getTimeZone());

        // The Calendar's time in millis should match the supplied epoch value.
        assertEquals("Calendar should contain the correct epoch milliseconds",
                     epochMillis, result.getTimeInMillis());
    }
}
