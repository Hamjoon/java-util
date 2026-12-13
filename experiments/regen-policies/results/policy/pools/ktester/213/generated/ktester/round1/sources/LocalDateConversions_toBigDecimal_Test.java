package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.math.BigDecimal;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.time.*;
import java.time.format.DateTimeParseException;
import java.util.*;
import java.util.concurrent.atomic.AtomicLong;
import java.util.stream.Stream;
import java.sql.Timestamp;

@ExtendWith(MockitoExtension.class)
class LocalDateConversions_toBigDecimal_Test {

    private static Converter converter;

    @BeforeEach
    void setupBeforeEach() {
        // The Converter class now requires a ConverterOptions instance.
        // Using a default‑constructed ConverterOptions provides the built‑in conversion table.
//         converter = new Converter(new ConverterOptions());
    }

    private static Stream<Arguments> validConversionProvider() {
        return Stream.of(// java.util.Date(Instant.ofEpochSecond(10))
        Arguments.of(Date.from(Instant.ofEpochSecond(10)), "10", "Date representing 10 seconds after epoch"), // java.time.Instant.ofEpochSecond(5, 250_000_000)
        Arguments.of(Instant.ofEpochSecond(5, 250_000_000), "5.25", "Instant with nanoseconds (5.25 seconds)"), // java.time.LocalDateTime.of(1970, 1, 1, 0, 0, 2, 500_000_000)
        Arguments.of(LocalDateTime.of(1970, 1, 1, 0, 0, 2, 500_000_000), "2.5", "LocalDateTime (UTC) representing 2.5 seconds after epoch"), // java.sql.Timestamp.valueOf("1970-01-01 00:00:03.750")
        Arguments.of(Timestamp.valueOf("1970-01-01 00:00:03.750"), "3.75", "Timestamp representing 3.75 seconds after epoch"), // Long.valueOf(1500L)
        Arguments.of(Long.valueOf(1500L), "1.5", "Long epoch milliseconds (1500 ms = 1.5 s)"), // ISO‑8601 string
        Arguments.of("1970-01-01T00:00:04.125Z", "4.125", "ISO‑8601 UTC string"), // Calendar set to UTC with 6250 ms
        Arguments.of(createUtcCalendar(6250L), "6.25", "Calendar (UTC) with 6250 ms epoch time"), // AtomicLong containing 7750 ms
        Arguments.of(new AtomicLong(7750L), "7.75", "AtomicLong containing epoch milliseconds"));
    }

    private static Calendar createUtcCalendar(long epochMilli) {
        Calendar cal = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
        cal.setTimeInMillis(epochMilli);
        return cal;
    }

    private static Stream<Arguments> exceptionProvider() {
        return Stream.of(// Null source and null converter
        Arguments.of(null, null, NullPointerException.class, "null source with null converter should throw NPE"), // Unsupported type Boolean
        Arguments.of(Boolean.TRUE, null, IllegalArgumentException.class, "Boolean source should cause IllegalArgumentException"));
    }

    private static Stream<Arguments> boundaryEpochProvider() {
        return Stream.of(Arguments.of(0L, "0", "Zero milliseconds since epoch"), Arguments.of(-2500L, "-2.5", "Negative milliseconds before epoch"), // Long.MAX_VALUE milliseconds -> seconds with three decimal places
        Arguments.of(Long.MAX_VALUE, "9223372036854775.807", "Maximum long value (ms) converted to seconds"));
    }

    private static Stream<Arguments> additionalTemporalProvider() {
        return Stream.of(// LocalDate epoch day
        Arguments.of(LocalDate.of(1970, 1, 1), "0", "LocalDate representing epoch day"), // LocalDate one day before epoch
        Arguments.of(LocalDate.of(1969, 12, 31), "-86400", "LocalDate one day before epoch"), // ZonedDateTime with -01:00 offset
        Arguments.of(ZonedDateTime.of(1970, 1, 1, 0, 0, 5, 0, ZoneOffset.ofHours(-1)), "3605", "ZonedDateTime with -01:00 offset"), // OffsetDateTime with -02:00 offset
        Arguments.of(OffsetDateTime.of(1970, 1, 1, 0, 0, 6, 0, ZoneOffset.ofHours(-2)), "7206", "OffsetDateTime with -02:00 offset"), // YearMonth interpreted as first day of month at midnight UTC
        Arguments.of(YearMonth.of(1970, 1), "0", "YearMonth of Jan 1970"), // Year interpreted as first day of year at midnight UTC
        Arguments.of(Year.of(1970), "0", "Year 1970"), // MonthDay without a year defaults to 1970‑01‑01
        Arguments.of(MonthDay.of(1, 1), "0", "MonthDay of Jan 1 (defaults to 1970)"));
    }

    @Test
    void toBigDecimal_fromInstant_returnsSameAsInstantConversions() {
        Instant now = Instant.now();
        BigDecimal expected = InstantConversions.toBigDecimal(now, converter);
        BigDecimal actual = LocalDateConversions.toBigDecimal(now, converter);
        assertEquals(expected, actual, "BigDecimal conversion of an Instant should delegate to InstantConversions");
    }

    @Test
    void toBigDecimal_fromDate_returnsSameAsInstantConversions() {
        Instant now = Instant.now();
        Date date = Date.from(now);
        BigDecimal expected = InstantConversions.toBigDecimal(now, converter);
        BigDecimal actual = LocalDateConversions.toBigDecimal(date, converter);
        assertEquals(expected, actual, "Date should be converted to Instant and then to the same BigDecimal");
    }

    @Test
    void toBigDecimal_fromLongEpochMilli_returnsSameAsInstantConversions() {
        Instant now = Instant.now();
        Long epochMilli = now.toEpochMilli();
        BigDecimal expected = InstantConversions.toBigDecimal(Instant.ofEpochMilli(epochMilli), converter);
        BigDecimal actual = LocalDateConversions.toBigDecimal(epochMilli, converter);
        assertEquals(expected, actual, "Long epoch milli should be converted to Instant and then to the same BigDecimal");
    }

    @Test
    void toBigDecimal_fromNull_returnsNull() {
        BigDecimal result = LocalDateConversions.toBigDecimal(null, converter);
        assertNull(result, "Converting a null source should yield null");
    }

    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("validConversionProvider")
    void toBigDecimal_validConversions(Object from, String expectedDecimalString, String description) {
        // The method under test treats a null converter as “use defaults”.
        Converter usedConverter = null;
        BigDecimal expected = new BigDecimal(expectedDecimalString);
        BigDecimal actual = LocalDateConversions.toBigDecimal(from, usedConverter);
        assertEquals(0, expected.compareTo(actual), () -> "Expected " + expected + " but got " + actual + ". " + description);
    }

    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("exceptionProvider")
    void toBigDecimal_invalidInputs(Object from, Converter conv, Class<? extends Throwable> expectedException, String description) {
        assertThrows(expectedException, () -> LocalDateConversions.toBigDecimal(from, conv), () -> "Expected " + expectedException.getSimpleName() + " for: " + description);
    }

    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("boundaryEpochProvider")
    void toBigDecimal_boundaryEpochValues(Long from, String expectedDecimalString, String description) {
        BigDecimal expected = new BigDecimal(expectedDecimalString);
        BigDecimal actual = LocalDateConversions.toBigDecimal(from, null);
        assertEquals(0, expected.compareTo(actual), () -> "Boundary test failed: " + description);
    }

    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("additionalTemporalProvider")
    void toBigDecimal_additionalTemporalTypes(Object from, String expectedDecimalString, String description) {
        BigDecimal expected = new BigDecimal(expectedDecimalString);
        BigDecimal actual = LocalDateConversions.toBigDecimal(from, null);
        assertEquals(0, expected.compareTo(actual), () -> "Additional temporal test failed: " + description);
    }

    @Test
    void toBigDecimal_malformedString_throwsDateTimeParseException() {
        String badString = "not-a-date";
        assertThrows(DateTimeParseException.class, () -> LocalDateConversions.toBigDecimal(badString, null), "Malformed ISO‑8601 string should cause DateTimeParseException");
    }
}