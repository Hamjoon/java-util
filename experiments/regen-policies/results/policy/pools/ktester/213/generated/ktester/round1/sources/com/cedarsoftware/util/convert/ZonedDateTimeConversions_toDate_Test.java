package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import java.time.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.sql.Timestamp;
import java.util.*;
import java.util.concurrent.atomic.AtomicLong;
import java.util.stream.Stream;
import static com.cedarsoftware.util.convert.MapConversions.ZONED_DATE_TIME;
import java.time.temporal.ChronoUnit;

class ZonedDateTimeConversions_toDate_Test {

    /**
     * Converter used for all tests – created once for the whole test class.
     */
    private static Converter converter;

    @BeforeAll
    static void setupBeforeAll() {
        // The Converter class provides a no‑arg constructor that uses default options.
        // This avoids the need to instantiate the abstract ConverterOptions directly.
//         converter = new Converter();
    }

    @AfterAll
    static void teardownAfterAll() {
        // No external resources to clean up, but we null‑ify the reference for completeness.
        converter = null;
    }

    static Stream<Arguments> numericInputProvider() {
        return Stream.of(Arguments.of("Long value interpreted as epoch milliseconds should be wrapped in a Date unchanged.", 1_609_459_200_000L, 1_609_459_200_000L), Arguments.of("Integer value is treated as milliseconds; conversion should produce a Date with the same millisecond value.", 1_622_505_600, 1_622_505_600L));
    }

    static Stream<Arguments> stringInputProvider() {
        return Stream.of(Arguments.of("Numeric string should be parsed to a long and converted to the corresponding Date.", "1609459200000", 1_609_459_200_000L), Arguments.of("ISO‑8601 date‑time string should be parsed by the underlying conversion logic to epoch milliseconds.", "2021-01-01T00:00:00Z", 1_609_459_200_000L));
    }

    static Stream<Arguments> javaUtilDateProvider() {
        return Stream.of(Arguments.of("When a Date is supplied, toLong should return its getTime() value; the resulting Date must be equal to the original.", new Date(1_609_459_200_000L), 1_609_459_200_000L));
    }

    static Stream<Arguments> timestampProvider() {
        return Stream.of(Arguments.of("Timestamp should be converted via its underlying instant; the resulting Date must match the timestamp instant.", Timestamp.from(Instant.ofEpochMilli(1_609_459_200_000L)), 1_609_459_200_000L));
    }

    static Stream<Arguments> javaTimeTemporalProvider() {
        return Stream.of(Arguments.of("LocalDateTime is interpreted as UTC (or system default zone) and converted to epoch milliseconds.", LocalDateTime.of(2021, 1, 1, 0, 0), 1_609_459_200_000L), Arguments.of("ZonedDateTime with UTC zone should be converted to the exact same epoch milliseconds.", ZonedDateTime.of(2021, 1, 1, 0, 0, 0, 0, ZoneId.of("UTC")), 1_609_459_200_000L), Arguments.of("LocalDate is interpreted as start of day at UTC and converted to the corresponding epoch milliseconds.", LocalDate.of(2021, 1, 1), 1_609_459_200_000L), Arguments.of("LocalTime is interpreted on the epoch date (1970‑01‑01) at UTC, yielding the correct millisecond offset.", LocalTime.of(12, 34, 56), 45_296_000L), Arguments.of("OffsetDateTime with a negative offset is normalised to UTC before conversion.", OffsetDateTime.of(2021, 1, 1, 0, 0, 0, 0, ZoneOffset.ofHours(-5)), 1_609_477_200_000L), Arguments.of("YearMonth is treated as the first day of the month at start of day UTC.", YearMonth.of(2021, 1), 1_609_459_200_000L), Arguments.of("Year is interpreted as the first day of the year at start of day UTC.", Year.of(2021), 1_609_459_200_000L), Arguments.of("MonthDay without a year defaults to the epoch year (1970) and is converted accordingly.", MonthDay.of(2, 28), 4_415_040_000L));
    }

    static Stream<Arguments> nullAndUnsupportedProvider() {
        return Stream.of(Arguments.of("Passing a null source object should result in a NullPointerException from toLong.", null, NullPointerException.class), Arguments.of("An object of an unsupported type should cause the conversion logic to throw IllegalArgumentException.", new Object(), IllegalArgumentException.class));
    }

    static Stream<Arguments> legacyDateProvider() {
        Calendar utcCal = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
        utcCal.setTimeInMillis(1_609_459_200_000L);
        return Stream.of(Arguments.of("Calendar instance in UTC should be converted to a Date preserving its millisecond value.", utcCal, 1_609_459_200_000L), Arguments.of("java.sql.Date is a thin wrapper around epoch millis and should be converted unchanged.", new java.sql.Date(1_609_459_200_000L), 1_609_459_200_000L));
    }

    static Stream<Arguments> numericWrapperProvider() {
        return Stream.of(Arguments.of("AtomicLong value is extracted and used as epoch milliseconds.", new AtomicLong(1_609_459_200_000L), 1_609_459_200_000L), Arguments.of("BigDecimal containing a whole number is converted to long and then to Date.", new BigDecimal("1609459200000"), 1_609_459_200_000L), Arguments.of("BigInteger is converted to long epoch milliseconds.", new BigInteger("1609459200000"), 1_609_459_200_000L));
    }

    static Stream<Arguments> stringParsingEdgeProvider() {
        return Stream.of(Arguments.of("ISO‑8601 string with a positive offset is normalised to UTC before conversion.", "2021-01-01T00:00:00+02:00", 1_609_452_000_000L), Arguments.of("A date string not matching the default ISO format should cause a parsing failure.", "01/01/2021 00:00:00", IllegalArgumentException.class), Arguments.of("Empty string is not a valid date representation and should trigger an exception.", "", IllegalArgumentException.class), Arguments.of("Completely invalid string should result in an IllegalArgumentException.", "not-a-date", IllegalArgumentException.class));
    }

    static Stream<Arguments> boundaryEpochProvider() {
        return Stream.of(Arguments.of("Conversion must handle the minimum long value without overflow.", Long.MIN_VALUE, Long.MIN_VALUE), Arguments.of("Conversion must handle the maximum long value without overflow.", Long.MAX_VALUE, Long.MAX_VALUE));
    }

    static Stream<Arguments> numericOverflowProvider() {
        return Stream.of(Arguments.of("BigDecimal value larger than Long.MAX_VALUE cannot be converted to a long epoch millisecond value.", new BigDecimal("9223372036854775808"), IllegalArgumentException.class), Arguments.of("BigInteger value exceeding the range of long should trigger an IllegalArgumentException.", new BigInteger("9223372036854775808"), IllegalArgumentException.class), Arguments.of("String representing a numeric value outside the long range cannot be parsed to a valid epoch millisecond.", "9223372036854775808", IllegalArgumentException.class), Arguments.of("NaN is not a valid epoch millisecond value and should cause an IllegalArgumentException.", Double.NaN, IllegalArgumentException.class), Arguments.of("Infinite double values cannot be converted to a long epoch millisecond and must raise an IllegalArgumentException.", Double.POSITIVE_INFINITY, IllegalArgumentException.class));
    }

    @Test
    void toDate_fromDate_returnsSameInstant() {
        Date source = new Date(1_234_567_890L);
        Date result = ZonedDateTimeConversions.toDate(source, converter);
        assertNotNull(result);
        assertEquals(source.getTime(), result.getTime(), "Date created from a Date should preserve the epoch milliseconds");
    }

    @Test
    void toDate_fromLong_returnsDateWithSameMillis() {
        Long millis = 9_876_543_210L;
        Date result = ZonedDateTimeConversions.toDate(millis, converter);
        assertNotNull(result);
        assertEquals(millis.longValue(), result.getTime(), "Date created from a Long should have the same epoch milliseconds");
    }

    @Test
    void toDate_fromInstant_returnsEquivalentDate() {
        Instant instant = Instant.now().truncatedTo(ChronoUnit.MILLIS);
        Date result = ZonedDateTimeConversions.toDate(instant, converter);
        assertNotNull(result);
        assertEquals(instant.toEpochMilli(), result.getTime(), "Date created from an Instant should represent the same instant");
    }

    @Test
    void toDate_fromZonedDateTime_returnsEquivalentDate() {
        ZonedDateTime zdt = ZonedDateTime.ofInstant(Instant.now().truncatedTo(ChronoUnit.MILLIS), ZoneId.of("UTC"));
        Date result = ZonedDateTimeConversions.toDate(zdt, converter);
        assertNotNull(result);
        assertEquals(zdt.toInstant().toEpochMilli(), result.getTime(), "Date created from a ZonedDateTime should represent the same instant");
    }

    @Test
    void toDate_fromStringNumberParsesToLong() {
        // The default Converter can turn a numeric String into a long.
        String source = "1625097600000";
        Date result = ZonedDateTimeConversions.toDate(source, converter);
        assertNotNull(result);
        assertEquals(1_625_097_600_000L, result.getTime(), "String representing epoch millis should be converted to the correct Date");
    }

    @Test
    void toDate_fromNullReturnsEpochZero() {
        Date result = ZonedDateTimeConversions.toDate(null, converter);
        assertNotNull(result);
        assertEquals(0L, result.getTime(), "Null source should be treated as epoch 0 (Converter returns 0 for numeric conversion)");
    }

    // ---------- Numeric inputs ----------
    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("numericInputProvider")
    void toDate_numericInputs(String description, Object from, long expectedEpoch) {
        Date result = ZonedDateTimeConversions.toDate(from, converter);
        assertNotNull(result);
        assertEquals(expectedEpoch, result.getTime(), description);
    }

    // ---------- String inputs ----------
    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("stringInputProvider")
    void toDate_stringInputs(String description, Object from, long expectedEpoch) {
        Date result = ZonedDateTimeConversions.toDate(from, converter);
        assertNotNull(result);
        assertEquals(expectedEpoch, result.getTime(), description);
    }

    // ---------- java.util.Date inputs ----------
    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("javaUtilDateProvider")
    void toDate_javaUtilDateInputs(String description, Object from, long expectedEpoch) {
        Date result = ZonedDateTimeConversions.toDate(from, converter);
        assertNotNull(result);
        assertEquals(expectedEpoch, result.getTime(), description);
    }

    // ---------- java.sql.Timestamp inputs ----------
    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("timestampProvider")
    void toDate_timestampInputs(String description, Object from, long expectedEpoch) {
        Date result = ZonedDateTimeConversions.toDate(from, converter);
        assertNotNull(result);
        assertEquals(expectedEpoch, result.getTime(), description);
    }

    // ---------- java.time temporal inputs ----------
    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("javaTimeTemporalProvider")
    void toDate_javaTimeTemporalInputs(String description, Object from, long expectedEpoch) {
        Date result = ZonedDateTimeConversions.toDate(from, converter);
        assertNotNull(result);
        assertEquals(expectedEpoch, result.getTime(), description);
    }

    // ---------- Null and unsupported inputs ----------
    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("nullAndUnsupportedProvider")
    void toDate_nullAndUnsupportedInputs(String description, Object from, Class<? extends Throwable> expectedException) {
        assertThrows(expectedException, () -> ZonedDateTimeConversions.toDate(from, converter), description);
    }

    // ---------- Legacy Java date/time inputs ----------
    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("legacyDateProvider")
    void toDate_legacyDateInputs(String description, Object from, long expectedEpoch) {
        Date result = ZonedDateTimeConversions.toDate(from, converter);
        assertNotNull(result);
        assertEquals(expectedEpoch, result.getTime(), description);
    }

    // ---------- Numeric wrapper and atomic types ----------
    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("numericWrapperProvider")
    void toDate_numericWrapperInputs(String description, Object from, long expectedEpoch) {
        Date result = ZonedDateTimeConversions.toDate(from, converter);
        assertNotNull(result);
        assertEquals(expectedEpoch, result.getTime(), description);
    }

    // ---------- Map with ZONED_DATE_TIME key ----------
    @Test
    void toDate_mapWithZonedDateTimeKey() {
        Map<String, Object> map = new LinkedHashMap<>();
        map.put(ZONED_DATE_TIME, ZonedDateTime.of(2021, 1, 1, 12, 30, 0, 0, ZoneId.of("UTC")));
        Date result = ZonedDateTimeConversions.toDate(map, converter);
        assertNotNull(result);
        assertEquals(1_609_501_800_000L, result.getTime(), "When a Map contains the ZONED_DATE_TIME entry, the conversion extracts that ZonedDateTime and converts it to a Date.");
    }

    // ---------- String parsing edge cases ----------
    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("stringParsingEdgeProvider")
    void toDate_stringParsingEdgeCases(String description, Object from, Object expected) {
        if (expected instanceof Class) {
            // expected exception
            assertThrows((Class<? extends Throwable>) expected, () -> ZonedDateTimeConversions.toDate(from, converter), description);
        } else {
            // expected epoch long
            long expectedEpoch = (Long) expected;
            Date result = ZonedDateTimeConversions.toDate(from, converter);
            assertNotNull(result);
            assertEquals(expectedEpoch, result.getTime(), description);
        }
    }

    // ---------- Boundary epoch values ----------
    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("boundaryEpochProvider")
    void toDate_boundaryEpochValues(String description, Object from, long expectedEpoch) {
        Date result = ZonedDateTimeConversions.toDate(from, converter);
        assertNotNull(result);
        assertEquals(expectedEpoch, result.getTime(), description);
    }

    // ---------- Numeric overflow scenarios ----------
    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("numericOverflowProvider")
    void toDate_numericOverflowScenarios(String description, Object from, Class<? extends Throwable> expectedException) {
        assertThrows(expectedException, () -> ZonedDateTimeConversions.toDate(from, converter), description);
    }
}