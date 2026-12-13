package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.math.BigInteger;
import java.time.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.sql.Timestamp;
import java.util.*;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class LocalDateTimeConversions_toBigInteger_Test {

    private static Converter converter;

    @BeforeAll
    static void setupBeforeAll() {
        // The Converter class now requires a ConverterOptions instance.
//         converter = new Converter(new ConverterOptions());
    }

    /**
     * Supplies the valid conversion scenarios.
     */
    private static Stream<Arguments> validConversionProvider() {
        // 2021‑01‑01T00:00:00Z
        final long epochMillis = 1_609_459_200_000L;
        final BigInteger expected = BigInteger.valueOf(epochMillis);
        return Stream.of(// java.util.Date
        Arguments.of(new Date(epochMillis), "Date → BigInteger", expected), // java.time.Instant
        Arguments.of(Instant.ofEpochMilli(epochMillis), "Instant → BigInteger", expected), // Long value (boxed)
        Arguments.of(Long.valueOf(epochMillis), "Long → BigInteger", expected), // primitive long (auto‑boxed by the test framework)
        Arguments.of(epochMillis, "long primitive → BigInteger", expected), // String containing numeric epoch‑millis
        Arguments.of(String.valueOf(epochMillis), "Numeric String → BigInteger", expected), // ISO‑8601 UTC date‑time string
        Arguments.of("2021-01-01T00:00:00Z", "ISO‑8601 String → BigInteger", expected), // LocalDateTime interpreted as UTC
        Arguments.of(LocalDateTime.of(2021, 1, 1, 0, 0), "LocalDateTime (UTC) → BigInteger", expected), // ZonedDateTime with UTC zone
        Arguments.of(ZonedDateTime.of(2021, 1, 1, 0, 0, 0, 0, ZoneOffset.UTC), "ZonedDateTime (UTC) → BigInteger", expected), // OffsetDateTime with UTC offset
        Arguments.of(OffsetDateTime.of(2021, 1, 1, 0, 0, 0, 0, ZoneOffset.UTC), "OffsetDateTime (UTC) → BigInteger", expected), // java.sql.Timestamp
        Arguments.of(new Timestamp(epochMillis), "Timestamp → BigInteger", expected), // Null input should produce null result
        Arguments.of(null, "null input → null result", null));
    }

    /**
     * Supplies inputs that should trigger a {@link ConversionException}.
     */
    private static Stream<Arguments> conversionExceptionProvider() {
        return Stream.of(// Unsupported Boolean type
        Arguments.of(Boolean.TRUE, "Boolean input should cause ConversionException"), // Unsupported collection type (List)
        Arguments.of(Arrays.asList(1, 2, 3), "List input should cause ConversionException"), // Numeric string with non‑digit characters
        Arguments.of("1609459abc000", "Malformed numeric String should cause ConversionException"), // Invalid ISO‑8601 date (Feb 30 does not exist)
        Arguments.of("2021-02-30T00:00:00Z", "Invalid ISO‑8601 date should cause ConversionException"), // Whitespace‑only string
        Arguments.of("   ", "Whitespace‑only String should cause ConversionException"), // Empty string
        Arguments.of("", "Empty String should cause ConversionException"));
    }

    @Test
    void toBigInteger_givenInstant_returnsSameBigInteger() {
        Instant now = Instant.now();
        BigInteger actual = LocalDateTimeConversions.toBigInteger(now, converter);
        BigInteger expected = InstantConversions.toBigInteger(now, converter);
        assertEquals(expected, actual, "BigInteger conversion of an Instant should be delegated correctly");
    }

    @Test
    void toBigInteger_givenDate_returnsBigIntegerOfInstant() {
        // current moment
        Date date = new Date();
        Instant instant = date.toInstant();
        BigInteger actual = LocalDateTimeConversions.toBigInteger(date, converter);
        BigInteger expected = InstantConversions.toBigInteger(instant, converter);
        assertEquals(expected, actual, "Date should be converted to Instant first and then to BigInteger");
    }

    @Test
    void toBigInteger_givenLocalDateTime_returnsBigIntegerOfInstant() {
        LocalDateTime ldt = LocalDateTime.of(2023, Month.MAY, 10, 12, 30, 45, 123_456_789);
        ZoneOffset offset = ZoneOffset.UTC;
        Instant instant = ldt.toInstant(offset);
        BigInteger actual = LocalDateTimeConversions.toBigInteger(ldt, converter);
        BigInteger expected = InstantConversions.toBigInteger(instant, converter);
        assertEquals(expected, actual, "LocalDateTime should be converted using the supplied ZoneOffset (UTC) and then to BigInteger");
    }

    @Test
    void toBigInteger_givenNull_returnsNull() {
        BigInteger actual = LocalDateTimeConversions.toBigInteger(null, converter);
        assertNull(actual, "Converting a null source should result in null");
    }

    /**
     * Parameterised test that checks successful conversion of supported source types
     * to the expected {@link BigInteger} representing epoch‑milliseconds.
     */
    @ParameterizedTest(name = "{index}: {2}")
    @MethodSource("validConversionProvider")
    void toBigInteger_validInputs(Object from, String description, BigInteger expected) {
        BigInteger actual = LocalDateTimeConversions.toBigInteger(from, converter);
        assertEquals(expected, actual, description);
    }

    /**
     * Parameterised test that verifies unsupported or malformed inputs result in a {@link ConversionException}.
     */
//     @ParameterizedTest(name = "{index}: {2}")
//     @MethodSource("conversionExceptionProvider")
//     void toBigInteger_unsupportedInputs(Object from, String description) {
//         assertThrows(ConversionException.class, () -> LocalDateTimeConversions.toBigInteger(from, converter), description);
//     }

    @Test
    void toBigInteger_nullConverter_throwsNullPointerException() {
        Date date = new Date(1_609_459_200_000L);
        assertThrows(NullPointerException.class, () -> LocalDateTimeConversions.toBigInteger(date, null), "Providing a null Converter should result in NullPointerException");
    }
}