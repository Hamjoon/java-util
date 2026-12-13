package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.BigDecimalConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.util.TimeZone;

public class BigDecimalConversions_toZonedDateTime_8_STest {

    @Test
    public void testToZonedDateTime() {
        // Arrange – mock a Converter that supplies a known TimeZone (UTC)
        Converter converter = Mockito.mock(Converter.class);
        TimeZone utc = TimeZone.getTimeZone("UTC");
        Mockito.when(converter.getTimeZone()).thenReturn(utc);

        // Act – convert a BigDecimal representing epoch‑millis 0
        BigDecimal epochZero = new BigDecimal("0");
        ZonedDateTime resultZero = BigDecimalConversions.toZonedDateTime(epochZero, converter);

        // Assert – the result should be the epoch start in UTC
        ZonedDateTime expectedZero = ZonedDateTime.ofInstant(Instant.ofEpochMilli(0L), utc.toZoneId());
        assertEquals("Conversion of epoch‑millis 0 should yield the UTC epoch start", expectedZero, resultZero);

        // Act – convert an already‑ZonedDateTime instance
        ZonedDateTime now = ZonedDateTime.now(utc.toZoneId());
        ZonedDateTime resultNow = BigDecimalConversions.toZonedDateTime(now, converter);

        // Assert – the method should return an equal ZonedDateTime (no alteration)
        assertEquals("Passing a ZonedDateTime should return an equal value", now, resultNow);
    }
}
