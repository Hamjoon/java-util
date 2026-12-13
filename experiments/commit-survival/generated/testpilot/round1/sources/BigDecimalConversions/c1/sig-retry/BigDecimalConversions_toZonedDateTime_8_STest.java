package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.BigDecimalConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import org.mockito.Mockito;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.ZoneId;
import java.time.ZonedDateTime;

import static org.junit.Assert.*;

public class BigDecimalConversions_toZonedDateTime_8_STest {

    @Test
    public void testToZonedDateTime() {
        // Arrange – a Converter that supplies UTC as the target zone
        Converter converter = Mockito.mock(Converter.class);
        ZoneId utc = ZoneId.of("UTC");
        // The Converter API provides getTargetZoneId() (not getZoneId())
        Mockito.when(converter.getTargetZoneId()).thenReturn(utc);

        // A BigDecimal representing epoch milliseconds for 2021‑06‑01T00:00:00Z
        BigDecimal epochMillis = new BigDecimal("1622505600000");
        ZonedDateTime expected = Instant.ofEpochMilli(1622505600000L).atZone(utc);

        // Act – convert the BigDecimal to a ZonedDateTime
        ZonedDateTime actual = BigDecimalConversions.toZonedDateTime(epochMillis, converter);

        // Assert – the conversion yields the expected ZonedDateTime
        assertEquals(expected, actual);

        // Additional sanity check: null input should produce null output
        assertNull(BigDecimalConversions.toZonedDateTime(null, converter));
    }
}
