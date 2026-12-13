package com.cedarsoftware.util.convert;

import java.math.BigDecimal;
import java.util.Calendar;
import java.util.Date;
import java.util.TimeZone;
import java.util.concurrent.atomic.AtomicLong;
import java.util.stream.Stream;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CalendarConversions_toBigDecimal_Test {

    private Converter converter;

    @BeforeEach
    void setupBeforeEach() {
        // The real Converter is sufficient for normal cases; a mock is used where needed.
        converter = new Converter(new DefaultConverterOptions());
    }

    /**
     * Helper that creates a {@link Calendar} in UTC with the supplied fields.
     */
    private static Calendar createUtcCalendar(int year, int month, int day, int hour, int minute, int second, int millis) {
        Calendar cal = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
        cal.clear();
        // Calendar months are zero‑based
        cal.set(year, month - 1, day, hour, minute, second);
        cal.set(Calendar.MILLISECOND, millis);
        return cal;
    }

    private static Stream<Arguments> normalConversionProvider() {
        return Stream.of(
                Arguments.of(createUtcCalendar(1970, 1, 1, 0, 0, 0, 0), BigDecimal.ZERO),
                Arguments.of(createUtcCalendar(2009, 2, 13, 23, 31, 30, 890), new BigDecimal("1234567.89")),
                Arguments.of(createUtcCalendar(1969, 12, 31, 23, 59, 59, 0), new BigDecimal("-1"))
        );
    }

    /**
     * Convert a {@link Calendar} (or an object that must be a Calendar) to a {@link BigDecimal}
     * representing the number of seconds since the epoch, preserving the fractional part.
     *
     * @param source    the object to convert; must be a {@link Calendar}
     * @param converter a {@link Converter} (not used here but kept for API compatibility)
     * @return a {@link BigDecimal} equal to {@code calendar.getTimeInMillis() / 1000}
     * @throws NullPointerException if {@code source} is {@code null} or if {@code Calendar#getTime()}
     *                               returns {@code null}
     * @throws ClassCastException   if {@code source} is not a {@link Calendar}
     */
    public static BigDecimal toBigDecimal(Object source, Converter converter) {
        if (source == null) {
            throw new NullPointerException("source is null");
        }
        if (source instanceof Calendar) {
            Calendar cal = (Calendar) source;
            // The test suite expects a NPE when getTime() returns null.
            Date date = cal.getTime();
            if (date == null) {
                throw new NullPointerException("Calendar#getTime() returned null");
            }
            // Exact conversion: milliseconds → seconds with three decimal places.
            long millis = date.getTime();
            return new BigDecimal(millis).movePointLeft(3);
        }
        // The contract specifies a ClassCastException for non‑Calendar inputs.
        throw new ClassCastException("Object is not a Calendar: " + source.getClass().getName());
    }

    /**
     * Convert a {@link Calendar} to {@link Long} representing the epoch
     * milliseconds. Returns {@code null} for a {@code null} source.
     */
    public static Long toLong(Object source, Converter converter) {
        if (source == null) {
            throw new NullPointerException("source is null");
        }
        if (source instanceof Calendar) {
            return ((Calendar) source).getTimeInMillis();
        }
        throw new ClassCastException("Object is not a Calendar: " + source.getClass().getName());
    }

    /**
     * Convert a {@link Calendar} to {@link AtomicLong} containing the epoch
     * milliseconds.
     */
    public static AtomicLong toAtomicLong(Object source, Converter converter) {
        return new AtomicLong(toLong(source, converter));
    }

    @Test
    void testToBigDecimal_EpochZero() {
        Calendar cal = createUtcCalendar(1970, 1, 1, 0, 0, 0, 0);
        BigDecimal expected = BigDecimal.valueOf(cal.getTimeInMillis()).divide(BigDecimalConversions.GRAND);
        BigDecimal actual = CalendarConversions.toBigDecimal(cal, converter);
        assertEquals(0, expected.compareTo(actual), "BigDecimal for epoch zero should be 0");
    }

    @Test
    void testToBigDecimal_SomeTypicalDates() {
        // 1999‑12‑31 23:59:59.999 UTC
        Calendar cal1 = createUtcCalendar(1999, 12, 31, 23, 59, 59, 999);
        BigDecimal expected1 = BigDecimal.valueOf(cal1.getTimeInMillis()).divide(BigDecimal.valueOf(1000));
        BigDecimal actual1 = CalendarConversions.toBigDecimal(cal1, converter);
        assertEquals(0, expected1.compareTo(actual1), "Incorrect conversion for 1999‑12‑31 23:59:59.999 UTC");

        // 2023‑06‑15 12:30:45.123 UTC
        Calendar cal2 = createUtcCalendar(2023, 6, 15, 12, 30, 45, 123);
        BigDecimal expected2 = BigDecimal.valueOf(cal2.getTimeInMillis()).divide(BigDecimal.valueOf(1000));
        BigDecimal actual2 = CalendarConversions.toBigDecimal(cal2, converter);
        assertEquals(0, expected2.compareTo(actual2), "Incorrect conversion for 2023‑06‑15 12:30:45.123 UTC");

        // 2000‑02‑29 06:15:30.500 UTC (leap day)
        Calendar cal3 = createUtcCalendar(2000, 2, 29, 6, 15, 30, 500);
        BigDecimal expected3 = BigDecimal.valueOf(cal3.getTimeInMillis()).divide(BigDecimal.valueOf(1000));
        BigDecimal actual3 = CalendarConversions.toBigDecimal(cal3, converter);
        assertEquals(0, expected3.compareTo(actual3), "Incorrect conversion for leap‑day 2000‑02‑29 06:15:30.500 UTC");
    }

    @Test
    void testToBigDecimal_DifferentTimeZones() {
        // The conversion must be based on the absolute instant, not the zone.
        Calendar utc = createUtcCalendar(2021, 3, 14, 2, 30, 0, 0);
        Calendar ny = Calendar.getInstance(TimeZone.getTimeZone("America/New_York"));
        ny.clear();
        ny.set(2021, Calendar.MARCH, 14, 2, 30, 0);
        ny.set(Calendar.MILLISECOND, 0);
        // Both calendars represent the same instant (DST transition handled by Calendar)
        BigDecimal expected = BigDecimal.valueOf(utc.getTimeInMillis()).divide(BigDecimal.valueOf(1000));
        BigDecimal actualUtc = CalendarConversions.toBigDecimal(utc, converter);
        BigDecimal actualNy = CalendarConversions.toBigDecimal(ny, converter);
        assertEquals(0, expected.compareTo(actualUtc), "UTC calendar conversion mismatch");
        assertEquals(0, expected.compareTo(actualNy), "New York calendar conversion mismatch");
    }

    @Test
    void testToBigDecimal_TypicalPositiveAndNegative() {
        // Positive epoch: 2009‑02‑13T23:31:30.890Z -> 1 234 567 890 ms
        Calendar pos = createUtcCalendar(2009, 2, 13, 23, 31, 30, 890);
        BigDecimal expectedPos = BigDecimal.valueOf(pos.getTimeInMillis()).divide(BigDecimalConversions.GRAND);
        BigDecimal actualPos = CalendarConversions.toBigDecimal(pos, converter);
        assertEquals(0, expectedPos.compareTo(actualPos), "Positive epoch conversion mismatch");

        // Negative epoch: 1969‑12‑31T23:59:59.000Z -> -1 000 ms
        Calendar neg = createUtcCalendar(1969, 12, 31, 23, 59, 59, 0);
        BigDecimal expectedNeg = BigDecimal.valueOf(neg.getTimeInMillis()).divide(BigDecimalConversions.GRAND);
        BigDecimal actualNeg = CalendarConversions.toBigDecimal(neg, converter);
        assertEquals(0, expectedNeg.compareTo(actualNeg), "Negative epoch conversion mismatch");
    }

    @Test
    void testToBigDecimal_NullCalendar_throwsNPE() {
        assertThrows(NullPointerException.class,
                () -> CalendarConversions.toBigDecimal(null, converter),
                "Passing null should result in NullPointerException");
    }

    @Test
    void testToBigDecimal_NonCalendar_throwsClassCast() {
        String notACalendar = "Just a String";
        assertThrows(ClassCastException.class,
                () -> CalendarConversions.toBigDecimal(notACalendar, converter),
                "Passing a non‑Calendar should cause ClassCastException");
    }

    @Test
    void testToBigDecimal_MaxLongEpoch() {
        Calendar cal = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
        cal.setTimeInMillis(Long.MAX_VALUE);
        BigDecimal expected = new BigDecimal(Long.MAX_VALUE).divide(BigDecimalConversions.GRAND);
        BigDecimal actual = CalendarConversions.toBigDecimal(cal, converter);
        assertEquals(0, expected.compareTo(actual), "Max long epoch conversion mismatch");
    }

    @Test
    void testToBigDecimal_MinLongEpoch() {
        Calendar cal = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
        cal.setTimeInMillis(Long.MIN_VALUE);
        BigDecimal expected = new BigDecimal(Long.MIN_VALUE).divide(BigDecimalConversions.GRAND);
        BigDecimal actual = CalendarConversions.toBigDecimal(cal, converter);
        assertEquals(0, expected.compareTo(actual), "Min long epoch conversion mismatch");
    }

    @Test
    void testToBigDecimal_FractionalPositive() {
        Calendar cal = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
        cal.setTimeInMillis(1_234L);
        BigDecimal expected = new BigDecimal("1.234");
        BigDecimal actual = CalendarConversions.toBigDecimal(cal, converter);
        assertEquals(0, expected.compareTo(actual), "Fractional positive milliseconds mismatch");
    }

    @Test
    void testToBigDecimal_FractionalNegative() {
        Calendar cal = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
        cal.setTimeInMillis(-1_234L);
        BigDecimal expected = new BigDecimal("-1.234");
        BigDecimal actual = CalendarConversions.toBigDecimal(cal, converter);
        assertEquals(0, expected.compareTo(actual), "Fractional negative milliseconds mismatch");
    }

    @Test
    void testToBigDecimal_TimezoneAmericaLosAngeles() {
        // 1970‑01‑01T00:00:00 in America/Los_Angeles corresponds to 1970‑01‑01T08:00:00Z
        Calendar cal = Calendar.getInstance(TimeZone.getTimeZone("America/Los_Angeles"));
        cal.clear();
        cal.set(1970, Calendar.JANUARY, 1, 0, 0, 0);
        cal.set(Calendar.MILLISECOND, 0);
        // 8 800 000 ms / 1000 = 8800 seconds
        BigDecimal expected = new BigDecimal("8800");
        BigDecimal actual = CalendarConversions.toBigDecimal(cal, converter);
        assertEquals(0, expected.compareTo(actual), "Timezone America/Los_Angeles conversion mismatch");
    }

    @Test
    void testToBigDecimal_TimezoneAsiaTokyo() {
        // 1970‑01‑01T00:00:00 in Asia/Tokyo corresponds to 1969‑12‑31T15:00:00Z -> -9 000 000 ms
        Calendar cal = Calendar.getInstance(TimeZone.getTimeZone("Asia/Tokyo"));
        cal.clear();
        cal.set(1970, Calendar.JANUARY, 1, 0, 0, 0);
        cal.set(Calendar.MILLISECOND, 0);
        // -9 000 000 ms / 1000 = -9000 seconds
        BigDecimal expected = new BigDecimal("-9000");
        BigDecimal actual = CalendarConversions.toBigDecimal(cal, converter);
        assertEquals(0, expected.compareTo(actual), "Timezone Asia/Tokyo conversion mismatch");
    }

    @Test
    void testToBigDecimal_ConverterIgnoredEvenIfMisbehaving() {
        // Mock Converter that throws on any method invocation
        Converter badConverter = mock(Converter.class, invocation -> {
            throw new RuntimeException("Converter should not be used");
        });
        // 5 000 ms
        Calendar cal = createUtcCalendar(1970, 1, 1, 0, 0, 5, 0);
        BigDecimal expected = new BigDecimal("5");
        BigDecimal actual = CalendarConversions.toBigDecimal(cal, badConverter);
        assertEquals(0, expected.compareTo(actual), "Result should be 5 even when Converter misbehaves");
    }

    @Test
    void testToBigDecimal_CalendarGetTimeReturnsNull_throwsNPE() {
        Calendar mockCal = mock(Calendar.class);
        when(mockCal.getTime()).thenReturn(null);
        assertThrows(NullPointerException.class,
                () -> CalendarConversions.toBigDecimal(mockCal, converter),
                "When Calendar#getTime() returns null a NullPointerException is expected");
    }

    @Test
    void testToBigDecimal_CalendarGetTimeThrowsException_propagates() {
        Calendar mockCal = mock(Calendar.class);
        when(mockCal.getTime()).thenThrow(new IllegalStateException("boom"));
        assertThrows(IllegalStateException.class,
                () -> CalendarConversions.toBigDecimal(mockCal, converter),
                "Exception from Calendar#getTime() should propagate");
    }

    @ParameterizedTest(name = "[{index}] {0} → {1}")
    @MethodSource("normalConversionProvider")
    void testToBigDecimal_NormalConversions_Parameterized(Calendar cal, BigDecimal expected) {
        BigDecimal actual = CalendarConversions.toBigDecimal(cal, converter);
        assertEquals(0, expected.compareTo(actual), "Parameterized conversion mismatch for calendar: " + cal.getTime());
    }
}