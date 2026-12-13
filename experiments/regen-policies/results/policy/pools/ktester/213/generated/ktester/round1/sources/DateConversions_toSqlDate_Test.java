package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.sql.Date;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class DateConversions_toSqlDate_Test {

    @Mock
    private Converter converter;

    @Mock
    private ConverterOptions options;

    @BeforeEach
    void setupBeforeEach() {
        // Default behaviour – UTC zone.
        when(converter.getOptions()).thenReturn(options);
        when(options.getZoneId()).thenReturn(ZoneId.of("UTC"));
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset mocks after each test to avoid cross‑test interference.
        reset(converter, options);
    }

    private static Stream<Arguments> normalCaseProvider() {
        return Stream.of(Arguments.of("UTC zone – instant maps to same calendar day", Instant.parse("2022-01-01T15:30:00Z"), "2022-01-01"), Arguments.of("Leap‑day handling – UTC instant on 2020‑02‑29", Instant.parse("2020-02-29T12:00:00Z"), "2020-02-29"));
    }

    private static Stream<Arguments> exceptionCaseProvider() {
        // Shared mocks for the cases that need a non‑null converter.
        Converter mockConverter = mock(Converter.class);
        ConverterOptions mockOptions = mock(ConverterOptions.class);
        when(mockConverter.getOptions()).thenReturn(mockOptions);
        when(mockOptions.getZoneId()).thenReturn(ZoneId.of("UTC"));
        // Converter that returns null options.
        Converter converterWithNullOptions = mock(Converter.class);
        when(converterWithNullOptions.getOptions()).thenReturn(null);
        // Converter whose options return a null ZoneId.
        ConverterOptions optionsWithNullZone = mock(ConverterOptions.class);
        when(optionsWithNullZone.getZoneId()).thenReturn(null);
        Converter converterWithNullZone = mock(Converter.class);
        when(converterWithNullZone.getOptions()).thenReturn(optionsWithNullZone);
        return Stream.of(Arguments.of("The 'from' argument is null – should throw NPE", null, mockConverter, NullPointerException.class), Arguments.of("The 'from' argument is a String – should throw ClassCastException", "2022-01-01", mockConverter, ClassCastException.class), Arguments.of("The 'converter' argument is null – should throw NPE", new java.util.Date(), null, NullPointerException.class), Arguments.of("Converter returns null for getOptions() – should throw NPE", new java.util.Date(), converterWithNullOptions, NullPointerException.class), Arguments.of("Converter's options contain a null ZoneId – should throw NPE", new java.util.Date(), converterWithNullZone, NullPointerException.class));
    }

    @Test
    void toSqlDate_usesUtcZoneByDefault() {
        // GIVEN
        Instant instant = Instant.parse("2021-06-15T12:34:56Z");
        java.util.Date javaUtilDate = java.util.Date.from(instant);
        LocalDate expectedLocalDate = instant.atZone(ZoneId.of("UTC")).toLocalDate();
        Date expectedSqlDate = Date.valueOf(expectedLocalDate);
        // WHEN
        Date actual = DateConversions.toSqlDate(javaUtilDate, converter);
        // THEN
        assertEquals(expectedSqlDate, actual, "The SQL Date should correspond to the UTC local date of the supplied instant.");
    }

    @Test
    void toSqlDate_respectsConverterZoneId() {
        // GIVEN
        // Use a zone where the UTC instant falls on the previous calendar day.
        ZoneId losAngeles = ZoneId.of("America/Los_Angeles");
        when(options.getZoneId()).thenReturn(losAngeles);
        // 2021‑01‑01T02:00:00Z -> 2020‑12‑31T18:00:00‑08:00 (previous day)
        Instant instant = Instant.parse("2021-01-01T02:00:00Z");
        java.util.Date javaUtilDate = java.util.Date.from(instant);
        LocalDate expectedLocalDate = instant.atZone(losAngeles).toLocalDate();
        Date expectedSqlDate = Date.valueOf(expectedLocalDate);
        // WHEN
        Date actual = DateConversions.toSqlDate(javaUtilDate, converter);
        // THEN
        assertEquals(expectedSqlDate, actual, "The SQL Date should be calculated using the Converter's ZoneId (America/Los_Angeles).");
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("normalCaseProvider")
    void toSqlDate_normalCases(String description, Instant instant, String expectedIsoDate) {
        // GIVEN
        java.util.Date javaUtilDate = java.util.Date.from(instant);
        LocalDate expectedLocalDate = instant.atZone(ZoneId.of("UTC")).toLocalDate();
        Date expectedSqlDate = Date.valueOf(expectedLocalDate);
        assertEquals(expectedIsoDate, expectedSqlDate.toString(), "Pre‑condition sanity check: expected ISO string matches the calculated SQL Date.");
        // WHEN
        Date actual = DateConversions.toSqlDate(javaUtilDate, converter);
        // THEN
        assertEquals(expectedSqlDate, actual, () -> "SQL Date should be " + expectedIsoDate + " for instant " + instant);
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("exceptionCaseProvider")
    void toSqlDate_exceptionCases(String description, Object from, Converter conv, Class<? extends Throwable> expectedException) {
        // WHEN / THEN
        assertThrows(expectedException, () -> DateConversions.toSqlDate(from, conv), () -> "Expected " + expectedException.getSimpleName() + " for case: " + description);
    }
}
