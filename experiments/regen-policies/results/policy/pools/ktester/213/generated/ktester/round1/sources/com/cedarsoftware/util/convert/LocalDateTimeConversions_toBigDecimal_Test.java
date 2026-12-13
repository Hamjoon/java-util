package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.math.BigDecimal;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import java.math.BigInteger;
import java.sql.Timestamp;
import java.time.*;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.concurrent.atomic.AtomicLong;
import java.util.stream.Stream;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class LocalDateTimeConversions_toBigDecimal_Test {

    private static Converter converter;

    @BeforeAll
    static void setupBeforeAll() {
        // Use a fresh Converter instance (the static factory method getInstance() no longer exists).
//         converter = new Converter();
    }

    @AfterAll
    static void teardownAfterAll() {
        // No external resources to clean up, but the method is kept for symmetry
        // with the provided template.
        converter = null;
    }

    static Stream<Arguments> successfulConversionProvider() {
        // Use a deterministic instant for all test cases.
        Instant instant = Instant.ofEpochSecond(1_617_283_945L, 123_456_789);
        // Ensure we have a usable Converter – if the @BeforeAll hasn't run yet, fall back to a fresh one.
//         Converter localConverter = (converter != null) ? converter : new Converter();
        BigDecimal expected = InstantConversions.toBigDecimal(instant, localConverter);
        // Various temporal types that LocalDateTimeConversions is expected to handle.
        LocalDateTime ldt = LocalDateTime.ofInstant(instant, ZoneOffset.UTC);
        OffsetDateTime odt = OffsetDateTime.ofInstant(instant, ZoneOffset.UTC);
        ZonedDateTime zdt = ZonedDateTime.ofInstant(instant, ZoneOffset.UTC);
        Timestamp ts = Timestamp.from(instant);
        Date date = Date.from(instant);
        return Stream.of(Arguments.of("Instant", instant, expected), Arguments.of("Date", date, expected), Arguments.of("LocalDateTime (UTC)", ldt, expected), Arguments.of("OffsetDateTime (UTC)", odt, expected), Arguments.of("ZonedDateTime (UTC)", zdt, expected), Arguments.of("Timestamp", ts, expected));
    }

    static Stream<Arguments> exceptionConversionProvider() {
        return Stream.of(Arguments.of("Negative epoch –1 second", Instant.ofEpochSecond(-1), NullPointerException.class), Arguments.of("Negative epoch –1 year (non‑leap)", Instant.ofEpochSecond(-31_536_000), NullPointerException.class), Arguments.of("Null source object", null, NullPointerException.class), Arguments.of("Unsupported plain Object", new Object(), IllegalArgumentException.class));
    }

    @Test
    void toBigDecimal_givenInstant_returnsSameAsInstantConversions() {
        // GIVEN
        Instant instant = Instant.ofEpochSecond(1_617_283_945L, 123_456_789);
        // WHEN
        BigDecimal actual = LocalDateTimeConversions.toBigDecimal(instant, converter);
        // THEN
        BigDecimal expected = InstantConversions.toBigDecimal(instant, converter);
        assertEquals(expected, actual, "Conversion of an Instant should delegate to InstantConversions.toBigDecimal");
    }

    @Test
    void toBigDecimal_givenDate_returnsSameAsInstantConversions() {
        // GIVEN
        Instant instant = Instant.ofEpochSecond(2_000_000_000L, 0);
        Date date = Date.from(instant);
        // WHEN
        BigDecimal actual = LocalDateTimeConversions.toBigDecimal(date, converter);
        // THEN
        BigDecimal expected = InstantConversions.toBigDecimal(instant, converter);
        assertEquals(expected, actual, "Conversion of a Date should be equivalent to converting its Instant representation");
    }

    @Test
    void toBigDecimal_givenNull_returnsNull() {
        // GIVEN
        Object source = null;
        // WHEN
        BigDecimal actual = LocalDateTimeConversions.toBigDecimal(source, converter);
        // THEN
        assertNull(actual, "Conversion of null should return null");
    }

    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("successfulConversionProvider")
    void toBigDecimal_successfulConversions(String description, Object source, BigDecimal expected) {
        BigDecimal actual = LocalDateTimeConversions.toBigDecimal(source, converter);
        assertEquals(expected, actual, () -> "Failed conversion: " + description);
    }

    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("exceptionConversionProvider")
    void toBigDecimal_errorCases(String description, Object source, Class<? extends Throwable> expectedException) {
        assertThrows(expectedException, () -> LocalDateTimeConversions.toBigDecimal(source, converter), () -> "Expected " + expectedException.getSimpleName() + " for: " + description);
    }

    @Test
    void toBigDecimal_givenInstant_delegatesToInstantConversions() {
        Instant instant = Instant.ofEpochSecond(1_617_283_945L, 123_456_789);
        BigDecimal actual = LocalDateTimeConversions.toBigDecimal(instant, converter);
        BigDecimal expected = InstantConversions.toBigDecimal(instant, converter);
        assertEquals(expected, actual, "Conversion of an Instant should delegate to InstantConversions.toBigDecimal");
    }

    @Test
    void toBigDecimal_givenDate_delegatesThroughInstant() {
        Instant instant = Instant.ofEpochSecond(2_000_000_000L, 0);
        Date date = Date.from(instant);
        BigDecimal actual = LocalDateTimeConversions.toBigDecimal(date, converter);
        BigDecimal expected = InstantConversions.toBigDecimal(instant, converter);
        assertEquals(expected, actual, "Conversion of a Date should be equivalent to converting its Instant representation");
    }
}