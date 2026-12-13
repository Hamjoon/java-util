package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.math.BigInteger;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.math.BigDecimal;
import java.time.*;
import java.util.*;
import java.util.concurrent.atomic.AtomicLong;
import java.util.stream.Stream;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.provider.Arguments;
import java.sql.Timestamp;

@ExtendWith(MockitoExtension.class)
class LocalDateConversions_toBigInteger_Test {

    /**
     * Shared {@link Converter} instance used by all tests.
     */
    private static Converter converter;

    /**
     * Shared {@link Converter} instance used by most tests.
     */
    private static Converter identityConverter;

    @BeforeAll
    static void setupBeforeAll() {
        // The library’s Converter provides a no‑arg constructor that supplies default options.
        // Using it avoids the abstract ConverterOptions problem.
//         converter = new Converter();
//         identityConverter = new Converter();
    }

    /**
     * Provides a stream of arguments for {@link #toBigInteger_validConversions}.
     *
     * Each argument consists of:
     *   1. the source object,
     *   2. the expected {@link BigInteger} result,
     *   3. a human‑readable description.
     */
    static Stream<Arguments> validConversionProvider() {
        ZoneId systemDefault = ZoneId.systemDefault();
        return Stream.of(// Instant input
        Arguments.of(Instant.parse("2023-03-15T12:34:56.789Z"), BigInteger.valueOf(Instant.parse("2023-03-15T12:34:56.789Z").toEpochMilli()), "Instant should be returned unchanged and converted to epoch‑millis"), // java.util.Date input
        Arguments.of(new Date(1678886096789L), BigInteger.valueOf(1678886096789L), "Date should be converted via Date.toInstant()"), // java.sql.Timestamp input
        Arguments.of(Timestamp.from(Instant.parse("2021-01-01T00:00:00.123Z")), BigInteger.valueOf(Instant.parse("2021-01-01T00:00:00.123Z").toEpochMilli()), "Timestamp behaves like Date"), // LocalDateTime input (system default zone)
        Arguments.of(LocalDateTime.of(2022, 12, 31, 23, 59, 59, 999_000_000), BigInteger.valueOf(LocalDateTime.of(2022, 12, 31, 23, 59, 59, 999_000_000).atZone(systemDefault).toInstant().toEpochMilli()), "LocalDateTime is interpreted in the system default zone"), // LocalDate input (midnight, system default zone)
        Arguments.of(LocalDate.of(2020, 2, 29), BigInteger.valueOf(LocalDate.of(2020, 2, 29).atStartOfDay(systemDefault).toInstant().toEpochMilli()), "LocalDate assumes start‑of‑day in the system default zone"), // ZonedDateTime input
        Arguments.of(ZonedDateTime.of(2021, 7, 4, 9, 30, 0, 0, ZoneId.of("America/New_York")), BigInteger.valueOf(ZonedDateTime.of(2021, 7, 4, 9, 30, 0, 0, ZoneId.of("America/New_York")).toInstant().toEpochMilli()), "ZonedDateTime directly provides an Instant"), // Long epoch‑millisecond input
        Arguments.of(Long.valueOf(1609459200000L), BigInteger.valueOf(1609459200000L), "Long interpreted as epoch‑millis"), // String ISO‑8601 instant input
        Arguments.of("2022-05-20T15:45:30.123Z", BigInteger.valueOf(Instant.parse("2022-05-20T15:45:30.123Z").toEpochMilli()), "ISO‑8601 string parsed to Instant"), // OffsetDateTime input
        Arguments.of(OffsetDateTime.of(2022, 10, 5, 14, 30, 0, 0, ZoneOffset.ofHours(-5)), BigInteger.valueOf(OffsetDateTime.of(2022, 10, 5, 14, 30, 0, 0, ZoneOffset.ofHours(-5)).toInstant().toEpochMilli()), "OffsetDateTime respects its offset"), // YearMonth input (system default zone)
        Arguments.of(YearMonth.of(2021, 3), BigInteger.valueOf(YearMonth.of(2021, 3).atDay(1).atStartOfDay(systemDefault).toInstant().toEpochMilli()), "YearMonth converted to first day of month at start‑of‑day"), // Year input (system default zone)
        Arguments.of(Year.of(2020), BigInteger.valueOf(Year.of(2020).atDay(1).atStartOfDay(systemDefault).toInstant().toEpochMilli()), "Year converted to first day of year at start‑of‑day"), // Calendar input (UTC)
        Arguments.of(createUtcCalendar(1678886096789L), BigInteger.valueOf(1678886096789L), "Calendar (UTC) should preserve exact epoch‑millis"), // AtomicLong input
        Arguments.of(new AtomicLong(1678886096789L), BigInteger.valueOf(1678886096789L), "AtomicLong value interpreted as epoch‑millis"), // BigDecimal input (epoch‑millis)
        Arguments.of(new BigDecimal("1678886096789"), BigInteger.valueOf(1678886096789L), "BigDecimal representing epoch‑millis converted to BigInteger"), // BigInteger input (epoch‑millis)
        Arguments.of(new BigInteger("1678886096789"), new BigInteger("1678886096789"), "BigInteger is returned unchanged"), // String numeric epoch‑millis input
        Arguments.of("1678886096789", BigInteger.valueOf(1678886096789L), "Plain numeric string parsed as long epoch‑millis"));
    }

    /**
     * Helper that creates a {@link GregorianCalendar} set to UTC with the given
     * epoch‑millisecond value.
     */
    private static Calendar createUtcCalendar(long epochMilli) {
        Calendar cal = new GregorianCalendar(TimeZone.getTimeZone("UTC"));
        cal.setTimeInMillis(epochMilli);
        return cal;
    }

    /**
     * Verify conversion of a {@link Date} to {@link BigInteger}.
     */
    @Test
    void toBigInteger_fromDate() {
        // current instant
        Date source = new Date();
        BigInteger expected = converter.convert(source, BigInteger.class);
        BigInteger actual = LocalDateConversions.toBigInteger(source, converter);
        assertEquals(expected, actual, "BigInteger conversion from java.util.Date should match Converter.convert");
    }

    /**
     * Verify conversion of a {@link LocalDateTime} to {@link BigInteger}.
     */
    @Test
    void toBigInteger_fromLocalDateTime() {
        LocalDateTime source = LocalDateTime.now();
        BigInteger expected = converter.convert(source, BigInteger.class);
        BigInteger actual = LocalDateConversions.toBigInteger(source, converter);
        assertEquals(expected, actual, "BigInteger conversion from LocalDateTime should match Converter.convert");
    }

    /**
     * Verify conversion of a {@link LocalDate} to {@link BigInteger}.
     */
    @Test
    void toBigInteger_fromLocalDate() {
        LocalDate source = LocalDate.now();
        BigInteger expected = converter.convert(source, BigInteger.class);
        BigInteger actual = LocalDateConversions.toBigInteger(source, converter);
        assertEquals(expected, actual, "BigInteger conversion from LocalDate should match Converter.convert");
    }

    /**
     * Verify conversion of an {@link Instant} to {@link BigInteger}.
     */
    @Test
    void toBigInteger_fromInstant() {
        Instant source = Instant.now();
        BigInteger expected = converter.convert(source, BigInteger.class);
        BigInteger actual = LocalDateConversions.toBigInteger(source, converter);
        assertEquals(expected, actual, "BigInteger conversion from Instant should match Converter.convert");
    }

    /**
     * Verify that a {@code null} source yields {@code null}.
     */
    @Test
    void toBigInteger_fromNull() {
        assertNull(LocalDateConversions.toBigInteger(null, converter), "Conversion of null should return null for object target types");
    }

    @ParameterizedTest(name = "{index}: {2}")
    @MethodSource("validConversionProvider")
    void toBigInteger_validConversions(Object source, BigInteger expected, String description) {
        // Act
        BigInteger actual = LocalDateConversions.toBigInteger(source, identityConverter);
        // Assert
        assertEquals(expected, actual, description);
    }

    @Test
    void toBigInteger_nullSource_throwsNullPointerException() {
        assertThrows(NullPointerException.class, () -> LocalDateConversions.toBigInteger(null, identityConverter), "Passing a null source should result in NullPointerException");
    }

    @Test
    void toBigInteger_nullConverter_throwsNullPointerException() {
        Instant source = Instant.parse("2023-01-01T00:00:00Z");
        assertThrows(NullPointerException.class, () -> LocalDateConversions.toBigInteger(source, null), "Passing a null Converter should cause NullPointerException");
    }

//     @Test
//     void toBigInteger_unsupportedSource_throwsConversionException() {
//         Boolean unsupported = Boolean.TRUE;
//         assertThrows(ConversionException.class, () -> LocalDateConversions.toBigInteger(unsupported, identityConverter), "Unsupported source type should trigger ConversionException");
//     }

    @Test
    void toBigInteger_fromInstant_simpleSanity() {
        Instant source = Instant.now();
        BigInteger expected = identityConverter.convert(source, BigInteger.class);
        BigInteger actual = LocalDateConversions.toBigInteger(source, identityConverter);
        assertEquals(expected, actual, "Instant conversion should match Converter.convert");
    }
}