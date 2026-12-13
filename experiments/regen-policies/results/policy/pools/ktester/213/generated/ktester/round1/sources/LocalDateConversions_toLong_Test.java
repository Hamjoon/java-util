package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.time.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.time.format.DateTimeParseException;
import java.util.*;
import java.util.concurrent.atomic.AtomicLong;
import java.util.stream.Stream;
import static org.mockito.Mockito.*;
import org.junit.jupiter.api.extension.ExtendWith;
import java.sql.Timestamp;

@ExtendWith(MockitoExtension.class)
class LocalDateConversions_toLong_Test {

    /**
     * Shared {@link Converter} instance used by all tests.
     */
    private static Converter converter;

    /**
     * Simple holder that can carry either an expected long value or an expected
     * exception class.  For the special converter‑exception test we also keep a
     * custom {@link Converter} instance.
     */
    private static class ArgumentsHolder {

        final Object input;

        // may be null
        final Long expectedLong;

        // may be null
        final Class<? extends Throwable> expectedException;

        // may be null
        final Converter customConverter;

        ArgumentsHolder(Object input, Long expectedLong) {
            this(input, expectedLong, null, null);
        }

        ArgumentsHolder(Object input, Class<? extends Throwable> expectedException) {
            this(input, null, expectedException, null);
        }

        ArgumentsHolder(Object input, Long expectedLong, Class<? extends Throwable> expectedException, Converter customConverter) {
            this.input = input;
            this.expectedLong = expectedLong;
            this.expectedException = expectedException;
            this.customConverter = customConverter;
        }

        ArgumentsHolder(Object input, Class<? extends Throwable> expectedException, Converter customConverter) {
            this(input, null, expectedException, customConverter);
        }

        @Override
        public String toString() {
            return String.valueOf(input);
        }
    }

    @BeforeAll
    static void setupBeforeAll() {
        // The real Converter with default options is sufficient for the happy‑path tests.
        // Use the constructor that takes a ConverterOptions instance.
//         converter = new Converter(new ConverterOptions());
    }

    @AfterAll
    static void teardownAfterAll() {
        converter = null;
    }

    /**
     * Valid conversions – direct types (Instant, Date, Calendar, etc.).
     */
    static Stream<ArgumentsHolder> validDirectTypesProvider() {
        Calendar utcCal = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
        utcCal.setTimeInMillis(1622548800000L);
        return Stream.of(// Instant
        new ArgumentsHolder(Instant.ofEpochMilli(1622548800000L), 1622548800000L), // java.util.Date
        new ArgumentsHolder(new Date(1622548800000L), 1622548800000L), // Calendar (UTC)
        new ArgumentsHolder(utcCal, 1622548800000L), // Long
        new ArgumentsHolder(Long.valueOf(1622548800000L), 1622548800000L), // Integer (seconds – treated as milliseconds per spec, so value * 1000)
        new ArgumentsHolder(Integer.valueOf(1622548800), 1622548800000L), // BigDecimal
        new ArgumentsHolder(new BigDecimal("1622548800000"), 1622548800000L), // BigInteger
        new ArgumentsHolder(new BigInteger("1622548800000"), 1622548800000L), // ISO‑8601 UTC string
        new ArgumentsHolder("2021-06-01T12:00:00Z", 1622548800000L), // LocalDateTime (assumed system default zone – tests run with UTC)
        new ArgumentsHolder(LocalDateTime.of(2021, 6, 1, 12, 0), 1622548800000L), // LocalDate (midnight)
        new ArgumentsHolder(LocalDate.of(2021, 6, 1), 1622505600000L), // ZonedDateTime in UTC
        new ArgumentsHolder(ZonedDateTime.of(2021, 6, 1, 12, 0, 0, 0, ZoneOffset.UTC), 1622548800000L), // OffsetDateTime in UTC
        new ArgumentsHolder(OffsetDateTime.of(2021, 6, 1, 12, 0, 0, 0, ZoneOffset.UTC), 1622548800000L));
    }

    /**
     * Null and invalid inputs.
     */
    static Stream<ArgumentsHolder> nullAndInvalidProvider() {
        return Stream.of(// both null – expect NPE
        new ArgumentsHolder(null, NullPointerException.class), // unsupported source type – expect IllegalArgumentException
        new ArgumentsHolder(new Object(), IllegalArgumentException.class));
    }

    /**
     * Numeric edge values that exceed Instant range.
     */
    static Stream<ArgumentsHolder> numericEdgeProvider() {
        return Stream.of(new ArgumentsHolder(Long.MAX_VALUE, DateTimeException.class), new ArgumentsHolder(Long.MIN_VALUE, DateTimeException.class), // one day before epoch
        new ArgumentsHolder(-86400000L, -86400000L));
    }

    /**
     * Other numeric wrapper types.
     */
    static Stream<ArgumentsHolder> otherNumericWrapperProvider() {
        return Stream.of(new ArgumentsHolder(Short.valueOf((short) 12345), 12345L), new ArgumentsHolder(Byte.valueOf((byte) 10), 10L), new ArgumentsHolder(Float.valueOf(1622548800000.0f), 1622548800000L), new ArgumentsHolder(Double.valueOf(1622548800000.0), 1622548800000L));
    }

    /**
     * String formats – valid and invalid.
     */
    static Stream<ArgumentsHolder> stringFormatsProvider() {
        return Stream.of(// numeric string
        new ArgumentsHolder("1622548800000", 1622548800000L), // ISO‑8601 with +02:00 offset
        new ArgumentsHolder("2021-06-01T12:00:00+02:00", 1622541600000L), // non‑ISO format – expect IllegalArgumentException
        new ArgumentsHolder("2021/06/01 12:00:00", IllegalArgumentException.class), // completely unparsable – expect IllegalArgumentException
        new ArgumentsHolder("not a date", IllegalArgumentException.class));
    }

    /**
     * SQL and Timestamp types.
     */
    static Stream<ArgumentsHolder> sqlAndTimestampProvider() {
        return Stream.of(new ArgumentsHolder(Timestamp.valueOf("2021-06-01 12:00:00"), 1622548800000L), new ArgumentsHolder(java.sql.Date.valueOf("2021-06-01"), 1622505600000L));
    }

    /**
     * AtomicLong wrapper.
     */
    static Stream<ArgumentsHolder> atomicLongProvider() {
        return Stream.of(new ArgumentsHolder(new AtomicLong(1622548800000L), 1622548800000L));
    }

    /**
     * Unsupported temporal types.
     */
    static Stream<ArgumentsHolder> unsupportedTemporalProvider() {
        return Stream.of(new ArgumentsHolder(LocalTime.of(12, 0), IllegalArgumentException.class), new ArgumentsHolder(Year.of(2021), IllegalArgumentException.class), new ArgumentsHolder(YearMonth.of(2021, 6), IllegalArgumentException.class), new ArgumentsHolder(MonthDay.of(12, 31), IllegalArgumentException.class), new ArgumentsHolder(OffsetTime.of(12, 0, 0, 0, ZoneOffset.UTC), IllegalArgumentException.class));
    }

    /**
     * Numeric special values (NaN, infinities).
     */
    static Stream<ArgumentsHolder> numericSpecialValuesProvider() {
        return Stream.of(new ArgumentsHolder(Double.NaN, IllegalArgumentException.class), new ArgumentsHolder(Float.POSITIVE_INFINITY, IllegalArgumentException.class));
    }

    /**
     * String numeric overflow.
     */
    static Stream<ArgumentsHolder> stringNumericOverflowProvider() {
        return Stream.of(// > Long.MAX_VALUE
        new ArgumentsHolder("9223372036854775808", IllegalArgumentException.class));
    }

    /**
     * Date overflow values.
     */
    static Stream<ArgumentsHolder> dateOverflowProvider() {
        return Stream.of(new ArgumentsHolder(new Date(Long.MAX_VALUE), DateTimeException.class), new ArgumentsHolder(new Date(Long.MIN_VALUE), DateTimeException.class));
    }

    /**
     * Converter that throws a RuntimeException.
     */
    static Stream<ArgumentsHolder> converterInducedExceptionProvider() {
        Converter explodingConverter = mock(Converter.class);
        when(explodingConverter.convert(any(), any())).thenThrow(new RuntimeException("converter failure"));
        return Stream.of(new ArgumentsHolder(new Object(), RuntimeException.class, explodingConverter));
    }

    @Test
    void toLong_fromLong_returnsSameValue() {
        // 2021‑06‑01T12:00:00Z
        Long source = 1_622_548_800_000L;
        long result = LocalDateConversions.toLong(source, converter);
        assertEquals(source.longValue(), result);
    }

    @Test
    void toLong_fromString_returnsParsedValue() {
        // 2021‑06‑01T12:00:00Z
        String source = "1622548800000";
        long result = LocalDateConversions.toLong(source, converter);
        assertEquals(1_622_548_800_000L, result);
    }

    @Test
    void toLong_fromDate_returnsDateTime() {
        Date source = new Date(1_622_548_800_000L);
        long result = LocalDateConversions.toLong(source, converter);
        assertEquals(source.getTime(), result);
    }

    @Test
    void toLong_fromInstant_returnsInstantValue() {
        Instant source = Instant.ofEpochMilli(1_622_548_800_000L);
        long result = LocalDateConversions.toLong(source, converter);
        assertEquals(source.toEpochMilli(), result);
    }

    @Test
    void toLong_fromLocalDateTime_assumesUTC() {
        // LocalDateTime has no zone, the Converter treats it as UTC.
        LocalDateTime source = LocalDateTime.of(2021, Month.JUNE, 1, 0, 0, 0);
        long expected = ZonedDateTime.of(source, ZoneOffset.UTC).toInstant().toEpochMilli();
        long result = LocalDateConversions.toLong(source, converter);
        assertEquals(expected, result);
    }

    @Test
    void toLong_fromZonedDateTime_respectsZone() {
        ZonedDateTime source = ZonedDateTime.of(2021, 6, 1, 12, 30, 15, 0, ZoneId.of("America/New_York"));
        long expected = source.toInstant().toEpochMilli();
        long result = LocalDateConversions.toLong(source, converter);
        assertEquals(expected, result);
    }

    @Test
    void toLong_fromCalendar_respectsTimeZone() {
        Calendar cal = Calendar.getInstance(TimeZone.getTimeZone("Europe/Paris"));
        cal.setTimeInMillis(1_622_548_800_000L);
        long result = LocalDateConversions.toLong(cal, converter);
        assertEquals(1_622_548_800_000L, result);
    }

    @Test
    void toLong_fromNull_returnsZero() {
        // According to Converter contract, a null source yields 0 for numeric primitives.
        long result = LocalDateConversions.toLong(null, converter);
        assertEquals(0L, result);
    }

    @ParameterizedTest(name = "[{index}] validDirectTypes: {0}")
    @MethodSource("validDirectTypesProvider")
    void toLong_validDirectTypes(ArgumentsHolder holder) {
        long result = LocalDateConversions.toLong(holder.input, converter);
        assertEquals(holder.expectedLong.longValue(), result);
    }

    @ParameterizedTest(name = "[{index}] nullOrInvalid: {0}")
    @MethodSource("nullAndInvalidProvider")
    void toLong_nullAndInvalid(ArgumentsHolder holder) {
        assertThrows(holder.expectedException, () -> LocalDateConversions.toLong(holder.input, converter));
    }

    @ParameterizedTest(name = "[{index}] numericEdge: {0}")
    @MethodSource("numericEdgeProvider")
    void toLong_numericEdgeValues(ArgumentsHolder holder) {
        if (holder.expectedException != null) {
            assertThrows(holder.expectedException, () -> LocalDateConversions.toLong(holder.input, converter));
        } else {
            long result = LocalDateConversions.toLong(holder.input, converter);
            assertEquals(holder.expectedLong.longValue(), result);
        }
    }

    @ParameterizedTest(name = "[{index}] otherNumericWrapper: {0}")
    @MethodSource("otherNumericWrapperProvider")
    void toLong_otherNumericWrappers(ArgumentsHolder holder) {
        long result = LocalDateConversions.toLong(holder.input, converter);
        assertEquals(holder.expectedLong.longValue(), result);
    }

    @ParameterizedTest(name = "[{index}] stringFormats: {0}")
    @MethodSource("stringFormatsProvider")
    void toLong_stringFormats(ArgumentsHolder holder) {
        if (holder.expectedException != null) {
            assertThrows(holder.expectedException, () -> LocalDateConversions.toLong(holder.input, converter));
        } else {
            long result = LocalDateConversions.toLong(holder.input, converter);
            assertEquals(holder.expectedLong.longValue(), result);
        }
    }

    @ParameterizedTest(name = "[{index}] sqlAndTimestamp: {0}")
    @MethodSource("sqlAndTimestampProvider")
    void toLong_sqlAndTimestamp(ArgumentsHolder holder) {
        long result = LocalDateConversions.toLong(holder.input, converter);
        assertEquals(holder.expectedLong.longValue(), result);
    }

    @ParameterizedTest(name = "[{index}] atomicLong: {0}")
    @MethodSource("atomicLongProvider")
    void toLong_atomicLong(ArgumentsHolder holder) {
        long result = LocalDateConversions.toLong(holder.input, converter);
        assertEquals(holder.expectedLong.longValue(), result);
    }

    @ParameterizedTest(name = "[{index}] unsupportedTemporal: {0}")
    @MethodSource("unsupportedTemporalProvider")
    void toLong_unsupportedTemporalTypes(ArgumentsHolder holder) {
        assertThrows(holder.expectedException, () -> LocalDateConversions.toLong(holder.input, converter));
    }

    @ParameterizedTest(name = "[{index}] numericSpecialValues: {0}")
    @MethodSource("numericSpecialValuesProvider")
    void toLong_numericSpecialValues(ArgumentsHolder holder) {
        assertThrows(holder.expectedException, () -> LocalDateConversions.toLong(holder.input, converter));
    }

    @ParameterizedTest(name = "[{index}] stringNumericOverflow: {0}")
    @MethodSource("stringNumericOverflowProvider")
    void toLong_stringNumericOverflow(ArgumentsHolder holder) {
        assertThrows(holder.expectedException, () -> LocalDateConversions.toLong(holder.input, converter));
    }

    @ParameterizedTest(name = "[{index}] dateOverflow: {0}")
    @MethodSource("dateOverflowProvider")
    void toLong_dateOverflowValues(ArgumentsHolder holder) {
        assertThrows(holder.expectedException, () -> LocalDateConversions.toLong(holder.input, converter));
    }

    @ParameterizedTest(name = "[{index}] converterInducedException: {0}")
    @MethodSource("converterInducedExceptionProvider")
    void toLong_converterInducedException(ArgumentsHolder holder) {
        assertThrows(holder.expectedException, () -> LocalDateConversions.toLong(holder.input, holder.customConverter));
    }
}