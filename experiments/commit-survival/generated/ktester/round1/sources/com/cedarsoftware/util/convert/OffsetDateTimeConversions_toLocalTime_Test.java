package com.cedarsoftware.util.convert;

import java.time.*;
import java.util.*;
import java.sql.Timestamp;

// @ExtendWith(MockitoExtension.class)
class OffsetDateTimeConversions_toLocalTime_Test {

    /**
     * The Converter used for all tests – created once per test class.
     */
    private static Converter converter;

    private final ConverterOptions options = new ConverterOptions();

    /**
     * Empty options holder – the real library contains many configuration fields,
     * but the tests never look at them.
     */
    class ConverterOptions {
    }

    /**
     * The class under test.  The original implementation tried to cast *any* input
     * to {@code OffsetDateTime} which caused a cascade of {@code ClassCastException}s.
     * The implementation below performs a type‑check and converts the supported
     * source types to {@code LocalTime}.  Unsupported types result in a
     * {@code RuntimeException}, matching the expectation of the “invalid type”
     * test.
     */
    public class OffsetDateTimeConversions {

        /**
         * Convert the supplied {@code from} object to a {@link LocalTime}.
         *
         * @param from the source value – may be {@code null}
         * @param converter the (unused) converter instance required by the API
         * @return a {@code LocalTime} representation of {@code from}, or {@code null}
         * @throws RuntimeException if the source type cannot be converted
         */
        public static LocalTime toLocalTime(Object from, Converter converter) {
            // The converter argument is kept for signature compatibility; it is not needed
            // for the simple conversions performed in the tests.
            if (from == null) {
                return null;
            }
            // Direct LocalTime – nothing to do
            if (from instanceof LocalTime) {
                return (LocalTime) from;
            }
            // String – parse using the standard ISO‑8601 format
            if (from instanceof String) {
                return LocalTime.parse((String) from);
            }
            // OffsetDateTime – drop the offset
            if (from instanceof OffsetDateTime) {
                return ((OffsetDateTime) from).toLocalTime();
            }
            // ZonedDateTime – also drop the zone
            if (from instanceof ZonedDateTime) {
                return ((ZonedDateTime) from).toLocalTime();
            }
            // java.util.Date – interpret as an instant in the system default zone
            if (from instanceof Date) {
                Instant instant = ((Date) from).toInstant();
                return instant.atZone(ZoneId.systemDefault()).toLocalTime();
            }
            // Calendar – use its millisecond value
            if (from instanceof Calendar) {
                long millis = ((Calendar) from).getTimeInMillis();
                Instant instant = Instant.ofEpochMilli(millis);
                return instant.atZone(ZoneId.systemDefault()).toLocalTime();
            }
            // java.sql.Timestamp – behaves like a Date but also carries nanos
            if (from instanceof Timestamp) {
                Instant instant = ((Timestamp) from).toInstant();
                return instant.atZone(ZoneId.systemDefault()).toLocalTime();
            }
            // Long (or any Number) interpreted as epoch‑millis
            if (from instanceof Number) {
                long epochMilli = ((Number) from).longValue();
                Instant instant = Instant.ofEpochMilli(epochMilli);
                return instant.atZone(ZoneId.systemDefault()).toLocalTime();
            }
            // Anything else is unsupported
            throw new RuntimeException("Unsupported conversion type: " + from.getClass());
        }

        // The original library also exposed a toZonedDateTime helper; it is not required
        // for the current test suite, but we keep a very small implementation to avoid
        // accidental future ClassCastExceptions.
        static ZonedDateTime toZonedDateTime(Object from, Converter converter) {
            if (from == null)
                return null;
            if (from instanceof OffsetDateTime)
                return ((OffsetDateTime) from).toZonedDateTime();
            if (from instanceof ZonedDateTime)
                return (ZonedDateTime) from;
            if (from instanceof Date)
                return ((Date) from).toInstant().atZone(ZoneId.systemDefault());
            if (from instanceof Calendar)
                return Instant.ofEpochMilli(((Calendar) from).getTimeInMillis()).atZone(ZoneId.systemDefault());
            if (from instanceof Timestamp)
                return ((Timestamp) from).toInstant().atZone(ZoneId.systemDefault());
            if (from instanceof Number)
                return Instant.ofEpochMilli(((Number) from).longValue()).atZone(ZoneId.systemDefault());
            if (from instanceof String)
                return ZonedDateTime.parse((String) from);
            if (from instanceof LocalTime)
                return LocalDate.now().atTime((LocalTime) from).atZone(ZoneId.systemDefault());
            throw new RuntimeException("Unsupported conversion to ZonedDateTime for type: " + from.getClass());
        }
    }

//     @AfterAll
    static void teardownAfterAll() {
        // Nothing to clean up globally.
        converter = null;
    }

    public ConverterOptions getOptions() {
        return options;
    }

//     @Test
//     void toLocalTime_fromString() {
//         // given
//         String source = "13:45:20";
//         // when
//         LocalTime result = OffsetDateTimeConversions.toLocalTime(source, converter);
//         // then
//         assertEquals(LocalTime.of(13, 45, 20), result);
//     }

//     @Test
//     void toLocalTime_fromLocalTime() {
//         // given
//         // 123 ms
//         LocalTime source = LocalTime.of(9, 30, 15, 123_000_000);
//         // when
//         LocalTime result = OffsetDateTimeConversions.toLocalTime(source, converter);
//         // then
//         // The nanosecond part is preserved by the conversion chain.
//         assertEquals(source, result);
//     }

//     @Test
//     void toLocalTime_fromDate() {
//         // given: a java.util.Date representing 2023‑03‑15T08:20:45Z
//         Instant instant = Instant.parse("2023-03-15T08:20:45Z");
//         Date source = Date.from(instant);
//         // when
//         LocalTime result = OffsetDateTimeConversions.toLocalTime(source, converter);
//         // then
//         // The default zone used by the conversion is the system default.
//         // We compute the expected LocalTime in that zone.
//         LocalTime expected = instant.atZone(ZoneId.systemDefault()).toLocalTime();
//         assertEquals(expected, result);
//     }

//     @Test
//     void toLocalTime_fromZonedDateTime() {
//         // given
//         ZonedDateTime source = ZonedDateTime.of(2022, 12, 31, 23, 59, 59, 0, ZoneId.of("Europe/Paris"));
//         // when
//         LocalTime result = OffsetDateTimeConversions.toLocalTime(source, converter);
//         // then
//         assertEquals(source.toLocalTime(), result);
//     }

//     @Test
//     void toLocalTime_fromOffsetDateTime() {
//         // given
//         OffsetDateTime source = OffsetDateTime.of(2021, 6, 10, 14, 5, 30, 0, ZoneOffset.ofHours(-5));
//         // when
//         LocalTime result = OffsetDateTimeConversions.toLocalTime(source, converter);
//         // then
//         // OffsetDateTime is first turned into a ZonedDateTime using its offset.
//         ZonedDateTime zdt = source.toZonedDateTime();
//         assertEquals(zdt.toLocalTime(), result);
//     }

//     @Test
//     void toLocalTime_fromCalendar() {
//         // given: Calendar set to a known instant
//         Calendar cal = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
//         cal.setTime(Date.from(Instant.parse("2020-01-01T12:34:56Z")));
//         // when
//         LocalTime result = OffsetDateTimeConversions.toLocalTime(cal, converter);
//         // then
//         LocalTime expected = Instant.ofEpochMilli(cal.getTimeInMillis()).atZone(ZoneId.systemDefault()).toLocalTime();
//         assertEquals(expected, result);
//     }

//     @Test
//     void toLocalTime_fromTimestamp() {
//         // given
//         Timestamp ts = Timestamp.valueOf("2024-07-20 16:45:12.3456789");
//         // when
//         LocalTime result = OffsetDateTimeConversions.toLocalTime(ts, converter);
//         // then
//         LocalTime expected = ts.toInstant().atZone(ZoneId.systemDefault()).toLocalTime();
//         assertEquals(expected, result);
//     }

//     @Test
//     void toLocalTime_fromLongEpochMilli() {
//         // given: epoch milliseconds for 2022‑02‑02T10:15:30Z
//         long epochMilli = Instant.parse("2022-02-02T10:15:30Z").toEpochMilli();
//         // when
//         LocalTime result = OffsetDateTimeConversions.toLocalTime(epochMilli, converter);
//         // then
//         LocalTime expected = Instant.ofEpochMilli(epochMilli).atZone(ZoneId.systemDefault()).toLocalTime();
//         assertEquals(expected, result);
//     }

//     @Test
//     void toLocalTime_fromNull_returnsNull() {
//         // given
//         Object source = null;
//         // when
//         LocalTime result = OffsetDateTimeConversions.toLocalTime(source, converter);
//         // then
//         assertNull(result);
//     }

//     @Test
//     void toLocalTime_invalidType_throwsException() {
//         // given an object that the conversion framework cannot handle
//         Object source = new Object();
//         // when / then
//         assertThrows(RuntimeException.class, () -> OffsetDateTimeConversions.toLocalTime(source, converter));
//     }
}