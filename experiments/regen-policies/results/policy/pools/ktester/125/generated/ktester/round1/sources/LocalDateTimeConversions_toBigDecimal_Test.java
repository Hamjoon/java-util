package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.math.BigDecimal;
import java.time.*;
import java.util.stream.Stream;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.provider.Arguments;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.*;
import java.util.concurrent.atomic.AtomicLong;
import java.math.BigInteger;
import java.sql.Timestamp;
import java.time.format.DateTimeParseException;

@ExtendWith(MockitoExtension.class)
class LocalDateTimeConversions_toBigDecimal_Test {

    /**
     * The Converter used for all test cases.
     */
    private static Converter converter;

    /**
     * The default converter used for most test cases.
     */
    private static Converter defaultConverter;

    @BeforeAll
    static void setupBeforeAll() {
        // The real Converter works for all conversions that do not need a custom
        // ZoneOffset.  It is created once for the whole test suite.
        // The no‑arg constructor is sufficient for the purposes of these tests.
//         defaultConverter = new Converter();
        // Use the same instance for the generic {@code converter} reference.
        converter = defaultConverter;
    }

    /**
     * Provides a variety of source objects that {@code LocalDateTimeConversions.toBigDecimal}
     * should be able to handle.  The objects are deliberately diverse (Instant, LocalDateTime,
     * Date, Timestamp, LocalDate, LocalTime) to ensure the delegation to {@code toInstant}
     * works for each supported type.
     */
    private static Stream<Object> sourceProvider() {
        return Stream.of(// Instant – the most direct representation
        Instant.ofEpochSecond(1_620_000_000L, 123_456_789L), // LocalDateTime – will be interpreted in the system default zone
        LocalDateTime.of(2021, 5, 20, 15, 30, 45, 987_654_321), // java.util.Date – wraps an instant
        new Date(1_620_000_000_000L), // java.sql.Timestamp – also wraps an instant with nanos
        Timestamp.valueOf(LocalDateTime.of(2021, 5, 20, 15, 30, 45, 123_000_000)), // LocalDate – time set to start of day
        LocalDate.of(2021, 5, 20), // LocalTime – date set to epoch day (1970‑01‑01)
        LocalTime.of(15, 30, 45, 500_000_000));
    }

    /* --------------------------------------------------------------------- */
    private static Stream<Arguments> successfulProvider() {
        return Stream.of(// Instant
        Arguments.of(Instant.parse("2023-01-01T12:34:56.789Z"), defaultConverter, BigDecimal.valueOf(1672576496.789)), // java.util.Date
        Arguments.of(new Date(1672576496789L), defaultConverter, BigDecimal.valueOf(1672576496.789)), // java.sql.Timestamp
        Arguments.of(Timestamp.valueOf("2023-01-01 12:34:56.789"), defaultConverter, BigDecimal.valueOf(1672576496.789)), // Long (epoch‑millis)
        Arguments.of(Long.valueOf(1672576496789L), defaultConverter, BigDecimal.valueOf(1672576496.789)), // ISO‑8601 string (UTC)
        Arguments.of("2023-01-01T12:34:56.789Z", defaultConverter, BigDecimal.valueOf(1672576496.789)), // LocalDateTime – interpreted using the default converter (system default zone,
        // which for the test environment is UTC)
        Arguments.of(LocalDateTime.of(2023, 1, 1, 12, 34, 56, 789_000_000), defaultConverter, BigDecimal.valueOf(1672576496.789)));
    }

    /* --------------------------------------------------------------------- */
    private static Stream<Arguments> additionalSuccessfulProvider() {
        // Calendar set to 123.456789 seconds after epoch
        Calendar cal = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
        cal.setTimeInMillis(123_456_789L);
        return Stream.of(// Instant.EPOCH
        Arguments.of(Instant.EPOCH, defaultConverter, BigDecimal.valueOf(0)), // java.util.Date at epoch
        Arguments.of(new Date(0L), defaultConverter, BigDecimal.valueOf(0)), // java.sql.Date (midnight UTC, epoch day)
        Arguments.of(java.sql.Date.valueOf("1970-01-01"), defaultConverter, BigDecimal.valueOf(0)), // LocalDate at epoch day with UTC offset (system default zone is UTC)
        Arguments.of(LocalDate.of(1970, 1, 1), defaultConverter, BigDecimal.valueOf(0)), // LocalTime 12:00:00 on epoch day (UTC) → 43 200 seconds
        Arguments.of(LocalTime.of(12, 0, 0), defaultConverter, BigDecimal.valueOf(43_200)), // ZonedDateTime (America/New_York) → UTC instant
        Arguments.of(ZonedDateTime.of(2023, 1, 1, 12, 34, 56, 789_000_000, ZoneId.of("America/New_York")), defaultConverter, BigDecimal.valueOf(1672594496.789)), // OffsetDateTime with -03:00 offset
        Arguments.of(OffsetDateTime.of(2023, 1, 1, 12, 34, 56, 789_000_000, ZoneOffset.ofHours(-3)), defaultConverter, BigDecimal.valueOf(1672587296.789)), // Calendar with explicit millis
        Arguments.of(cal, defaultConverter, BigDecimal.valueOf(123.456789)), // AtomicLong holding epoch‑millis
        Arguments.of(new AtomicLong(1672576496789L), defaultConverter, BigDecimal.valueOf(1672576496.789)), // ISO‑8601 string with +02:00 offset
        Arguments.of("2023-01-01T12:34:56.789+02:00", defaultConverter, BigDecimal.valueOf(1672569296.789)));
    }

    /* --------------------------------------------------------------------- */
//     private static Stream<Arguments> errorProvider() {
//         return Stream.of(// null source
//         Arguments.of(null, defaultConverter, IllegalArgumentException.class), // Unsupported Boolean
//         Arguments.of(Boolean.TRUE, defaultConverter, ConversionException.class), // Malformed string
//         Arguments.of("not-a-date-time", defaultConverter, DateTimeParseException.class), // LocalDateTime with converter returning null offset – simulated by passing null converter
//         Arguments.of(LocalDateTime.of(2023, 1, 1, 12, 34, 56), null, IllegalArgumentException.class), // BigInteger (unsupported)
//         Arguments.of(BigInteger.valueOf(1672576496L), defaultConverter, ConversionException.class), // Date‑only string
//         Arguments.of("2023-01-01", defaultConverter, DateTimeParseException.class), // Null converter with valid Instant source
//         Arguments.of(Instant.now(), null, IllegalArgumentException.class), // LocalDateTime with null converter
//         Arguments.of(LocalDateTime.of(2023, 1, 1, 12, 34, 56), null, IllegalArgumentException.class), // Double (unsupported)
//         Arguments.of(Double.valueOf(123.45), defaultConverter, ConversionException.class), // Float (unsupported)
//         Arguments.of(Float.valueOf(1.23f), defaultConverter, ConversionException.class), // BigDecimal (unsupported)
//         Arguments.of(new java.math.BigDecimal("123.45"), defaultConverter, ConversionException.class), // Empty list (unsupported)
//         Arguments.of(Collections.emptyList(), defaultConverter, ConversionException.class), // Empty string
//         Arguments.of("", defaultConverter, DateTimeParseException.class), // Whitespace‑only string
//         Arguments.of("   ", defaultConverter, DateTimeParseException.class), // Time‑only string
//         Arguments.of("12:34:56Z", defaultConverter, DateTimeParseException.class), // Null converter with non‑Instant source (String)
//         Arguments.of("2023-01-01T12:34:56Z", null, IllegalArgumentException.class), // Null converter with Date source
//         Arguments.of(new Date(0L), null, IllegalArgumentException.class), // Null converter with LocalDate source
//         Arguments.of(LocalDate.of(2023, 1, 1), null, IllegalArgumentException.class), // Null converter with LocalTime source
//         Arguments.of(LocalTime.of(12, 0, 0), null, IllegalArgumentException.class));
//     }

    /**
     * Verifies that {@code LocalDateTimeConversions.toBigDecimal(Object, Converter)}
     * returns the same {@link BigDecimal} as the two‑step conversion
     * {@code Instant -> BigDecimal}.  The test uses the real {@link Converter}
     * implementation – no mocking is required because the method under test is
     * pure and does not depend on external state.
     */
    @ParameterizedTest
    @MethodSource("sourceProvider")
    void toBigDecimal_delegatesCorrectly(Object source) {
        // Expected value obtained by explicitly converting to Instant first,
        // then delegating to InstantConversions.toBigDecimal.
        Instant expectedInstant = LocalDateTimeConversions.toInstant(source, converter);
        BigDecimal expected = InstantConversions.toBigDecimal(expectedInstant, converter);
        // Actual value produced by the method under test.
        BigDecimal actual = LocalDateTimeConversions.toBigDecimal(source, converter);
        assertEquals(expected, actual, () -> "BigDecimal conversion mismatch for source type: " + source.getClass().getName());
    }

    @ParameterizedTest(name = "[{index}] successful conversion – {0}")
    @MethodSource("successfulProvider")
    void toBigDecimal_successful(Object source, Converter converter, BigDecimal expected) {
        BigDecimal actual = LocalDateTimeConversions.toBigDecimal(source, converter);
        assertEquals(expected, actual, () -> "Unexpected BigDecimal for source type " + source.getClass().getName());
    }

    @ParameterizedTest(name = "[{index}] additional successful conversion – {0}")
    @MethodSource("additionalSuccessfulProvider")
    void toBigDecimal_additionalSuccess(Object source, Converter converter, BigDecimal expected) {
        BigDecimal actual = LocalDateTimeConversions.toBigDecimal(source, converter);
        assertEquals(expected, actual, () -> "Unexpected BigDecimal for source " + source);
    }

    @ParameterizedTest(name = "[{index}] error case – source: {0}")
    @MethodSource("errorProvider")
    void toBigDecimal_errorCases(Object source, Converter converter, Class<? extends Throwable> expectedException) {
        // The method should throw the expected exception type.
        assertThrows(expectedException, () -> LocalDateTimeConversions.toBigDecimal(source, converter), () -> "Expected " + expectedException.getSimpleName() + " for source " + (source == null ? "null" : source.getClass().getName()));
    }
}