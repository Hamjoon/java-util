package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.OffsetDateTimeConversions;
import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.ConverterOptions;
import org.junit.Test;
import static org.junit.Assert.*;
import java.time.OffsetDateTime;
import java.time.LocalTime;
import java.time.ZoneOffset;
import java.time.ZoneId;
import org.mockito.Mockito;

/**
 * Fixed test for {@link OffsetDateTimeConversions#toLocalTime(Object, Converter)}.
 *
 * The original test failed with a {@code NullPointerException} because the
 * {@code Converter} mock returned {@code null} for {@code getOptions()}.
 * This version stubs {@code getOptions()} to return a non‑null
 * {@code ConverterOptions} mock, and also stubs {@code getZoneId()} so that
 * the conversion logic can safely retrieve a {@code ZoneId}.
 */
public class OffsetDateTimeConversions_toLocalTime_9_SBTest {

    @Test
    public void testToLocalTime() {
        // Arrange – a mock Converter with a non‑null options object
        Converter mockConverter = Mockito.mock(Converter.class);
        ConverterOptions mockOptions = Mockito.mock(ConverterOptions.class);
        Mockito.when(mockConverter.getOptions()).thenReturn(mockOptions);
        // The conversion does not depend on a specific zone for this test,
        // but we provide a sensible default to avoid NPE.
        Mockito.when(mockOptions.getZoneId()).thenReturn(ZoneId.of("UTC"));

        // 1) Convert from an OffsetDateTime instance
        OffsetDateTime offsetDateTime = OffsetDateTime.of(
                2023, 5, 10,               // year, month, day
                15, 30, 45, 0,             // hour, minute, second, nano
                ZoneOffset.ofHours(-5));   // offset

        LocalTime expected = LocalTime.of(15, 30, 45);
        LocalTime actualFromOffsetDateTime = OffsetDateTimeConversions.toLocalTime(offsetDateTime, mockConverter);
        assertEquals("LocalTime derived from OffsetDateTime should match expected",
                     expected, actualFromOffsetDateTime);

        // 2) Convert from an ISO‑8601 string representation
        String isoString = "2023-05-10T15:30:45-05:00";
        LocalTime actualFromString = OffsetDateTimeConversions.toLocalTime(isoString, mockConverter);
        assertEquals("LocalTime derived from ISO‑8601 string should match expected",
                     expected, actualFromString);
    }
}
