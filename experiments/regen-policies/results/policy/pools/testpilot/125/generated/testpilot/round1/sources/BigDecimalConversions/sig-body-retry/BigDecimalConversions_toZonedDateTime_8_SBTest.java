package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.BigDecimalConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.util.Date;

/**
 * Tests for {@link BigDecimalConversions#toZonedDateTime(Object, Converter)}.
 *
 * The original test passed an {@link Instant} directly, which caused a
 * {@code ClassCastException} because {@code toZonedDateTime} expects a
 * {@link java.math.BigDecimal} (or a type it knows how to handle, such as
 * {@link java.util.Date}).  This fixed version supplies a {@code BigDecimal}
 * representing the epoch‑millisecond value of the {@code Instant} and verifies
 * that the conversion yields the correct {@link ZonedDateTime}.
 */
public class BigDecimalConversions_toZonedDateTime_8_SBTest {

    @Test
    public void testToZonedDateTime_FromBigDecimal() {
        // Arrange – mock Converter to return a known ZoneId
        Converter converter = Mockito.mock(Converter.class);
        ConverterOptions options = Mockito.mock(ConverterOptions.class);
        ZoneId expectedZone = ZoneId.of("America/New_York");
        Mockito.when(converter.getOptions()).thenReturn(options);
        Mockito.when(options.getZoneId()).thenReturn(expectedZone);

        // Use an Instant as the reference point
        Instant instant = Instant.parse("2023-01-01T12:34:56Z");
        // Convert the instant to epoch‑milliseconds and wrap it in a BigDecimal
        BigDecimal epochMilli = BigDecimal.valueOf(instant.toEpochMilli());

        // Act – convert the BigDecimal to ZonedDateTime
        ZonedDateTime zdt = BigDecimalConversions.toZonedDateTime(epochMilli, converter);

        // Assert – zone and instant must match expectations
        assertEquals("ZoneId should be the one supplied by the ConverterOptions",
                     expectedZone, zdt.getZone());
        assertEquals("Instant should be preserved", instant, zdt.toInstant());
    }

    @Test
    public void testToZonedDateTime_FromDate() {
        // Arrange – same mock setup as above
        Converter converter = Mockito.mock(Converter.class);
        ConverterOptions options = Mockito.mock(ConverterOptions.class);
        ZoneId expectedZone = ZoneId.of("America/New_York");
        Mockito.when(converter.getOptions()).thenReturn(options);
        Mockito.when(options.getZoneId()).thenReturn(expectedZone);

        // Use the same Instant and create a java.util.Date from it
        Instant instant = Instant.parse("2023-01-01T12:34:56Z");
        Date date = Date.from(instant);

        // Act – convert the Date to ZonedDateTime
        ZonedDateTime zdt = BigDecimalConversions.toZonedDateTime(date, converter);

        // Assert – zone and instant must match expectations
        assertEquals("ZoneId should be the one supplied by the ConverterOptions",
                     expectedZone, zdt.getZone());
        assertEquals("Instant derived from Date should match original",
                     instant, zdt.toInstant());
    }
}
