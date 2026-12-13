package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.time.*;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import java.time.format.DateTimeParseException;
import java.util.stream.Stream;
import java.sql.Timestamp;

@ExtendWith(MockitoExtension.class)
class NumberConversions_toLocalDate_Test {

    /**
     * The Converter instance used for all tests.
     */
    private Converter converter;

    @BeforeEach
    void setupBeforeEach() {
        // The Converter class requires a ConverterOptions instance.
//         converter = new Converter(new ConverterOptions());
    }

    @AfterEach
    void teardownAfterEach() {
        // Explicitly release the reference – helps the garbage collector when many tests run.
        converter = null;
    }

    static Stream<Arguments> validConversionProvider() {
        return Stream.of(// LocalDate – should be unchanged
        Arguments.of("LocalDate source returns same instance", LocalDate.of(2023, 5, 10), LocalDate.of(2023, 5, 10)), // LocalDateTime – truncates to date
        Arguments.of("LocalDateTime source truncates to date", LocalDateTime.of(2023, 5, 10, 15, 30, 45), LocalDate.of(2023, 5, 10)), // ZonedDateTime – date component preserved
        Arguments.of("ZonedDateTime source preserves its date", ZonedDateTime.of(2023, 5, 10, 15, 30, 0, 0, ZoneId.of("Europe/Paris")), LocalDate.of(2023, 5, 10)), // Instant – converted using system default zone
        Arguments.of("Instant source uses system default zone", Instant.parse("2023-05-10T12:00:00Z"), Instant.parse("2023-05-10T12:00:00Z").atZone(ZoneId.systemDefault()).toLocalDate()), // java.util.Date – interpreted as instant
        Arguments.of("java.util.Date source uses instant conversion", Date.from(Instant.parse("2023-05-10T00:00:00Z")), Instant.parse("2023-05-10T00:00:00Z").atZone(ZoneId.systemDefault()).toLocalDate()), // Calendar – respects its timezone
        Arguments.of("Calendar source respects its timezone", createUtcCalendar(2023, Calendar.MAY, 10, 0, 0, 0), ZonedDateTime.ofInstant(Instant.ofEpochMilli(createUtcCalendar(2023, Calendar.MAY, 10, 0, 0, 0).getTimeInMillis()), ZoneId.of("UTC")).toLocalDate()), // java.sql.Timestamp – treated like Date
        Arguments.of("Timestamp source treated like Date", Timestamp.valueOf("2023-05-10 23:59:59"), Timestamp.valueOf("2023-05-10 23:59:59").toInstant().atZone(ZoneId.systemDefault()).toLocalDate()), // OffsetDateTime – offset taken into account
        Arguments.of("OffsetDateTime source respects offset", OffsetDateTime.of(2023, 5, 10, 8, 15, 0, 0, ZoneOffset.ofHours(-4)), OffsetDateTime.of(2023, 5, 10, 8, 15, 0, 0, ZoneOffset.ofHours(-4)).atZoneSameInstant(ZoneId.systemDefault()).toLocalDate()), // Long epoch millis – interpreted as instant
        Arguments.of("Long epoch millis source interpreted as instant", Long.valueOf(Instant.parse("2023-05-10T00:00:00Z").toEpochMilli()), Instant.parse("2023-05-10T00:00:00Z").atZone(ZoneId.systemDefault()).toLocalDate()), // ISO‑8601 String – parsed directly
        Arguments.of("String source parsed as ISO‑8601 date", "2023-05-10", LocalDate.of(2023, 5, 10)));
    }

    private static Calendar createUtcCalendar(int year, int month, int day, int hour, int minute, int second) {
        Calendar cal = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
        cal.set(year, month, day, hour, minute, second);
        cal.set(Calendar.MILLISECOND, 0);
        return cal;
    }

    static Stream<Arguments> unsupportedSourceProvider() {
        return Stream.of(Arguments.of("Boolean source is unsupported", Boolean.TRUE), Arguments.of("Arbitrary Object is unsupported", new Object()), Arguments.of("LocalTime lacks date information", LocalTime.of(15, 30)));
    }

    static Stream<Arguments> invalidStringProvider() {
        return Stream.of(Arguments.of("Wrong delimiter", "2023/05/10"), Arguments.of("Invalid month (13)", "2023-13-01"), Arguments.of("Completely non‑date string", "not-a-date"));
    }

    @Test
    void toLocalDate_fromLocalDate_returnsSameInstance() {
        LocalDate source = LocalDate.of(2023, 5, 17);
        LocalDate result = NumberConversions.toLocalDate(source, converter);
        assertEquals(source, result);
    }

    @Test
    void toLocalDate_fromLocalDateTime_truncatesToDate() {
        LocalDateTime source = LocalDateTime.of(2023, 5, 17, 15, 30, 45);
        LocalDate expected = source.toLocalDate();
        LocalDate result = NumberConversions.toLocalDate(source, converter);
        assertEquals(expected, result);
    }

    @Test
    void toLocalDate_fromZonedDateTime_respectsZone() {
        ZonedDateTime source = ZonedDateTime.of(2023, 5, 17, 23, 0, 0, 0, ZoneId.of("UTC"));
        LocalDate expected = source.toLocalDate();
        LocalDate result = NumberConversions.toLocalDate(source, converter);
        assertEquals(expected, result);
    }

    @Test
    void toLocalDate_fromInstant_usesSystemDefaultZone() {
        Instant instant = Instant.parse("2023-05-17T12:34:56Z");
        ZoneId zone = ZoneId.systemDefault();
        LocalDate expected = instant.atZone(zone).toLocalDate();
        LocalDate result = NumberConversions.toLocalDate(instant, converter);
        assertEquals(expected, result);
    }

    @Test
    void toLocalDate_fromDate_usesInstantConversion() {
        Date source = Date.from(Instant.parse("2023-05-17T08:15:00Z"));
        ZoneId zone = ZoneId.systemDefault();
        LocalDate expected = source.toInstant().atZone(zone).toLocalDate();
        LocalDate result = NumberConversions.toLocalDate(source, converter);
        assertEquals(expected, result);
    }

    @Test
    void toLocalDate_fromCalendar_usesCalendarTime() {
        Calendar cal = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
        cal.set(2023, Calendar.MAY, 17, 0, 0, 0);
        cal.set(Calendar.MILLISECOND, 0);
        ZoneId zone = cal.getTimeZone().toZoneId();
        LocalDate expected = cal.toInstant().atZone(zone).toLocalDate();
        LocalDate result = NumberConversions.toLocalDate(cal, converter);
        assertEquals(expected, result);
    }

    @Test
    void toLocalDate_fromLongEpochMillis() {
        // 2023-05-17T00:00:00Z
        long epochMillis = 1684281600000L;
        ZoneId zone = ZoneId.systemDefault();
        LocalDate expected = Instant.ofEpochMilli(epochMillis).atZone(zone).toLocalDate();
        LocalDate result = NumberConversions.toLocalDate(epochMillis, converter);
        assertEquals(expected, result);
    }

    @Test
    void toLocalDate_fromString_parsesSupportedFormats() {
        String source = "2023-05-17";
        LocalDate expected = LocalDate.parse(source);
        LocalDate result = NumberConversions.toLocalDate(source, converter);
        assertEquals(expected, result);
    }

    @Test
    void toLocalDate_fromNull_returnsNull() {
        assertNull(NumberConversions.toLocalDate(null, converter));
    }

    @Test
    void toLocalDate_fromUnsupportedType_throwsException() {
        Object unsupported = new Object();
        assertThrows(IllegalArgumentException.class, () -> NumberConversions.toLocalDate(unsupported, converter));
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("validConversionProvider")
    void toLocalDate_validConversions(String description, Object source, LocalDate expected) {
        LocalDate result = NumberConversions.toLocalDate(source, converter);
        assertEquals(expected, result, description);
    }

    @Test
    void toLocalDate_fromYear_convertsToFirstDayOfYear() {
        Year source = Year.of(2023);
        LocalDate expected = LocalDate.of(2023, 1, 1);
        LocalDate result = NumberConversions.toLocalDate(source, converter);
        assertEquals(expected, result);
    }

    @Test
    void toLocalDate_nullSource_throwsNullPointerException() {
        assertThrows(NullPointerException.class, () -> NumberConversions.toLocalDate(null, converter));
    }

    @Test
    void toLocalDate_nullConverter_throwsNullPointerException() {
        assertThrows(NullPointerException.class, () -> NumberConversions.toLocalDate(LocalDate.now(), null));
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("unsupportedSourceProvider")
    void toLocalDate_unsupportedSource_throwsIllegalArgumentException(String description, Object source) {
        assertThrows(IllegalArgumentException.class, () -> NumberConversions.toLocalDate(source, converter), description);
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("invalidStringProvider")
    void toLocalDate_invalidString_throwsDateTimeParseException(String description, String source) {
        assertThrows(DateTimeParseException.class, () -> NumberConversions.toLocalDate(source, converter), description);
    }

    @Test
    void toLocalDate_doubleEpochMillis_throwsIllegalArgumentException() {
        Double source = Double.valueOf(1_620_000_000_000.0);
        assertThrows(IllegalArgumentException.class, () -> NumberConversions.toLocalDate(source, converter));
    }

    @Test
    void toLocalDate_yearMonth_throwsIllegalArgumentException() {
        YearMonth source = YearMonth.of(2023, 5);
        assertThrows(IllegalArgumentException.class, () -> NumberConversions.toLocalDate(source, converter));
    }
}