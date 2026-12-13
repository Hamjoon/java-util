package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.DateConversions;
import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.ConverterOptions;
import org.junit.Test;
import java.time.Instant;
import java.time.LocalTime;
import java.time.ZoneId;
import java.util.Date;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.is;
import org.mockito.Mockito;

/**
 * Tests for {@link DateConversions#toLocalTime(Object, Converter)}.
 */
public class DateConversions_toLocalTime_13_SBTest {

    @Test
    public void testToLocalTime() {
        // Arrange – an instant that we know the UTC time for
        Instant instant = Instant.parse("2023-03-25T15:30:45Z");
        // Convert the Instant to a java.util.Date because DateConversions expects a Date instance
        Date date = Date.from(instant);

        // Mock a Converter that returns a ConverterOptions with a specific ZoneId (America/New_York)
        Converter converterNY = Mockito.mock(Converter.class);
        ConverterOptions optionsNY = Mockito.mock(ConverterOptions.class);
        Mockito.when(converterNY.getOptions()).thenReturn(optionsNY);
        Mockito.when(optionsNY.getZoneId()).thenReturn(ZoneId.of("America/New_York"));

        // Act – convert using the New York zone
        LocalTime resultNY = DateConversions.toLocalTime(date, converterNY);

        // New York is UTC‑4 on 2023‑03‑25 (EDT), so the expected local time is 11:30:45
        LocalTime expectedNY = LocalTime.of(11, 30, 45);
        assertThat("LocalTime should be converted to New York time", resultNY, is(expectedNY));

        // Mock a second Converter that uses UTC
        Converter converterUTC = Mockito.mock(Converter.class);
        ConverterOptions optionsUTC = Mockito.mock(ConverterOptions.class);
        Mockito.when(converterUTC.getOptions()).thenReturn(optionsUTC);
        Mockito.when(optionsUTC.getZoneId()).thenReturn(ZoneId.of("UTC"));

        // Act – convert using UTC
        LocalTime resultUTC = DateConversions.toLocalTime(date, converterUTC);

        // In UTC the time should be unchanged
        LocalTime expectedUTC = LocalTime.of(15, 30, 45);
        assertThat("LocalTime should be unchanged when using UTC zone", resultUTC, is(expectedUTC));
    }
}
