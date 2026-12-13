package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.OffsetDateTimeConversions;
import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.ConverterOptions;
import org.junit.Test;
import org.mockito.Mockito;

import java.time.LocalDateTime;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.time.ZonedDateTime;
import java.time.ZoneId;

import static org.junit.Assert.*;

public class OffsetDateTimeConversions_toLocalDateTime_7_SBTest {

    @Test
    public void testToLocalDateTime() {
        // ------------------------------------------------------------
        // Common mock setup – Converter must return non‑null options
        // ------------------------------------------------------------
        @SuppressWarnings("unchecked")
        Converter mockConverter = Mockito.mock(Converter.class);
        ConverterOptions mockOptions = Mockito.mock(ConverterOptions.class);
        // The conversion logic uses the zone from the options; any non‑null zone works.
        Mockito.when(mockConverter.getOptions()).thenReturn(mockOptions);
        Mockito.when(mockOptions.getZoneId()).thenReturn(ZoneId.of("UTC"));

        // ------------------------------------------------------------
        // Scenario 1 – direct OffsetDateTime instance
        // ------------------------------------------------------------
        OffsetDateTime offsetDateTime = OffsetDateTime.of(
                2023, 5, 10,          // year, month, day
                15, 30, 45, 0,        // hour, minute, second, nano
                ZoneOffset.ofHours(-5) // offset -05:00
        );

        // Expected LocalDateTime is simply the date‑time part without the offset.
        LocalDateTime expectedLocal = offsetDateTime.toLocalDateTime();

        // Mock the conversion from OffsetDateTime to ZonedDateTime.
        ZonedDateTime zonedFromOffset = offsetDateTime.toZonedDateTime();
        Mockito.when(mockConverter.convert(
                Mockito.eq(offsetDateTime),
                Mockito.eq(ZonedDateTime.class)))
                .thenReturn(zonedFromOffset);

        // Call the method under test.
        LocalDateTime actualLocal = OffsetDateTimeConversions.toLocalDateTime(offsetDateTime, mockConverter);

        // Verify that the conversion used the mock and that the result matches the expectation.
        assertEquals("LocalDateTime derived from OffsetDateTime should match", expectedLocal, actualLocal);
        Mockito.verify(mockConverter, Mockito.times(1))
                .convert(Mockito.eq(offsetDateTime), Mockito.eq(ZonedDateTime.class));

        // ------------------------------------------------------------
        // Scenario 2 – String representation that the mock will translate
        // ------------------------------------------------------------
        String isoString = "2021-12-31T23:59:59+02:00";
        OffsetDateTime parsedOffset = OffsetDateTime.parse(isoString);
        ZonedDateTime zonedFromString = parsedOffset.toZonedDateTime();
        LocalDateTime expectedFromString = parsedOffset.toLocalDateTime();

        // Configure the mock to return the prepared ZonedDateTime when given the string.
        Mockito.when(mockConverter.convert(
                Mockito.eq(isoString),
                Mockito.eq(ZonedDateTime.class)))
                .thenReturn(zonedFromString);

        // Invoke the conversion again with the string input.
        LocalDateTime actualFromString = OffsetDateTimeConversions.toLocalDateTime(isoString, mockConverter);

        // Assertions for the string case.
        assertEquals("LocalDateTime derived from ISO‑8601 string should match", expectedFromString, actualFromString);
        Mockito.verify(mockConverter, Mockito.times(1))
                .convert(Mockito.eq(isoString), Mockito.eq(ZonedDateTime.class));
    }
}
