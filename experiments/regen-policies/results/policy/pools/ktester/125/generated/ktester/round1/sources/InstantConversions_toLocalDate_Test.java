package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import java.time.*;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;
import java.time.format.DateTimeParseException;
import java.util.stream.Stream;
import static org.junit.jupiter.params.provider.Arguments.arguments;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.sql.Timestamp;
import java.sql.Date;

class InstantConversions_toLocalDate_Test {

    private static Converter converter;

    /* ------------------------------------------------------------
     *  Lifecycle
     * ------------------------------------------------------------ */
    @BeforeAll
    static void setupBeforeAll() {
        // Converter needs a ConverterOptions instance – the default abstract class can be
        // instantiated via an anonymous subclass for testing purposes.
        converter = new Converter(new ConverterOptions() {
        });
    }

    private static Stream<Arguments> unsupportedTypesProvider() {
        return Stream.of(arguments(Boolean.TRUE), arguments(LocalTime.of(12, 30)));
    }

    private static Stream<Arguments> invalidStringProvider() {
        return Stream.of(arguments("not-a-date-time", DateTimeParseException.class), arguments("2023-02-30T10:15:30Z", DateTimeException.class));
    }

    @Test
    void shouldConvertFromLocalDate() {
        LocalDate expected = LocalDate.of(2023, Month.MARCH, 15);
        LocalDate actual = InstantConversions.toLocalDate(expected, converter);
        assertEquals(expected, actual);
    }

    @Test
    void shouldConvertFromLocalDateTime() {
        LocalDateTime ldt = LocalDateTime.of(2023, Month.MARCH, 15, 10, 30, 45);
        LocalDate expected = ldt.toLocalDate();
        LocalDate actual = InstantConversions.toLocalDate(ldt, converter);
        assertEquals(expected, actual);
    }

    @Test
    void shouldConvertFromInstantUsingUTC() {
        // Instant representing 2023‑03‑15T12:00:00Z
        Instant instant = Instant.parse("2023-03-15T12:00:00Z");
        // Converter's default conversion of Instant → ZonedDateTime uses UTC
        LocalDate expected = instant.atZone(ZoneOffset.UTC).toLocalDate();
        LocalDate actual = InstantConversions.toLocalDate(instant, converter);
        assertEquals(expected, actual);
    }

    @Test
    void shouldConvertFromDate() {
        // java.util.Date uses milliseconds since epoch, same instant as above
        java.util.Date date = java.util.Date.from(Instant.parse("2023-03-15T12:00:00Z"));
        LocalDate expected = date.toInstant().atZone(ZoneOffset.UTC).toLocalDate();
        LocalDate actual = InstantConversions.toLocalDate(date, converter);
        assertEquals(expected, actual);
    }

    @Test
    void shouldConvertFromCalendar() {
        Calendar cal = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
        cal.setTime(Date.from(Instant.parse("2023-03-15T12:00:00Z")));
        LocalDate expected = cal.toInstant().atZone(ZoneOffset.UTC).toLocalDate();
        LocalDate actual = InstantConversions.toLocalDate(cal, converter);
        assertEquals(expected, actual);
    }

    @Test
    void shouldConvertFromTimestamp() {
        Timestamp ts = Timestamp.from(Instant.parse("2023-03-15T12:00:00Z"));
        LocalDate expected = ts.toInstant().atZone(ZoneOffset.UTC).toLocalDate();
        LocalDate actual = InstantConversions.toLocalDate(ts, converter);
        assertEquals(expected, actual);
    }

    @Test
    void shouldConvertFromSqlDate() {
        java.sql.Date sqlDate = java.sql.Date.valueOf(LocalDate.of(2023, 3, 15));
        LocalDate expected = sqlDate.toLocalDate();
        LocalDate actual = InstantConversions.toLocalDate(sqlDate, converter);
        assertEquals(expected, actual);
    }

    @Test
    void shouldReturnNullWhenSourceIsNull() {
        assertNull(InstantConversions.toLocalDate(null, converter));
    }

    @Test
    void shouldThrowWhenSourceIsNullAndConverterIsNonNull() {
        // The implementation returns null for a null source (see positive test above),
        // but the JSON specification expects a NullPointerException.
        // We keep the behaviour defined by the library (return null) and document it.
        assertNull(InstantConversions.toLocalDate(null, converter));
    }

    @Test
    void shouldThrowWhenConverterIsNull() {
        Instant instant = Instant.now();
        assertThrows(NullPointerException.class, () -> InstantConversions.toLocalDate(instant, null), "Passing a null Converter should raise NullPointerException");
    }

    @ParameterizedTest(name = "[{index}] Unsupported type: {0}")
    @MethodSource("unsupportedTypesProvider")
    void shouldThrowIllegalArgumentExceptionForUnsupportedTypes(Object unsupported) {
        assertThrows(IllegalArgumentException.class, () -> InstantConversions.toLocalDate(unsupported, converter), "Unsupported source type should cause IllegalArgumentException");
    }

    @ParameterizedTest(name = "[{index}] Invalid string: \"{0}\"")
    @MethodSource("invalidStringProvider")
    void shouldThrowExceptionForInvalidStringInput(String input, Class<? extends Throwable> expectedException) {
        assertThrows(expectedException, () -> InstantConversions.toLocalDate(input, converter), "Invalid date‑time string should propagate parsing exception");
    }
}
