package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.math.BigDecimal;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import java.math.BigInteger;
import java.sql.Timestamp;
import java.time.*;
import java.time.format.DateTimeParseException;
import java.time.temporal.ChronoUnit;
import java.util.*;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class BigDecimalConversions_toLocalDate_Test {

    /**
     * Shared Converter instance used by all tests.
     */
    private static Converter converter;

    @BeforeAll
    static void setupBeforeAll() {
        // Force UTC as the default time‑zone for deterministic behaviour.
        TimeZone.setDefault(TimeZone.getTimeZone("UTC"));
        // The Converter now requires a ConverterOptions instance.
//         converter = new Converter(new ConverterOptions());
    }

    @AfterAll
    static void teardownAfterAll() {
        // Release the shared Converter reference.
        converter = null;
    }

    private static Stream<Arguments> successfulConversionProvider() {
        return Stream.of(// LocalDate – should be returned unchanged
        Arguments.of("LocalDate passed directly", LocalDate.of(2022, 12, 31), LocalDate.of(2022, 12, 31)), // LocalDateTime – date part extracted
        Arguments.of("LocalDateTime extraction", LocalDateTime.of(2022, 12, 31, 23, 59, 59), LocalDate.of(2022, 12, 31)), // ZonedDateTime (UTC) – date part
        Arguments.of("ZonedDateTime UTC", ZonedDateTime.of(2022, 12, 31, 10, 0, 0, 0, ZoneId.of("UTC")), LocalDate.of(2022, 12, 31)), // OffsetDateTime – normalised to UTC then date part
        Arguments.of("OffsetDateTime with negative offset", OffsetDateTime.of(2022, 12, 31, 22, 15, 0, 0, ZoneOffset.ofHours(-5)), LocalDate.of(2022, 12, 31)), // java.util.Date (milliseconds) – epoch‑millis conversion
        Arguments.of("java.util.Date representing 2022‑12‑31T23:59:59Z", new Date(1672531199000L), LocalDate.of(2022, 12, 31)), // java.sql.Timestamp – same as Date
        Arguments.of("java.sql.Timestamp conversion", Timestamp.valueOf("2022-12-31 23:59:59"), LocalDate.of(2022, 12, 31)), // Calendar (UTC) – set to 2022‑12‑31 23:59:59
        Arguments.of("Calendar UTC", createUtcCalendar(2022, Calendar.DECEMBER, 31, 23, 59, 59, 0), LocalDate.of(2022, 12, 31)), // Instant – epoch seconds conversion (2022‑12‑31T23:59:59Z)
        Arguments.of("Instant conversion", Instant.ofEpochSecond(1672531199L), LocalDate.of(2022, 12, 31)), // ISO‑8601 string with time‑zone
        Arguments.of("ISO‑8601 string with Z", "2022-12-31T23:59:59Z", LocalDate.of(2022, 12, 31)), // Long epoch seconds
        Arguments.of("Long epoch seconds", 1672531199L, LocalDate.of(2022, 12, 31)), // BigDecimal with fractional seconds – truncates/rounds to the second
        Arguments.of("BigDecimal fractional seconds", new BigDecimal("1672531199.123"), LocalDate.of(2022, 12, 31)));
    }

    private static Stream<Arguments> additionalSupportedProvider() {
        return Stream.of(// java.sql.Date – midnight UTC
        Arguments.of("java.sql.Date conversion", java.sql.Date.valueOf("2022-12-31"), LocalDate.of(2022, 12, 31)), // ISO‑8601 date‑only string
        Arguments.of("ISO‑8601 date‑only string", "2022-12-31", LocalDate.of(2022, 12, 31)), // ZonedDateTime in Europe/Paris (no day change after UTC conversion)
        Arguments.of("ZonedDateTime Europe/Paris", ZonedDateTime.of(2022, 12, 31, 23, 0, 0, 0, ZoneId.of("Europe/Paris")), LocalDate.of(2022, 12, 31)), // OffsetDateTime with positive offset
        Arguments.of("OffsetDateTime +02:00", OffsetDateTime.of(2022, 12, 31, 23, 30, 0, 0, ZoneOffset.ofHours(+2)), LocalDate.of(2022, 12, 31)), // BigDecimal zero – epoch date
        Arguments.of("BigDecimal zero epoch", new BigDecimal("0"), LocalDate.of(1970, 1, 1)), // Negative Long – one day before epoch
        Arguments.of("Negative Long epoch seconds", -1L, LocalDate.of(1969, 12, 31)));
    }

    private static Stream<Arguments> errorHandlingProvider() {
        return Stream.of(// Unsupported Boolean
        Arguments.of("Unsupported Boolean type", Boolean.TRUE, IllegalArgumentException.class), // Null reference
        Arguments.of("Null input", null, NullPointerException.class), // Unsupported Integer
        Arguments.of("Unsupported Integer type", Integer.valueOf(12345), IllegalArgumentException.class), // Long overflow – beyond Instant range
        Arguments.of("Long.MAX_VALUE overflow", Long.MAX_VALUE, DateTimeException.class));
    }

    private static Stream<Arguments> parsingErrorProvider() {
        return Stream.of(// Invalid month 13
        Arguments.of("Invalid month in ISO‑8601 string", "2022-13-01T00:00:00Z", DateTimeParseException.class), // Invalid hour 25
        Arguments.of("Invalid hour in ISO‑8601 string", "2022-12-31T25:00:00Z", DateTimeParseException.class), // Empty string
        Arguments.of("Empty string", "", DateTimeParseException.class));
    }

    /**
     * Creates a {@link Calendar} instance fixed to UTC and set to the supplied
     * date‑time components. The month parameter follows {@link Calendar} conventions
     * (0‑based), therefore callers should use the constant values from {@link Calendar}
     * (e.g., {@code Calendar.DECEMBER}).
     */
    private static Calendar createUtcCalendar(int year, int month, int day, int hour, int minute, int second, int millis) {
        Calendar cal = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
        cal.setLenient(false);
        cal.clear();
        cal.set(year, month, day, hour, minute, second);
        cal.set(Calendar.MILLISECOND, millis);
        return cal;
    }

    /**
     * Verify that a {@code BigDecimal} representing the epoch (0) is converted
     * to the correct {@link LocalDate} (1970‑01‑01).
     */
    @Test
    void testToLocalDateFromBigDecimalZero() {
        // given
        BigDecimal from = BigDecimal.ZERO;
        // when
        LocalDate result = BigDecimalConversions.toLocalDate(from, converter);
        // then
        assertEquals(LocalDate.of(1970, 1, 1), result, "BigDecimal zero should map to 1970-01-01");
    }

    /**
     * Verify that a {@link java.util.Date} representing the epoch (0 ms) is
     * converted to the same {@link LocalDate} as the epoch.
     */
    @Test
    void testToLocalDateFromDateEpoch() {
        // given
        Date from = new Date(0L);
        // when
        LocalDate result = BigDecimalConversions.toLocalDate(from, converter);
        // then
        assertEquals(LocalDate.of(1970, 1, 1), result, "Date epoch (0 ms) should map to 1970-01-01");
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("successfulConversionProvider")
    void testSuccessfulConversions(String description, Object from, LocalDate expected) {
        LocalDate result = BigDecimalConversions.toLocalDate(from, converter);
        assertEquals(expected, result, description);
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("additionalSupportedProvider")
    void testAdditionalSupportedTypes(String description, Object from, LocalDate expected) {
        LocalDate result = BigDecimalConversions.toLocalDate(from, converter);
        assertEquals(expected, result, description);
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("errorHandlingProvider")
    void testErrorHandling(String description, Object from, Class<? extends Throwable> expectedException) {
        assertThrows(expectedException, () -> BigDecimalConversions.toLocalDate(from, converter), description);
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("parsingErrorProvider")
    void testParsingErrors(String description, String from, Class<? extends Throwable> expectedException) {
        assertThrows(expectedException, () -> BigDecimalConversions.toLocalDate(from, converter), description);
    }
}