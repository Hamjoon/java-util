package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.math.BigInteger;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import org.mockito.junit.jupiter.MockitoExtension;
import java.sql.Timestamp;
import java.time.*;
import java.util.*;
import java.util.concurrent.atomic.AtomicLong;
import java.util.stream.Stream;
import java.time.format.DateTimeParseException;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class LocalDateConversions_toBigInteger_Test {

    private Converter converter;

    @BeforeEach
    void setupBeforeEach() {
        // The Converter constructor accepts a ConverterOptions argument; passing null uses defaults.
        converter = new Converter(null);
    }

    /**
     * Supplies all test cases defined in the JSON document.
     *
     * @return a stream of arguments for the parameterized test
     */
    private static Stream<Arguments> provideToBigIntegerCases() {
        // Default (non‑null) converter used for the majority of cases.
        Converter defaultConverter = new Converter(null);
        // Helper calendar in UTC set to epoch.
        Calendar utcCalendarAtEpoch = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
        utcCalendarAtEpoch.setTimeInMillis(0L);
        return Stream.of(// 1. null source → NullPointerException
        Arguments.of(null, defaultConverter, NullPointerException.class, null, "null source should throw NullPointerException"), // 2. Instant epoch → 0
        Arguments.of(Instant.ofEpochSecond(0), defaultConverter, null, BigInteger.ZERO, "Instant.ofEpochSecond(0) → 0"), // 3. Instant with nanoseconds → 1_000_000_500
        Arguments.of(Instant.ofEpochSecond(1, 500), defaultConverter, null, new BigInteger("1000000500"), "Instant.ofEpochSecond(1, 500) → 1_000_000_500"), // 4. java.util.Date epoch → 0
        Arguments.of(new Date(0L), defaultConverter, null, BigInteger.ZERO, "Date(0) → 0"), // 5. java.sql.Timestamp epoch → 0
        Arguments.of(new Timestamp(0L), defaultConverter, null, BigInteger.ZERO, "Timestamp(0) → 0"), // 6. LocalDateTime epoch (UTC) → 0
        Arguments.of(LocalDateTime.of(1970, 1, 1, 0, 0, 0), defaultConverter, null, BigInteger.ZERO, "LocalDateTime 1970‑01‑01T00:00:00 → 0"), // 7. LocalDateTime one second after epoch → 1_000_000_000
        Arguments.of(LocalDateTime.of(1970, 1, 1, 0, 0, 1), defaultConverter, null, new BigInteger("1000000000"), "LocalDateTime 1970‑01‑01T00:00:01 → 1_000_000_000"), // 8. ZonedDateTime with +02:00 offset that maps to epoch → 0
        Arguments.of(ZonedDateTime.of(1970, 1, 1, 2, 0, 0, 0, ZoneOffset.ofHours(2)), defaultConverter, null, BigInteger.ZERO, "ZonedDateTime 1970‑01‑01T02:00:00+02:00 → 0"), // 9. OffsetDateTime with -05:00 offset that maps to epoch → 0
        Arguments.of(OffsetDateTime.of(1969, 12, 31, 19, 0, 0, 0, ZoneOffset.ofHours(-5)), defaultConverter, null, BigInteger.ZERO, "OffsetDateTime 1969‑12‑31T19:00:00-05:00 → 0"), // 10. Calendar (UTC) at epoch → 0
        Arguments.of(utcCalendarAtEpoch, defaultConverter, null, BigInteger.ZERO, "Calendar UTC epoch → 0"), // 11. Long value 0 → 0
        Arguments.of(Long.valueOf(0L), defaultConverter, null, BigInteger.ZERO, "Long 0 → 0"), // 12. Long value 1500 (ms) → 1_500_000_000 (ns)
        Arguments.of(Long.valueOf(1500L), defaultConverter, null, new BigInteger("1500000000"), "Long 1500 → 1_500_000_000"), // 13. ISO‑8601 string epoch → 0
        Arguments.of("1970-01-01T00:00:00Z", defaultConverter, null, BigInteger.ZERO, "String \"1970-01-01T00:00:00Z\" → 0"), // 14. ISO‑8601 string with milliseconds → expected nanoseconds
        Arguments.of("2023-03-01T12:34:56.789Z", defaultConverter, null, new BigInteger("1677671696789000000"), "String \"2023-03-01T12:34:56.789Z\" → 1_677_671_696_789_000_000"), // 15. Already a BigInteger → unchanged
        Arguments.of(new BigInteger("12345678901234567890"), defaultConverter, null, new BigInteger("12345678901234567890"), "BigInteger input unchanged"), // 16. AtomicLong holding 2000 ms → 2_000_000_000 ns
        Arguments.of(new AtomicLong(2000L), defaultConverter, null, new BigInteger("2000000000"), "AtomicLong 2000 → 2_000_000_000"), // 17. Unsupported Boolean → IllegalArgumentException
        Arguments.of(Boolean.TRUE, defaultConverter, IllegalArgumentException.class, null, "Boolean.TRUE should cause IllegalArgumentException"), // 18. Non‑parseable string → DateTimeParseException
        Arguments.of("not-a-date", defaultConverter, DateTimeParseException.class, null, "Invalid date string should throw DateTimeParseException"), // 19. LocalDate (no time) → DateTimeException
        Arguments.of(LocalDate.of(2023, 3, 1), defaultConverter, DateTimeException.class, null, "LocalDate without time should throw DateTimeException"), // 20. LocalTime (no date) → DateTimeException
        Arguments.of(LocalTime.of(12, 34, 56), defaultConverter, DateTimeException.class, null, "LocalTime without date should throw DateTimeException"), // 21. java.sql.Date (unsupported) → IllegalArgumentException
        Arguments.of(new java.sql.Date(0L), defaultConverter, IllegalArgumentException.class, null, "java.sql.Date should cause IllegalArgumentException"), // 22. Null converter → NullPointerException
        Arguments.of(Instant.ofEpochSecond(0), null, NullPointerException.class, null, "Null converter argument should throw NullPointerException"), // 23. Arbitrary Object → IllegalArgumentException
        Arguments.of(new Object(), defaultConverter, IllegalArgumentException.class, null, "Unsupported Object should cause IllegalArgumentException"), // 24. Invalid month in ISO string → DateTimeParseException
        Arguments.of("2023-13-01T00:00:00Z", defaultConverter, DateTimeParseException.class, null, "String with invalid month should throw DateTimeParseException"));
    }

    /**
     * Verify that a {@link java.util.Date} is correctly converted to a {@link BigInteger}
     * representing the epoch‑millisecond value.
     */
    @Test
    void toBigInteger_givenDate_returnsEpochMillisAsBigInteger() {
        // GIVEN
        // 2021‑09‑01T00:00:00Z
        long epochMillis = 1_632_045_440_000L;
        Date date = new Date(epochMillis);
        BigInteger expected = BigInteger.valueOf(epochMillis);
        // WHEN
        BigInteger actual = LocalDateConversions.toBigInteger(date, converter);
        // THEN
        assertEquals(expected, actual, "The BigInteger result should equal the epoch‑millisecond value of the Date");
    }

    /**
     * Verify that a {@link java.time.Instant} is passed through unchanged and converted
     * to a {@link BigInteger} representing its epoch‑millisecond value.
     */
    @Test
    void toBigInteger_givenInstant_returnsEpochMillisAsBigInteger() {
        // GIVEN
        java.time.Instant instant = java.time.Instant.ofEpochMilli(1_600_000_000_000L);
        BigInteger expected = BigInteger.valueOf(1_600_000_000_000L);
        // WHEN
        BigInteger actual = LocalDateConversions.toBigInteger(instant, converter);
        // THEN
        assertEquals(expected, actual, "Instant should be converted to its epoch‑millisecond BigInteger representation");
    }

    /**
     * Verify that a {@code null} source value yields {@code null}.
     */
    @Test
    void toBigInteger_givenNull_returnsNull() {
        // GIVEN
        Object source = null;
        // WHEN
        BigInteger result = LocalDateConversions.toBigInteger(source, converter);
        // THEN
        assertNull(result, "Converting a null source should return null");
    }

    /**
     * Verify conversion of a {@link java.util.Calendar} instance.
     */
    @Test
    void toBigInteger_givenCalendar_returnsEpochMillisAsBigInteger() {
        // GIVEN
        java.util.Calendar calendar = java.util.Calendar.getInstance(TimeZone.getTimeZone("UTC"));
        calendar.setTimeInMillis(1_500_000_000_000L);
        BigInteger expected = BigInteger.valueOf(1_500_000_000_000L);
        // WHEN
        BigInteger actual = LocalDateConversions.toBigInteger(calendar, converter);
        // THEN
        assertEquals(expected, actual, "Calendar should be converted to its epoch‑millisecond BigInteger representation");
    }

    /**
     * Parameterized test that drives all scenarios from the supplied JSON.
     *
     * @param from               the source object to convert
     * @param conv               the {@link Converter} instance (may be {@code null})
     * @param expectedException the exception class we expect, or {@code null} if conversion succeeds
     * @param expectedResult     the expected {@link BigInteger} result when no exception is expected
     * @param description        a short description used as the test name
     */
    @ParameterizedTest(name = "{4}")
    @MethodSource("provideToBigIntegerCases")
    void toBigInteger_parameterized(Object from, Converter conv, Class<? extends Throwable> expectedException, BigInteger expectedResult, String description) {
        if (expectedException != null) {
            // Expecting an exception – verify that it is thrown.
            assertThrows(expectedException, () -> LocalDateConversions.toBigInteger(from, conv), description);
        } else {
            // Normal conversion – verify the returned BigInteger.
            BigInteger actual = LocalDateConversions.toBigInteger(from, conv);
            assertEquals(expectedResult, actual, description);
        }
    }
}
