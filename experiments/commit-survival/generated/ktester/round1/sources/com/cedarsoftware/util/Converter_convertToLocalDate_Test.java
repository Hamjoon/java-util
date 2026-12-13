package com.cedarsoftware.util;

import java.time.*;
import java.math.BigDecimal;
import java.time.format.DateTimeParseException;
import java.util.Calendar;
import java.util.Date;
import java.util.TimeZone;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Stream;
import java.sql.Timestamp;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;

/**
 * Tests for {@link Converter#convertToLocalDate(Object)}.
 */
@ExtendWith(MockitoExtension.class)
class Converter_convertToLocalDate_Test {

    /**
     * Fixed zone used for deterministic date‑time conversions.
     */
    private static final ZoneId ZONE_UTC = ZoneId.of("UTC");

    @BeforeAll
    static void setupBeforeAll() {
        // Force the JVM default time‑zone to UTC so that Date → LocalDate conversions are deterministic.
        TimeZone.setDefault(TimeZone.getTimeZone(ZONE_UTC));
    }

    private static Stream<Arguments> validConversionProvider() {
        // Helper calendar instance for the Calendar test case
        Calendar calendar = Calendar.getInstance(TimeZone.getTimeZone(ZONE_UTC));
        calendar.clear();
        calendar.set(2023, Calendar.MAY, 10);
        Date calendarDate = calendar.getTime();

        // Instant test case – expected date is derived from the system default zone (UTC due to @BeforeAll)
        Instant instant = Instant.parse("2023-05-10T00:00:00Z");
        LocalDate instantExpected = LocalDate.ofInstant(instant, ZONE_UTC);

        // java.util.Date test case – also uses UTC because of the forced default zone
        Date utilDate = Date.from(instant);

        // java.sql.Timestamp test case
        Timestamp timestamp = Timestamp.valueOf("2023-05-10 12:45:30");

        // java.sql.Date test case
        java.sql.Date sqlDate = java.sql.Date.valueOf("2023-05-10");

        // ZonedDateTime test case (UTC zone)
        ZonedDateTime zoned = ZonedDateTime.of(2023, 5, 10, 14, 30, 0, 0, ZONE_UTC);

        // Boundary dates – one day before 1970‑01‑01 UTC
        Date preEpoch = new Date(-86_400_000L);

        return Stream.of(
                Arguments.of("LocalDate instance is returned unchanged", LocalDate.of(2023, 5, 10), LocalDate.of(2023, 5, 10)),
                Arguments.of("LocalDateTime is truncated to its date part", LocalDateTime.of(2023, 5, 10, 14, 30, 0), LocalDate.of(2023, 5, 10)),
                Arguments.of("java.util.Date is converted using UTC default zone", utilDate, LocalDate.of(2023, 5, 10)),
                Arguments.of("java.sql.Timestamp is converted, time component ignored", timestamp, LocalDate.of(2023, 5, 10)),
                Arguments.of("Calendar set to a specific date yields the same LocalDate", calendar, LocalDate.of(2023, 5, 10)),
                Arguments.of("ISO‑8601 String is parsed into a LocalDate", "2023-05-10", LocalDate.of(2023, 5, 10)),
                Arguments.of("ZonedDateTime extracts the date part in its zone", zoned, LocalDate.of(2023, 5, 10)),
                Arguments.of("Instant is converted using the system default zone (UTC)", instant, instantExpected),
                Arguments.of("java.sql.Date maps directly to LocalDate", sqlDate, LocalDate.of(2023, 5, 10)),
                Arguments.of("LocalDate.MIN is returned unchanged", LocalDate.MIN, LocalDate.MIN),
                Arguments.of("LocalDate.MAX is returned unchanged", LocalDate.MAX, LocalDate.MAX),
                Arguments.of("Date before epoch converts to the preceding LocalDate", preEpoch, LocalDate.of(1969, 12, 31))
        );
    }

    private static Stream<Arguments> unsupportedConversionProvider() {
        return Stream.of(
                Arguments.of("Integer source is not convertible", 12345, IllegalArgumentException.class),
                Arguments.of("Boolean source is not convertible", true, IllegalArgumentException.class),
                Arguments.of("BigDecimal source is not convertible", BigDecimal.valueOf(20230510), IllegalArgumentException.class),
                Arguments.of("Non‑ISO String causes parsing failure", "05/10/2023", DateTimeParseException.class),
                Arguments.of("Empty String cannot be parsed", "", DateTimeParseException.class),
                Arguments.of("AtomicInteger source is not convertible", new AtomicInteger(20230510), IllegalArgumentException.class),
                Arguments.of("LocalTime cannot be converted to LocalDate", LocalTime.of(12, 30), IllegalArgumentException.class),
                Arguments.of("OffsetDateTime is unsupported", OffsetDateTime.now(), IllegalArgumentException.class),
                Arguments.of("YearMonth is unsupported", YearMonth.of(2023, 5), IllegalArgumentException.class),
                Arguments.of("MonthDay is unsupported", MonthDay.of(5, 10), IllegalArgumentException.class)
        );
    }

    @Test
    void convertFromLocalDate_returnsSameInstance() {
        // given
        LocalDate source = LocalDate.of(2023, Month.MARCH, 15);
        // when
        LocalDate result = Converter.convertToLocalDate(source);
        // then
        Assertions.assertEquals(source, result);
    }

    @Test
    void convertFromLocalDateTime_truncatesToDate() {
        // given
        LocalDateTime source = LocalDateTime.of(2023, Month.MARCH, 15, 10, 30, 45);
        LocalDate expected = source.toLocalDate();
        // when
        LocalDate result = Converter.convertToLocalDate(source);
        // then
        Assertions.assertEquals(expected, result);
    }

    @Test
    void convertFromZonedDateTime_truncatesToDate() {
        // given
        ZonedDateTime source = ZonedDateTime.of(2023, 3, 15, 22, 5, 0, 0, ZONE_UTC);
        LocalDate expected = source.toLocalDate();
        // when
        LocalDate result = Converter.convertToLocalDate(source);
        // then
        Assertions.assertEquals(expected, result);
    }

    @Test
    void convertFromUtilDate_usesInstantInUTC() {
        // given
        LocalDate expected = LocalDate.of(2023, Month.MARCH, 15);
        // Create a java.util.Date that represents the same day at start‑of‑day UTC
        Instant instant = expected.atStartOfDay(ZONE_UTC).toInstant();
        Date source = Date.from(instant);
        // when
        LocalDate result = Converter.convertToLocalDate(source);
        // then
        Assertions.assertEquals(expected, result);
    }

    @Test
    void convertFromSqlTimestamp_usesInstantInUTC() {
        // given
        LocalDate expected = LocalDate.of(2023, Month.MARCH, 15);
        Instant instant = expected.atStartOfDay(ZONE_UTC).toInstant();
        java.sql.Timestamp source = java.sql.Timestamp.from(instant);
        // when
        LocalDate result = Converter.convertToLocalDate(source);
        // then
        Assertions.assertEquals(expected, result);
    }

    @Test
    void convertFromString_parsesISODate() {
        // given
        String source = "2023-03-15";
        LocalDate expected = LocalDate.of(2023, Month.MARCH, 15);
        // when
        LocalDate result = Converter.convertToLocalDate(source);
        // then
        Assertions.assertEquals(expected, result);
    }

    @Test
    void convertFromNull_returnsNull() {
        // given
        Object source = null;
        // when
        LocalDate result = Converter.convertToLocalDate(source);
        // then
        Assertions.assertNull(result);
    }

    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("validConversionProvider")
    void convertToLocalDate_validConversions(String description, Object source, LocalDate expected) {
        // when
        LocalDate result = Converter.convertToLocalDate(source);
        // then
        Assertions.assertEquals(expected, result, description);
    }

    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("unsupportedConversionProvider")
    void convertToLocalDate_unsupportedTypes(String description, Object source, Class<? extends Throwable> expectedException) {
        // when / then
        Assertions.assertThrows(expectedException, () -> Converter.convertToLocalDate(source), description);
    }
}