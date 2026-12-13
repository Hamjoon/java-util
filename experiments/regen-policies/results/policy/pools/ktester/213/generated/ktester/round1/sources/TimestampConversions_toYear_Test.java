package com.cedarsoftware.util.convert;

import java.sql.Timestamp;
import java.time.Year;
import java.time.ZoneId;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.time.Instant;
import java.time.DateTimeException;
import java.util.stream.Stream;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.Mock;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TimestampConversions_toYear_Test {

    private Converter converter;

    @BeforeEach
    void setupBeforeEach() {
        // Use the default options – they provide a sensible ZoneId (system default).
        this.converter = new Converter(new DefaultConverterOptions());
    }

    /**
     * Helper that creates a {@link Timestamp} from a date string and a time component.
     */
    private static Timestamp createTimestamp(String dateStr, int hour, int minute, int second, int nanos) {
        return Timestamp.from(java.time.LocalDate.parse(dateStr).atTime(hour, minute, second, nanos).atZone(ZoneId.systemDefault()).toInstant());
    }

    /**
     * 1. Valid Timestamp Conversion **
     */
    private static Stream<Arguments> validConversionProvider() {
        return Stream.of(// 2022‑03‑15 10:30 UTC → Year 2022 (UTC zone)
        Arguments.of(Timestamp.from(Instant.parse("2022-03-15T10:30:00Z")), ZoneId.of("UTC"), Year.of(2022)), // 2022‑12‑31 23:00 UTC → in Europe/Paris (+01) becomes 2023‑01‑01 00:00 → Year 2023
        Arguments.of(Timestamp.from(Instant.parse("2022-12-31T23:00:00Z")), ZoneId.of("Europe/Paris"), Year.of(2023)), // Leap‑year timestamp in New York (UTC‑05) → still 2000‑02‑29 → Year 2000
        Arguments.of(Timestamp.from(Instant.parse("2000-02-29T12:00:00Z")), ZoneId.of("America/New_York"), Year.of(2000)));
    }

    /**
     * 3. Edge Cases and Boundary Conditions **
     */
    private static Stream<Arguments> edgeCaseProvider() {
        return Stream.of(// Epoch start UTC → Year 1970
        Arguments.of(Timestamp.from(Instant.parse("1970-01-01T00:00:00Z")), ZoneId.of("UTC"), Year.of(1970)), // 2023‑01‑01 00:30 UTC → Los Angeles (UTC‑08) = 2022‑12‑31 16:30 → Year 2022
        Arguments.of(Timestamp.from(Instant.parse("2023-01-01T00:30:00Z")), ZoneId.of("America/Los_Angeles"), Year.of(2022)), // DST spring‑forward in New York – still 2021
        Arguments.of(Timestamp.from(Instant.parse("2021-03-14T01:30:00Z")), ZoneId.of("America/New_York"), Year.of(2021)));
    }

    @Test
    void testTimestampToYear_basicCases() {
        // Classic dates spanning different centuries.
        assertEquals(Year.of(1888), TimestampConversions.toYear(createTimestamp("1888-01-02", 9, 15, 30, 333_333_333), converter));
        assertEquals(Year.of(1969), TimestampConversions.toYear(createTimestamp("1969-12-31", 18, 45, 15, 777_777_777), converter));
        assertEquals(Year.of(1970), TimestampConversions.toYear(createTimestamp("1970-01-01", 6, 20, 10, 111_111_111), converter));
        assertEquals(Year.of(2023), TimestampConversions.toYear(createTimestamp("2023-06-15", 21, 5, 55, 888_888_888), converter));
    }

    @Test
    void testTimestampToYear_edgeOfYearBoundaries() {
        // Verify that timestamps just before/after midnight are handled correctly.
        // 23:59:59.999 on Dec 31 should still be the same year.
        assertEquals(Year.of(1999), TimestampConversions.toYear(createTimestamp("1999-12-31", 23, 59, 59, 999_999_999), converter));
        // 00:00:00.000 on Jan 1 should be the new year.
        assertEquals(Year.of(2000), TimestampConversions.toYear(createTimestamp("2000-01-01", 0, 0, 0, 0), converter));
    }

//     @Test
//     void testTimestampToYear_withDifferentTimeZones() {
//         // The conversion uses the zone from ConverterOptions. Override it to a non‑default zone
//         // and ensure the year is still derived from the instant correctly.
//         DefaultConverterOptions options = new DefaultConverterOptions();
//         // The library provides a String‑based setter for the zone identifier.
//         options.setZoneId("UTC");
//         Converter utcConverter = new Converter(options);
//         // 2022-12-31 23:00 in UTC+1 is 2022-12-31 22:00 UTC – still 2022.
//         Timestamp ts = createTimestamp("2022-12-31", 23, 0, 0, 0);
//         assertEquals(Year.of(2022), TimestampConversions.toYear(ts, utcConverter));
//         // 2023-01-01 01:00 in UTC+2 is 2022-12-31 23:00 UTC – should map to 2022.
//         Timestamp ts2 = Timestamp.from(java.time.LocalDate.parse("2023-01-01").atTime(1, 0, 0, 0).atZone(ZoneId.of("UTC+2")).toInstant());
//         assertEquals(Year.of(2022), TimestampConversions.toYear(ts2, utcConverter));
//     }

    @Test
    void testTimestampToYear_nullInput() {
        // According to the JSON spec, a null source should cause NullPointerException.
        assertThrows(NullPointerException.class, () -> TimestampConversions.toYear(null, converter));
    }

    @ParameterizedTest(name = "[{index}] toYear with zone {1} yields {2}")
    @MethodSource("validConversionProvider")
    void testValidConversions(Timestamp ts, ZoneId zone, Year expectedYear) {
        // Mock Converter → ConverterOptions → ZoneId
        Converter mockConverter = mock(Converter.class);
        ConverterOptions mockOptions = mock(ConverterOptions.class);
        when(mockConverter.getOptions()).thenReturn(mockOptions);
        when(mockOptions.getZoneId()).thenReturn(zone);
        Year result = TimestampConversions.toYear(ts, mockConverter);
        assertEquals(expectedYear, result);
    }

    /**
     * 2. Null and Invalid Input Handling **
     */
    @Test
    void testNullTimestampThrowsNPE() {
        // Passing a null Timestamp should cause a NullPointerException.
        assertThrows(NullPointerException.class, () -> TimestampConversions.toYear(null, converter));
    }

    @Test
    void testNonTimestampInputThrowsClassCastException() {
        // Provide a String instead of Timestamp – the cast should fail.
        assertThrows(ClassCastException.class, () -> TimestampConversions.toYear("2022-01-01", converter));
    }

    @Test
    void testNullConverterThrowsNPE() {
        // Converter is null → getOptions() call throws NPE.
        Timestamp ts = new Timestamp(System.currentTimeMillis());
        assertThrows(NullPointerException.class, () -> TimestampConversions.toYear(ts, null));
    }

    @ParameterizedTest(name = "[{index}] Edge case timestamp → expected Year {2}")
    @MethodSource("edgeCaseProvider")
    void testEdgeCases(Timestamp ts, ZoneId zone, Year expected) {
        Converter mockConverter = mock(Converter.class);
        ConverterOptions mockOptions = mock(ConverterOptions.class);
        when(mockConverter.getOptions()).thenReturn(mockOptions);
        when(mockOptions.getZoneId()).thenReturn(zone);
        Year result = TimestampConversions.toYear(ts, mockConverter);
        assertEquals(expected, result);
    }

    @Test
    void testTimestampWithMaxLongThrowsDateTimeException() {
        // java.time cannot handle Timestamp(Long.MAX_VALUE) → expect DateTimeException.
        Timestamp maxTs = new Timestamp(Long.MAX_VALUE);
        Converter mockConverter = mock(Converter.class);
        ConverterOptions mockOptions = mock(ConverterOptions.class);
        when(mockConverter.getOptions()).thenReturn(mockOptions);
        when(mockOptions.getZoneId()).thenReturn(ZoneId.of("UTC"));
        assertThrows(DateTimeException.class, () -> TimestampConversions.toYear(maxTs, mockConverter));
    }

    @Test
    void testNullZoneIdThrowsNPE() {
        // ConverterOptions returns null ZoneId → atZone(null) throws NPE.
        Timestamp ts = Timestamp.from(Instant.parse("2022-06-15T12:00:00Z"));
        Converter mockConverter = mock(Converter.class);
        ConverterOptions mockOptions = mock(ConverterOptions.class);
        when(mockConverter.getOptions()).thenReturn(mockOptions);
        when(mockOptions.getZoneId()).thenReturn(null);
        assertThrows(NullPointerException.class, () -> TimestampConversions.toYear(ts, mockConverter));
    }

    /**
     * 4. Converter Options Null Handling **
     */
    @Test
    void testConverterWithNullOptionsThrowsNPE() {
        // Converter.getOptions() returns null → subsequent call triggers NPE.
        Timestamp ts = Timestamp.from(Instant.parse("2022-05-01T12:00:00Z"));
        Converter mockConverter = mock(Converter.class);
        when(mockConverter.getOptions()).thenReturn(null);
        assertThrows(NullPointerException.class, () -> TimestampConversions.toYear(ts, mockConverter));
    }
}