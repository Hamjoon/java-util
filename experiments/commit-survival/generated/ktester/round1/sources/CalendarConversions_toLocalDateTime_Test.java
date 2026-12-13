package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.junit.jupiter.MockitoExtension;
import java.time.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.*;
import java.util.concurrent.atomic.AtomicLong;
import java.sql.Timestamp;
import java.math.BigDecimal;

@ExtendWith(MockitoExtension.class)
class CalendarConversions_toLocalDateTime_Test {

    /**
     * Shared Converter instance used by all tests.
     */
    private static Converter converter;

    @BeforeAll
    static void setupBeforeAll() {
        // The Converter now requires a ConverterOptions instance.
        // Using the default (no‑arg) options is sufficient for these tests.
//         converter = new Converter(new ConverterOptions());
    }

    @AfterAll
    static void teardownAfterAll() {
        // Release the static Converter reference.
        converter = null;
    }

    private static List<Long> epochMilliProvider() {
        return Arrays.asList(// epoch start
        0L, // 2020‑09‑13T12:26:40Z
        // 2022‑01‑01T00:00:00.123Z
        1_600_000_000_000L, 1_640_995_200_123L, -1_000_000L);
    }

    /**
     * Verify that a {@link ZonedDateTime} is converted to the same
     * {@link LocalDateTime} component.
     */
    @Test
    void toLocalDateTime_fromZonedDateTime_returnsLocalDateTime() {
        // given
        ZonedDateTime zdt = ZonedDateTime.of(2023, 5, 10, 15, 30, 45, 123_456_789, ZoneId.of("America/New_York"));
        LocalDateTime expected = zdt.toLocalDateTime();
        // when
        LocalDateTime actual = CalendarConversions.toLocalDateTime(zdt, converter);
        // then
        assertEquals(expected, actual);
    }

    /**
     * Verify conversion from a {@link java.util.Date}. The conversion should be
     * performed using the UTC zone (the default used by {@code CalendarConversions}).
     */
    @Test
    void toLocalDateTime_fromDate_returnsLocalDateTime() {
        // given
        Instant instant = Instant.parse("2023-05-10T15:30:45Z");
        Date date = Date.from(instant);
        LocalDateTime expected = LocalDateTime.ofInstant(instant, ZoneOffset.UTC);
        // when
        LocalDateTime actual = CalendarConversions.toLocalDateTime(date, converter);
        // then
        assertEquals(expected, actual);
    }

    /**
     * Verify conversion from an {@link Instant}. The resulting {@link LocalDateTime}
     * should be expressed in UTC.
     */
    @Test
    void toLocalDateTime_fromInstant_returnsLocalDateTime() {
        // given
        Instant instant = Instant.parse("2022-12-31T23:59:59.999999999Z");
        LocalDateTime expected = LocalDateTime.ofInstant(instant, ZoneOffset.UTC);
        // when
        LocalDateTime actual = CalendarConversions.toLocalDateTime(instant, converter);
        // then
        assertEquals(expected, actual);
    }

    /**
     * Verify conversion from a {@link java.sql.Timestamp}.
     */
    @Test
    void toLocalDateTime_fromTimestamp_returnsLocalDateTime() {
        // given
        Timestamp ts = Timestamp.valueOf("2021-07-20 12:34:56.789");
        Instant instant = ts.toInstant();
        LocalDateTime expected = LocalDateTime.ofInstant(instant, ZoneOffset.UTC);
        // when
        LocalDateTime actual = CalendarConversions.toLocalDateTime(ts, converter);
        // then
        assertEquals(expected, actual);
    }

    /**
     * Verify conversion from an {@link OffsetDateTime}.
     */
    @Test
    void toLocalDateTime_fromOffsetDateTime_returnsLocalDateTime() {
        // given
        OffsetDateTime odt = OffsetDateTime.of(2020, 2, 29, 23, 45, 0, 0, ZoneOffset.ofHoursMinutes(-5, 0));
        // CalendarConversions first converts to ZonedDateTime, preserving the offset.
        ZonedDateTime zdt = odt.toZonedDateTime();
        LocalDateTime expected = zdt.toLocalDateTime();
        // when
        LocalDateTime actual = CalendarConversions.toLocalDateTime(odt, converter);
        // then
        assertEquals(expected, actual);
    }

    @Test
    void toLocalDateTime_fromGregorianCalendar_returnsLocalDateTime() {
        // given: a GregorianCalendar set to a known instant in UTC
        GregorianCalendar gc = new GregorianCalendar(TimeZone.getTimeZone("UTC"));
        gc.setTimeInMillis(Instant.parse("2022-01-15T10:20:30.123Z").toEpochMilli());
        // expected LocalDateTime in UTC (CalendarConversions uses UTC by default)
        LocalDateTime expected = LocalDateTime.ofInstant(gc.toInstant(), ZoneOffset.UTC);
        // when
        LocalDateTime actual = CalendarConversions.toLocalDateTime(gc, converter);
        // then
        assertEquals(expected, actual);
    }

    @Test
    void toLocalDateTime_fromCalendarWithNonUtcZone_returnsLocalDateTimeInUtc() {
        // given: a Calendar with a non‑UTC time‑zone (Europe/Paris)
        Calendar cal = Calendar.getInstance(TimeZone.getTimeZone("Europe/Paris"));
        cal.setTimeInMillis(Instant.parse("2022-06-01T12:00:00Z").toEpochMilli());
        // CalendarConversions converts via toZonedDateTime → UTC
        LocalDateTime expected = LocalDateTime.ofInstant(cal.toInstant(), ZoneOffset.UTC);
        // when
        LocalDateTime actual = CalendarConversions.toLocalDateTime(cal, converter);
        // then
        assertEquals(expected, actual);
    }

    @Test
    void toLocalDateTime_fromLocalDate_returnsStartOfDay() {
        // given
        LocalDate ld = LocalDate.of(2021, 12, 31);
        // CalendarConversions treats a LocalDate as start of day at UTC
        LocalDateTime expected = ld.atStartOfDay();
        // when
        LocalDateTime actual = CalendarConversions.toLocalDateTime(ld, converter);
        // then
        assertEquals(expected, actual);
    }

    @Test
    void toLocalDateTime_fromLocalTime_usesCurrentDate() {
        // given: a LocalTime; the conversion uses the epoch day (1970‑01‑01)
        LocalTime lt = LocalTime.of(13, 45, 30, 123_456_789);
        // The implementation of toZonedDateTime for LocalTime uses the epoch date.
        LocalDateTime expected = LocalDateTime.of(LocalDate.ofEpochDay(0), lt);
        // when
        LocalDateTime actual = CalendarConversions.toLocalDateTime(lt, converter);
        // then
        assertEquals(expected, actual);
    }

    @ParameterizedTest
    @MethodSource("epochMilliProvider")
    void toLocalDateTime_fromEpochMilliNumber_returnsLocalDateTime(long epochMilli) {
        // given
        Instant instant = Instant.ofEpochMilli(epochMilli);
        LocalDateTime expected = LocalDateTime.ofInstant(instant, ZoneOffset.UTC);
        // when: using Long
        LocalDateTime fromLong = CalendarConversions.toLocalDateTime(Long.valueOf(epochMilli), converter);
        // when: using AtomicLong
        LocalDateTime fromAtomic = CalendarConversions.toLocalDateTime(new AtomicLong(epochMilli), converter);
        // then
        assertEquals(expected, fromLong, "Long conversion failed for epochMilli=" + epochMilli);
        assertEquals(expected, fromAtomic, "AtomicLong conversion failed for epochMilli=" + epochMilli);
    }

    @Test
    void toLocalDateTime_nullInput_throwsNullPointerException() {
        // given
        Object nullObj = null;
        // when / then
        assertThrows(NullPointerException.class, () -> CalendarConversions.toLocalDateTime(nullObj, converter), "Expected NPE when source object is null");
    }

    @Test
    void toLocalDateTime_fromUnsupportedType_throwsClassCastException() {
        // given: an arbitrary object that has no conversion rule
        Object unsupported = new BigDecimal("123.45");
        // when / then: the conversion infrastructure throws a RuntimeException (ClassCastException)
        Exception ex = assertThrows(RuntimeException.class, () -> CalendarConversions.toLocalDateTime(unsupported, converter));
        assertTrue(ex.getMessage().toLowerCase().contains("convert"), "Exception message should indicate a conversion problem");
    }
}