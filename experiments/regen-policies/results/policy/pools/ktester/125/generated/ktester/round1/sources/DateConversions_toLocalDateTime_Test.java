package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.time.*;
import java.util.Calendar;
import java.util.Date;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.TimeZone;
import java.util.stream.Stream;
import java.sql.Timestamp;

@ExtendWith(MockitoExtension.class)
class DateConversions_toLocalDateTime_Test {

    private Converter converter;

    @BeforeEach
    void setupBeforeEach() {
        // The Converter class requires a ConverterOptions instance.
        // Using the default options is sufficient for these tests.
//         converter = new Converter(new ConverterOptions());
    }

    /**
     * Supplies malformed date‑time strings for the parameterized test above.
     *
     * @return a stream of arguments containing invalid strings
     */
    private static Stream<Arguments> invalidStringProvider() {
        return Stream.of(// month 13 does not exist
        Arguments.of("2022-13-01T00:00:00"), // completely non‑date text
        Arguments.of("not-a-date"), // empty string
        Arguments.of(""));
    }

    @Test
    void toLocalDateTime_fromLocalDateTime_returnsSameInstance() {
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime result = DateConversions.toLocalDateTime(now, converter);
        assertEquals(now, result);
    }

    @Test
    void toLocalDateTime_fromZonedDateTime_stripsZone() {
        ZonedDateTime zdt = ZonedDateTime.of(2023, 5, 15, 12, 30, 45, 123_456_789, ZoneId.of("Europe/Paris"));
        LocalDateTime expected = zdt.toLocalDateTime();
        LocalDateTime result = DateConversions.toLocalDateTime(zdt, converter);
        assertEquals(expected, result);
    }

    @Test
    void toLocalDateTime_fromDate_convertsUsingSystemDefaultZone() {
        // current instant
        Date date = new Date();
        Instant instant = date.toInstant();
        LocalDateTime expected = instant.atZone(ZoneId.systemDefault()).toLocalDateTime();
        LocalDateTime result = DateConversions.toLocalDateTime(date, converter);
        assertEquals(expected, result);
    }

    @Test
    void toLocalDateTime_fromTimestamp_convertsUsingSystemDefaultZone() {
        Timestamp ts = Timestamp.valueOf("2022-10-01 14:22:33.123456789");
        Instant instant = ts.toInstant();
        LocalDateTime expected = instant.atZone(ZoneId.systemDefault()).toLocalDateTime();
        LocalDateTime result = DateConversions.toLocalDateTime(ts, converter);
        assertEquals(expected, result);
    }

    @Test
    void toLocalDateTime_fromCalendar_convertsUsingCalendarTimeZone() {
        Calendar cal = Calendar.getInstance(TimeZone.getTimeZone("America/New_York"));
        cal.set(2021, Calendar.JULY, 20, 9, 15, 30);
        cal.set(Calendar.MILLISECOND, 250);
        Instant instant = cal.toInstant();
        LocalDateTime expected = instant.atZone(cal.getTimeZone().toZoneId()).toLocalDateTime();
        LocalDateTime result = DateConversions.toLocalDateTime(cal, converter);
        assertEquals(expected, result);
    }

    @Test
    void toLocalDateTime_fromLongEpochMilli_convertsCorrectly() {
        long epochMilli = System.currentTimeMillis();
        Instant instant = Instant.ofEpochMilli(epochMilli);
        LocalDateTime expected = instant.atZone(ZoneId.systemDefault()).toLocalDateTime();
        LocalDateTime result = DateConversions.toLocalDateTime(epochMilli, converter);
        assertEquals(expected, result);
    }

    @Test
    void toLocalDateTime_fromString_isoFormat_convertsCorrectly() {
        String iso = "2024-03-18T11:45:30";
        LocalDateTime expected = LocalDateTime.parse(iso, DateTimeFormatter.ISO_LOCAL_DATE_TIME);
        LocalDateTime result = DateConversions.toLocalDateTime(iso, converter);
        assertEquals(expected, result);
    }

    @Test
    void toLocalDateTime_nullInput_returnsNull() {
        assertNull(DateConversions.toLocalDateTime(null, converter));
    }

    /**
     * Verifies that passing a {@code null} source object **and** a {@code null}
     * {@link Converter} triggers a {@link NullPointerException}. The implementation
     * delegates to {@code toZonedDateTime}, which cannot operate on a null source.
     */
    @Test
    void toLocalDateTime_nullSourceAndNullConverter_throwsNPE() {
        Converter nullConverter = null;
        assertThrows(NullPointerException.class, () -> DateConversions.toLocalDateTime(null, nullConverter));
    }

    /**
     * Ensures that an unsupported source type (plain {@link Object}) results in
     * an {@link IllegalArgumentException}. The conversion logic should reject
     * values that it cannot interpret as a date/time.
     */
    @Test
    void toLocalDateTime_unsupportedType_throwsIllegalArgumentException() {
        Object unsupported = new Object();
        assertThrows(IllegalArgumentException.class, () -> DateConversions.toLocalDateTime(unsupported, converter));
    }

    /**
     * Parameterized test for various malformed string inputs that should cause
     * a {@link DateTimeParseException} when the method attempts to parse them
     * as a {@link ZonedDateTime}.
     *
     * @param malformed the string that cannot be parsed
     */
    @ParameterizedTest(name = "Invalid string \"{0}\" should throw DateTimeParseException")
    @MethodSource("invalidStringProvider")
    void toLocalDateTime_invalidString_throwsDateTimeParseException(String malformed) {
        assertThrows(DateTimeParseException.class, () -> DateConversions.toLocalDateTime(malformed, converter));
    }
}