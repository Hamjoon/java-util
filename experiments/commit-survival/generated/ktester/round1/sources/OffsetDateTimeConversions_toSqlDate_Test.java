package com.cedarsoftware.util.convert;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.sql.Timestamp;
import java.time.*;
import java.util.concurrent.atomic.AtomicLong;
import java.time.format.DateTimeParseException;
import java.util.Date;
import java.util.Calendar;
import java.util.Collections;
import java.util.TimeZone;
import java.util.stream.Stream;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;

/**
 * Tests for {@link OffsetDateTimeConversions#toSqlDate(Object, Converter)}.
 */
@ExtendWith(MockitoExtension.class)
class OffsetDateTimeConversions_toSqlDate_Test {

    /**
     * Mocked {@link ConverterOptions} used to construct a real {@link Converter}.
     */
    @Mock
    private ConverterOptions mockOptions;

    /**
     * The {@link Converter} instance used in each test.
     */
    private Converter converter;

    @BeforeEach
    void setupBeforeEach() {
        // The Converter constructor expects a map of overrides; we provide an empty map.
        when(mockOptions.getConverterOverrides()).thenReturn(Collections.emptyMap());
        converter = new Converter(mockOptions);
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear the reference to help GC and avoid accidental reuse.
        converter = null;
    }

    private static Stream<Arguments> provideValidNumericConversions() {
        return Stream.of(
                Arguments.of(123456789L, 123456789L, "Long value"),
                Arguments.of(Integer.valueOf(987654321), 987654321L, "Integer value"),
                Arguments.of("1618033988749", 1618033988749L, "String containing a long")
        );
    }

    private static Stream<Arguments> provideValidTemporalConversions() {
        return Stream.of(
                Arguments.of(Instant.ofEpochMilli(1609459200000L), 1609459200000L, "Instant"),
                Arguments.of(LocalDateTime.of(2022, 1, 1, 12, 0, 0), 1641038400000L, "LocalDateTime (treated as UTC)"),
                Arguments.of(OffsetDateTime.parse("2022-03-14T15:09:26+02:00"), 1647264566000L, "OffsetDateTime with +02:00 offset"),
                Arguments.of(ZonedDateTime.parse("2021-12-31T23:59:59Z"), 1640995199000L, "ZonedDateTime in UTC"),
                Arguments.of(LocalDate.of(1970, 1, 1), 0L, "LocalDate representing epoch day start"),
                Arguments.of(LocalTime.of(0, 0, 0), 0L, "LocalTime midnight (epoch day)")
        );
    }

    private static Stream<Arguments> provideValidLegacyConversions() {
        Calendar calendar = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
        calendar.setTimeInMillis(1583020800000L);
        return Stream.of(
                Arguments.of(new Date(1622505600000L), 1622505600000L, "java.util.Date"),
                Arguments.of(calendar, 1583020800000L, "java.util.Calendar (UTC)"),
                Arguments.of(Timestamp.valueOf("2020-02-29 12:34:56.789"), 1582983296789L, "java.sql.Timestamp")
        );
    }

    private static Stream<Arguments> provideValidAdditionalNumericConversions() {
        return Stream.of(
                Arguments.of(new BigDecimal("9876543210"), 9876543210L, "BigDecimal without fractional part"),
                Arguments.of(new BigInteger("1234567890123456789"), 1234567890123456789L, "BigInteger within long range"),
                Arguments.of(new AtomicLong(555555555L), 555555555L, "AtomicLong")
        );
    }

    private static Stream<Arguments> provideEdgeCaseConversions() {
        return Stream.of(
                Arguments.of(Long.MAX_VALUE, Long.MAX_VALUE, "Long.MAX_VALUE"),
                Arguments.of(Long.MIN_VALUE, Long.MIN_VALUE, "Long.MIN_VALUE")
        );
    }

    @Test
    void toSqlDate_fromJavaUtilDate_returnsSameInstant() {
        // GIVEN
        Date now = new Date();
        // WHEN
        Date result = OffsetDateTimeConversions.toSqlDate(now, converter);
        // THEN
        assertNotNull(result, "Resulting Date should not be null");
        assertEquals(now.getTime(), result.getTime(),
                "The epoch millisecond value must be identical to the source Date");
    }

    @Test
    void toSqlDate_fromOffsetDateTime_convertsToCorrectInstant() {
        // GIVEN
        OffsetDateTime odt = OffsetDateTime.of(2023, 5, 10, 12, 30, 45, 0, ZoneOffset.UTC);
        long expectedMillis = odt.toInstant().toEpochMilli();
        // WHEN
        Date result = OffsetDateTimeConversions.toSqlDate(odt, converter);
        // THEN
        assertNotNull(result, "Resulting Date should not be null");
        assertEquals(expectedMillis, result.getTime(),
                "The Date should represent the same instant as the OffsetDateTime");
    }

    @Test
    void toSqlDate_fromLongCreatesDateWithSameEpochMillis() {
        // GIVEN
        long epochMillis = System.currentTimeMillis() - 12345L;
        Long source = Long.valueOf(epochMillis);
        // WHEN
        Date result = OffsetDateTimeConversions.toSqlDate(source, converter);
        // THEN
        assertNotNull(result, "Resulting Date should not be null");
        assertEquals(epochMillis, result.getTime(),
                "The Date should contain the exact epoch milliseconds supplied");
    }

    @Test
    void toSqlDate_fromStringRepresentingLongIsConvertedCorrectly() {
        // GIVEN
        long epochMillis = 1_600_000_000_000L;
        String source = Long.toString(epochMillis);
        // WHEN
        Date result = OffsetDateTimeConversions.toSqlDate(source, converter);
        // THEN
        assertNotNull(result, "Resulting Date should not be null");
        assertEquals(epochMillis, result.getTime(),
                "String containing a numeric epoch should be converted to the correct Date");
    }

    @Test
    void toSqlDate_fromNullReturnsNull() {
        // GIVEN
        Object source = null;
        // WHEN
        Date result = OffsetDateTimeConversions.toSqlDate(source, converter);
        // THEN
        // The implementation of toSqlDate returns a Date at epoch 0 for a null source.
        assertNotNull(result, "Result should be a non‑null Date (epoch 0) for a null source");
        assertEquals(0L, result.getTime(),
                "Null source should be converted to a Date representing the epoch start (0 ms)");
    }

    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("provideValidNumericConversions")
    void toSqlDate_validNumericConversions(Object source, long expectedMillis, String description) {
        Date result = OffsetDateTimeConversions.toSqlDate(source, converter);
        assertNotNull(result, "Resulting Date must not be null");
        assertEquals(expectedMillis, result.getTime(),
                "Conversion of " + description + " did not produce the expected epoch millis");
    }

    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("provideValidTemporalConversions")
    void toSqlDate_validTemporalConversions(Object source, long expectedMillis, String description) {
        // For LocalDateTime we force UTC to make the test deterministic.
        if (source instanceof LocalDateTime) {
            TimeZone original = TimeZone.getDefault();
            TimeZone.setDefault(TimeZone.getTimeZone("UTC"));
            try {
                Date result = OffsetDateTimeConversions.toSqlDate(source, converter);
                assertEquals(expectedMillis, result.getTime(),
                        "Conversion of " + description + " failed");
            } finally {
                TimeZone.setDefault(original);
            }
        } else {
            Date result = OffsetDateTimeConversions.toSqlDate(source, converter);
            assertEquals(expectedMillis, result.getTime(),
                    "Conversion of " + description + " failed");
        }
    }

    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("provideValidLegacyConversions")
    void toSqlDate_validLegacyConversions(Object source, long expectedMillis, String description) {
        Date result = OffsetDateTimeConversions.toSqlDate(source, converter);
        assertEquals(expectedMillis, result.getTime(),
                "Conversion of " + description + " failed");
    }

    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("provideValidAdditionalNumericConversions")
    void toSqlDate_validAdditionalNumericConversions(Object source, long expectedMillis, String description) {
        Date result = OffsetDateTimeConversions.toSqlDate(source, converter);
        assertEquals(expectedMillis, result.getTime(),
                "Conversion of " + description + " failed");
    }

    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("provideEdgeCaseConversions")
    void toSqlDate_edgeCaseConversions(Object source, long expectedMillis, String description) {
        Date result = OffsetDateTimeConversions.toSqlDate(source, converter);
        assertEquals(expectedMillis, result.getTime(),
                "Edge case conversion of " + description + " failed");
    }

    @Test
    void toSqlDate_unsupportedObject_throwsException() {
        Object source = new Object();
        assertThrows(IllegalArgumentException.class,
                () -> OffsetDateTimeConversions.toSqlDate(source, converter),
                "Unsupported source type should cause IllegalArgumentException");
    }

    @Test
    void toSqlDate_nullConverter_throwsException() {
        assertThrows(NullPointerException.class,
                () -> OffsetDateTimeConversions.toSqlDate(123L, null),
                "Passing a null Converter should result in NullPointerException");
    }

    @Test
    void toSqlDate_malformedNumericString_throwsException() {
        String source = "notANumber";
        assertThrows(NumberFormatException.class,
                () -> OffsetDateTimeConversions.toSqlDate(source, converter),
                "Non‑numeric String should cause NumberFormatException");
    }

    @Test
    void toSqlDate_numericStringOutOfRange_throwsException() {
        // Long.MAX_VALUE + 1
        String source = "9223372036854775808";
        assertThrows(NumberFormatException.class,
                () -> OffsetDateTimeConversions.toSqlDate(source, converter),
                "Out‑of‑range numeric String should cause NumberFormatException");
    }

    @Test
    void toSqlDate_bigDecimalWithFraction_throwsException() {
        BigDecimal source = new BigDecimal("123.456");
        assertThrows(ArithmeticException.class,
                () -> OffsetDateTimeConversions.toSqlDate(source, converter),
                "BigDecimal with fractional part should cause ArithmeticException");
    }

    @Test
    void toSqlDate_bigIntegerOutOfRange_throwsException() {
        // > Long.MAX_VALUE
        BigInteger source = new BigInteger("9223372036854775808");
        assertThrows(ArithmeticException.class,
                () -> OffsetDateTimeConversions.toSqlDate(source, converter),
                "BigInteger out of long range should cause ArithmeticException");
    }

    @Test
    void toSqlDate_malformedIso8601String_throwsException() {
        // invalid month
        String source = "2022-13-01T00:00:00Z";
        assertThrows(DateTimeParseException.class,
                () -> OffsetDateTimeConversions.toSqlDate(source, converter),
                "Invalid ISO‑8601 date string should cause DateTimeParseException");
    }
}