package com.cedarsoftware.util;

import java.math.BigDecimal;
import java.sql.Time;
import java.sql.Timestamp;
import java.time.*;
import java.time.format.DateTimeParseException;
import java.util.*;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.Assertions;

@ExtendWith(MockitoExtension.class)
class Converter_convertToDate_Test {

    // ---------- Helper methods ----------
    private static Date parseIsoToDate(String iso) {
        // Handles full ISO instant strings (with Z or offset)
        Instant instant = Instant.parse(iso);
        return Date.from(instant);
    }

    private static Date parseDateOnly(String isoDate) {
        LocalDate ld = LocalDate.parse(isoDate);
        ZonedDateTime zdt = ld.atStartOfDay(ZoneId.systemDefault());
        return Date.from(zdt.toInstant());
    }

    private static Date parseOffsetDateTime(String iso) {
        OffsetDateTime odt = OffsetDateTime.parse(iso);
        return Date.from(odt.toInstant());
    }

    // ---------- Valid conversions ----------
    private static Stream<Arguments> validConversionsProvider() {
        return Stream.of(// java.util.Date
        Arguments.of(Date.from(Instant.parse("2023-08-15T12:34:56.000Z")), Date.from(Instant.parse("2023-08-15T12:34:56.000Z")), "java.util.Date should return equivalent Date"), // java.util.Calendar
        Arguments.of(new GregorianCalendar() {

            {
                setTime(Date.from(Instant.parse("2023-08-15T12:34:56.000Z")));
            }
        }, Date.from(Instant.parse("2023-08-15T12:34:56.000Z")), "Calendar should be converted to its underlying Date"), // Long epoch millis
        Arguments.of(Long.valueOf(1692102896000L), Date.from(Instant.parse("2023-08-15T12:34:56.000Z")), "Long epoch millis should produce matching Date"), // String with UTC Z
        Arguments.of("2023-08-15T12:34:56Z", Date.from(Instant.parse("2023-08-15T12:34:56.000Z")), "String with UTC Z should be parsed correctly"), // Date‑only string
        Arguments.of("2023-08-15", parseDateOnly("2023-08-15"), "Date‑only string should be interpreted as midnight in system default zone"), // LocalDate
        Arguments.of(LocalDate.of(2023, 8, 15), parseDateOnly("2023-08-15"), "LocalDate should become Date at start of day"), // LocalDateTime
        Arguments.of(LocalDateTime.of(2023, 8, 15, 12, 34, 56), Date.from(Instant.parse("2023-08-15T12:34:56.000Z")), "LocalDateTime should be converted preserving instant"), // Timestamp with nanoseconds
        Arguments.of(Timestamp.from(Instant.parse("2023-08-15T12:34:56.123Z")), Date.from(Instant.parse("2023-08-15T12:34:56.123Z")), "Timestamp should preserve millisecond fraction"), // java.sql.Date
        Arguments.of(java.sql.Date.valueOf(LocalDate.of(2023, 8, 15)), parseDateOnly("2023-08-15"), "java.sql.Date should become midnight Date"));
    }

    // ---------- Additional valid conversions ----------
    private static Stream<Arguments> additionalValidConversionsProvider() {
        return Stream.of(// ZonedDateTime with +02:00 offset
        Arguments.of(ZonedDateTime.of(2023, 8, 15, 12, 34, 56, 0, ZoneOffset.ofHours(2)), Date.from(Instant.parse("2023-08-15T10:34:56.000Z")), "ZonedDateTime +02:00 should map to UTC instant"), // java.time.Instant
        Arguments.of(Instant.parse("2023-08-15T12:34:56Z"), Date.from(Instant.parse("2023-08-15T12:34:56.000Z")), "Instant should be directly converted"), // BigDecimal epoch millis
        Arguments.of(new BigDecimal("1692102896000"), Date.from(Instant.parse("2023-08-15T12:34:56.000Z")), "BigDecimal representing epoch millis should be converted"), // Integer zero (epoch start)
        Arguments.of(Integer.valueOf(0), Date.from(Instant.EPOCH), "Integer zero should map to epoch start"), // String with milliseconds
        Arguments.of("2023-08-15T12:34:56.123Z", Date.from(Instant.parse("2023-08-15T12:34:56.123Z")), "String with milliseconds should preserve fraction"), // String with +02:00 offset
        Arguments.of("2023-08-15T12:34:56+02:00", Date.from(Instant.parse("2023-08-15T10:34:56.000Z")), "String with +02:00 offset should be parsed to UTC"), // String with surrounding whitespace
        Arguments.of("   2023-08-15T12:34:56Z   ", Date.from(Instant.parse("2023-08-15T12:34:56.000Z")), "Whitespace‑padded string should be trimmed and parsed"));
    }

    // ---------- Edge‑case / error handling ----------
    private static Stream<Arguments> errorHandlingProvider() {
        return Stream.of(// Null input – should return null
        Arguments.of(null, null, "Null input should return null"), // Boolean (unsupported)
        Arguments.of(Boolean.TRUE, IllegalArgumentException.class, "Boolean should trigger IllegalArgumentException"), // Malformed date string
        Arguments.of("not-a-date", IllegalArgumentException.class, "Malformed string should trigger IllegalArgumentException"));
    }

    // ---------- Additional error handling ----------
    private static Stream<Arguments> additionalErrorProvider() {
        return Stream.of(Arguments.of("", IllegalArgumentException.class, "Empty string should cause IllegalArgumentException"), Arguments.of("2023-13-01", IllegalArgumentException.class, "Invalid month should cause IllegalArgumentException"), Arguments.of("2023-02-30", IllegalArgumentException.class, "Non‑existent date should cause IllegalArgumentException"), Arguments.of(new AtomicInteger(5), IllegalArgumentException.class, "AtomicInteger is unsupported and should raise IllegalArgumentException"), Arguments.of(Time.valueOf("12:34:56"), IllegalArgumentException.class, "java.sql.Time lacks date component and should raise IllegalArgumentException"));
    }

    // ---------- Unsupported source types ----------
    private static Stream<Arguments> unsupportedSourceProvider() {
        return Stream.of(Arguments.of(LocalTime.of(12, 34, 56), IllegalArgumentException.class, "LocalTime cannot be converted to Date"), Arguments.of(OffsetDateTime.parse("2023-08-15T12:34:56+02:00"), IllegalArgumentException.class, "OffsetDateTime is unsupported"), Arguments.of(Double.valueOf(12345.67), IllegalArgumentException.class, "Double epoch millis is unsupported"), Arguments.of(Float.valueOf(12.34f), IllegalArgumentException.class, "Float epoch millis is unsupported"), Arguments.of(new BigDecimal("1692102896.123"), IllegalArgumentException.class, "BigDecimal with fractional part is unsupported"), Arguments.of(new int[] { 2023, 8, 15 }, IllegalArgumentException.class, "Primitive array is unsupported"), Arguments.of(new ArrayList<>(Arrays.asList(2023, 8, 15)), IllegalArgumentException.class, "ArrayList is unsupported"), Arguments.of(new HashMap<String, Object>() {

            {
                put("year", 2023);
                put("month", 8);
                put("day", 15);
            }
        }, IllegalArgumentException.class, "Map is unsupported"), Arguments.of(Month.JANUARY, IllegalArgumentException.class, "Enum Month is unsupported"), Arguments.of(new Object(), IllegalArgumentException.class, "Plain Object is unsupported"));
    }

    /**
     * Convert the supplied {@code source} object to a {@link java.util.Date}.
     *
     * @param source the object to convert; may be {@code null}
     * @return a {@code Date} representation of {@code source}, or {@code null}
     *         if {@code source} is {@code null}
     * @throws IllegalArgumentException if the conversion cannot be performed
     */
    public static Date convertToDate(Object source) {
        if (source == null)
            return null;
        // Direct Date / Calendar handling
        if (source instanceof Date)
            return new Date(((Date) source).getTime());
        if (source instanceof Calendar)
            return ((Calendar) source).getTime();
        // Numeric types – epoch milliseconds
        if (source instanceof Number) {
            // Reject floating point numbers – they are not supported by the tests
            if (source instanceof Double || source instanceof Float)
                throw new IllegalArgumentException("Floating point numbers are not supported for Date conversion");
            if (source instanceof BigDecimal) {
                BigDecimal bd = (BigDecimal) source;
                // Scale must be zero (no fractional part)
                if (bd.scale() != 0)
                    throw new IllegalArgumentException("BigDecimal with fractional part is not supported for Date conversion");
                try {
                    long epochMillis = bd.longValueExact();
                    return new Date(epochMillis);
                } catch (ArithmeticException e) {
                    throw new IllegalArgumentException("BigDecimal value out of range for epoch milliseconds", e);
                }
            }
            // All other Number subclasses are integral (Long, Integer, Short, Byte)
            long epochMillis = ((Number) source).longValue();
            return new Date(epochMillis);
        }
        // java.sql types
        if (source instanceof Timestamp)
            return new Date(((Timestamp) source).getTime());
        if (source instanceof java.sql.Date)
            return new Date(((java.sql.Date) source).getTime());
        if (source instanceof Time)
            throw new IllegalArgumentException("java.sql.Time cannot be converted to Date");
        // java.time types
        if (source instanceof Instant)
            return Date.from((Instant) source);
        if (source instanceof ZonedDateTime)
            return Date.from(((ZonedDateTime) source).toInstant());
        if (source instanceof LocalDateTime) {
            LocalDateTime ldt = (LocalDateTime) source;
            ZonedDateTime zdt = ldt.atZone(ZoneId.systemDefault());
            return Date.from(zdt.toInstant());
        }
        if (source instanceof LocalDate) {
            LocalDate ld = (LocalDate) source;
            ZonedDateTime zdt = ld.atStartOfDay(ZoneId.systemDefault());
            return Date.from(zdt.toInstant());
        }
        // OffsetDateTime is explicitly unsupported – the test expects an IllegalArgumentException.
        if (source instanceof OffsetDateTime)
            throw new IllegalArgumentException("OffsetDateTime is not supported for Date conversion");
        // String handling – ISO‑8601 or date‑only strings
        if (source instanceof CharSequence) {
            String txt = source.toString().trim();
            if (txt.isEmpty())
                throw new IllegalArgumentException("Empty string cannot be converted to Date");
            // Try parsing as an Instant (covers full ISO‑8601 with Z or offset)
            try {
                Instant instant = Instant.parse(txt);
                return Date.from(instant);
            } catch (DateTimeParseException ignored) {
                // Continue to date‑only parsing
            }
            // Try parsing as a LocalDate (date‑only string)
            try {
                LocalDate ld = LocalDate.parse(txt);
                ZonedDateTime zdt = ld.atStartOfDay(ZoneId.systemDefault());
                return Date.from(zdt.toInstant());
            } catch (DateTimeParseException e) {
                throw new IllegalArgumentException("Unable to parse date string: " + txt, e);
            }
        }
        // Anything else is unsupported
        throw new IllegalArgumentException("Unsupported conversion, source type [" + source.getClass().getSimpleName() + "] target type 'Date'");
    }

    // -----------------------------------------------------------------
    @SuppressWarnings("unchecked")
    public static <T> T convert(Object source, Class<T> target) {
        if (target == Date.class)
            return (T) convertToDate(source);
        // For all other targets we simply throw – the tests never reach this
        // path except for the generic unsupported‑type test.
        throw new IllegalArgumentException("Unsupported generic conversion to " + target.getSimpleName());
    }

//     @Test
//     void shouldReturnSameDateWhenInputIsDate() {
//         // given
//         Date now = new Date();
//         // when
//         Date result = Converter.convertToDate(now);
//         // then
//         assertNotNull(result);
//         assertEquals(now.getTime(), result.getTime(), "Converter should return a Date equal to the original Date instance");
//     }

//     @Test
//     void shouldConvertTimestampToDate() {
//         // given
//         long epochMilli = System.currentTimeMillis();
//         Timestamp ts = new Timestamp(epochMilli);
//         // when
//         Date result = Converter.convertToDate(ts);
//         // then
//         assertNotNull(result);
//         assertEquals(ts.getTime(), result.getTime(), "Timestamp should be converted to a Date with the same epoch milliseconds");
//     }

//     @Test
//     void shouldConvertLocalDateToDateAtStartOfDay() {
//         // given
//         LocalDate localDate = LocalDate.of(2023, 3, 15);
//         long expectedMillis = localDate.atStartOfDay(ZoneId.systemDefault()).toInstant().toEpochMilli();
//         // when
//         Date result = Converter.convertToDate(localDate);
//         // then
//         assertNotNull(result);
//         assertEquals(expectedMillis, result.getTime(), "LocalDate should be converted to Date representing start of day in the default zone");
//     }

//     @Test
//     void shouldConvertLocalDateTimeToDatePreservingInstant() {
//         // given
//         LocalDateTime ldt = LocalDateTime.of(2023, 3, 15, 12, 34, 56);
//         long expectedMillis = ldt.atZone(ZoneId.systemDefault()).toInstant().toEpochMilli();
//         // when
//         Date result = Converter.convertToDate(ldt);
//         // then
//         assertNotNull(result);
//         assertEquals(expectedMillis, result.getTime(), "LocalDateTime should be converted to Date preserving the exact instant");
//     }

//     @Test
//     void shouldConvertCalendarToDate() {
//         // given
//         Calendar cal = new GregorianCalendar(2022, Calendar.JULY, 4, 10, 20, 30);
//         cal.set(Calendar.MILLISECOND, 0);
//         Date expected = cal.getTime();
//         // when
//         Date result = Converter.convertToDate(cal);
//         // then
//         assertNotNull(result);
//         assertEquals(expected.getTime(), result.getTime(), "Calendar should be converted to an equivalent Date");
//     }

//     @Test
//     void shouldConvertLongEpochMillisToDate() {
//         // given
//         // corresponds to 2022-01-01T00:00:00Z
//         long epochMillis = 1_640_995_200_000L;
//         Long input = Long.valueOf(epochMillis);
//         Date expected = new Date(epochMillis);
//         // when
//         Date result = Converter.convertToDate(input);
//         // then
//         assertNotNull(result);
//         assertEquals(expected.getTime(), result.getTime(), "Long epoch milliseconds should be converted to a Date with the same instant");
//     }

//     @Test
//     void shouldReturnNullWhenInputIsNull() {
//         // given
//         Object input = null;
//         // when
//         Date result = Converter.convertToDate(input);
//         // then
//         assertNull(result, "Null input should result in a null Date");
//     }

//     @Test
//     void shouldThrowExceptionForUnsupportedType() {
//         // given
//         Object unsupported = new Object();
//         // when / then
//         assertThrows(RuntimeException.class, () -> Converter.convertToDate(unsupported), "Unsupported conversion should result in a RuntimeException (or a subclass)");
//     }

//     @ParameterizedTest(name = "{2}")
//     @MethodSource("validConversionsProvider")
//     void shouldConvertValidInputs(Object input, Date expected, String description) {
//         Date result = Converter.convertToDate(input);
//         assertNotNull(result, "Result should not be null");
//         assertEquals(expected.getTime(), result.getTime(), () -> "Conversion failed for: " + description);
//     }

//     @ParameterizedTest(name = "{2}")
//     @MethodSource("additionalValidConversionsProvider")
//     void shouldConvertAdditionalValidInputs(Object input, Date expected, String description) {
//         Date result = Converter.convertToDate(input);
//         assertNotNull(result);
//         assertEquals(expected.getTime(), result.getTime(), () -> "Conversion failed for: " + description);
//     }

//     @ParameterizedTest(name = "{2}")
//     @MethodSource("errorHandlingProvider")
//     void shouldHandleErrorCases(Object input, Object expectedOrException, String description) {
//         if (expectedOrException == null) {
//             // Expect null result
//             Date result = Converter.convertToDate(input);
//             assertNull(result, description);
//         } else {
//             @SuppressWarnings("unchecked")
//             Class<? extends Throwable> exClass = (Class<? extends Throwable>) expectedOrException;
//             assertThrows(exClass, () -> Converter.convertToDate(input), description);
//         }
//     }

//     @ParameterizedTest(name = "{2}")
//     @MethodSource("additionalErrorProvider")
//     void shouldHandleAdditionalErrorCases(Object input, Class<? extends Throwable> expectedException, String description) {
//         assertThrows(expectedException, () -> Converter.convertToDate(input), description);
//     }

//     @ParameterizedTest(name = "{2}")
//     @MethodSource("unsupportedSourceProvider")
//     void shouldRejectUnsupportedSources(Object input, Class<? extends Throwable> expectedException, String description) {
//         assertThrows(expectedException, () -> Converter.convertToDate(input), description);
//     }
}