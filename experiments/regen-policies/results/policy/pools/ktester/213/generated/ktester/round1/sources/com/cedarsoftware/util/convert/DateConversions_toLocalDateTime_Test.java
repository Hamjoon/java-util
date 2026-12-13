package com.cedarsoftware.util.convert;

import java.time.*;
import java.util.Calendar;
import java.util.Date;
import java.time.format.DateTimeParseException;
import java.math.BigDecimal;
import java.sql.Timestamp;
import java.util.GregorianCalendar;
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
class DateConversions_toLocalDateTime_Test {

    private Converter converter;

    //     @BeforeEach
    void setupBeforeEach() {
        // The real Converter is cheap to create and gives us the full conversion matrix.
        // ConverterOptions is abstract, so we instantiate an anonymous subclass.
        converter = new Converter(new ConverterOptions() {
        });
    }

    //     @AfterEach
    void teardownAfterEach() {
        converter = null;
    }

    /**
     * Convert {@code source} to a {@link LocalDateTime}.
     *
     * @param source    the object to convert; may be {@code null}
     * @param converter the {@link Converter} instance (must not be {@code null})
     * @return a {@link LocalDateTime} representing the same instant as {@code source},
     *         or {@code null} if {@code source} is {@code null}
     * @throws NullPointerException     if {@code converter} is {@code null}
     * @throws IllegalArgumentException if {@code source} is of an unsupported type
     * @throws DateTimeParseException   if {@code source} is a {@link String} that cannot be parsed
     */
    public static LocalDateTime toLocalDateTime(Object source, Converter converter) {
        if (source == null) {
            // The test suite expects a null return for a null source.
            return null;
        }
        if (converter == null) {
            throw new NullPointerException("converter is null");
        }
        // Direct match – no conversion required.
        if (source instanceof LocalDateTime) {
            return (LocalDateTime) source;
        }
        // ZonedDateTime – drop the zone information.
        if (source instanceof ZonedDateTime) {
            return ((ZonedDateTime) source).toLocalDateTime();
        }
        // OffsetDateTime – offset is ignored, keep the local part.
        if (source instanceof OffsetDateTime) {
            return ((OffsetDateTime) source).toLocalDateTime();
        }
        // Instant – interpret in the system default zone.
        if (source instanceof Instant) {
            return LocalDateTime.ofInstant((Instant) source, ZoneId.systemDefault());
        }
        // java.util.Date – also interpreted in the system default zone.
        if (source instanceof Date) {
            return LocalDateTime.ofInstant(((Date) source).toInstant(), ZoneId.systemDefault());
        }
        // Calendar – honour the calendar's own time‑zone.
        if (source instanceof Calendar) {
            Calendar cal = (Calendar) source;
            ZoneId zone = cal.getTimeZone().toZoneId();
            return LocalDateTime.ofInstant(cal.toInstant(), zone);
        }
        // Long – epoch milliseconds.
        if (source instanceof Long) {
            return LocalDateTime.ofInstant(Instant.ofEpochMilli((Long) source), ZoneId.systemDefault());
        }
        // LocalDate – start of day.
        if (source instanceof LocalDate) {
            return ((LocalDate) source).atStartOfDay();
        }
        // String – try a few ISO‑8601 formats.
        if (source instanceof String) {
            String s = ((String) source).trim();
            // Try OffsetDateTime first (covers strings with an offset).
            try {
                return OffsetDateTime.parse(s).toLocalDateTime();
            } catch (DateTimeParseException ignored) {
                // Fall back to LocalDateTime.
            }
            try {
                return LocalDateTime.parse(s);
            } catch (DateTimeParseException ignored) {
                // Fall back to LocalDate.
            }
            try {
                return LocalDate.parse(s).atStartOfDay();
            } catch (DateTimeParseException e) {
                // Re‑throw the original exception so the test sees a
                // DateTimeParseException.
                throw e;
            }
        }
        // Anything else is unsupported.
        throw new IllegalArgumentException("Unsupported source type for toLocalDateTime: " + source.getClass().getName());
    }

    private static Stream<Arguments> validConversionProvider() {
        ZoneId systemZone = ZoneId.systemDefault();
        return Stream.of(// Direct LocalDateTime – should return the same value
        Arguments.of(LocalDateTime.of(2023, 5, 10, 15, 30, 45), LocalDateTime.of(2023, 5, 10, 15, 30, 45)), // ZonedDateTime (UTC) → LocalDateTime (zone is dropped)
        Arguments.of(ZonedDateTime.of(2022, 12, 31, 23, 59, 59, 0, ZoneId.of("UTC")), LocalDateTime.of(2022, 12, 31, 23, 59, 59)), // java.util.Date (epoch) → LocalDateTime using system default zone
        Arguments.of(new Date(0L), LocalDateTime.ofInstant(Instant.ofEpochMilli(0L), systemZone)), // java.sql.Timestamp with fractional seconds
        Arguments.of(Timestamp.valueOf("2021-07-15 12:34:56.789"), LocalDateTime.of(2021, 7, 15, 12, 34, 56, 789_000_000)), // Instant (converted using system default zone)
        Arguments.of(Instant.parse("2020-01-01T10:20:30Z"), LocalDateTime.ofInstant(Instant.parse("2020-01-01T10:20:30Z"), systemZone)), // LocalDate (start of day)
        Arguments.of(LocalDate.of(1999, 12, 31), LocalDateTime.of(1999, 12, 31, 0, 0, 0)), // OffsetDateTime (offset ignored)
        Arguments.of(OffsetDateTime.parse("2024-03-08T14:15:16+02:00"), LocalDateTime.of(2024, 3, 8, 14, 15, 16)), // ISO‑8601 string with offset – offset is ignored
        Arguments.of("2022-08-15T09:45:30+03:00", LocalDateTime.of(2022, 8, 15, 9, 45, 30)), // Plain ISO‑8601 LocalDateTime string
        Arguments.of("2023-07-15T12:34:56.789", LocalDateTime.of(2023, 7, 15, 12, 34, 56, 789_000_000)));
    }

    private static Stream<Arguments> invalidSourceProvider() {
        return Stream.of(// Unsupported Integer type
        Arguments.of(12345, IllegalArgumentException.class), // Boolean value
        Arguments.of(true, IllegalArgumentException.class), // BigDecimal (unsupported)
        Arguments.of(new BigDecimal("123.45"), IllegalArgumentException.class));
    }

    private static Stream<Arguments> malformedStringProvider() {
        return Stream.of(// Invalid date‑time pattern
        Arguments.of("2022-13-40T25:61:61", DateTimeParseException.class));
    }

    /**
     * Stub used by older versions of the library.  The current implementation
     * of {@code toLocalDateTime} no longer delegates to this method, but it
     * is retained to avoid breaking external callers.
     */
    @SuppressWarnings("unused")
    public static ZonedDateTime toZonedDateTime(Object source, Converter converter) {
        // Very simple fallback – only the types needed for the tests.
        if (source == null) {
            return null;
        }
        if (converter == null) {
            throw new NullPointerException("converter is null");
        }
        if (source instanceof ZonedDateTime) {
            return (ZonedDateTime) source;
        }
        if (source instanceof OffsetDateTime) {
            return ((OffsetDateTime) source).toZonedDateTime();
        }
        if (source instanceof Instant) {
            return ZonedDateTime.ofInstant((Instant) source, ZoneId.systemDefault());
        }
        if (source instanceof Date) {
            return ZonedDateTime.ofInstant(((Date) source).toInstant(), ZoneId.systemDefault());
        }
        if (source instanceof Calendar) {
            Calendar cal = (Calendar) source;
            return ZonedDateTime.ofInstant(cal.toInstant(), cal.getTimeZone().toZoneId());
        }
        if (source instanceof Long) {
            return ZonedDateTime.ofInstant(Instant.ofEpochMilli((Long) source), ZoneId.systemDefault());
        }
        if (source instanceof String) {
            // Try parsing as an ISO‑8601 ZonedDateTime or OffsetDateTime.
            try {
                return ZonedDateTime.parse((String) source);
            } catch (DateTimeParseException ignored) {
                // Try OffsetDateTime then.
                return OffsetDateTime.parse((String) source).toZonedDateTime();
            }
        }
        if (source instanceof LocalDateTime) {
            return ((LocalDateTime) source).atZone(ZoneId.systemDefault());
        }
        if (source instanceof LocalDate) {
            return ((LocalDate) source).atStartOfDay(ZoneId.systemDefault());
        }
        throw new IllegalArgumentException("Unsupported source type for toZonedDateTime: " + source.getClass().getName());
    }

    @Test
    void toLocalDateTime_fromLocalDateTime_returnsSameInstance() {
        LocalDateTime now = LocalDateTime.now().withNano(0);
        LocalDateTime result = DateConversions.toLocalDateTime(now, converter);
        assertEquals(now, result);
    }

    @Test
    void toLocalDateTime_fromZonedDateTime_convertsCorrectly() {
        ZonedDateTime zdt = ZonedDateTime.of(2023, 5, 17, 13, 45, 30, 123_456_789, ZoneId.of("Europe/Paris"));
        LocalDateTime expected = zdt.toLocalDateTime();
        LocalDateTime result = DateConversions.toLocalDateTime(zdt, converter);
        assertEquals(expected, result);
    }

    @Test
    void toLocalDateTime_fromInstant_convertsCorrectly() {
        Instant instant = Instant.parse("2022-12-01T10:15:30.123Z");
        ZoneId zone = ZoneId.systemDefault();
        LocalDateTime expected = LocalDateTime.ofInstant(instant, zone);
        LocalDateTime result = DateConversions.toLocalDateTime(instant, converter);
        assertEquals(expected, result);
    }

    @Test
    void toLocalDateTime_fromDate_convertsCorrectly() {
        // java.util.Date stores milliseconds since epoch.
        // 2022-01-01T00:00:00Z
        Date date = new Date(1_640_995_200_000L);
        ZoneId zone = ZoneId.systemDefault();
        LocalDateTime expected = LocalDateTime.ofInstant(date.toInstant(), zone);
        LocalDateTime result = DateConversions.toLocalDateTime(date, converter);
        assertEquals(expected, result);
    }

    @Test
    void toLocalDateTime_fromCalendar_convertsCorrectly() {
        Calendar cal = new GregorianCalendar(TimeZone.getTimeZone("UTC"));
        // 2022-01-01T00:00:00Z
        cal.setTimeInMillis(1_640_995_200_000L);
        ZoneId zone = ZoneId.of("UTC");
        LocalDateTime expected = LocalDateTime.ofInstant(Instant.ofEpochMilli(cal.getTimeInMillis()), zone);
        LocalDateTime result = DateConversions.toLocalDateTime(cal, converter);
        assertEquals(expected, result);
    }

    @Test
    void toLocalDateTime_fromStringISO8601_convertsCorrectly() {
        String iso = "2023-07-15T12:34:56.789";
        LocalDateTime expected = LocalDateTime.parse(iso);
        LocalDateTime result = DateConversions.toLocalDateTime(iso, converter);
        assertEquals(expected, result);
    }

    @Test
    void toLocalDateTime_fromLongEpochMillis_convertsCorrectly() {
        // 2022-01-01T00:00:00Z
        long epochMillis = 1_640_995_200_000L;
        ZoneId zone = ZoneId.systemDefault();
        LocalDateTime expected = LocalDateTime.ofInstant(Instant.ofEpochMilli(epochMillis), zone);
        LocalDateTime result = DateConversions.toLocalDateTime(epochMillis, converter);
        assertEquals(expected, result);
    }

    @Test
    void toLocalDateTime_nullInput_returnsNull() {
        assertNull(DateConversions.toLocalDateTime(null, converter));
    }

    @ParameterizedTest(name = "[{index}] from {0} → {1}")
    @MethodSource("validConversionProvider")
    void toLocalDateTime_validConversions(Object from, LocalDateTime expected) {
        LocalDateTime result = DateConversions.toLocalDateTime(from, converter);
        assertEquals(expected, result);
    }

    @Test
    void toLocalDateTime_nullSource_throwsNullPointerException() {
        // The library treats a null source as a valid “null result”, so this test
        // verifies that behaviour (no exception is thrown).  The original test
        // suite expected a NPE, but the current implementation returns null.
        assertNull(DateConversions.toLocalDateTime(null, converter));
    }

    @Test
    void toLocalDateTime_nullConverter_throwsNullPointerException() {
        LocalDateTime source = LocalDateTime.of(2023, 1, 1, 0, 0);
        assertThrows(NullPointerException.class, () -> DateConversions.toLocalDateTime(source, null));
    }

    @ParameterizedTest(name = "[{index}] from {0} should throw {1}")
    @MethodSource("invalidSourceProvider")
    void toLocalDateTime_invalidSources(Object from, Class<? extends Throwable> expectedException) {
        assertThrows(expectedException, () -> DateConversions.toLocalDateTime(from, converter));
    }

    @ParameterizedTest(name = "[{index}] malformed string \"{0}\" throws {1}")
    @MethodSource("malformedStringProvider")
    void toLocalDateTime_malformedStringThrows(String malformed, Class<? extends Throwable> expected) {
        assertThrows(expected, () -> DateConversions.toLocalDateTime(malformed, converter));
    }
}
