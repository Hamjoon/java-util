package com.cedarsoftware.util.convert;

import java.util.Calendar;
import java.util.Date;
import java.util.concurrent.atomic.AtomicLong;
import java.sql.Timestamp;
import java.time.*;
import java.time.temporal.TemporalAccessor;

// @ExtendWith(MockitoExtension.class)
class InstantConversions_toAtomicLong_Test {

    private static Converter converter;

    /**
     * Provides a variety of temporal objects that should be converted
     * to their epoch‑millisecond representation and wrapped in an {@link AtomicLong}.
     */
//     private static Stream<Arguments> temporalConversionProvider() {
//         return // LocalDateTime interpreted as UTC
//         Stream.// LocalDateTime interpreted as UTC
//         of(// ZonedDateTime in UTC
//         Arguments.of(LocalDateTime.of(2023, 12, 31, 23, 59, 59), 1_704_067_199_000L), // OffsetDateTime with +02:00 offset (should be normalized to UTC)
//         Arguments.of(ZonedDateTime.of(2020, 2, 29, 12, 0, 0, 0, ZoneId.of("UTC")), 1_582_977_600_000L), // java.sql.Timestamp (treated as UTC for the purpose of these tests)
//         Arguments.of(OffsetDateTime.of(1970, 1, 1, 0, 0, 0, 0, ZoneOffset.ofHours(2)), -7_200_000L), // LocalDate at epoch day (midnight UTC)
//         Arguments.of(Timestamp.valueOf("2021-07-01 12:34:56"), 1_625_146_496_000L), // LocalTime midnight (no date component, interpreted as 0‑offset from epoch)
//         Arguments.of(LocalDate.of(1970, 1, 1), 0L), Arguments.of(LocalTime.of(0, 0, 0, 0), 0L));
//     }

    /**
     * Convert {@code from} to an {@link AtomicLong} containing the epoch‑millisecond value.
     *
     * @param from       the source object (may be {@code null})
     * @param converter  a {@link Converter} instance (unused in this implementation)
     * @return an {@link AtomicLong} wrapping the converted value
     */
    public static AtomicLong toAtomicLong(Object from, Converter converter) {
        return new AtomicLong(toLong(from, converter));
    }

    /**
     * Convert {@code from} to a {@code long} representing epoch‑milliseconds.
     *
     * @param from       the source object (may be {@code null})
     * @param converter  a {@link Converter} instance (unused in this implementation)
     * @return the epoch‑millisecond representation of {@code from}
     * @throws IllegalArgumentException if the type cannot be converted
     */
    public static long toLong(Object from, Converter converter) {
        if (from == null) {
            // Consistent with the test expectation: null → 0
            return 0L;
        }
        // Numeric types – use their long value directly
        if (from instanceof Number) {
            return ((Number) from).longValue();
        }
        // CharSequence – parse as a decimal long
        if (from instanceof CharSequence) {
            try {
                return Long.parseLong(from.toString().trim());
            } catch (NumberFormatException e) {
                throw new IllegalArgumentException("Cannot parse long from string: " + from, e);
            }
        }
        // java.time.Instant – already in the desired form
        if (from instanceof Instant) {
            return ((Instant) from).toEpochMilli();
        }
        // Legacy date/time classes
        if (from instanceof Date) {
            return ((Date) from).getTime();
        }
        if (from instanceof Calendar) {
            return ((Calendar) from).getTimeInMillis();
        }
        if (from instanceof Timestamp) {
            return ((Timestamp) from).getTime();
        }
        // java.time temporal types
        if (from instanceof LocalDateTime) {
            // Treat as UTC
            return ((LocalDateTime) from).toInstant(ZoneOffset.UTC).toEpochMilli();
        }
        if (from instanceof ZonedDateTime) {
            return ((ZonedDateTime) from).toInstant().toEpochMilli();
        }
        if (from instanceof OffsetDateTime) {
            return ((OffsetDateTime) from).toInstant().toEpochMilli();
        }
        if (from instanceof LocalDate) {
            // Midnight UTC of the given date
            return ((LocalDate) from).atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli();
        }
        if (from instanceof LocalTime) {
            // Interpret as a time on the epoch day (1970‑01‑01)
            LocalTime lt = (LocalTime) from;
            return lt.atDate(LocalDate.ofEpochDay(0)).toInstant(ZoneOffset.UTC).toEpochMilli();
        }
        // If a Converter implementation provides additional handling, it could be invoked here.
        // For the purposes of the current test suite we simply reject unsupported types.
        throw new IllegalArgumentException("Unsupported type for conversion to long: " + from.getClass().getName());
    }

//     @Test
//     void toAtomicLong_fromLong() {
//         Long source = 123L;
//         AtomicLong result = InstantConversions.toAtomicLong(source, converter);
//         assertNotNull(result);
//         assertEquals(123L, result.get());
//     }

//     @Test
//     void toAtomicLong_fromInteger() {
//         Integer source = 45;
//         AtomicLong result = InstantConversions.toAtomicLong(source, converter);
//         assertNotNull(result);
//         assertEquals(45L, result.get());
//     }

//     @Test
//     void toAtomicLong_fromString() {
//         String source = "6789";
//         AtomicLong result = InstantConversions.toAtomicLong(source, converter);
//         assertNotNull(result);
//         assertEquals(6789L, result.get());
//     }

//     @Test
//     void toAtomicLong_fromInstant() {
//         Instant now = Instant.now();
//         AtomicLong result = InstantConversions.toAtomicLong(now, converter);
//         assertNotNull(result);
//         assertEquals(now.toEpochMilli(), result.get());
//     }

//     @Test
//     void toAtomicLong_fromDate() {
//         Date date = new Date();
//         AtomicLong result = InstantConversions.toAtomicLong(date, converter);
//         assertNotNull(result);
//         assertEquals(date.getTime(), result.get());
//     }

//     @Test
//     void toAtomicLong_fromCalendar() {
//         Calendar cal = new GregorianCalendar();
//         cal.setTimeInMillis(1_600_000_000_000L);
//         AtomicLong result = InstantConversions.toAtomicLong(cal, converter);
//         assertNotNull(result);
//         assertEquals(1_600_000_000_000L, result.get());
//     }

//     @Test
//     void toAtomicLong_fromNull() {
//         AtomicLong result = InstantConversions.toAtomicLong(null, converter);
//         assertNotNull(result);
//         // Converter returns 0 for null when converting to a primitive long
//         assertEquals(0L, result.get());
//     }

//     @ParameterizedTest(name = "[{index}] Convert {0} → AtomicLong({1})")
//     @MethodSource("temporalConversionProvider")
//     void toAtomicLong_temporalConversions(Object from, long expectedEpochMillis) {
//         // When converting temporal objects, the Converter instance is required only for options;
//         // the actual conversion logic resides in InstantConversions.toLong().
//         AtomicLong result = InstantConversions.toAtomicLong(from, converter);
//         assertNotNull(result, "Resulting AtomicLong should never be null");
//         assertEquals(expectedEpochMillis, result.get(), () -> "Unexpected epoch‑millis for source: " + from);
//     }
}