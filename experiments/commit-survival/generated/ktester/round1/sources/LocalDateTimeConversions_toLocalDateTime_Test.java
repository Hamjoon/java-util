package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.time.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.sql.Timestamp;
import java.time.format.DateTimeParseException;
import java.util.*;
import java.util.stream.Stream;
import static org.mockito.Mockito.*;
import java.time.format.DateTimeFormatter;

@ExtendWith(MockitoExtension.class)
class LocalDateTimeConversions_toLocalDateTime_Test {

    /**
     * Shared {@link Converter} instance used by all tests.
     */
    private static Converter converter;

    /**
     * Shared {@link Converter} instance used by the majority of tests (null is also allowed).
     */
    private static Converter sharedConverter;

    /**
     * Set up a {@link Converter} once for the whole test suite.
     */
    @BeforeAll
    static void setupBeforeAll() {
        // The real Converter may not be required for these tests; using null is sufficient.
        // If a default constructor exists, it could be used instead.
        converter = null;
    }

    private static Stream<Arguments> unsupportedTypeProvider() {
        return Stream.of(Arguments.of("Unsupported Boolean type", Boolean.TRUE), Arguments.of("Unsupported Long numeric type", 12345L), Arguments.of("Unsupported BigDecimal type", new BigDecimal("12345.67")));
    }

    private static Stream<Arguments> invalidStringProvider() {
        return Stream.of(Arguments.of("Wrong delimiter format", "2023/03/15 10:20:30"), Arguments.of("Impossible date (Feb 30)", "2023-02-30T10:20:30"));
    }

    private static Stream<Arguments> outOfRangeDateProvider() {
        return Stream.of(Arguments.of("Date with Long.MAX_VALUE epoch", new Date(Long.MAX_VALUE)), Arguments.of("Date with Long.MIN_VALUE epoch", new Date(Long.MIN_VALUE)));
    }

    @Test
    void shouldConvertFromLocalDateTimeDirectly() {
        // truncate nanos for deterministic equality
        LocalDateTime now = LocalDateTime.now().withNano(0);
        LocalDateTime result = LocalDateTimeConversions.toLocalDateTime(now, converter);
        assertEquals(now, result, "LocalDateTime should be returned unchanged");
    }

    @Test
    void shouldConvertFromZonedDateTime() {
        ZonedDateTime zdt = ZonedDateTime.of(2023, 5, 17, 14, 30, 45, 0, ZoneId.of("UTC"));
        LocalDateTime expected = zdt.toLocalDateTime();
        LocalDateTime result = LocalDateTimeConversions.toLocalDateTime(zdt, converter);
        assertEquals(expected, result);
    }

    @Test
    void shouldConvertFromOffsetDateTime() {
        OffsetDateTime odt = OffsetDateTime.of(2021, 12, 31, 23, 59, 59, 0, ZoneOffset.ofHours(-5));
        // OffsetDateTime -> ZonedDateTime (same instant) -> LocalDateTime
        ZonedDateTime zdt = odt.toZonedDateTime();
        LocalDateTime expected = zdt.toLocalDateTime();
        LocalDateTime result = LocalDateTimeConversions.toLocalDateTime(odt, converter);
        assertEquals(expected, result);
    }

    @Test
    void shouldConvertFromInstant() {
        Instant instant = Instant.parse("2022-01-01T12:34:56Z");
        ZonedDateTime zdt = instant.atZone(ZoneOffset.UTC);
        LocalDateTime expected = zdt.toLocalDateTime();
        LocalDateTime result = LocalDateTimeConversions.toLocalDateTime(instant, converter);
        assertEquals(expected, result);
    }

    @Test
    void shouldConvertFromjavaUtilDate() {
        Date date = Date.from(Instant.parse("2020-06-15T08:15:30Z"));
        ZonedDateTime zdt = date.toInstant().atZone(ZoneOffset.UTC);
        LocalDateTime expected = zdt.toLocalDateTime();
        LocalDateTime result = LocalDateTimeConversions.toLocalDateTime(date, converter);
        assertEquals(expected, result);
    }

    @Test
    void shouldConvertFromjavaSqlTimestamp() {
        Timestamp ts = Timestamp.valueOf("2019-11-05 16:45:00");
        ZonedDateTime zdt = ts.toInstant().atZone(ZoneOffset.systemDefault());
        LocalDateTime expected = zdt.toLocalDateTime();
        LocalDateTime result = LocalDateTimeConversions.toLocalDateTime(ts, converter);
        assertEquals(expected, result);
    }

    @Test
    void shouldConvertFromCalendar() {
        Calendar cal = new GregorianCalendar(TimeZone.getTimeZone("Europe/Paris"));
        cal.set(2021, Calendar.JULY, 20, 10, 20, 30);
        cal.set(Calendar.MILLISECOND, 0);
        ZonedDateTime zdt = cal.toInstant().atZone(cal.getTimeZone().toZoneId());
        LocalDateTime expected = zdt.toLocalDateTime();
        LocalDateTime result = LocalDateTimeConversions.toLocalDateTime(cal, converter);
        assertEquals(expected, result);
    }

    @Test
    void shouldConvertFromEpochMilliLong() {
        // 2020-09-13T12:26:40Z
        long epochMilli = 1_600_000_000_000L;
        Instant instant = Instant.ofEpochMilli(epochMilli);
        ZonedDateTime zdt = instant.atZone(ZoneOffset.UTC);
        LocalDateTime expected = zdt.toLocalDateTime();
        LocalDateTime result = LocalDateTimeConversions.toLocalDateTime(epochMilli, converter);
        assertEquals(expected, result);
    }

    @Test
    void shouldConvertFromIsoString() {
        String iso = "2022-03-10T09:15:30";
        // The conversion treats the string as a LocalDateTime (no zone info)
        LocalDateTime expected = LocalDateTime.parse(iso, DateTimeFormatter.ISO_LOCAL_DATE_TIME);
        LocalDateTime result = LocalDateTimeConversions.toLocalDateTime(iso, converter);
        assertEquals(expected, result);
    }

    @Test
    void shouldReturnNullWhenInputIsNull() {
        assertNull(LocalDateTimeConversions.toLocalDateTime(null, converter), "Null input should produce null output");
    }

    @Test
    void shouldThrowExceptionForUnsupportedType() {
        // No conversion path defined
        Object unsupported = new Object();
        assertThrows(RuntimeException.class, () -> LocalDateTimeConversions.toLocalDateTime(unsupported, converter), "Unsupported source type should cause a conversion exception");
    }

    @Test
    void shouldReturnSameLocalDateTimeWhenInputIsLocalDateTime() {
        LocalDateTime src = LocalDateTime.of(2023, 3, 15, 10, 20, 30);
        LocalDateTime result = LocalDateTimeConversions.toLocalDateTime(src, null);
        assertEquals(src, result, "A LocalDateTime instance should be returned unchanged.");
    }

    @Test
    void shouldConvertFromLocalDate() {
        LocalDate src = LocalDate.of(2023, 3, 15);
        // 00:00
        LocalDateTime expected = src.atStartOfDay();
        LocalDateTime result = LocalDateTimeConversions.toLocalDateTime(src, null);
        assertEquals(expected, result, "LocalDate should become start‑of‑day LocalDateTime.");
    }

    @Test
    void shouldConvertFromUtilDate() {
        // 2023‑03‑15T10:20:30Z
        Date src = new Date(1678886430000L);
        LocalDateTime expected = Instant.ofEpochMilli(src.getTime()).atZone(ZoneOffset.UTC).toLocalDateTime();
        LocalDateTime result = LocalDateTimeConversions.toLocalDateTime(src, null);
        assertEquals(expected, result);
    }

    @Test
    void shouldConvertFromSqlTimestamp() {
        Timestamp src = Timestamp.valueOf("2023-03-15 10:20:30");
        LocalDateTime expected = src.toInstant().atZone(ZoneId.systemDefault()).toLocalDateTime();
        LocalDateTime result = LocalDateTimeConversions.toLocalDateTime(src, null);
        assertEquals(expected, result);
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("unsupportedTypeProvider")
    void shouldThrowIllegalArgumentExceptionForUnsupportedTypes(String description, Object input) {
        assertThrows(IllegalArgumentException.class, () -> LocalDateTimeConversions.toLocalDateTime(input, null), description);
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("invalidStringProvider")
    void shouldThrowDateTimeParseExceptionForBadStrings(String description, String input) {
        assertThrows(DateTimeParseException.class, () -> LocalDateTimeConversions.toLocalDateTime(input, null), description);
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("outOfRangeDateProvider")
    void shouldThrowDateTimeExceptionForOutOfRangeDate(String description, Date input) {
        assertThrows(DateTimeException.class, () -> LocalDateTimeConversions.toLocalDateTime(input, null), description);
    }

    @Test
    void shouldPropagateExceptionFromCustomConverter() {
        // Create a mock Converter that throws a RuntimeException for any conversion request.
        Converter mockConverter = mock(Converter.class);
        when(mockConverter.convert(any(), any())).thenThrow(new RuntimeException("converter failure"));
        String src = "2023-03-15T10:20:30";
        RuntimeException ex = assertThrows(RuntimeException.class, () -> LocalDateTimeConversions.toLocalDateTime(src, mockConverter));
        assertEquals("converter failure", ex.getMessage(), "Exception from the supplied Converter must propagate unchanged.");
    }

    @Test
    void shouldConvertFromCalendarWithSpecificZone() {
        Calendar cal = new GregorianCalendar(TimeZone.getTimeZone("Europe/Paris"));
        cal.set(2021, Calendar.JULY, 20, 10, 20, 30);
        cal.set(Calendar.MILLISECOND, 0);
        LocalDateTime expected = cal.toInstant().atZone(cal.getTimeZone().toZoneId()).toLocalDateTime();
        LocalDateTime result = LocalDateTimeConversions.toLocalDateTime(cal, null);
        assertEquals(expected, result);
    }
}
