package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.BigDecimalConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.time.Instant;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.util.Date;

/**
 * Tests for {@link BigDecimalConversions#toZonedDateTime(Object, Converter)}.
 */
public class BigDecimalConversions_toZonedDateTime_8_SBTest {

    @Test
    public void testToZonedDateTime() {
        // Arrange – create a mock Converter that returns a known ZoneId
        Converter converter = Mockito.mock(Converter.class);
        ConverterOptions options = Mockito.mock(ConverterOptions.class);
        ZoneId expectedZone = ZoneId.of("America/New_York");
        Mockito.when(converter.getOptions()).thenReturn(options);
        Mockito.when(options.getZoneId()).thenReturn(expectedZone);

        // Use an Instant as the source object – toInstant should simply return it
        Instant instant = Instant.parse("2023-01-01T12:34:56Z");
        ZonedDateTime zdtFromInstant = BigDecimalConversions.toZonedDateTime(instant, converter);

        // Verify that the resulting ZonedDateTime has the expected zone and instant
        assertEquals("ZoneId should be the one supplied by the ConverterOptions", expectedZone, zdtFromInstant.getZone());
        assertEquals("Instant should be preserved", instant, zdtFromInstant.toInstant());

        // Also verify that a java.util.Date is handled correctly (toInstant will convert it)
        Date date = Date.from(instant);
        ZonedDateTime zdtFromDate = BigDecimalConversions.toZonedDateTime(date, converter);
        assertEquals("ZoneId should be the one supplied by the ConverterOptions", expectedZone, zdtFromDate.getZone());
        assertEquals("Instant derived from Date should match original", instant, zdtFromDate.toInstant());
    }
}
