package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.DateConversions;
import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.ConversionOptions;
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
        // --------------------------------------------------------------------
        // Arrange – a known instant (2023‑01‑01T12:34:56Z) and a java.util.Date
        // --------------------------------------------------------------------
        Instant instant = Instant.parse("2023-01-01T12:34:56Z");
        Date date = Date.from(instant);

        // --------------------------------------------------------------
        // Mock a Converter that reports UTC as its target ZoneId
        // --------------------------------------------------------------
        Converter utcConverter = Mockito.mock(Converter.class);
        ConversionOptions utcOptions = Mockito.mock(ConversionOptions.class);
        Mockito.when(utcConverter.getOptions()).thenReturn(utcOptions);
        Mockito.when(utcOptions.getZoneId()).thenReturn(ZoneId.of("UTC"));

        // --------------------------------------------------------------
        // Act & Assert – conversion from Instant using UTC
        // --------------------------------------------------------------
        LocalTime utcFromInstant = DateConversions.toLocalTime(instant, utcConverter);
        assertEquals(LocalTime.of(12, 34, 56), utcFromInstant);

        // --------------------------------------------------------------
        // Act & Assert – conversion from java.util.Date using UTC
        // --------------------------------------------------------------
        LocalTime utcFromDate = DateConversions.toLocalTime(date, utcConverter);
        assertEquals(LocalTime.of(12, 34, 56), utcFromDate);

        // --------------------------------------------------------------
        // Mock a Converter that reports America/New_York as its target ZoneId
        // --------------------------------------------------------------
        Converter nyConverter = Mockito.mock(Converter.class);
        ConversionOptions nyOptions = Mockito.mock(ConversionOptions.class);
        Mockito.when(nyConverter.getOptions()).thenReturn(nyOptions);
        Mockito.when(nyOptions.getZoneId()).thenReturn(ZoneId.of("America/New_York"));

        // --------------------------------------------------------------
        // Act & Assert – conversion from the same Instant using New York zone
        //   2023‑01‑01T12:34:56Z  →  2023‑01‑01T07:34:56‑05:00 (EST)
        // --------------------------------------------------------------
        LocalTime nyFromInstant = DateConversions.toLocalTime(instant, nyConverter);
        assertEquals(LocalTime.of(7, 34, 56), nyFromInstant);
    }
}
