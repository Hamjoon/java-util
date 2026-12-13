package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import java.time.*;
import java.util.Date;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.sql.Timestamp;
import java.time.format.DateTimeParseException;
import java.util.Calendar;
import java.util.GregorianCalendar;
import java.util.TimeZone;
import java.util.stream.Stream;

class InstantConversions_toLocalDateTime_Test {

    /**
     * The Converter used for all test cases.
     */
    private Converter converter;

    @BeforeEach
    void setupBeforeEach() {
        // The Converter now requires a ConverterOptions instance.
        // Using the default options is sufficient for these tests.
//         converter = new Converter(new ConverterOptions());
    }

    private static Stream<Arguments> successfulConversionProvider() {
        // LocalDateTime (exact same value)
        LocalDateTime ldt = LocalDateTime.of(2023, 5, 17, 14, 30, 45, 123_000_000);
        // ZonedDateTime (zone should be dropped)
        ZonedDateTime zdt = ZonedDateTime.of(2023, 5, 17, 14, 30, 45, 0, ZoneId.of("Europe/Paris"));
        // OffsetDateTime (offset ignored)
        OffsetDateTime odt = OffsetDateTime.of(2023, 5, 17, 14, 30, 45, 0, ZoneOffset.ofHours(2));
        // Instant (interpreted in UTC)
        Instant instant = Instant.ofEpochSecond(1_640_995_200L, 500_000_000L);
        // java.util.Date (epoch ms, interpreted in UTC)
        Date date = new Date(1_640_995_200_000L);
        // java.sql.Timestamp (nanosecond precision)
        Timestamp ts = Timestamp.valueOf("2023-05-17 14:30:45.123");
        // Calendar with specific zone (America/New_York)
        Calendar cal = Calendar.getInstance(TimeZone.getTimeZone("America/New_York"));
        cal.set(2023, Calendar.MAY, 17, 14, 30, 45);
        cal.set(Calendar.MILLISECOND, 250);
        // Long epoch milliseconds (UTC)
        Long epochLong = 1_640_995_200_000L;
        // ISO‑8601 String
        String isoString = "2023-05-17T14:30:45.123";
        // LocalDate (midnight)
        LocalDate ld = LocalDate.of(2023, 5, 17);
        // LocalTime (combined with epoch date 1970‑01‑01)
        LocalTime lt = LocalTime.of(14, 30, 45, 123_000_000);
        return Stream.of(// 1. LocalDateTime – should be equal
        Arguments.of(ldt, ldt), // 2. ZonedDateTime – zone stripped
        Arguments.of(zdt, LocalDateTime.of(2023, 5, 17, 14, 30, 45)), // 3. OffsetDateTime – offset ignored
        Arguments.of(odt, LocalDateTime.of(2023, 5, 17, 14, 30, 45)), // 4. Instant – interpreted as UTC
        Arguments.of(instant, LocalDateTime.ofInstant(instant, ZoneOffset.UTC)), // 5. java.util.Date – interpreted as UTC
        Arguments.of(date, LocalDateTime.ofInstant(date.toInstant(), ZoneOffset.UTC)), // 6. java.sql.Timestamp – nanosecond precision preserved
        Arguments.of(ts, LocalDateTime.of(2023, 5, 17, 14, 30, 45, 123_000_000)), // 7. Calendar – respects its own time‑zone
        Arguments.of(cal, LocalDateTime.ofInstant(cal.toInstant(), ZoneId.of("America/New_York"))), // 8. Long epoch milliseconds – interpreted as UTC
        Arguments.of(epochLong, LocalDateTime.ofInstant(Instant.ofEpochMilli(epochLong), ZoneOffset.UTC)), // 9. ISO‑8601 String – parsed directly
        Arguments.of(isoString, LocalDateTime.parse(isoString)), // 10. LocalDate – converted to midnight
        Arguments.of(ld, LocalDateTime.of(2023, 5, 17, 0, 0)), // 11. LocalTime – combined with epoch date (1970‑01‑01)
        Arguments.of(lt, LocalDateTime.of(LocalDate.ofEpochDay(0), lt)));
    }

    private static Stream<Arguments> exceptionConversionProvider() {
        // Malformed ISO string
        String badString = "2023/05/17 14:30:45";
        // Unsupported numeric types
        Integer intVal = Integer.valueOf(12345);
        Double doubleVal = Double.valueOf(12.34);
        // Unsupported array type
        int[] intArray = new int[] { 2023, 5, 17 };
        // Null source (already covered in a dedicated test, but included here for completeness)
        Object nullObj = null;
        // Unsupported Boolean type
        Boolean bool = Boolean.TRUE;
        return Stream.of(Arguments.of(badString, DateTimeParseException.class), Arguments.of(intVal, IllegalArgumentException.class), Arguments.of(doubleVal, IllegalArgumentException.class), Arguments.of(intArray, IllegalArgumentException.class), Arguments.of(nullObj, NullPointerException.class), Arguments.of(bool, IllegalArgumentException.class));
    }

    @Test
    void toLocalDateTime_givenLocalDateTime_returnsSameInstance() {
        // GIVEN
        LocalDateTime now = LocalDateTime.now();
        // WHEN
        LocalDateTime result = InstantConversions.toLocalDateTime(now, converter);
        // THEN
        assertEquals(now, result, "When the source is already a LocalDateTime the conversion should return an equal value.");
    }

    @Test
    void toLocalDateTime_givenInstant_returnsEquivalentLocalDateTime() {
        // GIVEN
        Instant instant = Instant.parse("2023-03-15T12:34:56Z");
        // InstantConversions uses the system default zone
        ZoneId zone = ZoneId.systemDefault();
        LocalDateTime expected = LocalDateTime.ofInstant(instant, zone);
        // WHEN
        LocalDateTime result = InstantConversions.toLocalDateTime(instant, converter);
        // THEN
        assertEquals(expected, result, "Instant should be converted to a LocalDateTime using the system default time‑zone.");
    }

    @Test
    void toLocalDateTime_givenDate_returnsEquivalentLocalDateTime() {
        // GIVEN
        // epoch start
        Date date = new Date(0L);
        ZoneId zone = ZoneId.systemDefault();
        LocalDateTime expected = LocalDateTime.ofInstant(Instant.ofEpochMilli(date.getTime()), zone);
        // WHEN
        LocalDateTime result = InstantConversions.toLocalDateTime(date, converter);
        // THEN
        assertEquals(expected, result, "java.util.Date should be converted to a LocalDateTime representing the same instant in the system default zone.");
    }

    @Test
    void toLocalDateTime_givenNull_throwsNullPointerException() {
        // GIVEN
        Object source = null;
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> InstantConversions.toLocalDateTime(source, converter), "Passing a null source should result in a NullPointerException (the internal toZonedDateTime returns null).");
    }

    @ParameterizedTest(name = "[{index}] from={0}")
    @MethodSource("successfulConversionProvider")
    void toLocalDateTime_successfulConversions(Object from, LocalDateTime expected) {
        // WHEN
        LocalDateTime result = InstantConversions.toLocalDateTime(from, converter);
        // THEN
        assertEquals(expected, result, () -> "Conversion of " + from.getClass().getSimpleName() + " did not produce the expected LocalDateTime.");
    }

    @ParameterizedTest(name = "[{index}] from={0}")
    @MethodSource("exceptionConversionProvider")
    void toLocalDateTime_expectedExceptions(Object from, Class<? extends Throwable> expectedException) {
        // WHEN / THEN
        assertThrows(expectedException, () -> InstantConversions.toLocalDateTime(from, converter), () -> "Conversion of " + (from == null ? "null" : from.getClass().getSimpleName()) + " should throw " + expectedException.getSimpleName());
    }
}