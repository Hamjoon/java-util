package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.time.format.DateTimeFormatter;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.time.*;
import java.util.stream.Stream;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class OffsetDateTimeConversions_toString_Test {

    private static Converter converter;

    @BeforeAll
    static void setupBeforeAll() {
        // The converter is not used by the method under test, but we provide a mock
        // to satisfy the method signature and to guard against future changes.
        converter = mock(Converter.class);
    }

    @AfterAll
    static void teardownAfterAll() {
        converter = null;
    }

    private static Stream<Arguments> standardCases() {
        // a dummy converter – the method under test must ignore it
        Converter dummyConverter = mock(Converter.class);
        return Stream.of(Arguments.of("Typical OffsetDateTime with +02:00 offset", OffsetDateTime.of(2023, 5, 10, 15, 30, 45, 123_000_000, ZoneOffset.ofHoursMinutes(2, 0)), null, "2023-05-10T15:30:45.123+02:00"), Arguments.of("UTC OffsetDateTime – trailing 'Z' expected", OffsetDateTime.of(2023, 1, 1, 0, 0, 0, 0, ZoneOffset.UTC), null, "2023-01-01T00:00:00Z"), Arguments.of("Non‑null Converter is ignored", OffsetDateTime.of(2022, 12, 31, 23, 59, 59, 999_999_999, ZoneOffset.ofHours(-5)), dummyConverter, "2022-12-31T23:59:59.999999999-05:00"));
    }

    private static Stream<Arguments> exceptionCases() {
        return Stream.of(Arguments.of("Null source throws NullPointerException", null, null, NullPointerException.class), Arguments.of("Wrong type (LocalDate) throws ClassCastException", LocalDate.now(), null, ClassCastException.class));
    }

    private static Stream<Arguments> boundaryOffsetCases() {
        return Stream.of(Arguments.of("Maximum positive offset (+14:00) on a leap‑year date", OffsetDateTime.of(2024, 2, 29, 12, 0, 0, 0, ZoneOffset.ofHours(14)), "2024-02-29T12:00:00+14:00"), Arguments.of("Maximum negative offset (-12:00) at year end", OffsetDateTime.of(2021, 12, 31, 23, 59, 59, 0, ZoneOffset.ofHours(-12)), "2021-12-31T23:59:59-12:00"), Arguments.of("Offset with non‑zero minutes (+05:30)", OffsetDateTime.of(2022, 6, 15, 8, 45, 30, 0, ZoneOffset.ofHoursMinutes(5, 30)), "2022-06-15T08:45:30+05:30"), Arguments.of("Offset with negative minutes (-04:45)", OffsetDateTime.of(2022, 6, 15, 8, 45, 30, 0, ZoneOffset.ofHoursMinutes(-4, -45)), "2022-06-15T08:45:30-04:45"), Arguments.of("Offset that includes seconds (+05:30:15)", OffsetDateTime.of(2023, 3, 10, 14, 0, 0, 0, ZoneOffset.ofTotalSeconds(5 * 3600 + 30 * 60 + 15)), "2023-03-10T14:00:00+05:30:15"));
    }

    private static Stream<Arguments> nanosecondPrecisionCases() {
        return Stream.of(Arguments.of("Zero nanoseconds with UTC offset", OffsetDateTime.of(2025, 7, 20, 0, 0, 0, 0, ZoneOffset.UTC), "2025-07-20T00:00:00Z"), Arguments.of("Minimum non‑zero nanosecond (1) – padded to nine digits", OffsetDateTime.of(2025, 7, 20, 0, 0, 0, 1, ZoneOffset.UTC), "2025-07-20T00:00:00.000000001Z"), Arguments.of("Maximum nanosecond value (999,999,999)", OffsetDateTime.of(2025, 7, 20, 0, 0, 0, 999_999_999, ZoneOffset.UTC), "2025-07-20T00:00:00.999999999Z"));
    }

    private static Stream<Arguments> largeYearCases() {
        return Stream.of(Arguments.of("Upper bound year (9999) with UTC offset and fractional seconds", OffsetDateTime.of(9999, 12, 31, 23, 59, 59, 123_456_789, ZoneOffset.UTC), "9999-12-31T23:59:59.123456789Z"), Arguments.of("Very negative year value (-999999999)", OffsetDateTime.of(-999_999_999, 1, 1, 0, 0, 0, 0, ZoneOffset.ofHours(1)), "-999999999-01-01T00:00:00+01:00"));
    }

    private static Stream<Arguments> converterIgnoredCases() {
        // a mock that throws if any method is invoked – the method under test must not call it
        Converter explodingConverter = mock(Converter.class);
        doThrow(new RuntimeException("Should not be called")).when(explodingConverter).convert(any(), any());
        return Stream.of(Arguments.of("Misbehaving Converter must not be invoked", OffsetDateTime.of(2022, 8, 1, 12, 30, 15, 0, ZoneOffset.ofHours(3)), explodingConverter, "2022-08-01T12:30:15+03:00"), Arguments.of("Baseline with null converter", OffsetDateTime.of(2022, 8, 1, 12, 30, 15, 0, ZoneOffset.ofHours(3)), null, "2022-08-01T12:30:15+03:00"));
    }

    @Test
    void toString_formatsOffsetDateTime_usingIsoOffsetDateTime() {
        // given
        OffsetDateTime odt = OffsetDateTime.of(2023, 5, 10, 14, 30, 15, 123_456_789, ZoneOffset.ofHoursMinutes(5, 30));
        String expected = odt.format(DateTimeFormatter.ISO_OFFSET_DATE_TIME);
        // when
        String actual = OffsetDateTimeConversions.toString(odt, converter);
        // then
        assertEquals(expected, actual);
    }

    @Test
    void toString_formatsZeroOffsetCorrectly() {
        // given
        OffsetDateTime odt = OffsetDateTime.of(2021, 12, 31, 23, 59, 59, 0, ZoneOffset.UTC);
        String expected = odt.format(DateTimeFormatter.ISO_OFFSET_DATE_TIME);
        // when
        String actual = OffsetDateTimeConversions.toString(odt, converter);
        // then
        assertEquals(expected, actual);
    }

    @Test
    void toString_nullSource_throwsNullPointerException() {
        // given
        Object nullSource = null;
        // when / then
        assertThrows(NullPointerException.class, () -> OffsetDateTimeConversions.toString(nullSource, converter));
    }

    @Test
    void toString_invalidSourceType_throwsClassCastException() {
        // given
        Object notAnOffsetDateTime = "2023-01-01T00:00:00Z";
        // when / then
        assertThrows(ClassCastException.class, () -> OffsetDateTimeConversions.toString(notAnOffsetDateTime, converter));
    }

    /* --------------------------------------------------------------
     *  Standard Cases
     * -------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("standardCases")
    void toString_standardCases(String description, OffsetDateTime from, Converter conv, String expected) {
        // when
        String actual = OffsetDateTimeConversions.toString(from, conv);
        // then
        assertEquals(expected, actual);
    }

    /* --------------------------------------------------------------
     *  Exception Cases
     * -------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("exceptionCases")
    void toString_exceptionCases(String description, Object from, Converter conv, Class<? extends Throwable> expectedException) {
        assertThrows(expectedException, () -> OffsetDateTimeConversions.toString(from, conv));
    }

    /* --------------------------------------------------------------
     *  Boundary Offsets
     * -------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("boundaryOffsetCases")
    void toString_boundaryOffsets(String description, OffsetDateTime from, String expected) {
        String actual = OffsetDateTimeConversions.toString(from, null);
        assertEquals(expected, actual);
    }

    /* --------------------------------------------------------------
     *  Nanosecond Precision
     * -------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("nanosecondPrecisionCases")
    void toString_nanosecondPrecision(String description, OffsetDateTime from, String expected) {
        String actual = OffsetDateTimeConversions.toString(from, null);
        assertEquals(expected, actual);
    }

    /* --------------------------------------------------------------
     *  Large Year Values
     * -------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("largeYearCases")
    void toString_largeYearValues(String description, OffsetDateTime from, String expected) {
        String actual = OffsetDateTimeConversions.toString(from, null);
        assertEquals(expected, actual);
    }

    /* --------------------------------------------------------------
     *  Converter Ignored Edge Cases
     * -------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("converterIgnoredCases")
    void toString_converterIgnored(String description, OffsetDateTime from, Converter conv, String expected) {
        String actual = OffsetDateTimeConversions.toString(from, conv);
        assertEquals(expected, actual);
    }
}
