package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.DateConversions;
import org.junit.Test;
import org.mockito.Mockito;

import java.time.Instant;
import java.time.ZoneId;
import java.util.Date;

import static org.junit.Assert.assertEquals;

/**
 * Tests for {@link DateConversions#toString(Object, Converter)}.
 */
public class DateConversions_toString_17_SBTest {

    @Test
    public void testToString() {
        // Arrange – a known instant (2023‑01‑02T03:04:05.006Z)
        Date date = Date.from(Instant.parse("2023-01-02T03:04:05.006Z"));

        // Mock a Converter that returns Options with a specific ZoneId (America/New_York, UTC‑05:00)
        Converter converter = Mockito.mock(Converter.class);
        Options options = Mockito.mock(Options.class);
        Mockito.when(converter.getOptions()).thenReturn(options);
        Mockito.when(options.getZoneId()).thenReturn(ZoneId.of("America/New_York"));

        // Act – convert the Date to a String
        String result = DateConversions.toString(date, converter);

        // Expected local time in New York: 2023‑01‑01T22:04:05.006‑05:00
        String expected = "2023-01-01T22:04:05.006-05:00";

        // Assert
        assertEquals("The formatted date string does not match the expected value.", expected, result);
    }
}
