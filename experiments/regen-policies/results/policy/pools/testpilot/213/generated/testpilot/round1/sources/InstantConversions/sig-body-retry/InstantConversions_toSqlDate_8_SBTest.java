package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.ConverterOptions;
import com.cedarsoftware.util.convert.InstantConversions;
import org.junit.Test;

import java.time.Instant;
import java.time.ZoneId;
import java.sql.Date;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class InstantConversions_toSqlDate_8_SBTest {

    @Test
    public void testToSqlDate() {
        // Instant that falls on 2023‑01‑01T02:00:00Z
        Instant instant = Instant.parse("2023-01-01T02:00:00Z");
        // Convert using a zone that is 8 hours behind UTC, causing the date to roll back to the previous day
        ZoneId zone = ZoneId.of("America/Los_Angeles");

        // Mock the ConverterOptions to return the desired ZoneId
        ConverterOptions options = mock(ConverterOptions.class);
        when(options.getZoneId()).thenReturn(zone);

        // Mock the Converter to return our mocked options
        Converter converter = mock(Converter.class);
        when(converter.getOptions()).thenReturn(options);

        // Perform the conversion
        Date sqlDate = InstantConversions.toSqlDate(instant, converter);

        // Expected date is 2022‑12‑31 after applying the Los Angeles offset
        assertEquals(Date.valueOf("2022-12-31"), sqlDate);
    }
}
