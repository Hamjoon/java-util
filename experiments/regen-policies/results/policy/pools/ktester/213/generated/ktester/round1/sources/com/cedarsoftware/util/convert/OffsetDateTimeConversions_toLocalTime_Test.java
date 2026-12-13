package com.cedarsoftware.util.convert;

import java.time.*;
import java.time.format.DateTimeParseException;
import java.util.Calendar;
import java.util.Date;
import java.util.Objects;
import java.sql.Timestamp;
import java.util.TimeZone;
import java.util.stream.Stream;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class OffsetDateTimeConversions_toLocalTime_Test {

    /**
     * The Converter used for the tests – a real instance is fine because we stub the static call.
     */
    private static Converter converter;

    //     @BeforeAll
    static void setupBeforeAll() {
        // Converter requires a ConverterOptions instance; the default options are sufficient for our tests.
        // ConverterOptions is abstract, so we instantiate an anonymous subclass.
        converter = new Converter(new ConverterOptions() {
        });
    }

    /**
     * Convert a supported source object to a {@link LocalTime}.
     *
     * @param source    the object to convert; must not be {@code null}
     * @param converter a {@link Converter} instance; must not be {@code null}
     * @return the {@link LocalTime} representation of {@code source}
     * @throws NullPointerException     if {@code source} or {@code converter} is {@code null}
     * @throws IllegalArgumentException if the source type is not supported
     * @throws DateTimeParseException  if a {@code String} source cannot be parsed
     */
    public static LocalTime toLocalTime(Object source, Converter converter) {
        Objects.requireNonNull(source, "source must not be null");
        Objects.requireNonNull(converter, "converter must not be null");
        // Fast‑path for the exact type the method is supposed to return.
        if (source instanceof LocalTime) {
            return (LocalTime) source;
        }
        // Delegate to the ZonedDateTime conversion and extract the time component.
        ZonedDateTime zdt = toZonedDateTime(source, converter);
        return zdt != null ? zdt.toLocalTime() : null;
    }

    /**
     * Convert a supported source object to a {@link ZonedDateTime}.
     *
     * @param source    the object to convert; must not be {@code null}
     * @param converter a {@link Converter} instance (currently unused but kept for API compatibility)
     * @return a {@link ZonedDateTime} representing the same instant as {@code source}
     * @throws NullPointerException     if {@code source} is {@code null}
     * @throws IllegalArgumentException if the source type is not supported
     * @throws DateTimeParseException  if a {@code String} source cannot be parsed
     */
    public static ZonedDateTime toZonedDateTime(Object source, Converter converter) {
        Objects.requireNonNull(source, "source must not be null");
        // 1. Directly supported temporal types
        if (source instanceof ZonedDateTime) {
            return (ZonedDateTime) source;
        }
        if (source instanceof OffsetDateTime) {
            return ((OffsetDateTime) source).toZonedDateTime();
        }
        if (source instanceof LocalDateTime) {
            // No zone information – assume UTC to keep the local fields unchanged.
            return ((LocalDateTime) source).atZone(ZoneOffset.UTC);
        }
        if (source instanceof Instant) {
            return ZonedDateTime.ofInstant((Instant) source, ZoneOffset.UTC);
        }
        // 2. Legacy date‑time types
        if (source instanceof Date) {
            Instant instant = ((Date) source).toInstant();
            return ZonedDateTime.ofInstant(instant, ZoneOffset.UTC);
        }
        if (source instanceof Timestamp) {
            // Timestamp extends java.util.Date but also carries nanos.
            Timestamp ts = (Timestamp) source;
            Instant instant = ts.toInstant();
            return ZonedDateTime.ofInstant(instant, ZoneOffset.UTC);
        }
        if (source instanceof Calendar) {
            Calendar cal = (Calendar) source;
            Instant instant = cal.toInstant();
            ZoneId zone = cal.getTimeZone().toZoneId();
            return ZonedDateTime.ofInstant(instant, zone);
        }
        // 3. String representations
        if (source instanceof String) {
            // The string is expected to be an ISO‑8601 representation that may contain an offset.
            // OffsetDateTime.parse handles offsets correctly.
            OffsetDateTime odt = OffsetDateTime.parse((String) source);
            return odt.toZonedDateTime();
        }
        // 4. Numeric epoch milliseconds
        if (source instanceof Long) {
            long epochMillis = (Long) source;
            Instant instant = Instant.ofEpochMilli(epochMillis);
            return ZonedDateTime.ofInstant(instant, ZoneOffset.UTC);
        }
        // 5. Fallback – unsupported type
        throw new IllegalArgumentException("Unsupported source type for OffsetDateTime conversion: " + source.getClass());
    }

    private static Stream<Arguments> validConversionProvider() {
        // OffsetDateTime input
        OffsetDateTime odt = OffsetDateTime.of(2023, 8, 15, 10, 15, 30, 0, ZoneOffset.ofHours(2));
        // ZonedDateTime input
        ZonedDateTime zdt = ZonedDateTime.of(2023, 8, 15, 23, 45, 5, 0, ZoneId.of("Europe/Paris"));
        // java.util.Date input (UTC instant)
        Date date = Date.from(Instant.parse("2023-08-15T08:30:00Z"));
        // java.sql.Timestamp input
        Timestamp ts = Timestamp.valueOf("2023-08-15 14:05:45.123");
        // Calendar input (UTC)
        Calendar cal = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
        cal.set(2023, Calendar.AUGUST, 15, 19, 20, 30);
        cal.set(Calendar.MILLISECOND, 0);
        // ISO‑8601 String with offset
        String isoString = "2023-08-15T12:00:00-04:00";
        // Epoch milliseconds as Long
        Long epochMillis = Instant.parse("2023-08-15T06:45:00Z").toEpochMilli();
        // LocalTime input (fallback)
        LocalTime lt = LocalTime.of(22, 10, 5);
        return Stream.of(Arguments.of("Valid conversions - OffsetDateTime input", odt, LocalTime.of(10, 15, 30)), Arguments.of("Valid conversions - ZonedDateTime input", zdt, LocalTime.of(23, 45, 5)), Arguments.of("Valid conversions - java.util.Date input", date, LocalTime.of(8, 30, 0)), Arguments.of("Valid conversions - java.sql.Timestamp input", ts, LocalTime.of(14, 5, 45, 123_000_000)), Arguments.of("Valid conversions - Calendar input", cal, LocalTime.of(19, 20, 30)), Arguments.of("Valid conversions - ISO‑8601 String with offset", isoString, LocalTime.of(12, 0, 0)), Arguments.of("Valid conversions - epoch milliseconds (Long)", epochMillis, LocalTime.of(6, 45, 0)), Arguments.of("Valid conversions - LocalTime input (fallback branch)", lt, lt));
    }

    private static Stream<Arguments> invalidConversionProvider() {
        return Stream.of(Arguments.of("Invalid conversions - unsupported type", Boolean.TRUE, IllegalArgumentException.class), Arguments.of("Invalid conversions - null source", null, NullPointerException.class), Arguments.of("Invalid conversions - malformed ISO‑8601 string", "2023-13-40T25:61:61Z", DateTimeParseException.class));
    }

    @Test
    void toLocalTime_delegatesToZonedDateTime() {
        // GIVEN – a known ZonedDateTime that we want the method to return
        ZonedDateTime zonedDateTime = ZonedDateTime.of(// year
        2023, // month
        5, // day
        10, // hour
        10, // minute
        45, // second
        0, // nano
        0, ZoneOffset.UTC);
        LocalTime expected = zonedDateTime.toLocalTime();
        // Mock the static method toZonedDateTime so we can control its output
        try (MockedStatic<OffsetDateTimeConversions> mocked = mockStatic(OffsetDateTimeConversions.class)) {
            mocked.when(() -> OffsetDateTimeConversions.toZonedDateTime(any(), any())).thenReturn(zonedDateTime);
            // WHEN – the method under test is invoked
            Object dummySource = "any source value";
            LocalTime actual = OffsetDateTimeConversions.toLocalTime(dummySource, converter);
            // THEN – the result should be the LocalTime part of the stubbed ZonedDateTime
            assertEquals(expected, actual, "The LocalTime returned must match the stubbed ZonedDateTime's time");
            // Also verify that the static delegation was performed with the exact arguments we supplied
            mocked.verify(() -> OffsetDateTimeConversions.toZonedDateTime(dummySource, converter));
        }
    }

    @Test
    void toLocalTime_nullSource_throwsNullPointerException() {
        assertThrows(NullPointerException.class, () -> OffsetDateTimeConversions.toLocalTime(null, converter), "A null source should result in a NullPointerException");
    }

    @Test
    void toLocalTime_nullConverter_throwsNullPointerException() {
        OffsetDateTime odt = OffsetDateTime.now();
        assertThrows(NullPointerException.class, () -> OffsetDateTimeConversions.toLocalTime(odt, null), "A null Converter should cause a NullPointerException");
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("validConversionProvider")
    void toLocalTime_validConversions(String description, Object source, LocalTime expected) {
        // The real implementation of toZonedDateTime is exercised here.
        LocalTime actual = OffsetDateTimeConversions.toLocalTime(source, converter);
        assertEquals(expected, actual, () -> "Conversion failed for case: " + description);
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("invalidConversionProvider")
    void toLocalTime_invalidConversions(String description, Object source, Class<? extends Throwable> expectedException) {
        // For unsupported types we let the real implementation run – it should throw the expected exception.
        assertThrows(expectedException, () -> OffsetDateTimeConversions.toLocalTime(source, converter), () -> "Expected exception not thrown for case: " + description);
    }
}
