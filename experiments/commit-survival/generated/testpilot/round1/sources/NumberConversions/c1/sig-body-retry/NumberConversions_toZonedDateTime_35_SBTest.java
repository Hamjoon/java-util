package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.NumberConversions;
import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.Options;
import org.junit.Test;
import static org.junit.Assert.*;
import java.time.Instant;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import org.mockito.Mockito;

/**
 * Tests for {@link NumberConversions#toZonedDateTime(Object, Converter)}.
 */
public class NumberConversions_toZonedDateTime_35_SBTest {

    @Test
    public void testToZonedDateTime() {
        // Arrange – a known instant and a mock Converter that supplies a specific ZoneId
        Instant instant = Instant.parse("2022-03-15T10:15:30Z");
        ZoneId expectedZone = ZoneId.of("America/Los_Angeles");

        Converter converter = Mockito.mock(Converter.class);
        Options options = Mockito.mock(Options.class);
        Mockito.when(options.getZoneId()).thenReturn(expectedZone);
        Mockito.when(converter.getOptions()).thenReturn(options);

        // Act – convert the instant to a ZonedDateTime using the mocked converter
        ZonedDateTime result = NumberConversions.toZonedDateTime(instant, converter);

        // Assert – the instant part and the zone must match the expectations
        assertEquals("The instant part of the ZonedDateTime should be unchanged",
                     instant, result.toInstant());
        assertEquals("The zone of the ZonedDateTime should be the one supplied by the converter",
                     expectedZone, result.getZone());
    }
}
