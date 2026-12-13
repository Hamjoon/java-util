package com.cedarsoftware.util.convert;

import org.junit.Test;
import static org.junit.Assert.*;

import org.mockito.Mockito;

import java.time.Instant;
import java.time.ZoneId;
import java.time.ZonedDateTime;

/**
 * Tests for {@link BigDecimalConversions#toZonedDateTime(Object, Converter)}.
 */
public class BigDecimalConversions_toZonedDateTime_8_SBTest {

    @Test
    public void testToZonedDateTime() {
        // ------------------------------------------------------------
        // Arrange – a mock Converter that returns a known ZoneId via its
        // options.  We avoid deep‑stubs because they would try to mock
        // java.time.ZoneId (a sealed class).  Instead we mock the
        // Converter and its Options separately.
        // ------------------------------------------------------------
        Converter converter = Mockito.mock(Converter.class);
        Converter.Options options = Mockito.mock(Converter.Options.class);
        ZoneId expectedZone = ZoneId.of("America/New_York");

        Mockito.when(options.getZoneId()).thenReturn(expectedZone);
        Mockito.when(converter.getOptions()).thenReturn(options);

        // ------------------------------------------------------------
        // Act – convert an Instant (the simplest type that toInstant
        // should recognise) to a ZonedDateTime.
        // ------------------------------------------------------------
        Instant instant = Instant.parse("2022-03-15T10:20:30Z");
        ZonedDateTime zdtFromInstant = BigDecimalConversions.toZonedDateTime(instant, converter);

        // ------------------------------------------------------------
        // Assert – the resulting ZonedDateTime must carry the expected
        // ZoneId and must represent the same instant.
        // ------------------------------------------------------------
        assertEquals("ZoneId should be the one supplied by the Converter",
                     expectedZone, zdtFromInstant.getZone());
        assertEquals("Instant value must be preserved",
                     instant, zdtFromInstant.toInstant());

        // ------------------------------------------------------------
        // Act – also verify that a java.util.Date is handled correctly.
        // ------------------------------------------------------------
        java.util.Date date = java.util.Date.from(instant);
        ZonedDateTime zdtFromDate = BigDecimalConversions.toZonedDateTime(date, converter);

        // ------------------------------------------------------------
        // Assert – same expectations as for the Instant case.
        // ------------------------------------------------------------
        assertEquals("ZoneId should be the one supplied by the Converter",
                     expectedZone, zdtFromDate.getZone());
        assertEquals("Instant value must be preserved when converting from Date",
                     instant, zdtFromDate.toInstant());
    }
}
