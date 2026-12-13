package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.ZonedDateTimeConversions;
import com.cedarsoftware.util.convert.Converter.Options;
import org.junit.Test;
import static org.junit.Assert.*;
import java.time.ZonedDateTime;
import java.time.ZoneId;
import java.time.Year;
import org.mockito.Mockito;

/**
 * Tests for {@link ZonedDateTimeConversions#toYear(Object, Converter)}.
 */
public class ZonedDateTimeConversions_toYear_15_SBTest {

    @Test
    public void testToYear() {
        // Arrange: a ZonedDateTime that will cross the year boundary when converted to UTC
        ZonedDateTime source = ZonedDateTime.of(
                2022, 12, 31, 23, 30, 0, 0,
                ZoneId.of("America/New_York")   // UTC‑5
        );

        // Mock the Converter and its Options to return UTC as the target zone
        Converter converter = Mockito.mock(Converter.class);
        Options options = Mockito.mock(Options.class);
        Mockito.when(converter.getOptions()).thenReturn(options);
        Mockito.when(options.getZoneId()).thenReturn(ZoneId.of("UTC"));

        // Act: invoke the conversion
        Year result = ZonedDateTimeConversions.toYear(source, converter);

        // Assert: the year should be 2023 after the zone conversion
        assertEquals(Year.of(2023), result);
    }
}
