package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.DateConversions;
import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.Options;
import org.junit.Test;
import org.mockito.Mockito;

import java.time.Instant;
import java.time.LocalTime;
import java.time.ZoneId;
import java.util.Date;

import static org.junit.Assert.assertEquals;

public class DateConversions_toLocalTime_13_SBTest {

    @Test
    public void testToLocalTime() {
        // Arrange – a known instant and a converter whose zone is America/New_York (UTC‑5)
        Instant instant = Instant.parse("2023-01-01T12:34:56Z");
        LocalTime expectedLocalTime = LocalTime.of(7, 34, 56); // 12:34:56 UTC → 07:34:56 in New York

        // Mock the Converter and its Options to return the desired ZoneId
        Converter converter = Mockito.mock(Converter.class);
        Options options = Mockito.mock(Options.class);
        Mockito.when(converter.getOptions()).thenReturn(options);
        Mockito.when(options.getZoneId()).thenReturn(ZoneId.of("America/New_York"));

        // Act – convert from an Instant
        LocalTime fromInstant = DateConversions.toLocalTime(instant, converter);
        // Act – convert from a java.util.Date (which wraps the same instant)
        LocalTime fromDate = DateConversions.toLocalTime(Date.from(instant), converter);

        // Assert – both conversions yield the expected LocalTime
        assertEquals("LocalTime from Instant should match expected value", expectedLocalTime, fromInstant);
        assertEquals("LocalTime from Date should match expected value",   expectedLocalTime, fromDate);
    }
}
