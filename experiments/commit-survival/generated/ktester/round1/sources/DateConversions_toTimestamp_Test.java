package com.cedarsoftware.util.convert;

import java.sql.Timestamp;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.time.*;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.Date;
import java.util.Calendar;
import java.util.TimeZone;
import java.util.concurrent.atomic.AtomicLong;
import java.util.stream.Stream;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;

import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import static org.mockito.ArgumentMatchers.*;

/**
 * Unit tests for {@link DateConversions#toTimestamp(Object, Converter)}.
 */
@ExtendWith(MockitoExtension.class)
class DateConversions_toTimestamp_Test {

    /**
     * The mock {@link Converter} that will be supplied to the static method under test.
     */
    @Mock
    Converter converter;

    @BeforeEach
    void setupBeforeEach() {
        // Ensure the mock is clean before each test.
        reset(converter);
    }

    private static Stream<Arguments> numericSource() {
        long epoch = 1625097600000L;
        return Stream.of(
                Arguments.of(epoch, epoch),                                 // Long
                Arguments.of(new BigDecimal("1625097600000"), epoch),       // BigDecimal
                Arguments.of(new AtomicLong(epoch), epoch),                // AtomicLong
                Arguments.of(new BigInteger("1625097600000"), epoch)       // BigInteger
        );
    }

    private static Stream<Arguments> stringSource() {
        long epoch = 1625097600000L;
        return Stream.of(
                Arguments.of("1625097600000", epoch),                      // numeric string
                Arguments.of("2021-07-01 00:00:00", epoch)                 // default format string
        );
    }

    private static Stream<Arguments> epochBoundarySource() {
        return Stream.of(
                Arguments.of(0L, 0L),
                Arguments.of(-86_400_000L, -86_400_000L),
                Arguments.of(Long.MAX_VALUE, Long.MAX_VALUE)
        );
    }

    private static Stream<Arguments> isoStringSource() {
        return Stream.of(
                Arguments.of("2021-07-01T00:00:00Z",
                        Instant.parse("2021-07-01T00:00:00Z").toEpochMilli()),
                Arguments.of("2021-07-01T02:00:00+02:00",
                        Instant.parse("2021-07-01T00:00:00Z").toEpochMilli()),
                Arguments.of("2021-07-01",
                        LocalDate.parse("2021-07-01")
                                .atStartOfDay(ZoneOffset.UTC)
                                .toInstant()
                                .toEpochMilli())
        );
    }

    /**
     * Verify that a {@link Long} value is turned into a {@link Timestamp}
     * whose epoch‑millis match the original long.
     */
    @Test
    void toTimestamp_fromLong_returnsCorrectTimestamp() {
        long epochMillis = 1_638_000_123_456L;
        Long input = epochMillis;
        Timestamp result = DateConversions.toTimestamp(input, converter);
        assertNotNull(result);
        assertEquals(epochMillis, result.getTime());
    }

    /**
     * Verify that a {@link Date} is converted to a {@link Timestamp}
     * using the supplied {@link Converter}.  The mock converter is
     * stubbed to return the {@code Date#getTime()} value when asked
     * for a {@code Long}.
     */
    @Test
    void toTimestamp_fromDate_usesConverterAndReturnsCorrectTimestamp() {
        Date date = new Date();
        long expectedMillis = date.getTime();
        when(converter.convert(eq(date), eq(Long.class))).thenReturn(expectedMillis);
        Timestamp result = DateConversions.toTimestamp(date, converter);
        assertNotNull(result);
        assertEquals(expectedMillis, result.getTime());
        verify(converter, times(1)).convert(eq(date), eq(Long.class));
    }

    // ---------- Direct Timestamp ----------
    @Test
    void toTimestamp_fromTimestamp_returnsEquivalent() {
        Timestamp src = new Timestamp(1625097600000L);
        Timestamp result = DateConversions.toTimestamp(src, null);
        assertEquals(src.getTime(), result.getTime());
    }

    // ---------- java.util.Date ----------
    @Test
    void toTimestamp_fromUtilDate_returnsCorrectTimestamp() {
        Date src = new Date(1625097600000L);
        Timestamp result = DateConversions.toTimestamp(src, null);
        assertEquals(1625097600000L, result.getTime());
    }

    // ---------- java.time.Instant ----------
    @Test
    void toTimestamp_fromInstant_returnsCorrectTimestamp() {
        Instant src = Instant.ofEpochMilli(1625097600000L);
        Timestamp result = DateConversions.toTimestamp(src, null);
        assertEquals(1625097600000L, result.getTime());
    }

    // ---------- Numeric types ----------
    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("numericSource")
    void toTimestamp_fromNumericTypes(Object input, long expectedMillis) {
        Timestamp result = DateConversions.toTimestamp(input, null);
        assertEquals(expectedMillis, result.getTime());
    }

    // ---------- String representations ----------
    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("stringSource")
    void toTimestamp_fromString(Object input, long expectedMillis) {
        Timestamp result = DateConversions.toTimestamp(input, null);
        assertEquals(expectedMillis, result.getTime());
    }

    // ---------- Calendar ----------
    @Test
    void toTimestamp_fromCalendar_utc() {
        Calendar cal = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
        cal.setTimeInMillis(1625097600000L);
        Timestamp result = DateConversions.toTimestamp(cal, null);
        assertEquals(1625097600000L, result.getTime());
    }

    @Test
    void toTimestamp_fromCalendar_nonUtcZone() {
        Calendar cal = Calendar.getInstance(TimeZone.getTimeZone("America/New_York"));
        cal.setTimeInMillis(1625097600000L);
        Timestamp result = DateConversions.toTimestamp(cal, null);
        assertEquals(1625097600000L, result.getTime());
    }

    // ---------- Custom Converter usage ----------
    @Test
    void toTimestamp_customConverterUsed() {
        Object custom = new Object();
        long fixedMillis = 1625097600000L;
        when(converter.convert(eq(custom), eq(Long.class))).thenReturn(fixedMillis);
        Timestamp result = DateConversions.toTimestamp(custom, converter);
        assertEquals(fixedMillis, result.getTime());
        verify(converter, times(1)).convert(eq(custom), eq(Long.class));
    }

    // ---------- LocalDateTime ----------
    @Test
    void toTimestamp_fromLocalDateTime_systemDefaultZone() {
        LocalDateTime ldt = LocalDateTime.of(2021, 7, 1, 0, 0, 0);
        ZoneId zone = ZoneId.systemDefault();
        long expected = ldt.atZone(zone).toInstant().toEpochMilli();
        Timestamp result = DateConversions.toTimestamp(ldt, null);
        assertEquals(expected, result.getTime());
    }

    @Test
    void toTimestamp_fromLocalDateTime_withNanosTruncated() {
        LocalDateTime ldt = LocalDateTime.of(1970, 1, 1, 0, 0, 0, 123_000_000);
        ZoneId zone = ZoneId.systemDefault();
        long expected = ldt.atZone(zone).toInstant().toEpochMilli();
        Timestamp result = DateConversions.toTimestamp(ldt, null);
        assertEquals(expected, result.getTime());
    }

    // ---------- ZonedDateTime ----------
    @Test
    void toTimestamp_fromZonedDateTime_utc() {
        ZonedDateTime zdt = ZonedDateTime.of(2021, 7, 1, 0, 0, 0, 0, ZoneId.of("UTC"));
        long expected = zdt.toInstant().toEpochMilli();
        Timestamp result = DateConversions.toTimestamp(zdt, null);
        assertEquals(expected, result.getTime());
    }

    @Test
    void toTimestamp_fromZonedDateTime_parisOffset() {
        ZonedDateTime zdt = ZonedDateTime.of(2021, 7, 1, 2, 0, 0, 0, ZoneId.of("Europe/Paris"));
        long expected = zdt.toInstant().toEpochMilli();
        Timestamp result = DateConversions.toTimestamp(zdt, null);
        assertEquals(expected, result.getTime());
    }

    // ---------- OffsetDateTime ----------
    @Test
    void toTimestamp_fromOffsetDateTime_utc() {
        OffsetDateTime odt = OffsetDateTime.of(2021, 7, 1, 0, 0, 0, 0, ZoneOffset.UTC);
        long expected = odt.toInstant().toEpochMilli();
        Timestamp result = DateConversions.toTimestamp(odt, null);
        assertEquals(expected, result.getTime());
    }

    @Test
    void toTimestamp_fromOffsetDateTime_plus0530() {
        OffsetDateTime odt = OffsetDateTime.of(2021, 7, 1, 5, 30, 0, 0, ZoneOffset.ofHoursMinutes(5, 30));
        long expected = odt.toInstant().toEpochMilli();
        Timestamp result = DateConversions.toTimestamp(odt, null);
        assertEquals(expected, result.getTime());
    }

    // ---------- java.sql.Date ----------
    @Test
    void toTimestamp_fromSqlDate() {
        java.sql.Date sqlDate = new java.sql.Date(1625097600000L);
        Timestamp result = DateConversions.toTimestamp(sqlDate, null);
        assertEquals(1625097600000L, result.getTime());
    }

    // ---------- LocalDate ----------
    @Test
    void toTimestamp_fromLocalDate() {
        LocalDate ld = LocalDate.of(2021, 7, 1);
        ZoneId zone = ZoneId.systemDefault();
        long expected = ld.atStartOfDay(zone).toInstant().toEpochMilli();
        Timestamp result = DateConversions.toTimestamp(ld, null);
        assertEquals(expected, result.getTime());
    }

    // ---------- LocalTime ----------
    @Test
    void toTimestamp_fromLocalTime() {
        LocalTime lt = LocalTime.of(12, 34, 56);
        LocalDate today = LocalDate.now();
        ZoneId zone = ZoneId.systemDefault();
        long expected = lt.atDate(today).atZone(zone).toInstant().toEpochMilli();
        Timestamp result = DateConversions.toTimestamp(lt, null);
        assertEquals(expected, result.getTime());
    }

    // ---------- Epoch boundary values ----------
    @ParameterizedTest(name = "epoch={0}")
    @MethodSource("epochBoundarySource")
    void toTimestamp_fromEpochBoundary(long input, long expected) {
        Timestamp result = DateConversions.toTimestamp(input, null);
        assertEquals(expected, result.getTime());
    }

    // ---------- ISO‑8601 string formats ----------
    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("isoStringSource")
    void toTimestamp_fromIsoString(String input, long expected) {
        Timestamp result = DateConversions.toTimestamp(input, null);
        assertEquals(expected, result.getTime());
    }

    // ---------- Invalid inputs ----------
    @Test
    void toTimestamp_nullSource_throwsNPE() {
        assertThrows(NullPointerException.class,
                () -> DateConversions.toTimestamp(null, null));
    }

    @Test
    void toTimestamp_unsupportedType_throwsException() {
        assertThrows(RuntimeException.class,
                () -> DateConversions.toTimestamp(Boolean.TRUE, null));
    }

    @ParameterizedTest(name = "malformed={0}")
    @ValueSource(strings = { "2021/07/01 00:00:00", "not-a-date", "" })
    void toTimestamp_malformedString_throwsIllegalArgument(String input) {
        assertThrows(IllegalArgumentException.class,
                () -> DateConversions.toTimestamp(input, null));
    }

    @Test
    void toTimestamp_converterThrows_propagatesException() {
        Object custom = new Object();
        when(converter.convert(eq(custom), eq(Long.class)))
                .thenThrow(new RuntimeException("converter failure"));
        RuntimeException ex = assertThrows(RuntimeException.class,
                () -> DateConversions.toTimestamp(custom, converter));
        assertEquals("converter failure", ex.getMessage());
    }

    @Test
    void toTimestamp_nullConverterUnsupportedType_throwsIllegalArgument() {
        Object unsupported = new Object();
        assertThrows(IllegalArgumentException.class,
                () -> DateConversions.toTimestamp(unsupported, null));
    }
}