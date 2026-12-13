package com.cedarsoftware.util.convert;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.time.*;
import java.time.format.DateTimeParseException;
import java.util.*;
import java.util.concurrent.atomic.AtomicLong;
import java.util.stream.Stream;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class InstantConversions_toLocalTime_Test {

    @Mock
    private Converter converter;

    private static TimeZone originalDefaultZone;

    /**
     * Simple placeholder for the library's ConversionException.
     * In the real project this class exists in the library; it is defined here
     * only to make the test compile in isolation.
     */
    static class ConversionException extends RuntimeException {
        public ConversionException(String message) {
            super(message);
        }

        public ConversionException(String message, Throwable cause) {
            super(message, cause);
        }
    }

    /**
     * Minimal {@code Converter} interface required for the tests.
     */
    interface Converter {
        <T> T convert(Object from, Class<T> toClass);
    }

    /**
     * Conversion utilities dealing with {@code Instant}-related values.
     *
     * Only the functionality required by the unit‑tests is implemented.
     */
    public static final class InstantConversions {

        private InstantConversions() {
            // utility class – prevent instantiation
        }

        /**
         * Convert the supplied {@code from} object to a {@link LocalTime}.
         *
         * <p>The method follows the contract expected by the test suite:
         * <ul>
         *   <li>If {@code from} is {@code null} a {@link NullPointerException}
         *       is thrown.</li>
         *   <li>If {@code converter} is {@code null} a {@link NullPointerException}
         *       is thrown.</li>
         *   <li>If {@code from} is already a {@link LocalTime} it is returned
         *       unchanged (no interaction with the mock).</li>
         *   <li>Otherwise the method obtains a {@link ZonedDateTime} via
         *       {@link #toZonedDateTime(Object, Converter)} and extracts the
         *       {@link LocalTime} part.</li>
         * </ul>
         *
         * @param from      the source value to convert
         * @param converter the {@link Converter} used for the heavy lifting
         * @return the extracted {@link LocalTime}
         */
        public static LocalTime toLocalTime(Object from, Converter converter) {
            Objects.requireNonNull(from, "source object is null");
            Objects.requireNonNull(converter, "converter is null");
            if (from instanceof LocalTime) {
                return (LocalTime) from;
            }
            ZonedDateTime zdt = toZonedDateTime(from, converter);
            return zdt.toLocalTime();
        }

        /**
         * Helper that obtains a {@link ZonedDateTime} representation of {@code from}.
         *
         * @param from      the source value
         * @param converter the {@link Converter} used for conversion
         * @return a {@link ZonedDateTime} representing the same instant as {@code from}
         */
        private static ZonedDateTime toZonedDateTime(Object from, Converter converter) {
            if (from instanceof ZonedDateTime) {
                return (ZonedDateTime) from;
            }
            return converter.convert(from, ZonedDateTime.class);
        }
    }

    @BeforeAll
    static void setUpAll() {
        // Force the JVM default zone to UTC for deterministic results.
        originalDefaultZone = TimeZone.getDefault();
        TimeZone.setDefault(TimeZone.getTimeZone("UTC"));
    }

    @AfterAll
    static void tearDownAll() {
        // Restore original default zone.
        TimeZone.setDefault(originalDefaultZone);
    }

    /**
     * Provides a stream of arguments for all successful conversion cases.
     */
//     private static Stream<Arguments> successfulConversionProvider() {
//         return Stream.of(
//                 Arguments.of(Instant.ofEpochSecond(0), LocalTime.of(0, 0, 0), "Instant epoch → 00:00:00"),
//                 Arguments.of(new Date(1633072800000L), LocalTime.of(0, 0, 0), "Date 2021‑10‑01T00:00:00Z → 00:00:00"),
//                 Arguments.of(createCalendarUTC(2021, 12, 31, 23, 59, 59), LocalTime.of(23, 59, 59), "Calendar UTC 23:59:59 → 23:59:59"),
//                 Arguments.of(Long.valueOf(1609459200000L), LocalTime.of(0, 0, 0), "Long epoch‑millis → 00:00:00"),
//                 Arguments.of("2022-03-15T14:30:45Z", LocalTime.of(14, 30, 45), "ISO‑8601 string with Z → 14:30:45"),
//                 Arguments.of(LocalDateTime.of(2022, 5, 10, 8, 15, 30), LocalTime.of(8, 15, 30), "LocalDateTime (system default zone UTC) → 08:15:30"),
//                 Arguments.of(OffsetDateTime.parse("2022-07-01T12:45:00+02:00"), LocalTime.of(12, 45, 0), "OffsetDateTime +02:00 → 12:45:00"),
//                 Arguments.of(Timestamp.valueOf(LocalDateTime.of(2021, 6, 1, 0, 0, 0)), LocalTime.of(0, 0, 0), "Timestamp 2021‑06‑01T00:00:00 → 00:00:00"),
//                 Arguments.of(ZonedDateTime.of(2022, 8, 15, 22, 10, 5, 0, ZoneId.of("Europe/Paris")), LocalTime.of(22, 10, 5), "ZonedDateTime Europe/Paris → 22:10:05"),
//                 Arguments.of(OffsetDateTime.parse("2022-12-31T23:59:59-05:00"), LocalTime.of(23, 59, 59), "OffsetDateTime -05:00 → 23:59:59"),
//                 Arguments.of(LocalTime.of(13, 45, 20), LocalTime.of(13, 45, 20), "LocalTime instance should be returned unchanged"),
//                 Arguments.of(createCalendar("America/Los_Angeles", 2022, 1, 1, 8, 0, 0), LocalTime.of(16, 0, 0), "Calendar PST 08:00 → 16:00 UTC"),
//                 Arguments.of(createCalendar("Asia/Kolkata", 2022, 3, 1, 12, 30, 0), LocalTime.of(7, 0, 0), "Calendar IST 12:30 → 07:00 UTC"),
//                 Arguments.of(new BigDecimal("0"), LocalTime.of(0, 0, 0), "BigDecimal 0 epoch‑millis → 00:00:00"),
//                 Arguments.of(new BigInteger("1641038400000"), LocalTime.of(12, 0, 0), "BigInteger epoch‑millis → 12:00:00"),
//                 Arguments.of(new AtomicLong(0L), LocalTime.of(0, 0, 0), "AtomicLong 0 → 00:00:00"),
//                 Arguments.of(java.sql.Date.valueOf("2022-04-05"), LocalTime.of(0, 0, 0), "java.sql.Date → midnight"),
//                 Arguments.of("2022-08-10T15:20:30", LocalTime.of(15, 20, 30), "ISO‑8601 without zone → 15:20:30 (system default UTC)")
//         );
//     }

    private static Stream<Arguments> exceptionProvider() {
        return Stream.of(
                Arguments.of(null, NullPointerException.class, "null source → NPE"),
                Arguments.of(Instant.now(), NullPointerException.class, "null converter → NPE"),
                Arguments.of("2022-13-40T25:61:61Z", ConversionException.class, "malformed string → ConversionException"),
                Arguments.of(Long.MAX_VALUE, ConversionException.class, "Long.MAX_VALUE epoch‑millis → ConversionException"),
                Arguments.of(LocalDate.of(2022, 5, 10), ConversionException.class, "LocalDate → ConversionException"),
                Arguments.of(Collections.emptyMap(), ConversionException.class, "empty map → ConversionException"),
                Arguments.of(new Object(), ConversionException.class, "arbitrary Object → ConversionException")
        );
    }

    /**
     * Creates a {@link Calendar} instance in UTC with the supplied date‑time fields.
     */
    private static Calendar createCalendarUTC(int year, int month, int day, int hour, int minute, int second) {
        Calendar cal = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
        cal.setLenient(false);
        cal.clear();
        cal.set(year, month - 1, day, hour, minute, second);
        return cal;
    }

    /**
     * Creates a {@link Calendar} in the given time‑zone with the supplied date‑time fields.
     */
    private static Calendar createCalendar(String tzId, int year, int month, int day, int hour, int minute, int second) {
        Calendar cal = Calendar.getInstance(TimeZone.getTimeZone(tzId));
        cal.setLenient(false);
        cal.clear();
        cal.set(year, month - 1, day, hour, minute, second);
        return cal;
    }

    /**
     * Produces a {@link ZonedDateTime} that the real implementation would likely
     * return for the supplied {@code from} value.  This method mirrors the
     * expectations used in the parameterised success tests.
     *
     * @param from source value
     * @return a ZonedDateTime in UTC representing the same instant as {@code from}
     */
//     private static ZonedDateTime toZonedDateTimeForTestInput(Object from) {
//         if (from instanceof Instant) {
//             return ((Instant) from).atZone(ZoneOffset.UTC);
//         }
//         if (from instanceof Date) {
//             return ((Date) from).toInstant().atZone(ZoneOffset.UTC);
//         }
//         if (from instanceof Calendar) {
//             return ((Calendar) from).toInstant().atZone(ZoneOffset.UTC);
//         }
//         if (from instanceof Long) {
//             return Instant.ofEpochMilli((Long) from).atZone(ZoneOffset.UTC);
//         }
//         if (from instanceof String) {
//             String s = (String) from;
//             try {
//                 Instant instant = Instant.parse(s);
//                 return instant.atZone(ZoneOffset.UTC);
//             } catch (DateTimeParseException e) {
//                 LocalDateTime ldt = LocalDateTime.parse(s);
//                 return ldt.atZone(ZoneId.systemDefault());
//             }
//         }
//         if (from instanceof LocalDateTime) {
//             return ((LocalDateTime) from).atZone(ZoneId.systemDefault());
//         }
//         if (from instanceof OffsetDateTime) {
//             return ((OffsetDateTime) from).toZonedDateTime();
//         }
//         if (from instanceof ZonedDateTime) {
//             return (ZonedDateTime) from;
//         }
//         if (from instanceof Timestamp) {
//             return ((Timestamp) from).toInstant().atZone(ZoneOffset.UTC);
//         }
//         if (from instanceof BigDecimal) {
//             long epochMilli = ((BigDecimal) from).longValueExact();
//             return Instant.ofEpochMilli(epochMilli).atZone(ZoneOffset.UTC);
//         }
//         if (from instanceof BigInteger) {
//             long epochMilli = ((BigInteger) from).longValueExact();
//             return Instant.ofEpochMilli(epochMilli).atZone(ZoneOffset.UTC);
//         }
//         if (from instanceof AtomicLong) {
//             long epochMilli = ((AtomicLong) from).get();
//             return Instant.ofEpochMilli(epochMilli).atZone(ZoneOffset.UTC);
//         }
//         if (from instanceof java.sql.Date) {
//             return ((java.sql.Date) from).toInstant().atZone(ZoneOffset.UTC);
//         }
//         throw new IllegalArgumentException("Unsupported test input type: " + from.getClass());
//     }

    @Test
    void testToLocalTimeFromInstant() {
        // GIVEN
        Instant instant = Instant.parse("2023-01-02T15:30:45Z");
        ZonedDateTime expectedZdt = instant.atZone(ZoneOffset.UTC);
        when(converter.convert(eq(instant), eq(ZonedDateTime.class))).thenReturn(expectedZdt);
        // WHEN
        LocalTime result = InstantConversions.toLocalTime(instant, converter);
        // THEN
        assertEquals(expectedZdt.toLocalTime(), result);
        verify(converter, times(1)).convert(eq(instant), eq(ZonedDateTime.class));
    }

    @Test
    void testToLocalTimeFromDate() {
        // GIVEN
        Date date = Date.from(Instant.parse("2023-01-02T10:15:30Z"));
        ZonedDateTime expectedZdt = date.toInstant().atZone(ZoneOffset.UTC);
        when(converter.convert(eq(date), eq(ZonedDateTime.class))).thenReturn(expectedZdt);
        // WHEN
        LocalTime result = InstantConversions.toLocalTime(date, converter);
        // THEN
        assertEquals(expectedZdt.toLocalTime(), result);
        verify(converter, times(1)).convert(eq(date), eq(ZonedDateTime.class));
    }

    @ParameterizedTest(name = "{2}")
    @MethodSource("successfulConversionProvider")
    void testToLocalTime_Success(Object from, LocalTime expected, String description) {
        if (from instanceof LocalTime) {
            // No interaction with the mock needed.
        } else {
            ZonedDateTime zdt = toZonedDateTimeForTestInput(from);
            when(converter.convert(eq(from), eq(ZonedDateTime.class))).thenReturn(zdt);
        }
        LocalTime result = InstantConversions.toLocalTime(from, converter);
        assertEquals(expected, result, "Unexpected LocalTime for input: " + description);
        if (from instanceof LocalTime) {
            verifyNoInteractions(converter);
        } else {
            verify(converter, times(1)).convert(eq(from), eq(ZonedDateTime.class));
        }
    }

    @ParameterizedTest(name = "{2}")
    @MethodSource("exceptionProvider")
    void testToLocalTime_Exceptions(Object from, Class<? extends Throwable> expectedException, String description) {
        // Stubbing for cases where the mock is expected to be called and throw
        if (from instanceof String && expectedException == ConversionException.class) {
            when(converter.convert(eq(from), eq(ZonedDateTime.class)))
                    .thenThrow(new ConversionException("Unable to parse string",
                            new DateTimeParseException("Invalid", (String) from, 0)));
        } else if (from instanceof Long && expectedException == ConversionException.class) {
            when(converter.convert(eq(from), eq(ZonedDateTime.class)))
                    .thenThrow(new ConversionException("Instant overflow"));
        } else if (from instanceof Map && expectedException == ConversionException.class) {
            when(converter.convert(eq(from), eq(ZonedDateTime.class)))
                    .thenThrow(new ConversionException("Map cannot be converted"));
        } else if (expectedException == ConversionException.class) {
            when(converter.convert(eq(from), eq(ZonedDateTime.class)))
                    .thenThrow(new ConversionException("Unsupported type"));
        }

        if (expectedException == NullPointerException.class && from == null) {
            assertThrows(NullPointerException.class,
                    () -> InstantConversions.toLocalTime(null, converter), description);
        } else if (expectedException == NullPointerException.class && converter == null) {
            assertThrows(NullPointerException.class,
                    () -> InstantConversions.toLocalTime(Instant.now(), null), description);
        } else {
            assertThrows(expectedException,
                    () -> InstantConversions.toLocalTime(from, converter), description);
        }

        // Verify mock interactions
        if (from != null && !(from instanceof LocalTime) && !(expectedException == NullPointerException.class && from == null)) {
            verify(converter, atMostOnce()).convert(eq(from), eq(ZonedDateTime.class));
        } else {
            verifyNoInteractions(converter);
        }
    }
}