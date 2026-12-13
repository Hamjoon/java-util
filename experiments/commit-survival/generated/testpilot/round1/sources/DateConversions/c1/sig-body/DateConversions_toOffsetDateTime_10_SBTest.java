package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.DateConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.time.ZoneId;
import java.time.OffsetDateTime;
import java.util.Date;

/**
 * Tests for {@link DateConversions#toOffsetDateTime(Object, Converter)}.
 */
public class DateConversions_toOffsetDateTime_10_SBTest {

    @Test
    public void testToOffsetDateTime() {
        // Arrange – a known instant (2023‑01‑01T12:34:56Z)
        long epochMilli = 1672576496000L; // 2023‑01‑01T12:34:56Z
        Date date = new Date(epochMilli);

        // Mock the Converter and its Options to supply a specific ZoneId
        Converter converter = Mockito.mock(Converter.class);
        ConverterOptions options = Mockito.mock(ConverterOptions.class);
        Mockito.when(converter.getOptions()).thenReturn(options);
        Mockito.when(options.getZoneId()).thenReturn(ZoneId.of("America/New_York"));

        // Act – invoke the method under test
        OffsetDateTime result = DateConversions.toOffsetDateTime(date, converter);

        // Expected OffsetDateTime: the instant placed in the mocked zone
        OffsetDateTime expected = date.toInstant()
                                      .atZone(ZoneId.of("America/New_York"))
                                      .toOffsetDateTime();

        // Assert – the conversion respects the supplied ZoneId
        assertEquals("OffsetDateTime should match the expected value for the mocked zone",
                     expected, result);

        // Additional sanity checks
        assertEquals("Year should be 2023", 2023, result.getYear());
        assertEquals("Month should be JANUARY", 1, result.getMonthValue());
        assertEquals("Day should be 1", 1, result.getDayOfMonth());
        // New York is UTC‑5 in winter, so offset should be -05:00
        assertEquals("Offset should be -05:00", "-05:00", result.getOffset().getId());
    }
}
