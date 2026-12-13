package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.time.*;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.Mock;
import java.time.format.DateTimeParseException;
import static org.mockito.Mockito.*;
import java.sql.Timestamp;

@ExtendWith(MockitoExtension.class)
class CalendarConversions_toLocalDate_Test {

    private static Converter converter;

    @BeforeAll
    static void setupBeforeAll() {
        // The Converter needs a concrete ConverterOptions instance – the library provides
        // {@code DefaultConverterOptions} as the standard implementation.
        ConverterOptions options = new DefaultConverterOptions();
        converter = new Converter(options);
    }

    @Test
    void toLocalDate_fromDate() {
        // 1970‑01‑01T00:00:00Z
        Date date = new Date(0L);
        LocalDate expected = LocalDate.of(1970, 1, 1);
        LocalDate actual = CalendarConversions.toLocalDate(date, converter);
        assertEquals(expected, actual);
    }

    @Test
    void toLocalDate_fromTimestamp() {
        Timestamp ts = new Timestamp(0L);
        LocalDate expected = LocalDate.of(1970, 1, 1);
        LocalDate actual = CalendarConversions.toLocalDate(ts, converter);
        assertEquals(expected, actual);
    }

    @Test
    void toLocalDate_fromLocalDateTime() {
        LocalDateTime ldt = LocalDateTime.of(2022, 5, 15, 10, 30, 45);
        LocalDate expected = LocalDate.of(2022, 5, 15);
        LocalDate actual = CalendarConversions.toLocalDate(ldt, converter);
        assertEquals(expected, actual);
    }

    @Test
    void toLocalDate_fromZonedDateTime() {
        ZonedDateTime zdt = ZonedDateTime.of(2021, 12, 31, 23, 59, 59, 0, ZoneOffset.UTC);
        LocalDate expected = LocalDate.of(2021, 12, 31);
        LocalDate actual = CalendarConversions.toLocalDate(zdt, converter);
        assertEquals(expected, actual);
    }

    @Test
    void toLocalDate_fromOffsetDateTime() {
        OffsetDateTime odt = OffsetDateTime.of(2020, 2, 29, 12, 0, 0, 0, ZoneOffset.ofHours(-5));
        LocalDate expected = LocalDate.of(2020, 2, 29);
        LocalDate actual = CalendarConversions.toLocalDate(odt, converter);
        assertEquals(expected, actual);
    }

    @Test
    void toLocalDate_fromCalendar() {
        Calendar cal = new GregorianCalendar(TimeZone.getTimeZone("UTC"));
        // 1970‑01‑01T00:00:00Z
        cal.setTimeInMillis(0L);
        LocalDate expected = LocalDate.of(1970, 1, 1);
        LocalDate actual = CalendarConversions.toLocalDate(cal, converter);
        assertEquals(expected, actual);
    }

    @Test
    void toLocalDate_fromLongEpochMilli() {
        // epoch start
        Long epochMilli = 0L;
        LocalDate expected = LocalDate.of(1970, 1, 1);
        LocalDate actual = CalendarConversions.toLocalDate(epochMilli, converter);
        assertEquals(expected, actual);
    }

    @Test
    void toLocalDate_fromNullReturnsNull() {
        assertNull(CalendarConversions.toLocalDate(null, converter));
    }

    /**
     * When the source object is {@code null} the underlying {@code toZonedDateTime}
     * implementation is expected to throw a {@link NullPointerException}.
     */
    @Test
    void test_toLocalDate_nullSource_throwsNPE() {
        // Arrange: a mocked Converter (the actual behavior is irrelevant because the source is null)
        Converter mockConverter = mock(Converter.class);
        // Act & Assert
        assertThrows(NullPointerException.class, () -> CalendarConversions.toLocalDate(null, mockConverter), "Expected NullPointerException when source object is null");
    }

    /**
     * When the {@link Converter} argument itself is {@code null} the method should
     * fail fast with a {@link NullPointerException}.
     */
    @Test
    void test_toLocalDate_nullConverter_throwsNPE() {
        // any non‑null source
        LocalDate now = LocalDate.now();
        assertThrows(NullPointerException.class, () -> CalendarConversions.toLocalDate(now, null), "Expected NullPointerException when Converter is null");
    }

    /**
     * Passing an unsupported type (e.g., {@link Boolean}) must result in an
     * {@link IllegalArgumentException}.
     */
    @Test
    void test_toLocalDate_unsupportedType_throwsIllegalArgumentException() {
        Converter mockConverter = mock(Converter.class);
        Boolean unsupported = Boolean.TRUE;
        assertThrows(IllegalArgumentException.class, () -> CalendarConversions.toLocalDate(unsupported, mockConverter), "Expected IllegalArgumentException for unsupported Boolean source");
    }

    /**
     * A string that looks like a date but contains an impossible calendar date
     * (e.g., February 30th) should cause a {@link DateTimeException}
     * during conversion.
     */
    @Test
    void test_toLocalDate_invalidDateString_throwsDateTimeException() {
        Converter mockConverter = mock(Converter.class);
        String invalidDate = "2023-02-30";
        assertThrows(DateTimeException.class, () -> CalendarConversions.toLocalDate(invalidDate, mockConverter), "Expected DateTimeException for impossible date string");
    }

    /**
     * A completely unparsable string should trigger a {@link DateTimeParseException},
     * which is a subclass of {@link DateTimeException}.
     */
    @Test
    void test_toLocalDate_malformedString_throwsDateTimeParseException() {
        Converter mockConverter = mock(Converter.class);
        String malformed = "not-a-date";
        assertThrows(DateTimeParseException.class, () -> CalendarConversions.toLocalDate(malformed, mockConverter), "Expected DateTimeParseException for non‑date string");
    }
}
