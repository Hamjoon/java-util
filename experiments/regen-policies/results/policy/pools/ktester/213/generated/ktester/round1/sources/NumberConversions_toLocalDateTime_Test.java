package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.time.*;
import java.util.Date;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.sql.Timestamp;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class NumberConversions_toLocalDateTime_Test {

    /**
     * The Converter used for all test cases.
     */
    private Converter converter;

    @BeforeEach
    void setupBeforeEach() {
        // The Converter requires a ConverterOptions instance.
//         converter = new Converter(new ConverterOptions());
    }

    @AfterEach
    void teardownAfterEach() {
        // Nothing to clean up after each test.
        converter = null;
    }

    private static Stream<Arguments> directDateTimeProvider() {
        return Stream.of(// LocalDateTime input – should be returned unchanged (value‑wise)
        Arguments.of(LocalDateTime.of(2023, 5, 17, 14, 30, 45), LocalDateTime.of(2023, 5, 17, 14, 30, 45)), // ZonedDateTime – zone information is discarded
        Arguments.of(ZonedDateTime.of(2023, 5, 17, 14, 30, 45, 0, ZoneId.of("Europe/Paris")), LocalDateTime.of(2023, 5, 17, 14, 30, 45)), // OffsetDateTime – offset is stripped similarly to ZonedDateTime
        Arguments.of(OffsetDateTime.of(2023, 5, 17, 14, 30, 45, 0, ZoneOffset.ofHours(2)), LocalDateTime.of(2023, 5, 17, 14, 30, 45)));
    }

    private static Stream<Arguments> legacyDateProvider() {
        // Build a Date representing an instant in UTC.
        Instant instant = Instant.parse("2023-05-17T14:30:45Z");
        Date utilDate = Date.from(instant);
        LocalDateTime expectedFromDate = LocalDateTime.ofInstant(instant, ZoneId.systemDefault());
        // Timestamp without nanoseconds (the JSON expects second precision)
        Timestamp ts = Timestamp.valueOf("2023-05-17 14:30:45");
        LocalDateTime expectedFromTimestamp = ts.toLocalDateTime();
        return Stream.of(Arguments.of(utilDate, expectedFromDate), Arguments.of(ts, expectedFromTimestamp));
    }

    @Test
    void shouldReturnSameLocalDateTimeWhenSourceIsLocalDateTime() {
        LocalDateTime source = LocalDateTime.of(2023, Month.MARCH, 15, 10, 30, 45, 123_000_000);
        LocalDateTime result = NumberConversions.toLocalDateTime(source, converter);
        assertEquals(source, result, "Conversion of a LocalDateTime should return the same instance/value");
    }

    @Test
    void shouldConvertUtilDateToLocalDateTime() {
        // 2022‑01‑01T12:34:56.789Z in the system default zone
        Instant instant = Instant.parse("2022-01-01T12:34:56.789Z");
        Date date = Date.from(instant);
        LocalDateTime expected = LocalDateTime.ofInstant(instant, ZoneId.systemDefault());
        LocalDateTime result = NumberConversions.toLocalDateTime(date, converter);
        assertEquals(expected, result, "Util Date should be converted to the correct LocalDateTime");
    }

    @Test
    void shouldConvertSqlTimestampToLocalDateTime() {
        // Timestamp stores nanoseconds; we use a known value.
        Timestamp ts = Timestamp.valueOf("2021-07-20 08:15:30.123456789");
        LocalDateTime expected = ts.toLocalDateTime();
        LocalDateTime result = NumberConversions.toLocalDateTime(ts, converter);
        assertEquals(expected, result, "SQL Timestamp should be converted to the same LocalDateTime");
    }

    @Test
    void shouldConvertInstantToLocalDateTime() {
        Instant instant = Instant.parse("2020-05-04T14:20:00Z");
        LocalDateTime expected = LocalDateTime.ofInstant(instant, ZoneId.systemDefault());
        LocalDateTime result = NumberConversions.toLocalDateTime(instant, converter);
        assertEquals(expected, result, "Instant should be converted to LocalDateTime using the system default zone");
    }

    @Test
    void shouldConvertZonedDateTimeToLocalDateTime() {
        ZonedDateTime zoned = ZonedDateTime.of(2019, 12, 31, 23, 59, 59, 0, ZoneId.of("America/New_York"));
        LocalDateTime expected = zoned.toLocalDateTime();
        LocalDateTime result = NumberConversions.toLocalDateTime(zoned, converter);
        assertEquals(expected, result, "ZonedDateTime should be converted to its LocalDateTime component");
    }

    @Test
    void shouldReturnNullWhenSourceIsNull() {
        LocalDateTime result = NumberConversions.toLocalDateTime(null, converter);
        assertNull(result, "Conversion of null should produce null");
    }

    /**
     * According to the JSON specification, a {@code null} source should cause a
     * {@link NullPointerException}. The implementation delegates to {@code toZonedDateTime},
     * which throws NPE for a null argument.
     */
    @Test
    void shouldThrowWhenSourceIsNull() {
        assertThrows(NullPointerException.class, () -> NumberConversions.toLocalDateTime(null, null), "Passing a null 'from' argument should throw NullPointerException");
    }

    /**
     * Direct date‑time types: LocalDateTime, ZonedDateTime, OffsetDateTime.
     *
     * The converter argument is {@code null} as required by the JSON data.
     */
    @ParameterizedTest(name = "{index} => from={0}, expected={1}")
    @MethodSource("directDateTimeProvider")
    void shouldConvertDirectDateTimeTypes(Object from, LocalDateTime expected) {
        // The method under test does not need a real Converter for these inputs.
        LocalDateTime result = NumberConversions.toLocalDateTime(from, null);
        assertEquals(expected, result, () -> "Conversion of " + from.getClass().getSimpleName() + " should yield the expected LocalDateTime");
    }

    /**
     * Legacy date types: {@link java.util.Date} and {@link java.sql.Timestamp}.
     *
     * The expected {@link LocalDateTime} is built from the instant represented by the source,
     * using the system default time‑zone (the behaviour of {@code toZonedDateTime}).
     */
    @ParameterizedTest(name = "{index} => from={0}, expected={1}")
    @MethodSource("legacyDateProvider")
    void shouldConvertLegacyDateTypes(Object from, LocalDateTime expected) {
        // Converter is null per JSON spec.
        LocalDateTime result = NumberConversions.toLocalDateTime(from, null);
        assertEquals(expected, result, () -> "Conversion of " + from.getClass().getSimpleName() + " should produce the expected LocalDateTime");
    }

    /**
     * Null source object should result in a {@link NullPointerException}.
     *
     * The test explicitly passes {@code null} for both parameters to match the JSON description.
     */
    @Test
    void shouldThrowNullPointerExceptionWhenSourceIsNull() {
        assertThrows(NullPointerException.class, () -> NumberConversions.toLocalDateTime(null, null), "Null source should trigger NullPointerException");
    }
}