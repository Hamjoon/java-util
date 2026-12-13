package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.time.*;
import java.util.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.Mockito;
import java.time.format.DateTimeParseException;
import java.util.stream.Stream;

class NumberConversions_toLocalDate_Test {

    private Converter converter;

    @BeforeEach
    void setupBeforeEach() {
        // Converter now requires a ConverterOptions instance.
        // ConverterOptions is abstract, so we instantiate an anonymous subclass.
        converter = new Converter(new ConverterOptions() {
        });
    }

    @AfterEach
    void teardownAfterEach() {
        converter = null;
    }

    private static Stream<Arguments> provideSuccessfulConversions() {
        return Stream.of(// java.util.Date (UTC) → LocalDate
        Arguments.of(parseSource("java.util.Date:2023-03-15T00:00:00Z"), "2023-03-15", "Convert a java.util.Date representing 2023-03-15 UTC to a LocalDate; the date part should be preserved."), // java.sql.Date → LocalDate
        Arguments.of(parseSource("java.sql.Date:2023-03-15"), "2023-03-15", "Convert a java.sql.Date (sub‑class of java.util.Date) to LocalDate; should return the same calendar date."), // LocalDate (already) → LocalDate
        Arguments.of(parseSource("java.time.LocalDate:2022-02-28"), "2022-02-28", "When the source object is already a LocalDate, the method should return it unchanged."), // LocalDateTime → LocalDate
        Arguments.of(parseSource("java.time.LocalDateTime:2021-12-31T23:59:59"), "2021-12-31", "Convert a LocalDateTime to LocalDate; only the date component is kept."), // ZonedDateTime (leap day, non‑UTC) → LocalDate
        Arguments.of(parseSource("java.time.ZonedDateTime:2020-02-29T00:00:00+02:00[Europe/Paris]"), "2020-02-29", "Convert a ZonedDateTime on a leap day with a non‑UTC offset; the local date in that zone should be returned."), // OffsetDateTime → LocalDate
        Arguments.of(parseSource("java.time.OffsetDateTime:2020-03-01T01:00:00+01:00"), "2020-03-01", "Convert an OffsetDateTime to LocalDate; the offset does not affect the extracted date."), // Instant (epoch) → LocalDate (system default zone)
        Arguments.of(parseSource("java.time.Instant:1970-01-01T00:00:00Z"), "1970-01-01", "Convert the epoch Instant to LocalDate; assuming UTC is used, the result is 1970‑01‑01."), // Calendar (UTC) → LocalDate
        Arguments.of(parseSource("java.util.Calendar:1999-12-31T00:00:00Z"), "1999-12-31", "Convert a Calendar set to 1999‑12‑31 UTC to LocalDate."), // Year → LocalDate (first day of year)
        Arguments.of(parseSource("java.time.Year:2024"), "2024-01-01", "Convert a Year to LocalDate; the expected date is the first day of that year."), // null source → null result
        Arguments.of(null, null, "Passing a null source object should result in a null return (no conversion performed)."), // Extreme future LocalDate
        Arguments.of(parseSource("java.time.LocalDate:999999999-12-31"), "999999999-12-31", "Convert the maximum supported LocalDate; ensures the method handles extreme future dates."), // Extreme past LocalDate
        Arguments.of(parseSource("java.time.LocalDate:-999999999-01-01"), "-999999999-01-01", "Convert the minimum supported LocalDate; ensures the method handles extreme past dates."));
    }

    private static Stream<Arguments> provideExceptionCases() {
        return Stream.of(// Unsupported Integer source
        Arguments.of(parseSource("java.lang.Integer:123"), IllegalArgumentException.class, "Unsupported source type (Integer) should cause an IllegalArgumentException."), // LocalTime has no date component
        Arguments.of(parseSource("java.time.LocalTime:12:34:56"), IllegalArgumentException.class, "A LocalTime instance lacks a date component; conversion to ZonedDateTime (and thus LocalDate) should fail with IllegalArgumentException."), // Instant far in the future (beyond LocalDate range)
        Arguments.of(parseSource("java.time.Instant:+1000000000-01-01T00:00:00Z"), DateTimeException.class, "Instant far in the future exceeds the LocalDate range; toZonedDateTime should throw DateTimeException."), // Instant far in the past (beyond LocalDate range)
        Arguments.of(parseSource("java.time.Instant:-1000000000-01-01T00:00:00Z"), DateTimeException.class, "Instant far in the past exceeds the LocalDate range; conversion should raise DateTimeException."), // Converter that throws RuntimeException
        Arguments.of("throwingConverter", RuntimeException.class, "When a custom Converter throws a RuntimeException during conversion, the exception should propagate unchanged."));
    }

    /* -------------------------------------------------------------
     *  Helper to translate the JSON “type:value” strings into real objects.
     * ------------------------------------------------------------- */
    private static Object parseSource(String spec) {
        if (spec == null) {
            return null;
        }
        // The JSON uses the literal string "throwingConverter" only for the converter field,
        // not for the source object.  We therefore never hit this branch for 'from'.
        if (spec.equals("throwingConverter")) {
            // placeholder – actual mock is created in the test method.
            return spec;
        }
        int colon = spec.indexOf(':');
        String type = colon == -1 ? spec : spec.substring(0, colon);
        String value = colon == -1 ? "" : spec.substring(colon + 1);
        switch(type) {
            case "java.util.Date":
                return java.util.Date.from(Instant.parse(value));
            case "java.sql.Date":
                return java.sql.Date.valueOf(LocalDate.parse(value));
            case "java.time.LocalDate":
                return LocalDate.parse(value);
            case "java.time.LocalDateTime":
                return LocalDateTime.parse(value);
            case "java.time.ZonedDateTime":
                return ZonedDateTime.parse(value);
            case "java.time.OffsetDateTime":
                return OffsetDateTime.parse(value);
            case "java.time.Instant":
                return Instant.parse(value);
            case "java.util.Calendar":
                Calendar cal = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
                cal.setTime(java.util.Date.from(Instant.parse(value)));
                return cal;
            case "java.time.Year":
                return Year.of(Integer.parseInt(value));
            case "java.lang.String":
                return value;
            case "java.lang.Integer":
                return Integer.valueOf(value);
            case "java.time.LocalTime":
                return LocalTime.parse(value);
            default:
                throw new IllegalArgumentException("Unsupported test source type: " + type);
        }
    }

    @Test
    void shouldConvertLocalDateDirectly() {
        LocalDate source = LocalDate.of(2023, Month.MARCH, 15);
        LocalDate result = NumberConversions.toLocalDate(source, converter);
        assertEquals(source, result);
    }

    @Test
    void shouldConvertLocalDateTime() {
        LocalDateTime source = LocalDateTime.of(2023, Month.APRIL, 10, 14, 30, 45);
        LocalDate expected = source.toLocalDate();
        LocalDate result = NumberConversions.toLocalDate(source, converter);
        assertEquals(expected, result);
    }

    @Test
    void shouldConvertZonedDateTime() {
        ZonedDateTime source = ZonedDateTime.of(2022, 12, 5, 9, 0, 0, 0, ZoneId.of("America/New_York"));
        LocalDate expected = source.toLocalDate();
        LocalDate result = NumberConversions.toLocalDate(source, converter);
        assertEquals(expected, result);
    }

    @Test
    void shouldConvertOffsetDateTime() {
        OffsetDateTime source = OffsetDateTime.of(2021, 7, 20, 18, 15, 0, 0, ZoneOffset.ofHours(-4));
        LocalDate expected = source.toLocalDate();
        LocalDate result = NumberConversions.toLocalDate(source, converter);
        assertEquals(expected, result);
    }

    @Test
    void shouldConvertInstant() {
        Instant source = Instant.parse("2020-01-02T12:34:56Z");
        LocalDate expected = source.atZone(ZoneId.systemDefault()).toLocalDate();
        LocalDate result = NumberConversions.toLocalDate(source, converter);
        assertEquals(expected, result);
    }

    @Test
    void shouldConvertDate() {
        java.util.Date source = java.util.Date.from(Instant.parse("2019-11-08T05:00:00Z"));
        LocalDate expected = source.toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
        LocalDate result = NumberConversions.toLocalDate(source, converter);
        assertEquals(expected, result);
    }

    @Test
    void shouldConvertCalendar() {
        Calendar cal = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
        cal.set(2018, Calendar.JUNE, 25, 0, 0, 0);
        cal.set(Calendar.MILLISECOND, 0);
        LocalDate expected = cal.toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
        LocalDate result = NumberConversions.toLocalDate(cal, converter);
        assertEquals(expected, result);
    }

    @Test
    void shouldConvertStringRepresentingDate() {
        String source = "2024-02-29";
        LocalDate expected = LocalDate.of(2024, 2, 29);
        LocalDate result = NumberConversions.toLocalDate(source, converter);
        assertEquals(expected, result);
    }

    @Test
    void shouldReturnNullWhenSourceIsNull() {
        LocalDate result = NumberConversions.toLocalDate(null, converter);
        assertNull(result);
    }

    /* -------------------------------------------------------------
     *  Successful conversion test cases (group: toLocalDate)
     * ------------------------------------------------------------- */
    @ParameterizedTest(name = "{index}: {2}")
    @MethodSource("provideSuccessfulConversions")
    void shouldConvertSuccessfully(Object from, String expectedDateString, String description) {
        LocalDate result = NumberConversions.toLocalDate(from, converter);
        if (expectedDateString == null) {
            assertNull(result, description);
        } else {
            LocalDate expected = LocalDate.parse(expectedDateString);
            assertEquals(expected, result, description);
        }
    }

    /* -------------------------------------------------------------
     *  Exception‑producing test cases (group: toLocalDate_exceptions)
     * ------------------------------------------------------------- */
//     @ParameterizedTest(name = "{index}: {2}")
//     @MethodSource("provideExceptionCases")
//     void shouldThrowExpectedException(Object from, Class<? extends Throwable> expectedException, String description) {
//         Converter usedConverter = this.converter;
//         if (from instanceof String && "throwingConverter".equals(from)) {
//             usedConverter = Mockito.mock(Converter.class, invocation -> {
//                 throw new RuntimeException("forced by mock");
//             });
//         }
//         assertThrows(expectedException, () -> NumberConversions.toLocalDate(from, usedConverter), description);
//     }
}