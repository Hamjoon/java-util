package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.sql.Timestamp;
import java.time.*;
import java.util.*;
import java.util.concurrent.atomic.*;
import java.util.stream.Stream;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class NumberConversions_toDate_Test {

    /**
     * Shared {@link Converter} instance used by all test methods.
     */
    private static Converter converter;

    @BeforeAll
    static void setupBeforeAll() {
        // Force UTC to avoid system‑dependent results for LocalDateTime/ZonedDateTime etc.
        TimeZone.setDefault(TimeZone.getTimeZone("UTC"));
        // The Converter class now requires a ConverterOptions instance.
        // ConverterOptions has a public no‑arg constructor that provides the default behaviour.
//         converter = new Converter(new ConverterOptions());
    }

    @AfterAll
    static void teardownAfterAll() {
        // Nothing to clean up globally.
        converter = null;
    }

    private static Stream<Arguments> numericConversionsProvider() {
        return Stream.of(Arguments.of(123L, 123L, "Long value should be interpreted as milliseconds since epoch"), Arguments.of(Integer.valueOf(456), 456L, "Integer value is converted to long via toLong"), Arguments.of(new BigDecimal("789"), 789L, "BigDecimal is accepted by toLong and yields the correct Date"), Arguments.of(new BigInteger("101112"), 101112L, "BigInteger is handled similarly to other numeric types"));
    }

    private static Stream<Arguments> temporalConversionsProvider() {
        // Helper constants
        // 2021‑01‑01T00:00:00Z
        long epoch2021Jan01 = 1609459200000L;
        Calendar utcCal = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
        utcCal.setTimeInMillis(epoch2021Jan01);
        return Stream.of(Arguments.of(new Date(epoch2021Jan01), epoch2021Jan01, "Passing a java.util.Date should return an equal Date (same instant)"), Arguments.of(utcCal, epoch2021Jan01, "Calendar instance is converted to its millisecond value"), Arguments.of(Instant.ofEpochMilli(epoch2021Jan01), epoch2021Jan01, "Instant is transformed to epoch milliseconds"), Arguments.of(LocalDateTime.of(2021, 1, 1, 0, 0), epoch2021Jan01, "LocalDateTime is interpreted as UTC and converted to epoch milliseconds"), Arguments.of(ZonedDateTime.of(2021, 1, 1, 0, 0, 0, 0, ZoneOffset.UTC), epoch2021Jan01, "ZonedDateTime with UTC zone yields the same instant as the epoch milliseconds"), Arguments.of(OffsetDateTime.of(2021, 1, 1, 0, 0, 0, 0, ZoneOffset.UTC), epoch2021Jan01, "OffsetDateTime is converted to an instant and then to Date"), Arguments.of(Year.of(2021), epoch2021Jan01, "Year is interpreted as the start of the year (2021‑01‑01T00:00Z)"), // Additional temporal objects
        Arguments.of(new Timestamp(epoch2021Jan01), epoch2021Jan01, "java.sql.Timestamp should be converted to its underlying epoch milliseconds"), Arguments.of(LocalDate.of(2021, 1, 1), epoch2021Jan01, "LocalDate is interpreted as the start of the day (midnight) in UTC"), Arguments.of(ZonedDateTime.of(2021, 1, 1, 0, 0, 0, 0, ZoneId.of("America/Los_Angeles")), 1609430400000L, "ZonedDateTime with a non‑UTC zone is converted to its instant (UTC)"), Arguments.of(OffsetDateTime.of(2021, 1, 1, 0, 0, 0, 0, ZoneOffset.ofHours(-5)), 1609477200000L, "OffsetDateTime with a -05:00 offset is normalised to UTC instant"));
    }

    private static Stream<Arguments> stringConversionsProvider() {
        return Stream.of(Arguments.of("1622505600000", 1622505600000L, "Numeric string is parsed to long and wrapped in a Date"), Arguments.of("2021-06-01T00:00:00Z", 1622505600000L, "ISO‑8601 instant string is parsed to an Instant, then to Date"));
    }

    private static Stream<Arguments> atomicConversionsProvider() {
        return Stream.of(Arguments.of(new AtomicLong(5000L), 5000L, "AtomicLong is unwrapped to its long value and used as epoch milliseconds"), Arguments.of(new AtomicInteger(250), 250L, "AtomicInteger is converted to a long and then to a Date"));
    }

    private static Stream<Arguments> unsupportedObjectProvider() {
        return Stream.of(Arguments.of(new Object(), IllegalArgumentException.class, "An object that cannot be interpreted as a temporal or numeric value should cause a conversion exception"), Arguments.of("not-a-number", NumberFormatException.class, "A non‑numeric string cannot be parsed to a long and must raise an exception"));
    }

    private static Stream<Arguments> overflowAndMalformedStringProvider() {
        return Stream.of(Arguments.of(new BigInteger("9223372036854775808"), ArithmeticException.class, "BigInteger larger than Long.MAX_VALUE should cause overflow exception"), Arguments.of(" 1622505600000 ", NumberFormatException.class, "String with surrounding whitespace is not a valid numeric literal"), Arguments.of("", NumberFormatException.class, "Empty string cannot be parsed to a number"));
    }

    private static Stream<Arguments> floatingPointEdgeProvider() {
        return Stream.of(Arguments.of(Double.NaN, "NaN cannot be represented as a long epoch millisecond"), Arguments.of(Float.POSITIVE_INFINITY, "Positive infinity is not a finite number"), Arguments.of(Float.NEGATIVE_INFINITY, "Negative infinity cannot be mapped to a valid epoch millisecond"));
    }

    @Test
    void toDate_givenLong_returnsDateWithSameEpochMillis() {
        Long source = 1_642_000_000_000L;
        Date result = NumberConversions.toDate(source, converter);
        assertNotNull(result);
        assertEquals(source.longValue(), result.getTime(), "Date should have the same epoch milliseconds as the source Long");
    }

    @Test
    void toDate_givenInteger_returnsDateWithSameEpochMillis() {
        Integer source = 1_642_000_000;
        Date result = NumberConversions.toDate(source, converter);
        assertNotNull(result);
        assertEquals(source.longValue(), result.getTime(), "Date should have the same epoch milliseconds as the source Integer");
    }

    @Test
    void toDate_givenStringNumeric_returnsDateWithSameEpochMillis() {
        String source = "1642000000000";
        Date result = NumberConversions.toDate(source, converter);
        assertNotNull(result);
        assertEquals(Long.parseLong(source), result.getTime(), "Date should have the same epoch milliseconds as the numeric String");
    }

    @Test
    void toDate_givenInstant_returnsDateWithSameEpochMillis() {
        Instant instant = Instant.now();
        Date result = NumberConversions.toDate(instant, converter);
        assertNotNull(result);
        assertEquals(instant.toEpochMilli(), result.getTime(), "Date should represent the same instant as the source Instant");
    }

    @Test
    void toDate_givenDate_returnsEqualDate() {
        Date source = new Date(1_642_000_000_000L);
        Date result = NumberConversions.toDate(source, converter);
        assertNotNull(result);
        assertEquals(source.getTime(), result.getTime(), "Resulting Date should have the same epoch milliseconds as the source Date");
    }

    @Test
    void toDate_givenNull_returnsEpochZeroDate() {
        Date result = NumberConversions.toDate(null, converter);
        assertNotNull(result);
        assertEquals(0L, result.getTime(), "Null source should be converted to a Date at epoch 0 (1970‑01‑01T00:00:00Z)");
    }

    @ParameterizedTest(name = "{index}: {2}")
    @MethodSource("numericConversionsProvider")
    void toDate_validNumericConversions(Object source, long expectedMillis, String description) {
        Date result = NumberConversions.toDate(source, converter);
        assertNotNull(result);
        assertEquals(expectedMillis, result.getTime(), () -> "Failed for case: " + description);
    }

    @ParameterizedTest(name = "{index}: {2}")
    @MethodSource("temporalConversionsProvider")
    void toDate_validTemporalConversions(Object source, long expectedMillis, String description) {
        Date result = NumberConversions.toDate(source, converter);
        assertNotNull(result);
        assertEquals(expectedMillis, result.getTime(), () -> "Failed for case: " + description);
    }

    @ParameterizedTest(name = "{index}: {2}")
    @MethodSource("stringConversionsProvider")
    void toDate_validStringConversions(String source, long expectedMillis, String description) {
        Date result = NumberConversions.toDate(source, converter);
        assertNotNull(result);
        assertEquals(expectedMillis, result.getTime(), () -> "Failed for case: " + description);
    }

    @ParameterizedTest(name = "{index}: {2}")
    @MethodSource("atomicConversionsProvider")
    void toDate_validAtomicConversions(Object source, long expectedMillis, String description) {
        Date result = NumberConversions.toDate(source, converter);
        assertNotNull(result);
        assertEquals(expectedMillis, result.getTime(), () -> "Failed for case: " + description);
    }

    @Test
    void toDate_nullSource_returnsEpochZeroDate() {
        Date result = NumberConversions.toDate(null, converter);
        assertNotNull(result);
        assertEquals(0L, result.getTime(), "When the source value is null, toLong should return 0, resulting in epoch Date");
    }

    @Test
    void toDate_nullConverter_throwsNullPointerException() {
        assertThrows(NullPointerException.class, () -> NumberConversions.toDate(123L, null), "A null Converter argument should cause NPE");
    }

    @Test
    void toDate_longMaxValue_returnsDateWithSameEpochMillis() {
        Date result = NumberConversions.toDate(Long.MAX_VALUE, converter);
        assertNotNull(result);
        assertEquals(Long.MAX_VALUE, result.getTime(), "Maximum long value should be wrapped in a Date");
    }

    @Test
    void toDate_longMinValue_returnsDateWithSameEpochMillis() {
        Date result = NumberConversions.toDate(Long.MIN_VALUE, converter);
        assertNotNull(result);
        assertEquals(Long.MIN_VALUE, result.getTime(), "Minimum long value (negative epoch) should be correctly converted");
    }

    @Test
    void toDate_negativeDate_returnsSameNegativeInstant() {
        Date source = new Date(-1000L);
        Date result = NumberConversions.toDate(source, converter);
        assertNotNull(result);
        assertEquals(-1000L, result.getTime(), "A Date with a negative millisecond value should be returned unchanged");
    }

    @ParameterizedTest(name = "{index}: {2}")
    @MethodSource("unsupportedObjectProvider")
    void toDate_unsupportedObject_throwsException(Object source, Class<? extends Throwable> expected, String description) {
        assertThrows(expected, () -> NumberConversions.toDate(source, converter), () -> "Expected " + expected.getSimpleName() + " for case: " + description);
    }

    @ParameterizedTest(name = "{index}: {2}")
    @MethodSource("overflowAndMalformedStringProvider")
    void toDate_overflowOrMalformedString_throwsException(Object source, Class<? extends Throwable> expected, String description) {
        assertThrows(expected, () -> NumberConversions.toDate(source, converter), () -> "Expected " + expected.getSimpleName() + " for case: " + description);
    }

    @ParameterizedTest(name = "{index}: {2}")
    @MethodSource("floatingPointEdgeProvider")
    void toDate_floatingPointEdgeValues_throwsIllegalArgumentException(Object source, String description) {
        assertThrows(IllegalArgumentException.class, () -> NumberConversions.toDate(source, converter), () -> "Expected IllegalArgumentException for case: " + description);
    }
}