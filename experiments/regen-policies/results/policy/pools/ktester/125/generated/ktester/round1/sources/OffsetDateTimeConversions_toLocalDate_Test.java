package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.time.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.sql.Timestamp;
import java.time.format.DateTimeParseException;
import java.util.*;
import java.util.concurrent.atomic.AtomicLong;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class OffsetDateTimeConversions_toLocalDate_Test {

    private Converter converter;

    @BeforeEach
    void setupBeforeEach() {
        // Converter with default options – sufficient for the built‑in conversions
        // Use the no‑arg constructor of ConverterOptions to obtain default settings
//         converter = new Converter(new ConverterOptions());
    }

    @AfterEach
    void teardownAfterEach() {
        // Nothing to clean up per‑test
        converter = null;
    }

    // -----------------------------------------------------------------
    private static Stream<Arguments> validConversionsProvider() {
        return Stream.of(// ZonedDateTime (UTC)
        Arguments.of(ZonedDateTime.of(2023, 8, 15, 12, 30, 0, 0, ZoneOffset.UTC), "2023-08-15", "ZonedDateTime should be converted to its LocalDate part."), // OffsetDateTime with negative offset
        Arguments.of(OffsetDateTime.of(2022, 12, 31, 23, 59, 59, 0, ZoneOffset.ofHours(-5)), "2022-12-31", "OffsetDateTime should be converted to its LocalDate part, ignoring the offset."), // LocalDate (should be unchanged)
        Arguments.of(LocalDate.of(2021, 5, 10), "2021-05-10", "LocalDate input should be returned unchanged."), // LocalDateTime
        Arguments.of(LocalDateTime.of(2020, 2, 29, 6, 15, 0), "2020-02-29", "LocalDateTime should be converted to its date component."), // java.util.Date (epoch millis for 2023‑01‑01)
        Arguments.of(new Date(1672531200000L), "2023-01-01", "java.util.Date (epoch milliseconds) should be converted to the corresponding LocalDate in the system default zone."), // java.sql.Timestamp
        Arguments.of(Timestamp.valueOf("2022-11-30 13:45:00"), "2022-11-30", "java.sql.Timestamp should be converted to its date part."), // Calendar (UTC, 2024‑06‑05)
        Arguments.of(createUtcCalendar(2024, Calendar.JUNE, 5, 0, 0, 0), "2024-06-05", "java.util.Calendar should be converted to the LocalDate representing its instant."), // Long epoch millis (2023‑01‑01)
        Arguments.of(1672531200000L, "2023-01-01", "Long epoch milliseconds should be interpreted as an instant and converted to the corresponding LocalDate."), // ISO‑8601 date string
        Arguments.of("2023-08-15", "2023-08-15", "ISO-8601 date string should be parsed to LocalDate."), // ISO‑8601 zoned date‑time string
        Arguments.of("2023-08-15T12:34:56+02:00[Europe/Paris]", "2023-08-15", "ISO-8601 zoned date‑time string should be parsed and its date component returned."));
    }

    // -----------------------------------------------------------------
    private static Stream<Arguments> numericEpochProvider() {
        return Stream.of(Arguments.of(new BigDecimal("1672531200000"), "2023-01-01", "BigDecimal representing epoch milliseconds should be converted to the correct LocalDate."), Arguments.of(new BigInteger("-86400000"), "1969-12-31", "Negative epoch milliseconds (one day before 1970‑01‑01) should yield the corresponding LocalDate."), Arguments.of(new AtomicLong(0L), "1970-01-01", "AtomicLong holding epoch milliseconds zero should be interpreted as the Unix epoch date."));
    }

    // -----------------------------------------------------------------
    private static Stream<Arguments> unsupportedTypesProvider() {
        return Stream.of(Arguments.of(Boolean.TRUE, "A Boolean value cannot be interpreted as a date/time – the conversion should raise IllegalArgumentException."), Arguments.of(new HashMap<>(), "An arbitrary Map is not a supported source type for date conversion."));
    }

    // -----------------------------------------------------------------
    private static Stream<Arguments> parsingErrorProvider() {
        return Stream.of(Arguments.of("not-a-date", DateTimeParseException.class, "String that does not match any ISO‑8601 date/time pattern should cause a DateTimeParseException."), Arguments.of("2023-08-15T12:34:56+02:00[Invalid/Zone]", DateTimeException.class, "String with a malformed time‑zone identifier should raise a DateTimeException during parsing."), Arguments.of("2023-08-15T12:34:56", DateTimeParseException.class, "ISO‑8601 date‑time without offset/zone cannot be parsed to a ZonedDateTime and results in a DateTimeParseException."), Arguments.of("", DateTimeParseException.class, "Empty string input should be rejected with a DateTimeParseException."));
    }

    // -----------------------------------------------------------------
    private static Stream<Arguments> outOfRangeProvider() {
        return Stream.of(Arguments.of(Long.MAX_VALUE, DateTimeException.class, "Epoch‑millisecond value larger than the maximum supported instant causes a DateTimeException."), Arguments.of(new BigDecimal("12345.678"), IllegalArgumentException.class, "BigDecimal with a fractional part cannot be interpreted as whole epoch milliseconds – conversion should fail."));
    }

    // -----------------------------------------------------------------
    private static Calendar createUtcCalendar(int year, int month, int day, int hour, int minute, int second) {
        Calendar cal = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
        cal.setLenient(false);
        // clear all fields first
        cal.clear();
        cal.set(year, month, day, hour, minute, second);
        return cal;
    }

    @Test
    void toLocalDate_fromOffsetDateTime() {
        OffsetDateTime odt = OffsetDateTime.of(2023, 5, 10, 15, 30, 45, 0, ZoneOffset.UTC);
        LocalDate result = OffsetDateTimeConversions.toLocalDate(odt, converter);
        assertEquals(LocalDate.of(2023, 5, 10), result);
    }

    @Test
    void toLocalDate_fromZonedDateTime() {
        ZonedDateTime zdt = ZonedDateTime.of(2022, 12, 31, 23, 59, 59, 0, ZoneId.of("America/New_York"));
        LocalDate result = OffsetDateTimeConversions.toLocalDate(zdt, converter);
        assertEquals(LocalDate.of(2022, 12, 31), result);
    }

    @Test
    void toLocalDate_fromLocalDateTime() {
        LocalDateTime ldt = LocalDateTime.of(2021, 3, 15, 8, 0, 0);
        LocalDate result = OffsetDateTimeConversions.toLocalDate(ldt, converter);
        assertEquals(LocalDate.of(2021, 3, 15), result);
    }

    @Test
    void toLocalDate_fromString() {
        // The Converter can parse ISO‑8601 date strings
        String isoDate = "2020-07-04";
        LocalDate result = OffsetDateTimeConversions.toLocalDate(isoDate, converter);
        assertEquals(LocalDate.of(2020, 7, 4), result);
    }

    @Test
    void toLocalDate_fromDate() {
        // Date representing 2019‑01‑01T00:00:00Z
        Instant instant = Instant.parse("2019-01-01T00:00:00Z");
        Date date = Date.from(instant);
        LocalDate result = OffsetDateTimeConversions.toLocalDate(date, converter);
        assertEquals(LocalDate.of(2019, 1, 1), result);
    }

    @Test
    void toLocalDate_fromLongEpochMillis() {
        // Epoch millis for 2018‑11‑30T12:34:56Z
        long epochMillis = Instant.parse("2018-11-30T12:34:56Z").toEpochMilli();
        LocalDate result = OffsetDateTimeConversions.toLocalDate(epochMillis, converter);
        assertEquals(LocalDate.of(2018, 11, 30), result);
    }

    @Test
    void toLocalDate_fromNullReturnsNull() {
        LocalDate result = OffsetDateTimeConversions.toLocalDate(null, converter);
        assertNull(result);
    }

    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("validConversionsProvider")
    void toLocalDate_validConversions(Object from, String expectedIso, String description) {
        LocalDate expected = LocalDate.parse(expectedIso);
        LocalDate result = OffsetDateTimeConversions.toLocalDate(from, converter);
        assertEquals(expected, result, description);
    }

    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("numericEpochProvider")
    void toLocalDate_numericEpochConversions(Object from, String expectedIso, String description) {
        LocalDate expected = LocalDate.parse(expectedIso);
        LocalDate result = OffsetDateTimeConversions.toLocalDate(from, converter);
        assertEquals(expected, result, description);
    }

    // -----------------------------------------------------------------
    @Test
    void toLocalDate_nullSourceThrowsNPE() {
        assertThrows(NullPointerException.class, () -> OffsetDateTimeConversions.toLocalDate(null, converter), "The source object is null – the method should throw a NullPointerException.");
    }

    @Test
    void toLocalDate_nullConverterThrowsNPE() {
        // any non‑null source
        LocalDate now = LocalDate.now();
        assertThrows(NullPointerException.class, () -> OffsetDateTimeConversions.toLocalDate(now, null), "The Converter argument is null – the method should fail with a NullPointerException.");
    }

    @ParameterizedTest(name = "[{index}] {1}")
    @MethodSource("unsupportedTypesProvider")
    void toLocalDate_unsupportedTypes(Object from, String description) {
        assertThrows(IllegalArgumentException.class, () -> OffsetDateTimeConversions.toLocalDate(from, converter), description);
    }

    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("parsingErrorProvider")
    void toLocalDate_parsingErrors(String input, Class<? extends Throwable> expectedException, String description) {
        assertThrows(expectedException, () -> OffsetDateTimeConversions.toLocalDate(input, converter), description);
    }

    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("outOfRangeProvider")
    void toLocalDate_outOfRangeOrInvalidNumeric(Object from, Class<? extends Throwable> expectedException, String description) {
        assertThrows(expectedException, () -> OffsetDateTimeConversions.toLocalDate(from, converter), description);
    }
}