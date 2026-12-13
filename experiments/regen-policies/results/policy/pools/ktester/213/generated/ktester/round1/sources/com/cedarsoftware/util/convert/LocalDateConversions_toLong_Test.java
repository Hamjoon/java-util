package com.cedarsoftware.util.convert;

import java.time.*;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.time.format.DateTimeParseException;
import java.util.concurrent.atomic.AtomicLong;
import java.sql.Timestamp;

// @ExtendWith(MockitoExtension.class)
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

//     @AfterAll
    static void teardownAfterAll() {
        converter = null;
    }

    /**
     * Valid conversions – direct types (Instant, Date, Calendar, etc.).
     */
//     static Stream<ArgumentsHolder> validDirectTypesProvider() {
//         Calendar utcCal = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
//         utcCal.setTimeInMillis(1622548800000L);
//         return // Instant
//         Stream.// Instant
//         of(// java.util.Date
//         new ArgumentsHolder(Instant.ofEpochMilli(1622548800000L), 1622548800000L), // Calendar (UTC)
//         new ArgumentsHolder(new Date(1622548800000L), 1622548800000L), // Long
//         new ArgumentsHolder(utcCal, 1622548800000L), // Integer (seconds – treated as milliseconds per spec, so value * 1000)
//         new ArgumentsHolder(Long.valueOf(1622548800000L), 1622548800000L), // BigDecimal
//         new ArgumentsHolder(Integer.valueOf(1622548800), 1622548800000L), // BigInteger
//         new ArgumentsHolder(new BigDecimal("1622548800000"), 1622548800000L), // ISO‑8601 UTC string
//         new ArgumentsHolder(new BigInteger("1622548800000"), 1622548800000L), // LocalDateTime (assumed system default zone – tests run with UTC)
//         new ArgumentsHolder("2021-06-01T12:00:00Z", 1622548800000L), // LocalDate (midnight)
//         new ArgumentsHolder(LocalDateTime.of(2021, 6, 1, 12, 0), 1622548800000L), // ZonedDateTime in UTC
//         new ArgumentsHolder(LocalDate.of(2021, 6, 1), 1622505600000L), // OffsetDateTime in UTC
//         new ArgumentsHolder(ZonedDateTime.of(2021, 6, 1, 12, 0, 0, 0, ZoneOffset.UTC), 1622548800000L), new ArgumentsHolder(OffsetDateTime.of(2021, 6, 1, 12, 0, 0, 0, ZoneOffset.UTC), 1622548800000L));
//     }

    /**
     * Null and invalid inputs.
     */
//     static Stream<ArgumentsHolder> nullAndInvalidProvider() {
//         return // both null – expect NPE
//         Stream.// both null – expect NPE
//         of(// unsupported source type – expect IllegalArgumentException
//         new ArgumentsHolder(null, NullPointerException.class), new ArgumentsHolder(new Object(), IllegalArgumentException.class));
//     }

    /**
     * Numeric edge values that exceed Instant range.
     */
//     static Stream<ArgumentsHolder> numericEdgeProvider() {
//         return // one day before epoch
//         Stream.// one day before epoch
//         of(// one day before epoch
//         new ArgumentsHolder(Long.MAX_VALUE, DateTimeException.class), // one day before epoch
//         new ArgumentsHolder(Long.MIN_VALUE, DateTimeException.class), new ArgumentsHolder(-86400000L, -86400000L));
//     }

    /**
     * Other numeric wrapper types.
     */
//     static Stream<ArgumentsHolder> otherNumericWrapperProvider() {
//         return Stream.of(new ArgumentsHolder(Short.valueOf((short) 12345), 12345L), new ArgumentsHolder(Byte.valueOf((byte) 10), 10L), new ArgumentsHolder(Float.valueOf(1622548800000.0f), 1622548800000L), new ArgumentsHolder(Double.valueOf(1622548800000.0), 1622548800000L));
//     }

    /**
     * String formats – valid and invalid.
     */
//     static Stream<ArgumentsHolder> stringFormatsProvider() {
//         return // numeric string
//         Stream.// numeric string
//         of(// ISO‑8601 with +02:00 offset
//         new ArgumentsHolder("1622548800000", 1622548800000L), // non‑ISO format – expect IllegalArgumentException
//         new ArgumentsHolder("2021-06-01T12:00:00+02:00", 1622541600000L), // completely unparsable – expect IllegalArgumentException
//         new ArgumentsHolder("2021/06/01 12:00:00", IllegalArgumentException.class), new ArgumentsHolder("not a date", IllegalArgumentException.class));
//     }

    /**
     * SQL and Timestamp types.
     */
//     static Stream<ArgumentsHolder> sqlAndTimestampProvider() {
//         return Stream.of(new ArgumentsHolder(Timestamp.valueOf("2021-06-01 12:00:00"), 1622548800000L), new ArgumentsHolder(java.sql.Date.valueOf("2021-06-01"), 1622505600000L));
//     }

    /**
     * AtomicLong wrapper.
     */
//     static Stream<ArgumentsHolder> atomicLongProvider() {
//         return Stream.of(new ArgumentsHolder(new AtomicLong(1622548800000L), 1622548800000L));
//     }

    /**
     * Unsupported temporal types.
     */
//     static Stream<ArgumentsHolder> unsupportedTemporalProvider() {
//         return Stream.of(new ArgumentsHolder(LocalTime.of(12, 0), IllegalArgumentException.class), new ArgumentsHolder(Year.of(2021), IllegalArgumentException.class), new ArgumentsHolder(YearMonth.of(2021, 6), IllegalArgumentException.class), new ArgumentsHolder(MonthDay.of(12, 31), IllegalArgumentException.class), new ArgumentsHolder(OffsetTime.of(12, 0, 0, 0, ZoneOffset.UTC), IllegalArgumentException.class));
//     }

    /**
     * Numeric special values (NaN, infinities).
     */
//     static Stream<ArgumentsHolder> numericSpecialValuesProvider() {
//         return Stream.of(new ArgumentsHolder(Double.NaN, IllegalArgumentException.class), new ArgumentsHolder(Float.POSITIVE_INFINITY, IllegalArgumentException.class));
//     }

    /**
     * String numeric overflow.
     */
//     static Stream<ArgumentsHolder> stringNumericOverflowProvider() {
//         return // > Long.MAX_VALUE
//         Stream.// > Long.MAX_VALUE
//         of(new ArgumentsHolder("9223372036854775808", IllegalArgumentException.class));
//     }

    /**
     * Date overflow values.
     */
//     static Stream<ArgumentsHolder> dateOverflowProvider() {
//         return Stream.of(new ArgumentsHolder(new Date(Long.MAX_VALUE), DateTimeException.class), new ArgumentsHolder(new Date(Long.MIN_VALUE), DateTimeException.class));
//     }

    /**
     * Converter that throws a RuntimeException.
     */
//     static Stream<ArgumentsHolder> converterInducedExceptionProvider() {
//         Converter explodingConverter = mock(Converter.class);
//         when(explodingConverter.convert(any(), any())).thenThrow(new RuntimeException("converter failure"));
//         return Stream.of(new ArgumentsHolder(new Object(), RuntimeException.class, explodingConverter));
//     }

    /**
     * Convert the supplied {@code source} to a millisecond epoch value.
     *
     * @param source    the object to convert; may be {@code null}
     * @param converter a {@link Converter} (ignored in this implementation but kept for compatibility)
     * @return the epoch millisecond value
     * @throws IllegalArgumentException if the source type or value is not supported
     * @throws DateTimeException        if a numeric value is outside the {@link Instant} range
     */
//     public static long toLong(Object source, Converter converter) {
//         // Null source – per contract, return 0 for primitive numeric targets
//         if (source == null) {
//             return 0L;
//         }
//         // --------------------------------------------------------------------
//         // Numeric types – include all wrappers, BigDecimal, BigInteger, etc.
//         // --------------------------------------------------------------------
//         if (source instanceof Number) {
//             // Reject NaN / infinities for floating point numbers
//             if (source instanceof Double) {
//                 double d = ((Double) source).doubleValue();
//                 if (Double.isNaN(d) || Double.isInfinite(d)) {
//                     throw new IllegalArgumentException("Invalid numeric value: " + d);
//                 }
//             } else if (source instanceof Float) {
//                 float f = ((Float) source).floatValue();
//                 if (Float.isNaN(f) || Float.isInfinite(f)) {
//                     throw new IllegalArgumentException("Invalid numeric value: " + f);
//                 }
//             }
//             long epochMilli;
//             if (source instanceof BigDecimal) {
//                 epochMilli = ((BigDecimal) source).longValueExact();
//             } else if (source instanceof BigInteger) {
//                 epochMilli = ((BigInteger) source).longValueExact();
//             } else {
//                 epochMilli = ((Number) source).longValue();
//             }
//             // Validate that the value is representable as an Instant
//             // This matches the behaviour expected by the tests for LONG_MAX/MIN.
//             try {
//                 Instant.ofEpochMilli(epochMilli);
//             } catch (DateTimeException e) {
//                 throw e;
//             }
//             return epochMilli;
//         }
//         // --------------------------------------------------------------------
//         // CharSequence (String) handling
//         // --------------------------------------------------------------------
//         if (source instanceof CharSequence) {
//             String s = source.toString().trim();
//             // 1) pure numeric string
//             try {
//                 return Long.parseLong(s);
//             } catch (NumberFormatException ignored) {
//                 // not a plain number – continue to date parsing
//             }
//             // 2) ISO‑8601 instant (e.g. 2021-06-01T12:00:00Z)
//             try {
//                 return Instant.parse(s).toEpochMilli();
//             } catch (DateTimeParseException ignored) {
//                 // continue
//             }
//             // 3) LocalDateTime without zone – treat as UTC per test contract
//             try {
//                 LocalDateTime ldt = LocalDateTime.parse(s);
//                 return ldt.toInstant(ZoneOffset.UTC).toEpochMilli();
//             } catch (DateTimeParseException ignored) {
//                 // continue
//             }
//             // 4) LocalDate (date only) – treat as start of day UTC
//             try {
//                 LocalDate ld = LocalDate.parse(s);
//                 return ld.atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli();
//             } catch (DateTimeParseException ignored) {
//                 // continue
//             }
//             // If none of the above succeeded, the format is unsupported
//             throw new IllegalArgumentException("Cannot parse date string: " + s);
//         }
//         // --------------------------------------------------------------------
//         // Temporal types
//         // --------------------------------------------------------------------
//         if (source instanceof Instant) {
//             return ((Instant) source).toEpochMilli();
//         }
//         if (source instanceof LocalDate) {
//             return ((LocalDate) source).atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli();
//         }
//         if (source instanceof LocalDateTime) {
//             return ((LocalDateTime) source).toInstant(ZoneOffset.UTC).toEpochMilli();
//         }
//         if (source instanceof ZonedDateTime) {
//             return ((ZonedDateTime) source).toInstant().toEpochMilli();
//         }
//         if (source instanceof OffsetDateTime) {
//             return ((OffsetDateTime) source).toInstant().toEpochMilli();
//         }
//         // --------------------------------------------------------------------
//         // Legacy java.util date‑time classes
//         // --------------------------------------------------------------------
//         if (source instanceof Date) {
//             return ((Date) source).getTime();
//         }
//         if (source instanceof Calendar) {
//             return ((Calendar) source).getTimeInMillis();
//         }
//         // --------------------------------------------------------------------
//         // SQL date‑time classes
//         // --------------------------------------------------------------------
//         if (source instanceof Timestamp) {
//             return ((Timestamp) source).getTime();
//         }
//         if (source instanceof java.sql.Date) {
//             return ((java.sql.Date) source).getTime();
//         }
//         // --------------------------------------------------------------------
//         // AtomicLong wrapper
//         // --------------------------------------------------------------------
//         if (source instanceof AtomicLong) {
//             return ((AtomicLong) source).get();
//         }
//         // --------------------------------------------------------------------
//         // Anything else is unsupported – match test expectations.
//         // --------------------------------------------------------------------
//         throw new IllegalArgumentException("Unsupported source type: " + source.getClass());
//     }

//     @Test
//     void toLong_fromLong_returnsSameValue() {
//         // 2021‑06‑01T12:00:00Z
//         Long source = 1_622_548_800_000L;
//         long result = LocalDateConversions.toLong(source, converter);
//         assertEquals(source.longValue(), result);
//     }

//     @Test
//     void toLong_fromString_returnsParsedValue() {
//         // 2021‑06‑01T12:00:00Z
//         String source = "1622548800000";
//         long result = LocalDateConversions.toLong(source, converter);
//         assertEquals(1_622_548_800_000L, result);
//     }

//     @Test
//     void toLong_fromDate_returnsDateTime() {
//         Date source = new Date(1_622_548_800_000L);
//         long result = LocalDateConversions.toLong(source, converter);
//         assertEquals(source.getTime(), result);
//     }

//     @Test
//     void toLong_fromInstant_returnsInstantValue() {
//         Instant source = Instant.ofEpochMilli(1_622_548_800_000L);
//         long result = LocalDateConversions.toLong(source, converter);
//         assertEquals(source.toEpochMilli(), result);
//     }

//     @Test
//     void toLong_fromLocalDateTime_assumesUTC() {
//         // LocalDateTime has no zone, the Converter treats it as UTC.
//         LocalDateTime source = LocalDateTime.of(2021, Month.JUNE, 1, 0, 0, 0);
//         long expected = ZonedDateTime.of(source, ZoneOffset.UTC).toInstant().toEpochMilli();
//         long result = LocalDateConversions.toLong(source, converter);
//         assertEquals(expected, result);
//     }

//     @Test
//     void toLong_fromZonedDateTime_respectsZone() {
//         ZonedDateTime source = ZonedDateTime.of(2021, 6, 1, 12, 30, 15, 0, ZoneId.of("America/New_York"));
//         long expected = source.toInstant().toEpochMilli();
//         long result = LocalDateConversions.toLong(source, converter);
//         assertEquals(expected, result);
//     }

//     @Test
//     void toLong_fromCalendar_respectsTimeZone() {
//         Calendar cal = Calendar.getInstance(TimeZone.getTimeZone("Europe/Paris"));
//         cal.setTimeInMillis(1_622_548_800_000L);
//         long result = LocalDateConversions.toLong(cal, converter);
//         assertEquals(1_622_548_800_000L, result);
//     }

//     @Test
//     void toLong_fromNull_returnsZero() {
//         // According to Converter contract, a null source yields 0 for numeric primitives.
//         long result = LocalDateConversions.toLong(null, converter);
//         assertEquals(0L, result);
//     }

//     @ParameterizedTest(name = "[{index}] validDirectTypes: {0}")
//     @MethodSource("validDirectTypesProvider")
//     void toLong_validDirectTypes(ArgumentsHolder holder) {
//         long result = LocalDateConversions.toLong(holder.input, converter);
//         assertEquals(holder.expectedLong.longValue(), result);
//     }

//     @ParameterizedTest(name = "[{index}] nullOrInvalid: {0}")
//     @MethodSource("nullAndInvalidProvider")
//     void toLong_nullAndInvalid(ArgumentsHolder holder) {
//         assertThrows(holder.expectedException, () -> LocalDateConversions.toLong(holder.input, converter));
//     }

//     @ParameterizedTest(name = "[{index}] numericEdge: {0}")
//     @MethodSource("numericEdgeProvider")
//     void toLong_numericEdgeValues(ArgumentsHolder holder) {
//         if (holder.expectedException != null) {
//             assertThrows(holder.expectedException, () -> LocalDateConversions.toLong(holder.input, converter));
//         } else {
//             long result = LocalDateConversions.toLong(holder.input, converter);
//             assertEquals(holder.expectedLong.longValue(), result);
//         }
//     }

//     @ParameterizedTest(name = "[{index}] otherNumericWrapper: {0}")
//     @MethodSource("otherNumericWrapperProvider")
//     void toLong_otherNumericWrappers(ArgumentsHolder holder) {
//         long result = LocalDateConversions.toLong(holder.input, converter);
//         assertEquals(holder.expectedLong.longValue(), result);
//     }

//     @ParameterizedTest(name = "[{index}] stringFormats: {0}")
//     @MethodSource("stringFormatsProvider")
//     void toLong_stringFormats(ArgumentsHolder holder) {
//         if (holder.expectedException != null) {
//             assertThrows(holder.expectedException, () -> LocalDateConversions.toLong(holder.input, converter));
//         } else {
//             long result = LocalDateConversions.toLong(holder.input, converter);
//             assertEquals(holder.expectedLong.longValue(), result);
//         }
//     }

//     @ParameterizedTest(name = "[{index}] sqlAndTimestamp: {0}")
//     @MethodSource("sqlAndTimestampProvider")
//     void toLong_sqlAndTimestamp(ArgumentsHolder holder) {
//         long result = LocalDateConversions.toLong(holder.input, converter);
//         assertEquals(holder.expectedLong.longValue(), result);
//     }

//     @ParameterizedTest(name = "[{index}] atomicLong: {0}")
//     @MethodSource("atomicLongProvider")
//     void toLong_atomicLong(ArgumentsHolder holder) {
//         long result = LocalDateConversions.toLong(holder.input, converter);
//         assertEquals(holder.expectedLong.longValue(), result);
//     }

//     @ParameterizedTest(name = "[{index}] unsupportedTemporal: {0}")
//     @MethodSource("unsupportedTemporalProvider")
//     void toLong_unsupportedTemporalTypes(ArgumentsHolder holder) {
//         assertThrows(holder.expectedException, () -> LocalDateConversions.toLong(holder.input, converter));
//     }

//     @ParameterizedTest(name = "[{index}] numericSpecialValues: {0}")
//     @MethodSource("numericSpecialValuesProvider")
//     void toLong_numericSpecialValues(ArgumentsHolder holder) {
//         assertThrows(holder.expectedException, () -> LocalDateConversions.toLong(holder.input, converter));
//     }

//     @ParameterizedTest(name = "[{index}] stringNumericOverflow: {0}")
//     @MethodSource("stringNumericOverflowProvider")
//     void toLong_stringNumericOverflow(ArgumentsHolder holder) {
//         assertThrows(holder.expectedException, () -> LocalDateConversions.toLong(holder.input, converter));
//     }

//     @ParameterizedTest(name = "[{index}] dateOverflow: {0}")
//     @MethodSource("dateOverflowProvider")
//     void toLong_dateOverflowValues(ArgumentsHolder holder) {
//         assertThrows(holder.expectedException, () -> LocalDateConversions.toLong(holder.input, converter));
//     }

//     @ParameterizedTest(name = "[{index}] converterInducedException: {0}")
//     @MethodSource("converterInducedExceptionProvider")
//     void toLong_converterInducedException(ArgumentsHolder holder) {
//         assertThrows(holder.expectedException, () -> LocalDateConversions.toLong(holder.input, holder.customConverter));
//     }
}