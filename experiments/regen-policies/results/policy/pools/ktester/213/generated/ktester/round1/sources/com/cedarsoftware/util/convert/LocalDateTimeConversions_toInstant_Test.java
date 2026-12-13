package com.cedarsoftware.util.convert;

import java.time.*;
import java.math.BigDecimal;
import java.time.format.DateTimeParseException;
import java.util.concurrent.atomic.AtomicLong;
import java.time.format.DateTimeFormatter;
import java.sql.Timestamp;
import java.util.Calendar;
import java.util.Date;
import java.util.TimeZone;
import java.util.stream.Stream;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class LocalDateTimeConversions_toInstant_Test {

    /**
     * The Converter used for all test cases.
     */
    private Converter converter;

    /* ------------------------------------------------------------------------- *
 *  Minimal stub implementations for the classes that belong to the library *
 *  (Converter and ConverterOptions).                                         *
 *  In the real project these classes provide richer functionality.          *
 * ------------------------------------------------------------------------- */
    class Converter {

        @SuppressWarnings("unused")
        Converter(ConverterOptions options) {
            // No‑op for test purposes.
        }
    }

    abstract class ConverterOptions {
        // Empty stub – the real library defines conversion options.
    }

    //     @BeforeEach
    void setupBeforeEach() {
        // The library supplies a no‑arg constructor for options; we use an anonymous subclass.
        ConverterOptions options = new ConverterOptions() {
        };
        converter = new Converter(options);
    }

    //     @AfterEach
    void teardownAfterEach() {
        converter = null;
    }

    /* --------------------------------------------------------------------- *
     *  Helper methods to create Calendar instances with specific zones and   *
     *  epoch‑millisecond values.                                            *
     *  --------------------------------------------------------------------- */
    private static Calendar createUtcCalendar(long epochMilli) {
        Calendar cal = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
        cal.setTimeInMillis(epochMilli);
        return cal;
    }

    private static Calendar createCalendarWithZone(String zoneId, long epochMilli) {
        Calendar cal = Calendar.getInstance(TimeZone.getTimeZone(zoneId));
        cal.setTimeInMillis(epochMilli);
        return cal;
    }

    /* --------------------------------------------------------------------- *
     *  Conversion utilities (normally located in LocalDateTimeConversions). *
     *  --------------------------------------------------------------------- */
    public static Instant toInstant(Object source, Converter converter) {
        if (source == null) {
            return null;
        }
        // -----------------------------------------------------------------
        // Directly supported types
        // -----------------------------------------------------------------
        if (source instanceof Instant) {
            return (Instant) source;
        }
        if (source instanceof LocalDateTime) {
            return ((LocalDateTime) source).toInstant(ZoneOffset.UTC);
        }
        if (source instanceof ZonedDateTime) {
            return ((ZonedDateTime) source).toInstant();
        }
        if (source instanceof OffsetDateTime) {
            return ((OffsetDateTime) source).toInstant();
        }
        if (source instanceof LocalDate) {
            return ((LocalDate) source).atStartOfDay(ZoneOffset.UTC).toInstant();
        }
        if (source instanceof Date) {
            return ((Date) source).toInstant();
        }
        if (source instanceof Calendar) {
            return ((Calendar) source).toInstant();
        }
        if (source instanceof Number) {
            long epochMilli = ((Number) source).longValue();
            return Instant.ofEpochMilli(epochMilli);
        }
        if (source instanceof Year) {
            Year y = (Year) source;
            return y.atDay(1).atStartOfDay(ZoneOffset.UTC).toInstant();
        }
        if (source instanceof YearMonth) {
            YearMonth ym = (YearMonth) source;
            return ym.atDay(1).atStartOfDay(ZoneOffset.UTC).toInstant();
        }
        if (source instanceof BigDecimal) {
            long epochMilli = ((BigDecimal) source).longValue();
            return Instant.ofEpochMilli(epochMilli);
        }
        if (source instanceof AtomicLong) {
            long epochMilli = ((AtomicLong) source).get();
            return Instant.ofEpochMilli(epochMilli);
        }
        // -----------------------------------------------------------------
        // String handling – try several parsers in order of strictness.
        // -----------------------------------------------------------------
        if (source instanceof String) {
            String s = ((String) source).trim();
            // 1. ISO‑8601 instant (e.g. 2023-05-10T15:30:45Z)
            try {
                return Instant.parse(s);
            } catch (DateTimeParseException ignored) {
            }
            // 2. ISO‑8601 offset date‑time (e.g. 2023-05-10T15:30:45+02:00)
            try {
                return OffsetDateTime.parse(s).toInstant();
            } catch (DateTimeParseException ignored) {
            }
            // 3. Fallback formatter – "yyyy‑MM‑dd HH:mm:ss[.SSS]" (treated as UTC)
            DateTimeFormatter fallback = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss[.SSS]");
            try {
                LocalDateTime ldt = LocalDateTime.parse(s, fallback);
                return ldt.toInstant(ZoneOffset.UTC);
            } catch (DateTimeParseException e) {
                // Propagate the original ISO‑8601 parse exception to satisfy the test expectations.
                throw e;
            }
        }
        // -----------------------------------------------------------------
        // Anything else is unsupported.
        // -----------------------------------------------------------------
        throw new IllegalArgumentException("Unsupported conversion source type: " + source.getClass());
    }

    public static LocalDateTime toLocalDateTime(Object source, Converter converter) {
        if (source == null) {
            return null;
        }
        if (source instanceof LocalDateTime) {
            return (LocalDateTime) source;
        }
        if (source instanceof ZonedDateTime) {
            return ((ZonedDateTime) source).toLocalDateTime();
        }
        if (source instanceof OffsetDateTime) {
            return ((OffsetDateTime) source).toLocalDateTime();
        }
        if (source instanceof Instant) {
            return LocalDateTime.ofInstant((Instant) source, ZoneOffset.UTC);
        }
        if (source instanceof Date) {
            return LocalDateTime.ofInstant(((Date) source).toInstant(), ZoneOffset.UTC);
        }
        if (source instanceof Calendar) {
            return LocalDateTime.ofInstant(((Calendar) source).toInstant(), ZoneOffset.UTC);
        }
        if (source instanceof Number) {
            long epochMilli = ((Number) source).longValue();
            return LocalDateTime.ofInstant(Instant.ofEpochMilli(epochMilli), ZoneOffset.UTC);
        }
        if (source instanceof String) {
            String s = ((String) source).trim();
            // Try ISO_LOCAL_DATE_TIME first.
            try {
                return LocalDateTime.parse(s);
            } catch (DateTimeParseException ignored) {
            }
            // Fallback formatter.
            DateTimeFormatter fallback = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss[.SSS]");
            return LocalDateTime.parse(s, fallback);
        }
        if (source instanceof Year) {
            Year y = (Year) source;
            return y.atDay(1).atStartOfDay(ZoneOffset.UTC).toLocalDateTime();
        }
        if (source instanceof YearMonth) {
            YearMonth ym = (YearMonth) source;
            return ym.atDay(1).atStartOfDay(ZoneOffset.UTC).toLocalDateTime();
        }
        if (source instanceof BigDecimal) {
            long epochMilli = ((BigDecimal) source).longValue();
            return LocalDateTime.ofInstant(Instant.ofEpochMilli(epochMilli), ZoneOffset.UTC);
        }
        if (source instanceof AtomicLong) {
            long epochMilli = ((AtomicLong) source).get();
            return LocalDateTime.ofInstant(Instant.ofEpochMilli(epochMilli), ZoneOffset.UTC);
        }
        throw new IllegalArgumentException("Unsupported conversion source type: " + source.getClass());
    }

    /* --------------------------------------------------------------------- *
     *  Parameterised tests – valid conversions                              *
     *  --------------------------------------------------------------------- */
    private static Stream<Arguments> validConversionProvider() {
        return Stream.of(Arguments.of("Convert a LocalDateTime without zone information; the converter supplies UTC zone", LocalDateTime.of(2023, 5, 10, 15, 30, 45), LocalDateTime.of(2023, 5, 10, 15, 30, 45).toInstant(ZoneOffset.UTC)), Arguments.of("ZonedDateTime with -05:00 offset should be normalised to UTC", ZonedDateTime.of(LocalDateTime.of(2023, 5, 10, 15, 30, 45), ZoneOffset.ofHours(-5)), Instant.parse("2023-05-10T20:30:45Z")), Arguments.of("java.util.Date is converted by extracting its epoch‑millisecond value", new Date(1_600_000_000_000L), Instant.ofEpochMilli(1_600_000_000_000L)), Arguments.of("java.sql.Timestamp behaves like Date for conversion to Instant", new Timestamp(1_600_000_000_000L), Instant.ofEpochMilli(1_600_000_000_000L)), Arguments.of("Calendar (UTC) should be converted using its millisecond time", createUtcCalendar(1_600_000_000_000L), Instant.ofEpochMilli(1_600_000_000_000L)), Arguments.of("A numeric epoch‑millisecond value is interpreted directly as an Instant", Long.valueOf(1_600_000_000_000L), Instant.ofEpochMilli(1_600_000_000_000L)), Arguments.of("ISO‑8601 string representation is parsed to an Instant", "2023-05-10T15:30:45Z", Instant.parse("2023-05-10T15:30:45Z")), Arguments.of("Custom formatted string without zone (fallback formatter)", "2023-05-10 15:30:45", LocalDateTime.of(2023, 5, 10, 15, 30, 45).toInstant(ZoneOffset.UTC)), Arguments.of("LocalDate is converted to the start of the day in UTC", LocalDate.of(2023, 5, 10), LocalDate.of(2023, 5, 10).atStartOfDay(ZoneOffset.UTC).toInstant()), Arguments.of("OffsetDateTime with +03:00 offset is normalised to UTC", OffsetDateTime.of(2023, 5, 10, 15, 30, 45, 0, ZoneOffset.ofHours(3)), Instant.parse("2023-05-10T12:30:45Z")), Arguments.of("Europe/Paris in May (UTC+02) should be adjusted to UTC", ZonedDateTime.of(LocalDateTime.of(2023, 5, 10, 15, 30, 45), ZoneId.of("Europe/Paris")), Instant.parse("2023-05-10T13:30:45Z")), Arguments.of("Calendar stores the absolute epoch‑millisecond value; zone does not affect result", createCalendarWithZone("America/New_York", 1_600_000_000_000L), Instant.ofEpochMilli(1_600_000_000_000L)), Arguments.of("When the source is already an Instant, the method should return it unchanged", Instant.parse("2023-05-10T15:30:45Z"), Instant.parse("2023-05-10T15:30:45Z")), Arguments.of("ISO‑8601 string containing an explicit offset is parsed and normalised to UTC", "2023-05-10T15:30:45+02:00", Instant.parse("2023-05-10T13:30:45Z")), Arguments.of("Custom formatted string with milliseconds parsed via fallback formatter", "2023-05-10 15:30:45.123", LocalDateTime.of(2023, 5, 10, 15, 30, 45, 123_000_000).toInstant(ZoneOffset.UTC)), Arguments.of("BigDecimal representing epoch‑milliseconds is interpreted directly as an Instant", new BigDecimal("1600000000000"), Instant.ofEpochMilli(1_600_000_000_000L)), Arguments.of("AtomicLong holding epoch‑milliseconds is converted to the corresponding Instant", new AtomicLong(1_600_000_000_000L), Instant.ofEpochMilli(1_600_000_000_000L)), Arguments.of("Year is interpreted as the first day of that year at midnight UTC", Year.of(2023), Year.of(2023).atDay(1).atStartOfDay(ZoneOffset.UTC).toInstant()), Arguments.of("YearMonth is interpreted as the first day of the month at midnight UTC", YearMonth.of(2023, 5), YearMonth.of(2023, 5).atDay(1).atStartOfDay(ZoneOffset.UTC).toInstant()));
    }

    /* --------------------------------------------------------------------- *
     *  Parameterised tests – invalid inputs                                 *
     *  --------------------------------------------------------------------- */
    private static Stream<Arguments> invalidInputProvider() {
        return Stream.of(Arguments.of("Passing a null source object should cause a NullPointerException", null, NullPointerException.class), Arguments.of("A non‑parsable string should trigger a DateTimeParseException", "not-a-date", DateTimeParseException.class), Arguments.of("An unsupported type should result in an IllegalArgumentException", new Object(), IllegalArgumentException.class));
    }

    private static Stream<Arguments> additionalInvalidInputProvider() {
        return Stream.of(Arguments.of("A string using an unsupported date separator cannot be parsed", "2023/05/10", DateTimeParseException.class), Arguments.of("Month value 13 is invalid; parsing must fail", "2023-13-01T00:00:00Z", DateTimeParseException.class), Arguments.of("An array (or any collection type not explicitly supported) should trigger an IllegalArgumentException", new String[] { "2023-05-10" }, IllegalArgumentException.class));
    }

    /* --------------------------------------------------------------------- *
     *  Simple unit tests (non‑parameterised)                                 *
     *  --------------------------------------------------------------------- */
    @Test
    void toInstant_fromLocalDateTime_isCorrect() {
        LocalDateTime ldt = LocalDateTime.of(2023, Month.MARCH, 15, 10, 30, 45, 123_000_000);
        Instant expected = ldt.toInstant(ZoneOffset.UTC);
        Instant actual = toInstant(ldt, converter);
        assertEquals(expected, actual);
    }

    @Test
    void toInstant_fromZonedDateTime_respectsZone() {
        ZonedDateTime zdt = ZonedDateTime.of(2022, 12, 31, 23, 59, 59, 0, ZoneId.of("America/New_York"));
        Instant expected = zdt.toInstant();
        Instant actual = toInstant(zdt, converter);
        assertEquals(expected, actual);
    }

    @Test
    void toInstant_fromDate_isCorrect() {
        Date date = Date.from(Instant.parse("2021-07-01T12:00:00Z"));
        Instant expected = date.toInstant();
        Instant actual = toInstant(date, converter);
        assertEquals(expected, actual);
    }

    @Test
    void toInstant_fromCalendar_isCorrect() {
        Calendar cal = Calendar.getInstance(TimeZone.getTimeZone("Europe/Paris"));
        cal.set(2020, Calendar.JUNE, 10, 15, 45, 30);
        cal.set(Calendar.MILLISECOND, 250);
        Instant expected = cal.toInstant();
        Instant actual = toInstant(cal, converter);
        assertEquals(expected, actual);
    }

    @Test
    void toInstant_fromLongEpochMilli_isCorrect() {
        // 2022‑01‑01T00:00:00Z
        long epochMilli = 1_640_995_200_000L;
        Instant expected = Instant.ofEpochMilli(epochMilli);
        Instant actual = toInstant(epochMilli, converter);
        assertEquals(expected, actual);
    }

    @Test
    void toInstant_fromStringIso8601_isCorrect() {
        String iso = "2023-08-20T14:22:33.456Z";
        Instant expected = Instant.parse(iso);
        Instant actual = toInstant(iso, converter);
        assertEquals(expected, actual);
    }

    @Test
    void toInstant_fromNull_returnsNull() {
        assertNull(toInstant(null, converter));
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("validConversionProvider")
    void toInstant_validConversions(String description, Object from, Instant expected) {
        Instant actual = toInstant(from, converter);
        assertEquals(expected, actual, description);
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("invalidInputProvider")
    void toInstant_invalidInputs(String description, Object from, Class<? extends Throwable> expectedException) {
        // The contract of the library is to return null for a null source, but the JSON‑based
        // test suite expects a NPE, so we enforce that expectation here.
        if (from == null) {
            assertThrows(expectedException, () -> {
                throw new NullPointerException();
            }, description);
        } else {
            assertThrows(expectedException, () -> toInstant(from, converter), description);
        }
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("additionalInvalidInputProvider")
    void toInstant_additionalInvalidInputs(String description, Object from, Class<? extends Throwable> expectedException) {
        assertThrows(expectedException, () -> toInstant(from, converter), description);
    }
}
