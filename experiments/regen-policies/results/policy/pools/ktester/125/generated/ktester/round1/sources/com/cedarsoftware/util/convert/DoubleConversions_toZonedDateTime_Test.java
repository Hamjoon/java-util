package com.cedarsoftware.util.convert;

import java.util.Date;
import java.time.Instant;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class DoubleConversions_toZonedDateTime_Test {

    /**
     * The Converter used for all test cases.
     */
    private static Converter converter;

    /**
     * The ZoneId that the Converter is configured to use.
     */
    private static ZoneId zoneId;

    //     @BeforeAll
    static void setupBeforeAll() {
        // Use Mockito to create a Converter whose options return a known ZoneId.
        zoneId = ZoneId.systemDefault();
        ConverterOptions mockOptions = mock(ConverterOptions.class);
        when(mockOptions.getZoneId()).thenReturn(zoneId);
        converter = mock(Converter.class);
        when(converter.getOptions()).thenReturn(mockOptions);
    }

    @Test
    void toZonedDateTime_fromDate_returnsCorrectZonedDateTime() {
        // GIVEN a java.util.Date that represents a known instant
        Instant instant = Instant.parse("2021-01-01T00:00:00Z");
        Date date = Date.from(instant);
        // WHEN converting the Date to a ZonedDateTime
        ZonedDateTime actual = DoubleConversions.toZonedDateTime(date, converter);
        // THEN the result should be the same instant at the Converter's zone
        ZonedDateTime expected = instant.atZone(zoneId);
        assertEquals(expected, actual);
    }

    @Test
    void toZonedDateTime_fromIsoString_returnsCorrectZonedDateTime() {
        // GIVEN an ISO‑8601 string that the Converter can parse to an Instant
        String isoString = "2022-03-14T15:09:26Z";
        Instant instant = Instant.parse(isoString);
        // WHEN converting the String to a ZonedDateTime
        ZonedDateTime actual = DoubleConversions.toZonedDateTime(isoString, converter);
        // THEN the result should be the same instant at the Converter's zone
        ZonedDateTime expected = instant.atZone(zoneId);
        assertEquals(expected, actual);
    }

    @Test
    void toZonedDateTime_fromLongEpochMilli_returnsCorrectZonedDateTime() {
        // GIVEN a Long representing epoch milliseconds (2022-01-01T00:00:00Z)
        long epochMilli = 1_640_995_200_000L;
        Instant instant = Instant.ofEpochMilli(epochMilli);
        // WHEN converting the Long to a ZonedDateTime
        ZonedDateTime actual = DoubleConversions.toZonedDateTime(epochMilli, converter);
        // THEN the result should be the same instant at the Converter's zone
        ZonedDateTime expected = instant.atZone(zoneId);
        assertEquals(expected, actual);
    }

    @Test
    void test_toZonedDateTime_nullFrom() {
        // GIVEN a null source object and a valid converter
        Object from = null;
        // WHEN the conversion is attempted
        // THEN a NullPointerException is expected.
        assertThrows(NullPointerException.class, () -> DoubleConversions.toZonedDateTime(from, converter));
    }

    @Test
    void test_toZonedDateTime_nullConverter() {
        // GIVEN a non‑null source object but a null converter
        Instant now = Instant.now();
        // WHEN the conversion is attempted
        // THEN a NullPointerException is expected because the method dereferences the converter.
        assertThrows(NullPointerException.class, () -> DoubleConversions.toZonedDateTime(now, null));
    }

    @Test
    void test_toZonedDateTime_converterOptionsNull() {
        // GIVEN a mock Converter whose getOptions() returns null
        Converter mockConverter = mock(Converter.class);
        when(mockConverter.getOptions()).thenReturn(null);
        // WHEN the conversion is attempted with a valid source
        // THEN a NullPointerException should be thrown when the method accesses options.
        assertThrows(NullPointerException.class, () -> DoubleConversions.toZonedDateTime(Instant.now(), mockConverter));
    }

    @Test
    void test_toZonedDateTime_zoneIdNull() {
        // GIVEN a mock ConverterOptions that returns null for getZoneId()
        ConverterOptions mockOptions = mock(ConverterOptions.class);
        when(mockOptions.getZoneId()).thenReturn(null);
        // AND a mock Converter that returns the above options
        Converter mockConverter = mock(Converter.class);
        when(mockConverter.getOptions()).thenReturn(mockOptions);
        // WHEN the conversion is attempted
        // THEN a NullPointerException is expected from ZonedDateTime.atZone(null)
        assertThrows(NullPointerException.class, () -> DoubleConversions.toZonedDateTime(Instant.now(), mockConverter));
    }

    @Test
    void test_toZonedDateTime_invalidFromType() {
        // GIVEN a source object of an unsupported type (a non‑parseable String)
        String badString = "not-a-date";
        // WHEN the conversion is attempted
        // THEN an IllegalArgumentException is expected.
        assertThrows(IllegalArgumentException.class, () -> DoubleConversions.toZonedDateTime(badString, converter));
    }
}
