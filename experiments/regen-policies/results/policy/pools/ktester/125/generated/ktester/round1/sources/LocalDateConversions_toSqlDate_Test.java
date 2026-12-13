package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.sql.Timestamp;
import java.time.*;
import java.util.*;
import java.util.concurrent.atomic.AtomicLong;
import java.util.stream.Stream;
import static org.mockito.Mockito.*;
import static org.junit.jupiter.params.provider.Arguments.arguments;

@ExtendWith(MockitoExtension.class)
class LocalDateConversions_toSqlDate_Test {

    /**
     * Shared {@link Converter} used for all test cases.
     */
    private static Converter converter;

    /**
     * Shared {@link Converter} used for the majority of test cases.
     */
    private static Converter sharedConverter;

    /**
     * Set up shared resources once before any tests run.
     */
    @BeforeAll
    static void setupBeforeAll() {
        // The Converter class requires a ConverterOptions instance.
        // An empty/default options object is sufficient for these tests.
//         converter = new Converter(new ConverterOptions());
        // Use the same instance for the parameterised tests.
        sharedConverter = converter;
    }

    /**
     * Clean up shared resources after all tests have finished.
     */
    @AfterAll
    static void teardownAfterAll() {
        sharedConverter = null;
    }

    /**
     * Provides a variety of source objects that {@code toLong} can convert.
     */
    private static Stream<Arguments> validConversionsProvider() {
        return Stream.of(// Long
        arguments(123L, 123L), // BigInteger
        arguments(new BigInteger("456"), 456L), // numeric String (no whitespace)
        arguments("789", 789L), // numeric String with surrounding whitespace
        arguments("   42   ", 42L), // LocalDate (midnight UTC)
        arguments(LocalDate.of(1970, 1, 2), LocalDate.of(1970, 1, 2).atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli()), // LocalDateTime (treated as UTC)
        arguments(LocalDateTime.of(1970, 1, 1, 0, 0, 1), LocalDateTime.of(1970, 1, 1, 0, 0, 1).atZone(ZoneOffset.UTC).toInstant().toEpochMilli()), // Instant
        arguments(Instant.ofEpochMilli(5555L), 5555L), // Calendar (UTC)
        arguments(createCalendar(ZoneOffset.UTC, 9999L), 9999L), // java.util.Date
        arguments(new Date(12345L), 12345L), // java.sql.Timestamp
        arguments(new Timestamp(67890L), 67890L), // ZonedDateTime (UTC)
        arguments(ZonedDateTime.of(1970, 1, 1, 0, 0, 2, 0, ZoneId.of("UTC")), 2000L), // OffsetDateTime (UTC)
        arguments(OffsetDateTime.of(1970, 1, 1, 0, 0, 3, 0, ZoneOffset.UTC), 3000L), // BigDecimal (fractional part is truncated by longValueExact)
        arguments(new BigDecimal("9876.543"), 9876L), // AtomicLong
        arguments(new AtomicLong(5555L), 5555L), // java.sql.Date (subclass of java.util.Date)
        arguments(new java.sql.Date(7777L), 7777L));
    }

    /**
     * Provides source objects that are not supported by {@code toLong}.
     */
    private static Stream<Arguments> unsupportedSourcesProvider() {
        return Stream.of(arguments(LocalTime.of(12, 34, 56), IllegalArgumentException.class), arguments(OffsetTime.of(12, 34, 56, 0, ZoneOffset.UTC), IllegalArgumentException.class), arguments(Map.of("key", "value"), IllegalArgumentException.class));
    }

    /**
     * Provides source objects that cause parsing/overflow errors.
     */
    private static Stream<Arguments> parsingErrorProvider() {
        return Stream.of(// non‑numeric string
        arguments("not-a-number", NumberFormatException.class), // numeric string overflow
        arguments("9223372036854775808", NumberFormatException.class), // BigInteger overflow
        arguments(new BigInteger("9223372036854775808"), ArithmeticException.class));
    }

    /**
     * Provides Calendar and Zoned/OffsetDateTime objects with non‑UTC zones.
     */
    private static Stream<Arguments> timezoneEdgeProvider() {
        // Calendar in America/New_York with explicit epoch millis
        Calendar nyCal = Calendar.getInstance(TimeZone.getTimeZone("America/New_York"));
        // 2021‑01‑01T00:00:00Z
        nyCal.setTimeInMillis(1609459200000L);
        // ZonedDateTime 2021‑12‑31T23:00:00‑05:00 (America/New_York)
        ZonedDateTime zdt = ZonedDateTime.of(2021, 12, 31, 23, 0, 0, 0, ZoneId.of("America/New_York"));
        // Expected UTC instant: 2022‑01‑01T04:00:00Z → 1641015600000 ms
        long expectedUtc = 1641015600000L;
        // OffsetDateTime with -05:00 offset, same instant as above
        OffsetDateTime odt = OffsetDateTime.of(2021, 12, 31, 23, 0, 0, 0, ZoneOffset.ofHours(-5));
        return Stream.of(arguments(nyCal, 1609459200000L), arguments(zdt, expectedUtc), arguments(odt, expectedUtc));
    }

    /**
     * Provides negative and far‑future dates.
     */
    private static Stream<Arguments> negativeAndLargeProvider() {
        return Stream.of(// Date before epoch
        arguments(new Date(-86_400_000L), -86_400_000L), // Instant before epoch
        arguments(Instant.ofEpochMilli(-12_345L), -12_345L), // Far‑future LocalDate (year 3000)
        arguments(LocalDate.of(3000, 1, 1), LocalDate.of(3000, 1, 1).atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli()));
    }

    /**
     * Helper to create a {@link Calendar} in a given zone with a specific epoch millis.
     */
    private static Calendar createCalendar(ZoneOffset offset, long epochMillis) {
        Calendar cal = Calendar.getInstance(TimeZone.getTimeZone(offset));
        cal.setTimeInMillis(epochMillis);
        return cal;
    }

    /**
     * Verify conversion from a {@link Long} value (milliseconds since epoch).
     */
    @Test
    void toSqlDate_fromLong_returnsCorrectDate() {
        // given
        // 2022‑01‑01T00:00:00Z
        Long millis = 1_640_995_200_000L;
        java.util.Date expected = new java.util.Date(millis);
        // when
        java.sql.Date actual = LocalDateConversions.toSqlDate(millis, converter);
        // then
        assertEquals(expected, actual, "Date created from Long milliseconds should match expected value");
    }

    /**
     * Verify conversion from a numeric {@link String}.
     */
    @Test
    void toSqlDate_fromString_returnsCorrectDate() {
        // given
        // same instant as above
        String millisString = "1640995200000";
        java.util.Date expected = new java.util.Date(1_640_995_200_000L);
        // when
        java.sql.Date actual = LocalDateConversions.toSqlDate(millisString, converter);
        // then
        assertEquals(expected, actual, "Date created from numeric String should match expected value");
    }

    /**
     * Verify conversion from an existing {@link java.util.Date} instance.
     */
    @Test
    void toSqlDate_fromDate_returnsSameInstant() {
        // given
        java.util.Date source = new java.util.Date(1_640_995_200_000L);
        java.util.Date expected = new java.util.Date(source.getTime());
        // when
        java.sql.Date actual = LocalDateConversions.toSqlDate(source, converter);
        // then
        assertEquals(expected, actual, "Date created from another Date should have the same epoch milliseconds");
    }

    /**
     * Verify that a {@code null} source yields a Date representing epoch (0 ms).
     */
    @Test
    void toSqlDate_fromNull_returnsEpochDate() {
        // given
        Object source = null;
        // Converter returns 0 for null numeric conversion
        java.util.Date expected = new java.util.Date(0L);
        // when
        java.sql.Date actual = LocalDateConversions.toSqlDate(source, converter);
        // then
        assertEquals(expected, actual, "Null source should be converted to epoch Date (0 ms)");
    }

    /**
     * Verify conversion from a {@link java.time.LocalDate} (midnight UTC).
     */
    @Test
    void toSqlDate_fromLocalDate_returnsMidnightUtcDate() {
        // given
        java.time.LocalDate localDate = java.time.LocalDate.of(2022, 1, 1);
        // LocalDate is interpreted as start of day at UTC by the Converter’s toLong logic.
        long expectedMillis = localDate.atStartOfDay(java.time.ZoneOffset.UTC).toInstant().toEpochMilli();
        java.util.Date expected = new java.util.Date(expectedMillis);
        // when
        java.sql.Date actual = LocalDateConversions.toSqlDate(localDate, converter);
        // then
        assertEquals(expected, actual, "LocalDate should be converted to Date at UTC midnight");
    }

    @ParameterizedTest(name = "[{index}] from {0} → expected epoch {1}")
    @MethodSource("validConversionsProvider")
    void toSqlDate_validConversions(Object source, long expectedMillis) {
        java.sql.Date actual = LocalDateConversions.toSqlDate(source, sharedConverter);
        assertEquals(expectedMillis, actual.getTime(), () -> "Conversion of " + source + " should yield epoch millis " + expectedMillis);
    }

    @ParameterizedTest(name = "[{index}] unsupported source {0} throws {1}")
    @MethodSource("unsupportedSourcesProvider")
    void toSqlDate_unsupportedSources(Object source, Class<? extends Throwable> expectedException) {
        assertThrows(expectedException, () -> LocalDateConversions.toSqlDate(source, sharedConverter), () -> "Expected " + expectedException.getSimpleName() + " for source: " + source);
    }

    @ParameterizedTest(name = "[{index}] source {0} throws {1}")
    @MethodSource("parsingErrorProvider")
    void toSqlDate_parsingErrors(Object source, Class<? extends Throwable> expectedException) {
        assertThrows(expectedException, () -> LocalDateConversions.toSqlDate(source, sharedConverter), () -> "Expected " + expectedException.getSimpleName() + " for source: " + source);
    }

    @ParameterizedTest(name = "[{index}] source {0} → expected epoch {1}")
    @MethodSource("timezoneEdgeProvider")
    void toSqlDate_timezoneEdgeCases(Object source, long expectedMillis) {
        java.sql.Date actual = LocalDateConversions.toSqlDate(source, sharedConverter);
        assertEquals(expectedMillis, actual.getTime(), () -> "Timezone conversion of " + source + " should yield " + expectedMillis);
    }

    @ParameterizedTest(name = "[{index}] source {0} → expected epoch {1}")
    @MethodSource("negativeAndLargeProvider")
    void toSqlDate_negativeAndLargeValues(Object source, long expectedMillis) {
        java.sql.Date actual = LocalDateConversions.toSqlDate(source, sharedConverter);
        assertEquals(expectedMillis, actual.getTime(), () -> "Conversion of " + source + " should yield " + expectedMillis);
    }

    /**
     * Mock that pretends to convert any input to the fixed long value 12 345.
     */
    @Test
    void toSqlDate_customConverterReturnsFixedValue() {
        // Arrange – a mock Converter that returns 12 345L for any conversion request.
        Converter custom = mock(Converter.class);
        // The real Converter uses `convert(Object, Class<T>)` for type‑specific conversion.
        when(custom.convert(any(), eq(Long.class))).thenReturn(12_345L);
        // Act
        java.sql.Date actual = LocalDateConversions.toSqlDate("anyObject", custom);
        // Assert
        assertEquals(12_345L, actual.getTime(), "Custom converter should force the epoch millis to 12 345");
    }

    /**
     * Mock that maps a null source to 0 instead of throwing NPE.
     */
    @Test
    void toSqlDate_customConverterHandlesNullGracefully() {
        Converter custom = mock(Converter.class);
        when(custom.convert(isNull(), eq(Long.class))).thenReturn(0L);
        java.sql.Date actual = LocalDateConversions.toSqlDate(null, custom);
        assertEquals(0L, actual.getTime(), "Custom converter should map null to epoch start (0 ms)");
    }

    /**
     * Passing a {@code null} source with a {@code null} converter should raise NPE.
     */
    @Test
    void toSqlDate_nullSourceAndNullConverter_throwsNPE() {
        assertThrows(NullPointerException.class, () -> LocalDateConversions.toSqlDate(null, null), "Both arguments null should cause NullPointerException");
    }
}