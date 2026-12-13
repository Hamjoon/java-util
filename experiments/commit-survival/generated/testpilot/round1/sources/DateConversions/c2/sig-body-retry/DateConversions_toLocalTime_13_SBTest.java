package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.DateConversions;
import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.Options;
import org.junit.Test;
import static org.junit.Assert.*;
import java.time.*;
import java.util.Date;
import org.mockito.Mockito;

/**
 * Tests for {@link DateConversions#toLocalTime(Object, Converter)}.
 */
public class DateConversions_toLocalTime_13_SBTest {

    @Test
    public void testToLocalTime() {
        // Arrange ------------------------------------------------------------
        // Instant representing 2021‑01‑01T12:00:00Z
        Instant instant = Instant.parse("2021-01-01T12:00:00Z");
        Date date = Date.from(instant);

        // Mock a Converter that returns an Options object with a specific ZoneId
        Converter mockConverter = Mockito.mock(Converter.class);
        Options mockOptions = Mockito.mock(Options.class);
        Mockito.when(mockConverter.getOptions()).thenReturn(mockOptions);
        // Use a zone that is offset -5 from UTC (America/New_York without DST on 2021‑01‑01)
        Mockito.when(mockOptions.getZoneId()).thenReturn(ZoneId.of("America/New_York"));

        // Act ----------------------------------------------------------------
        LocalTime result = DateConversions.toLocalTime(date, mockConverter);

        // Assert -------------------------------------------------------------
        // 12:00 UTC -> 07:00 in America/New_York on 2021‑01‑01
        LocalTime expected = LocalTime.of(7, 0);
        assertEquals("LocalTime should be converted according to the supplied ZoneId", expected, result);
    }
}
