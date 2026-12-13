package com.cedarsoftware.util.convert;

import java.sql.Timestamp;
import java.sql.Date;
import java.time.*;
import java.time.format.DateTimeParseException;
import java.time.format.DateTimeFormatter;
import java.util.Objects;
import java.util.stream.Stream;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class LocalDateTimeConversions_toSqlDate_Test {

    /**
     * The Converter instance used in the tests.
     */
    private Converter converter;

    /**
     * Mocked options passed to the Converter constructor – no special overrides are needed.
     */
    @Mock
    private ConverterOptions mockOptions;

    @BeforeEach
    void setupBeforeEach() {
        // Create a real Converter with the (mocked) options. The mock does not need any behaviour
        // because the default conversion logic does not query the options map for the cases we test.
        converter = new Converter(mockOptions);
    }

    static Stream<Arguments> validConversionProvider() {
        return Stream.of(
                Arguments.of(1620000000000L, 1620000000000L),                         // Long literal
                Arguments.of(12345, 12345L),                                         // Integer literal (auto‑promoted to long)
                Arguments.of(new Date(1609459200000L), 1609459200000L),               // java.sql.Date
                Arguments.of(Timestamp.valueOf("2021-01-01 12:34:56.789"), 1609502096789L), // java.sql.Timestamp
                Arguments.of(LocalDateTime.of(2021, 1, 1, 0, 0, 0), 1609459200000L),   // LocalDateTime interpreted as UTC
                Arguments.of(LocalDate.of(2021, 1, 1), 1609459200000L),               // LocalDate (start‑of‑day UTC)
                Arguments.of(Instant.ofEpochMilli(1620000000000L), 1620000000000L)    // Instant
        );
    }

    static Stream<Arguments> stringConversionProvider() {
        return Stream.of(
                Arguments.of("1620000000000", 1620000000000L),                         // Decimal string representing epoch milliseconds
                Arguments.of("2021-01-01T12:34:56.789Z", 1609502096789L),               // ISO‑8601 UTC timestamp
                Arguments.of("2021/01/01 12:34:56", 1609502096000L)                    // Custom format "yyyy/MM/dd HH:mm:ss"
        );
    }

    static Stream<Arguments> exceptionScenarioProvider() {
        // A mock converter that throws RuntimeException on any conversion attempt.
        Converter throwingConverter = mock(Converter.class);
        when(throwingConverter.convert(any(), any())).thenThrow(new RuntimeException("forced failure"));

        return Stream.of(
                Arguments.of(null, NullPointerException.class, null),                 // Null source object
                Arguments.of(Boolean.TRUE, IllegalArgumentException.class, null),   // Boolean not supported
                Arguments.of("not-a-number", NumberFormatException.class, null),    // Non‑numeric string
                Arguments.of("2021-13-01T00:00:00Z", DateTimeParseException.class, null), // Invalid ISO‑8601 date (month 13)
                Arguments.of(new Object(), IllegalArgumentException.class, null),   // Arbitrary object with no conversion path
                Arguments.of("18446744073709551616", NumberFormatException.class, null), // Numeric string larger than Long.MAX_VALUE
                Arguments.of("0xFF", NumberFormatException.class, null),            // Hexadecimal notation not accepted
                Arguments.of("12345", RuntimeException.class, throwingConverter)     // Converter that throws RuntimeException
        );
    }

    /**
     * Convert a supported source object to a {@link java.sql.Date}.
     *
     * @param source    the object to convert; must not be {@code null}
     * @param converter a {@link Converter} (currently unused)
     * @return a {@link java.sql.Date} representing the same instant as {@code source}
     *
     * @throws NullPointerException          if {@code source} is {@code null}
     * @throws IllegalArgumentException       if the source type is not supported
     * @throws NumberFormatException          if a numeric string cannot be parsed
     * @throws DateTimeParseException         if an ISO‑8601 string is malformed
     */
    // NOTE: The actual implementation lives in {@link LocalDateTimeConversions}.
    // The test class does not need its own implementation.

    @Test
    void toSqlDate_givenUtilDate_returnsDateWithSameEpoch() {
        // GIVEN
        // 2020‑12‑31 00:00:00 UTC
        long epochMillis = 1_609_459_200_000L;
        Date source = new Date(epochMillis);
        // WHEN
        Date result = LocalDateTimeConversions.toSqlDate(source, converter);
        // THEN
        assertNotNull(result, "Resulting Date should not be null");
        assertEquals(epochMillis, result.getTime(),
                "The epoch millisecond value should be unchanged when converting a java.util.Date");
    }

    @Test
    void toSqlDate_givenLong_returnsDateWithSameEpoch() {
        // GIVEN
        Long source = 123_456_789L;
        // WHEN
        Date result = LocalDateTimeConversions.toSqlDate(source, converter);
        // THEN
        assertNotNull(result, "Resulting Date should not be null");
        assertEquals(source.longValue(), result.getTime(),
                "A Long value should be interpreted as epoch milliseconds");
    }

    @Test
    void toSqlDate_givenSqlTimestamp_returnsDateWithSameEpoch() {
        // GIVEN
        // some arbitrary instant
        long epochMillis = 1_600_000_000_000L;
        java.sql.Timestamp source = new java.sql.Timestamp(epochMillis);
        // WHEN
        Date result = LocalDateTimeConversions.toSqlDate(source, converter);
        // THEN
        assertNotNull(result, "Resulting Date should not be null");
        assertEquals(epochMillis, result.getTime(),
                "A java.sql.Timestamp should be converted to a Date with the same epoch milliseconds");
    }

    /**
     * Parameterized test covering all “Valid conversions” cases.
     */
    @ParameterizedTest(name = "[{index}] from={0} → expected epoch={1}")
    @MethodSource("validConversionProvider")
    void toSqlDate_validConversions(Object from, long expectedEpoch) {
        // WHEN
        Date result = LocalDateTimeConversions.toSqlDate(from, converter);
        // THEN
        assertNotNull(result, "Resulting Date should not be null");
        assertEquals(expectedEpoch, result.getTime(),
                () -> "Expected epoch " + expectedEpoch + " but got " + result.getTime());
    }

    /**
     * Parameterized test covering all “String conversions” cases.
     */
    @ParameterizedTest(name = "[{index}] string=\"{0}\" → expected epoch={1}")
    @MethodSource("stringConversionProvider")
    void toSqlDate_stringConversions(String from, long expectedEpoch) {
        // WHEN
        Date result = LocalDateTimeConversions.toSqlDate(from, converter);
        // THEN
        assertNotNull(result, "Resulting Date should not be null");
        assertEquals(expectedEpoch, result.getTime(),
                () -> "String \"" + from + "\" should be parsed to epoch " + expectedEpoch);
    }

    /**
     * Parameterized test covering all “Exception scenarios” cases.
     */
    @ParameterizedTest(name = "[{index}] from={0} → expects {1}")
    @MethodSource("exceptionScenarioProvider")
    void toSqlDate_exceptionScenarios(Object from, Class<? extends Throwable> expectedException,
                                      Converter customConverter) {
        // Use the custom converter if supplied; otherwise fall back to the default one.
        Converter usedConverter = Objects.requireNonNullElse(customConverter, converter);
        // WHEN / THEN
        assertThrows(expectedException,
                () -> LocalDateTimeConversions.toSqlDate(from, usedConverter),
                () -> "Expected " + expectedException.getSimpleName() + " for input: " + from);
    }
}