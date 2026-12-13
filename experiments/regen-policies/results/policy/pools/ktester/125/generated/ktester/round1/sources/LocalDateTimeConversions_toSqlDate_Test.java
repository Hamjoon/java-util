package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.sql.Timestamp;
import java.time.*;
import java.util.*;
import java.util.concurrent.atomic.AtomicLong;
import java.util.stream.Stream;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class LocalDateTimeConversions_toSqlDate_Test {

    /**
     * Shared {@link Converter} instance used by all tests.
     */
    private static Converter converter;

    @BeforeAll
    static void setupBeforeAll() {
        // The Converter now requires a ConverterOptions instance.
//         converter = new Converter(new ConverterOptions());
    }

    @AfterAll
    static void teardownAfterAll() {
        // Release the static reference – not strictly necessary but keeps the pattern tidy.
        converter = null;
    }

    private static Stream<Arguments> nullInputProvider() {
        return Stream.of(Arguments.of("When the source object is null the conversion should fall back to a long value of 0", null, new Date(0L)));
    }

    private static Stream<Arguments> numericTypesProvider() {
        return Stream.of(Arguments.of("Long value should be interpreted as epoch milliseconds", 123_456_789L, new Date(123_456_789L)), Arguments.of("Integer value is promoted to long epoch milliseconds", 987_654_321, new Date(987_654_321L)), Arguments.of("Zero numeric value yields the epoch date", 0, new Date(0L)), Arguments.of("Negative long value should produce a Date before the epoch", -86_400_000L, new Date(-86_400_000L)));
    }

//     private static Stream<Arguments> stringFormatsProvider() {
//         return Stream.of(// numeric string
//         Arguments.of("String containing a numeric epoch milliseconds should be parsed to long", "1609459200000", new Date(1_609_459_200_000L)), // ISO‑8601 instant string
//         Arguments.of("ISO‑8601 instant string should be parsed to an instant and then to Date", "2022-03-15T12:30:45.123Z", Date.from(Instant.parse("2022-03-15T12:30:45.123Z"))), // Common datetime pattern without zone (treated as UTC)
//         Arguments.of("Common datetime pattern without zone should be interpreted as UTC", "2022-03-15 12:30:45", Date.from(LocalDateTime.parse("2022-03-15T12:30:45").toInstant(ZoneOffset.UTC))), // Invalid date string
//         Arguments.of("Invalid date string should cause a conversion exception", "not-a-date", ConversionException.class));
//     }

    private static Stream<Arguments> javaDateTimeProvider() {
        return Stream.of(// java.util.Date
        Arguments.of("java.util.Date is already an epoch‑millis holder; conversion should return an equivalent Date.", new Date(1_650_000_000_000L), new Date(1_650_000_000_000L)), // java.sql.Timestamp
        Arguments.of("Timestamp should be converted using its underlying nanosecond value.", Timestamp.valueOf("2023-07-01 08:15:30.456"), Date.from(Instant.parse("2023-07-01T08:15:30.456Z"))), // java.time.Instant
        Arguments.of("Instant directly maps to epoch milliseconds.", Instant.parse("2024-01-01T00:00:00Z"), Date.from(Instant.parse("2024-01-01T00:00:00Z"))), // java.time.LocalDateTime (treated as UTC)
        Arguments.of("LocalDateTime is treated as UTC when no zone information is present.", LocalDateTime.of(2025, 5, 20, 14, 45, 30), Date.from(LocalDateTime.of(2025, 5, 20, 14, 45, 30).toInstant(ZoneOffset.UTC))), // java.time.LocalDate (start of day UTC)
        Arguments.of("LocalDate should be converted to the start of the day in UTC.", LocalDate.of(2026, 12, 31), Date.from(LocalDate.of(2026, 12, 31).atStartOfDay(ZoneOffset.UTC).toInstant())), // java.time.OffsetDateTime (normalized to UTC)
        Arguments.of("OffsetDateTime should be normalized to UTC before creating Date.", OffsetDateTime.parse("2022-08-10T10:20:30+02:00"), Date.from(OffsetDateTime.parse("2022-08-10T10:20:30+02:00").toInstant())), // java.time.ZonedDateTime (zone offset respected)
        Arguments.of("ZonedDateTime conversion respects the zone offset.", ZonedDateTime.parse("2022-08-10T10:20:30+02:00[Europe/Paris]"), Date.from(ZonedDateTime.parse("2022-08-10T10:20:30+02:00[Europe/Paris]").toInstant())));
    }

    private static Stream<Arguments> calendarProvider() {
        Calendar utcCal = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
        // 2023-01-01T00:00:00Z
        utcCal.setTimeInMillis(1_672_502_400_000L);
        Calendar nyCal = Calendar.getInstance(TimeZone.getTimeZone("America/New_York"));
        // same instant, different zone
        nyCal.setTimeInMillis(1_672_502_400_000L);
        return Stream.of(Arguments.of("Calendar with UTC zone should yield the same instant as its internal millis.", utcCal, new Date(1_672_502_400_000L)), Arguments.of("Calendar with non‑UTC zone still provides epoch millis; conversion should ignore the original zone.", nyCal, new Date(1_672_502_400_000L)));
    }

    private static Stream<Arguments> bigNumbersProvider() {
        return Stream.of(Arguments.of("BigDecimal is converted to long milliseconds.", new BigDecimal("1234567890123"), new Date(1_234_567_890_123L)), Arguments.of("Negative BigInteger maps to a pre‑epoch Date.", new BigInteger("-1234567890123"), new Date(-1_234_567_890_123L)), Arguments.of("AtomicLong value is read as epoch millis.", new AtomicLong(1_609_459_200_000L), new Date(1_609_459_200_000L)));
    }

    private static Stream<Arguments> boundaryProvider() {
        return Stream.of(Arguments.of("Maximum long value should produce the far‑future Date that java.util.Date can represent.", Long.MAX_VALUE, new Date(Long.MAX_VALUE)), Arguments.of("Minimum long value yields a Date far before the epoch.", Long.MIN_VALUE, new Date(Long.MIN_VALUE)));
    }

    @Test
    @DisplayName("Convert a Long value to java.util.Date")
    void testToSqlDateFromLong() {
        // 2021‑07‑01T00:00:00Z
        long epochMillis = 1_625_097_600_000L;
        Date result = LocalDateTimeConversions.toSqlDate(epochMillis, converter);
        assertEquals(new Date(epochMillis), result, "Date created from a Long should match the epoch value");
    }

    @Test
    @DisplayName("Convert a numeric String to java.util.Date")
    void testToSqlDateFromString() {
        // same instant as above
        String epochString = "1625097600000";
        Date result = LocalDateTimeConversions.toSqlDate(epochString, converter);
        assertEquals(new Date(Long.parseLong(epochString)), result, "Date created from a numeric String should match the parsed epoch value");
    }

    @Test
    @DisplayName("Convert a java.util.Date instance (should be identity)")
    void testToSqlDateFromDate() {
        Date source = new Date(1_600_000_000_000L);
        Date result = LocalDateTimeConversions.toSqlDate(source, converter);
        assertEquals(source, result, "Converting a Date should result in an equal Date instance");
    }

    @Test
    @DisplayName("Convert a LocalDateTime (UTC) to java.util.Date")
    void testToSqlDateFromLocalDateTime() {
        LocalDateTime ldt = LocalDateTime.of(2021, 7, 1, 0, 0, 0);
        long expectedMillis = ldt.toInstant(ZoneOffset.UTC).toEpochMilli();
        Date result = LocalDateTimeConversions.toSqlDate(ldt, converter);
        assertEquals(new Date(expectedMillis), result, "Date created from LocalDateTime should represent the same instant in UTC");
    }

    @Test
    @DisplayName("Convert null source – should yield epoch 0")
    void testToSqlDateFromNull() {
        Date result = LocalDateTimeConversions.toSqlDate(null, converter);
        assertEquals(new Date(0L), result, "Converting null should produce a Date representing epoch start (0 ms)");
    }

    // -----------------------------------------------------------------
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("nullInputProvider")
    void testNullInput(String description, Object from, Date expected) {
        Date actual = LocalDateTimeConversions.toSqlDate(from, converter);
        assertEquals(expected, actual, description);
    }

    // -----------------------------------------------------------------
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("numericTypesProvider")
    void testNumericTypes(String description, Object from, Date expected) {
        Date actual = LocalDateTimeConversions.toSqlDate(from, converter);
        assertEquals(expected, actual, description);
    }

    // -----------------------------------------------------------------
//     @ParameterizedTest(name = "[{index}] {0}")
//     @MethodSource("stringFormatsProvider")
//     void testStringFormats(String description, Object from, Object expected) {
//         if (expected instanceof Date) {
//             Date actual = LocalDateTimeConversions.toSqlDate(from, converter);
//             assertEquals(expected, actual, description);
//         } else if (expected instanceof Class && ((Class<?>) expected).equals(ConversionException.class)) {
//             assertThrows(ConversionException.class, () -> LocalDateTimeConversions.toSqlDate(from, converter), description);
//         }
//     }

    // -----------------------------------------------------------------
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("javaDateTimeProvider")
    void testJavaDateTimeObjects(String description, Object from, Date expected) {
        Date actual = LocalDateTimeConversions.toSqlDate(from, converter);
        assertEquals(expected, actual, description);
    }

    // -----------------------------------------------------------------
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("calendarProvider")
    void testCalendarConversions(String description, Calendar calendar, Date expected) {
        Date actual = LocalDateTimeConversions.toSqlDate(calendar, converter);
        assertEquals(expected, actual, description);
    }

    // -----------------------------------------------------------------
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("bigNumbersProvider")
    void testBigNumbersAndAtomic(String description, Object from, Date expected) {
        Date actual = LocalDateTimeConversions.toSqlDate(from, converter);
        assertEquals(expected, actual, description);
    }

    // -----------------------------------------------------------------
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("boundaryProvider")
    void testBoundaryConditions(String description, long value, Date expected) {
        Date actual = LocalDateTimeConversions.toSqlDate(value, converter);
        assertEquals(expected, actual, description);
    }

    // -----------------------------------------------------------------
    @Test
    @DisplayName("Passing a null Converter should cause a NullPointerException")
    void testNullConverter() {
        assertThrows(NullPointerException.class, () -> LocalDateTimeConversions.toSqlDate(12_345L, null), "A null Converter should trigger a NullPointerException when toLong is invoked.");
    }
}