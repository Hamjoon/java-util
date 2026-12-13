package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import java.time.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.util.*;
import java.util.concurrent.atomic.AtomicLong;
import java.util.stream.Stream;
import org.junit.jupiter.params.provider.Arguments;
import java.sql.Timestamp;
import java.time.format.DateTimeParseException;
import org.junit.jupiter.api.extension.ExtendWith;
import java.sql.Time;
import static org.mockito.Mockito.*;
import java.lang.reflect.Constructor;

@ExtendWith(MockitoExtension.class)
class CalendarConversions_toLocalTime_Test {

    /**
     * Shared Converter instance used by all test methods.
     */
    private static Converter converter;

    /**
     * Shared real Converter used for the majority of test cases.
     */
    private static Converter realConverter;

    /**
     * Original default time‑zone – restored after all tests.
     */
    private static TimeZone originalDefaultZone;

    /**
     * Simple converter that parses a {@code String} into {@code LocalTime}.
     */
//     private static class StringToLocalTimeConverter extends Converter {

        StringToLocalTimeConverter() {
//             super(new ConverterOptions());
        }

        @Override
        public <T> T convert(Object source, Class<T> target) {
            if (source instanceof String && target == LocalTime.class) {
                @SuppressWarnings("unchecked")
                T result = (T) LocalTime.parse((String) source);
                return result;
            }
            return super.convert(source, target);
        }
    }

    /**
     * Converter that extracts the value associated with the key “time” from a {@code Map}.
     */
//     private static class MapToLocalTimeConverter extends Converter {

        MapToLocalTimeConverter() {
//             super(new ConverterOptions());
        }

        @Override
        public <T> T convert(Object source, Class<T> target) {
            if (source instanceof Map && target == LocalTime.class) {
                @SuppressWarnings("unchecked")
                Map<String, Object> map = (Map<String, Object>) source;
                Object timeObj = map.get("time");
                if (timeObj == null) {
                    throw new IllegalArgumentException("Map does not contain required key 'time'");
                }
                if (timeObj instanceof String) {
                    @SuppressWarnings("unchecked")
                    T result = (T) LocalTime.parse((String) timeObj);
                    return result;
                }
                throw new IllegalArgumentException("Value for key 'time' is not a String");
            }
            return super.convert(source, target);
        }
    }

    /**
     * Converter that always returns {@code null}. Used to test NPE propagation.
     */
//     private static class NullReturningConverter extends Converter {

        NullReturningConverter() {
//             super(new ConverterOptions());
        }

        @Override
        public <T> T convert(Object source, Class<T> target) {
            // deliberately return null
            return null;
        }
    }

    /**
     * Converter that throws an {@code IllegalStateException} for any conversion request.
     */
//     private static class ExceptionThrowingConverter extends Converter {

        ExceptionThrowingConverter() {
//             super(new ConverterOptions());
        }

        @Override
        public <T> T convert(Object source, Class<T> target) {
            throw new IllegalStateException("Intentional exception from test converter");
        }
    }

    @BeforeAll
    static void setupBeforeAll() {
        // Create a mock ConverterOptions (ConverterOptions is abstract)
        ConverterOptions options = mock(ConverterOptions.class);
        // Use reflection to invoke the non‑public constructor of Converter that accepts ConverterOptions
        Constructor<Converter> ctor = Converter.class.getDeclaredConstructor(ConverterOptions.class);
        ctor.setAccessible(true);
        converter = ctor.newInstance(options);
        originalDefaultZone = TimeZone.getDefault();
    }

    @AfterAll
    static void teardownAfterAll() {
        // Restore the original default zone to avoid side‑effects on other test classes.
        TimeZone.setDefault(originalDefaultZone);
        converter = null;
    }

    /**
     * Helper that invokes the focal method and returns the result.
     */
//     private static LocalTime invoke(Object source) {
//         return CalendarConversions.toLocalTime(source, conv);
//     }

    /**
     * Supplies arguments for the “various source types” group.
     */
    private static Stream<Arguments> sourceTypeProvider() {
        // mock that returns null for any conversion (used later)
        Converter nullReturningMock = mock(Converter.class);
        when(nullReturningMock.convert(any(), any())).thenReturn(null);
        // mock that always throws IllegalStateException
        Converter exceptionThrowingMock = mock(Converter.class);
        when(exceptionThrowingMock.convert(any(), any())).thenThrow(new IllegalStateException("Intentional exception from test converter"));
        return Stream.of(// LocalTime (identity conversion)
        Arguments.of(LocalTime.of(10, 15, 30), converter, LocalTime.of(10, 15, 30), null), // LocalDateTime
        Arguments.of(LocalDateTime.of(2023, 5, 17, 22, 45, 5), converter, LocalTime.of(22, 45, 5), null), // java.util.Date (UTC instant)
        Arguments.of(Date.from(Instant.parse("2023-03-01T08:20:15Z")), converter, LocalTime.of(8, 20, 15), null), // java.sql.Timestamp
        Arguments.of(Timestamp.valueOf("2022-12-31 23:59:59"), converter, LocalTime.of(23, 59, 59), null), // Calendar in UTC
        Arguments.of(createUtcCalendar(2021, Calendar.JUNE, 15, 14, 30, 0), converter, LocalTime.of(14, 30, 0), null), // Long epoch milli
        Arguments.of(Long.valueOf(Instant.parse("2020-01-01T05:05:05Z").toEpochMilli()), converter, LocalTime.of(5, 5, 5), null), // String via the real converter (behaviour defined by library)
        Arguments.of("13:45:20", converter, LocalTime.of(13, 45, 20), null), // Null source – expect null result
        Arguments.of(null, converter, null, null), // Unsupported type Boolean – expect IllegalArgumentException
        Arguments.of(Boolean.TRUE, converter, null, IllegalArgumentException.class), // Converter that returns null → NullPointerException
        Arguments.of("10:15:30", nullReturningMock, null, NullPointerException.class), // Converter that throws exception → IllegalStateException
        Arguments.of(LocalDateTime.of(2023, 1, 1, 10, 0, 0), exceptionThrowingMock, null, IllegalStateException.class));
    }

    /**
     * Supplies arguments for the “additional source types” group.
     */
    private static Stream<Arguments> additionalSourceProvider() {
        // Force UTC as the default zone for the relevant cases.
        TimeZone.setDefault(TimeZone.getTimeZone("UTC"));
        return Stream.of(// ZonedDateTime during DST transition (Europe/Paris)
        Arguments.of(ZonedDateTime.of(2022, 10, 30, 1, 30, 0, 0, ZoneId.of("Europe/Paris")), converter, LocalTime.of(1, 30, 0), null), // OffsetDateTime with negative offset
        Arguments.of(OffsetDateTime.of(2022, 10, 30, 1, 30, 0, 0, ZoneOffset.ofHours(-5)), converter, LocalTime.of(1, 30, 0), null), // Instant when default zone is UTC
        Arguments.of(Instant.parse("2023-01-01T00:00:00Z"), converter, LocalTime.of(0, 0, 0), null), // java.util.Date at epoch (0L)
        Arguments.of(new Date(0L), converter, LocalTime.of(0, 0, 0), null), // Long.MIN_VALUE – out of range → DateTimeException
        Arguments.of(Long.MIN_VALUE, converter, null, DateTimeException.class), // Long.MAX_VALUE – out of range → DateTimeException
        Arguments.of(Long.MAX_VALUE, converter, null, DateTimeException.class), // BigDecimal epoch millis (2021‑06‑01T00:00:00Z)
        Arguments.of(new BigDecimal("1622505600000"), converter, LocalTime.of(0, 0, 0), null), // BigInteger epoch millis
        Arguments.of(new BigInteger("1622505600000"), converter, LocalTime.of(0, 0, 0), null), // AtomicLong holding epoch millis
        Arguments.of(new AtomicLong(1622505600000L), converter, LocalTime.of(0, 0, 0), null), // Map with key “time”
        Arguments.of(Collections.singletonMap("time", "15:45:30"), converter, LocalTime.of(15, 45, 30), null), // LocalDate – should become start‑of‑day
        Arguments.of(LocalDate.of(2023, 4, 1), converter, LocalTime.of(0, 0, 0), null), // java.sql.Time
        Arguments.of(Time.valueOf("12:34:56"), converter, LocalTime.of(12, 34, 56), null), // Invalid time string – parsing exception
        Arguments.of("25:00:00", converter, null, DateTimeParseException.class));
    }

    /**
     * Supplies arguments for the “null converter handling” group.
     */
    private static Stream<Arguments> nullConverterProvider() {
        return Stream.of(Arguments.of(LocalTime.of(12, 0, 0), null, NullPointerException.class));
    }

    /**
     * Supplies arguments for the “unsupported source types” group.
     */
    private static Stream<Arguments> unsupportedSourceProvider() {
        return Stream.of(Arguments.of(Float.valueOf(3.14f), IllegalArgumentException.class), Arguments.of(Character.valueOf('A'), IllegalArgumentException.class));
    }

    /**
     * Supplies arguments for the “converter throws exception” group.
     */
    private static Stream<Arguments> converterThrowsProvider() {
        Converter exceptionMock = mock(Converter.class);
        when(exceptionMock.convert(any(), any())).thenThrow(new IllegalStateException("Intentional exception from test converter"));
        return Stream.of(Arguments.of(LocalDateTime.of(2023, 1, 1, 10, 0, 0), exceptionMock, IllegalStateException.class));
    }

    /**
     * Supplies arguments for the “numeric out‑of‑range values” group.
     */
    private static Stream<Arguments> numericOutOfRangeProvider() {
        return Stream.of(Arguments.of(new BigDecimal("9223372036854775808"), DateTimeException.class), Arguments.of(new BigInteger("-9223372036854775809"), DateTimeException.class));
    }

    /**
     * Supplies arguments for the “map missing required key” group.
     */
    private static Stream<Arguments> mapMissingKeyProvider() {
        return Stream.of(Arguments.of(Collections.singletonMap("notTime", "12:00:00"), converter, IllegalArgumentException.class));
    }

    /**
     * Utility to create a UTC {@link Calendar} set to the supplied date‑time fields.
     */
    private static Calendar createUtcCalendar(int year, int month, int day, int hour, int minute, int second) {
        Calendar cal = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
        cal.set(year, month, day, hour, minute, second);
        cal.set(Calendar.MILLISECOND, 0);
        return cal;
    }

//     @Test
//     void toLocalTime_fromDate() {
//         // 2021‑01‑01T12:34:56.789Z
//         Instant instant = Instant.ofEpochMilli(1609502096789L);
//         Date date = Date.from(instant);
//         // Expected LocalTime in the system default zone
//         LocalTime expected = instant.atZone(ZoneId.systemDefault()).toLocalTime();
//         LocalTime actual = invoke(date, converter);
//         assertEquals(expected, actual, "LocalTime derived from java.util.Date should match expected value");
//     }

//     @Test
//     void toLocalTime_fromTimestamp() {
//         // 2022‑03‑15T08:15:30.123Z
//         Instant instant = Instant.ofEpochMilli(1647326130123L);
//         Timestamp ts = Timestamp.from(instant);
//         LocalTime expected = instant.atZone(ZoneId.systemDefault()).toLocalTime();
//         LocalTime actual = invoke(ts, converter);
//         assertEquals(expected, actual);
//     }

//     @Test
//     void toLocalTime_fromLocalDateTime() {
//         LocalDateTime ldt = LocalDateTime.of(2020, Month.FEBRUARY, 29, 23, 45, 12, 345_000_000);
//         LocalTime expected = ldt.atZone(ZoneId.systemDefault()).toLocalTime();
//         LocalTime actual = invoke(ldt, converter);
//         assertEquals(expected, actual);
//     }

//     @Test
//     void toLocalTime_fromOffsetDateTime() {
//         OffsetDateTime odt = OffsetDateTime.of(2023, 7, 4, 14, 30, 0, 0, ZoneOffset.ofHours(-5));
//         LocalTime expected = odt.toZonedDateTime().toLocalTime();
//         LocalTime actual = invoke(odt, converter);
//         assertEquals(expected, actual);
//     }

//     @Test
//     void toLocalTime_fromZonedDateTime() {
//         ZonedDateTime zdt = ZonedDateTime.of(2024, 12, 31, 23, 59, 59, 0, ZoneId.of("Europe/Paris"));
//         LocalTime expected = zdt.toLocalTime();
//         LocalTime actual = invoke(zdt, converter);
//         assertEquals(expected, actual);
//     }

//     @Test
//     void toLocalTime_fromCalendar() {
//         // Create a Calendar in the system default time‑zone with a known instant.
//         Calendar cal = new GregorianCalendar(TimeZone.getTimeZone(ZoneId.systemDefault()));
//         cal.setTimeInMillis(1650000000123L);
//         Instant instant = Instant.ofEpochMilli(cal.getTimeInMillis());
//         LocalTime expected = instant.atZone(ZoneId.systemDefault()).toLocalTime();
//         LocalTime actual = invoke(cal, converter);
//         assertEquals(expected, actual);
//     }

//     @Test
//     void toLocalTime_fromLongEpochMilli() {
//         long epochMilli = 1678901234567L;
//         Instant instant = Instant.ofEpochMilli(epochMilli);
//         LocalTime expected = instant.atZone(ZoneId.systemDefault()).toLocalTime();
//         LocalTime actual = invoke(epochMilli, converter);
//         assertEquals(expected, actual);
//     }

//     @Test
//     void toLocalTime_fromNull_returnsNull() {
//         assertNull(invoke(null, converter), "Converting a null source should result in null");
//     }

//     @ParameterizedTest(name = "{index}: convert {0} expecting {2}")
//     @MethodSource("sourceTypeProvider")
//     void toLocalTime_variousSources(Object source, Converter conv, LocalTime expected, Class<? extends Throwable> expectedException) {
//         if (expectedException != null) {
//             assertThrows(expectedException, () -> invoke(source, conv));
//         } else {
//             LocalTime actual = invoke(source, conv);
//             assertEquals(expected, actual);
//         }
//     }

//     @ParameterizedTest(name = "{index}: convert {0} expecting {2}")
//     @MethodSource("additionalSourceProvider")
//     void toLocalTime_additionalSources(Object source, Converter conv, LocalTime expected, Class<? extends Throwable> expectedException) {
//         if (expectedException != null) {
//             assertThrows(expectedException, () -> invoke(source, conv));
//         } else {
//             LocalTime actual = invoke(source, conv);
//             assertEquals(expected, actual);
//         }
//     }

//     @ParameterizedTest
//     @MethodSource("nullConverterProvider")
//     void toLocalTime_nullConverter(Object source, Converter conv, Class<? extends Throwable> expectedException) {
//         assertThrows(expectedException, () -> invoke(source, conv));
//     }

//     @ParameterizedTest
//     @MethodSource("unsupportedSourceProvider")
//     void toLocalTime_unsupportedSource(Object source, Class<? extends Throwable> expectedException) {
//         assertThrows(expectedException, () -> invoke(source, converter));
//     }

//     @ParameterizedTest
//     @MethodSource("converterThrowsProvider")
//     void toLocalTime_converterThrows(Object source, Converter conv, Class<? extends Throwable> expectedException) {
//         assertThrows(expectedException, () -> invoke(source, conv));
//     }

//     @ParameterizedTest
//     @MethodSource("numericOutOfRangeProvider")
//     void toLocalTime_numericOutOfRange(Object source, Class<? extends Throwable> expectedException) {
//         assertThrows(expectedException, () -> invoke(source, converter));
//     }

//     @ParameterizedTest
//     @MethodSource("mapMissingKeyProvider")
//     void toLocalTime_mapMissingKey(Object source, Converter conv, Class<? extends Throwable> expectedException) {
//         assertThrows(expectedException, () -> invoke(source, conv));
//     }
}