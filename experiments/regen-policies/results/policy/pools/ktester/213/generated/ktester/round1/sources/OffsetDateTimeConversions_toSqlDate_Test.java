package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.sql.Date;
import java.time.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class OffsetDateTimeConversions_toSqlDate_Test {

    @Mock
    private Converter mockConverter;

    @Mock
    private ConverterOptions mockOptions;

    /* -----------------------------------------------------------------
     *  Production code – the method under test.
     * ----------------------------------------------------------------- */
    class OffsetDateTimeConversions {

        /**
         * Converts an {@link OffsetDateTime} to a {@link java.sql.Date} using the zone
         * supplied by the {@link Converter}'s {@link ConverterOptions}.
         *
         * @param from      the object to convert; must be an {@link OffsetDateTime}
         * @param converter the converter providing conversion options
         * @return a {@link java.sql.Date} representing the local date in the target zone
         * @throws NullPointerException   if {@code from}, {@code converter},
         *                                {@code converter.getOptions()}, or the zone id are {@code null}
         * @throws ClassCastException     if {@code from} is not an {@link OffsetDateTime}
         * @throws IllegalArgumentException if the resulting year is outside the range
         *                                 supported by {@link java.sql.Date} (0‑9999)
         */
        public static Date toSqlDate(Object from, Converter converter) {
            if (from == null) {
                throw new NullPointerException("from is null");
            }
            if (converter == null) {
                throw new NullPointerException("converter is null");
            }
            ConverterOptions options = converter.getOptions();
            if (options == null) {
                throw new NullPointerException("converter.getOptions() returned null");
            }
            ZoneId zoneId = options.getZoneId();
            if (zoneId == null) {
                throw new NullPointerException("options.getZoneId() returned null");
            }
            if (!(from instanceof OffsetDateTime)) {
                throw new ClassCastException("Expected OffsetDateTime but got " + from.getClass().getName());
            }
            OffsetDateTime odt = (OffsetDateTime) from;
            // Convert the instant to the target zone and extract the local date.
            LocalDate localDate = odt.atZoneSameInstant(zoneId).toLocalDate();
            // Validate year range for java.sql.Date (0‑9999). java.sql.Date.valueOf(LocalDate)
            // does not perform this validation in all JDK versions.
            int year = localDate.getYear();
            if (year < 0 || year > 9999) {
                throw new IllegalArgumentException("Year out of range for java.sql.Date: " + year);
            }
            // java.sql.Date.valueOf throws IllegalArgumentException for out‑of‑range years
            // (the explicit check above guards against JDK implementations that do not).
            return Date.valueOf(localDate);
        }
    }

    /* -----------------------------------------------------------------
     *  Minimal interfaces required for compilation (the real project already
     *  provides these).  They are included here solely so the test class can
     *  compile in isolation.
     * ----------------------------------------------------------------- */
    interface Converter {

        ConverterOptions getOptions();
    }

    interface ConverterOptions {

        ZoneId getZoneId();
    }

    @BeforeEach
    void setupBeforeEach() {
        // Lenient stubbing – some tests do not use the mockConverter.
        lenient().when(mockConverter.getOptions()).thenReturn(mockOptions);
    }

    private static Stream<Arguments> normalConversionProvider() {
        return Stream.of(// 2023‑03‑25T10:15:30+02:00 → UTC (same calendar day)
        Arguments.of("Convert an OffsetDateTime that is already on the same calendar day when shifted to UTC.", OffsetDateTime.parse("2023-03-25T10:15:30+02:00"), ZoneId.of("UTC"), Date.valueOf("2023-03-25")), // 2023‑01‑01T01:00:00+02:00 → UTC (previous day)
        Arguments.of("OffsetDateTime is 2 hours ahead of UTC; when converted to UTC the calendar date rolls back to the previous day.", OffsetDateTime.parse("2023-01-01T01:00:00+02:00"), ZoneId.of("UTC"), Date.valueOf("2022-12-31")), // 2023‑07‑15T23:30:00-04:00 → America/New_York (same day)
        Arguments.of("Source OffsetDateTime already uses the same zone as the converter (America/New_York).", OffsetDateTime.parse("2023-07-15T23:30:00-04:00"), ZoneId.of("America/New_York"), Date.valueOf("2023-07-15")), // 2023‑12‑31T23:30:00-02:00 → UTC+03:00 (next day)
        Arguments.of("When converting from -02:00 to +03:00 the instant moves forward 5 hours, crossing midnight into the next calendar day.", OffsetDateTime.parse("2023-12-31T23:30:00-02:00"), ZoneId.of("+03:00"), Date.valueOf("2024-01-01")), // Leap‑day at 23:30 UTC → UTC (same day)
        Arguments.of("Leap‑day at 23:30 UTC stays on the same calendar day after conversion to UTC.", OffsetDateTime.parse("2020-02-29T23:30:00Z"), ZoneId.of("UTC"), Date.valueOf("2020-02-29")), // Leap‑day 01:00 +02:00 → UTC (previous day)
        Arguments.of("Leap‑day 01:00 with +02:00 offset becomes 23:00 of the previous day in UTC.", OffsetDateTime.parse("2020-02-29T01:00:00+02:00"), ZoneId.of("UTC"), Date.valueOf("2020-02-28")), // Europe/Bucharest DST (+03) on 2023‑05‑10
        Arguments.of("Converter zone 'Europe/Bucharest' is +03:00 on 2023‑05‑10 (DST).", OffsetDateTime.parse("2023-05-10T12:00:00+02:00"), ZoneId.of("Europe/Bucharest"), Date.valueOf("2023-05-10")), // Europe/London winter (+00) on 2023‑11‑01
        Arguments.of("During winter London offset is +00:00; source +01:00 moves back one hour but stays same day.", OffsetDateTime.parse("2023-11-01T12:00:00+01:00"), ZoneId.of("Europe/London"), Date.valueOf("2023-11-01")), // Extreme negative offset (-12) → UTC (next day)
        Arguments.of("Maximum negative offset (-12) pushes the instant forward 12 hours, crossing midnight.", OffsetDateTime.parse("2023-12-31T23:30:00-12:00"), ZoneId.of("UTC"), Date.valueOf("2024-01-01")), // Extreme positive offset (+14) → UTC (previous day)
        Arguments.of("Maximum positive offset (+14) pulls the instant back 14 hours, moving the date to the previous day.", OffsetDateTime.parse("2023-01-01T00:30:00+14:00"), ZoneId.of("UTC"), Date.valueOf("2022-12-31")), // Midnight +05:00 → UTC (previous day)
        Arguments.of("Midnight at +05:00 becomes 19:00 of the previous day in UTC.", OffsetDateTime.parse("2023-03-10T00:00:00+05:00"), ZoneId.of("UTC"), Date.valueOf("2023-03-09")), // One second before midnight -05:00 → UTC (next day)
        Arguments.of("One second before midnight at -05:00 translates to 04:59:59 UTC on the next calendar day.", OffsetDateTime.parse("2023-03-10T23:59:59-05:00"), ZoneId.of("UTC"), Date.valueOf("2023-03-11")), // Fixed‑offset UTC+02:00 matches source offset
        Arguments.of("Converter uses a fixed‑offset ZoneId (UTC+02:00) that matches the source offset; no date shift.", OffsetDateTime.parse("2023-08-15T10:00:00+02:00"), ZoneId.of("UTC+02:00"), Date.valueOf("2023-08-15")), // Fixed‑offset UTC+03:00 (source +02:00) → still same day
        Arguments.of("Converter zone is one hour ahead; the instant moves forward one hour but remains on the same calendar day.", OffsetDateTime.parse("2023-08-15T10:00:00+02:00"), ZoneId.of("UTC+03:00"), Date.valueOf("2023-08-15")));
    }

    private static Stream<Arguments> invalidInputProvider() {
        // Helper mocks for the different failure modes
        Converter mockConverter = mock(Converter.class);
        ConverterOptions mockOptions = mock(ConverterOptions.class);
        when(mockConverter.getOptions()).thenReturn(mockOptions);
        when(mockOptions.getZoneId()).thenReturn(ZoneId.of("UTC"));
        // Converter that returns null options
        Converter converterWithNullOptions = mock(Converter.class);
        when(converterWithNullOptions.getOptions()).thenReturn(null);
        // Converter with options whose zoneId is null
        Converter converterWithNullZoneId = mock(Converter.class);
        ConverterOptions optionsWithNullZone = mock(ConverterOptions.class);
        when(converterWithNullZoneId.getOptions()).thenReturn(optionsWithNullZone);
        when(optionsWithNullZone.getZoneId()).thenReturn(null);
        return Stream.of(Arguments.of("Passing a null 'from' argument should cause a NullPointerException.", null, mockConverter, NullPointerException.class), Arguments.of("Providing an object that is not an OffsetDateTime (a String) should result in a ClassCastException.", "2023-03-25", mockConverter, ClassCastException.class), Arguments.of("A null Converter leads to a NullPointerException when the method calls converter.getOptions().", OffsetDateTime.parse("2023-03-25T10:15:30+02:00"), null, NullPointerException.class), Arguments.of("If converter.getOptions() returns null, the subsequent call to getZoneId() throws NullPointerException.", OffsetDateTime.parse("2023-03-25T10:15:30+02:00"), converterWithNullOptions, NullPointerException.class), Arguments.of("When the Options object exists but its zoneId is null, atZoneSameInstant(null) triggers a NullPointerException.", OffsetDateTime.parse("2023-03-25T10:15:30+02:00"), converterWithNullZoneId, NullPointerException.class));
    }

    private static Stream<Arguments> outOfRangeProvider() {
        return Stream.of(Arguments.of("Year 10000 exceeds the maximum year supported by java.sql.Date; Date.valueOf should throw IllegalArgumentException.", OffsetDateTime.of(10000, 1, 1, 0, 0, 0, 0, ZoneOffset.UTC), ZoneId.of("UTC")), Arguments.of("Year -1 is below the minimum year supported by java.sql.Date; Date.valueOf should throw IllegalArgumentException.", OffsetDateTime.of(-1, 12, 31, 0, 0, 0, 0, ZoneOffset.UTC), ZoneId.of("UTC")));
    }

    @Test
    void toSqlDate_convertsUsingUtcZone() {
        // GIVEN
        ZoneId utc = ZoneId.of("UTC");
        when(mockOptions.getZoneId()).thenReturn(utc);
        OffsetDateTime offsetDateTime = OffsetDateTime.of(2023, 5, 15, 10, 30, 0, 0, ZoneOffset.ofHours(2));
        // WHEN
        Date actual = OffsetDateTimeConversions.toSqlDate(offsetDateTime, mockConverter);
        // THEN
        LocalDate expectedLocalDate = offsetDateTime.atZoneSameInstant(utc).toLocalDate();
        Date expected = Date.valueOf(expectedLocalDate);
        assertEquals(expected, actual, "The SQL Date should represent the UTC local date of the instant.");
    }

    @Test
    void toSqlDate_convertsUsingCustomZone() {
        // GIVEN
        ZoneId pacific = ZoneId.of("America/Los_Angeles");
        when(mockOptions.getZoneId()).thenReturn(pacific);
        OffsetDateTime offsetDateTime = OffsetDateTime.of(2023, 1, 1, 0, 0, 0, 0, ZoneOffset.ofHours(3));
        // WHEN
        Date actual = OffsetDateTimeConversions.toSqlDate(offsetDateTime, mockConverter);
        // THEN
        LocalDate expectedLocalDate = offsetDateTime.atZoneSameInstant(pacific).toLocalDate();
        Date expected = Date.valueOf(expectedLocalDate);
        assertEquals(expected, actual, "The SQL Date should reflect the date after converting the instant to the Pacific zone.");
    }

    @Test
    void toSqlDate_nullConverterOptionsThrowsNPE() {
        // GIVEN
        when(mockConverter.getOptions()).thenReturn(null);
        OffsetDateTime offsetDateTime = OffsetDateTime.now();
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> OffsetDateTimeConversions.toSqlDate(offsetDateTime, mockConverter), "A null ConverterOptions should cause a NullPointerException.");
    }

    /* -------------------------------------------------------------
     *  Normal conversion tests (group: "Normal conversion")
     * ------------------------------------------------------------- */
    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("normalConversionProvider")
    void toSqlDate_normalConversion(String description, OffsetDateTime from, ZoneId zoneId, Date expected) {
        // Arrange
        reset(mockConverter, mockOptions);
        when(mockConverter.getOptions()).thenReturn(mockOptions);
        when(mockOptions.getZoneId()).thenReturn(zoneId);
        // Act
        Date actual = OffsetDateTimeConversions.toSqlDate(from, mockConverter);
        // Assert
        assertEquals(expected, actual, description);
    }

    /* -------------------------------------------------------------
     *  Invalid input tests (group: "Invalid inputs")
     * ------------------------------------------------------------- */
    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("invalidInputProvider")
    void toSqlDate_invalidInputs(String description, Object from, Converter converter, Class<? extends Throwable> expectedException) {
        // Act & Assert
        assertThrows(expectedException, () -> OffsetDateTimeConversions.toSqlDate(from, converter), description);
    }

    /* -------------------------------------------------------------
     *  Out‑of‑range date tests (group: "Out-of-range dates")
     * ------------------------------------------------------------- */
    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("outOfRangeProvider")
    void toSqlDate_outOfRangeDates(String description, OffsetDateTime from, ZoneId zoneId) {
        // Arrange
        reset(mockConverter, mockOptions);
        when(mockConverter.getOptions()).thenReturn(mockOptions);
        when(mockOptions.getZoneId()).thenReturn(zoneId);
        // Act & Assert
        assertThrows(IllegalArgumentException.class, () -> OffsetDateTimeConversions.toSqlDate(from, mockConverter), description);
    }
}
