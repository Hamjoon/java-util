package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.NumberConversions;
import org.junit.Test;
import static org.junit.Assert.*;

import java.time.Instant;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.util.Date;

import org.mockito.Mockito;

/**
 * Tests for {@link NumberConversions#toZonedDateTime(Object, Converter)}.
 */
public class NumberConversions_toZonedDateTime_36_SBTest {

    @Test
    public void testToZonedDateTime() {
        // ------------------------------------------------------------
        // Arrange – a mock Converter that always returns the UTC zone.
        // ------------------------------------------------------------
        Converter converter = Mockito.mock(Converter.class);
        Converter.Options options = Mockito.mock(Converter.Options.class);
        Mockito.when(converter.getOptions()).thenReturn(options);
        Mockito.when(options.getZoneId()).thenReturn(ZoneId.of("UTC"));

        // ------------------------------------------------------------
        // 1. Convert a java.util.Date (epoch 0) → ZonedDateTime at UTC.
        // ------------------------------------------------------------
        Date epochDate = new Date(0L);
        ZonedDateTime fromDate = NumberConversions.toZonedDateTime(epochDate, converter);
        ZonedDateTime expectedFromDate = ZonedDateTime.ofInstant(Instant.EPOCH, ZoneId.of("UTC"));
        assertEquals("Date conversion failed", expectedFromDate, fromDate);

        // ------------------------------------------------------------
        // 2. Convert an Instant → ZonedDateTime at UTC.
        // ------------------------------------------------------------
        Instant instant = Instant.parse("2021-03-14T15:09:26Z");
        ZonedDateTime fromInstant = NumberConversions.toZonedDateTime(instant, converter);
        ZonedDateTime expectedFromInstant = ZonedDateTime.ofInstant(instant, ZoneId.of("UTC"));
        assertEquals("Instant conversion failed", expectedFromInstant, fromInstant);

        // ------------------------------------------------------------
        // 3. Convert an ISO‑8601 string → ZonedDateTime at UTC.
        // ------------------------------------------------------------
        String isoString = "2022-12-31T23:59:59Z";
        ZonedDateTime fromString = NumberConversions.toZonedDateTime(isoString, converter);
        ZonedDateTime expectedFromString = ZonedDateTime.parse(isoString);
        assertEquals("String conversion failed", expectedFromString, fromString);
    }
}
