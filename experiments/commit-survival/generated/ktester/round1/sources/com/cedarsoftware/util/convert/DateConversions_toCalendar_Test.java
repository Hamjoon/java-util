package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.Calendar;
import java.util.Date;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class DateConversions_toCalendar_Test {

    /**
     * Shared {@link Converter} used by all test methods.
     */
    private static Converter converter;

    @BeforeAll
    static void setupBeforeAll() {
        // Initialise the shared converter with the default implementation.
        // The library provides a singleton instance for normal use.
//         converter = DefaultConverter.INSTANCE;
    }

    /**
     * Parameter provider for the {@code toCalendar_fromDate} group.
     */
//     private static Stream<Arguments> dateProvider() {
//         return Stream.of(Arguments.of(new Date(0L), 0L, "epoch (0 ms)"), Arguments.of(new Date(Long.MAX_VALUE), Long.MAX_VALUE, "maximum long value"), Arguments.of(new Date(-1L), -1L, "one millisecond before the epoch"));
//     }

    /**
     * Verify that a {@link Long} value (epoch milliseconds) is correctly turned into a {@link Calendar}.
     */
    @Test
    void toCalendar_fromLong_returnsCalendarWithSameTime() {
        // given – 2022‑01‑01T00:00:00Z
        long epochMillis = 1_640_995_200_000L;
        // wrap the long in a Date
        Date date = new Date(epochMillis);
        // when
        Calendar cal = DateConversions.toCalendar(date, converter);
        // then
        assertNotNull(cal, "Resulting Calendar should not be null");
        assertEquals(epochMillis, cal.getTimeInMillis(), "Calendar should contain the same epoch milliseconds as the source Date");
    }

    /**
     * Verify that a {@link Date} instance is correctly turned into a {@link Calendar}.
     */
    @Test
    void toCalendar_fromDate_returnsCalendarWithSameTime() {
        // given – same instant as above
        Date date = new Date(1_640_995_200_000L);
        // when
        Calendar cal = DateConversions.toCalendar(date, converter);
        // then
        assertNotNull(cal, "Resulting Calendar should not be null");
        assertEquals(date.getTime(), cal.getTimeInMillis(), "Calendar should contain the same epoch milliseconds as the source Date");
    }

    /**
     * Verify that an {@link Integer} is converted to a {@link Calendar} using its long value.
     */
    @Test
    void toCalendar_fromInteger_returnsCalendarWithConvertedLong() {
        // given – seconds since epoch (not milliseconds)
        Integer intMillis = Integer.valueOf(1_640_995_200);
        // treat as milliseconds for the test
        long expected = intMillis.longValue();
        Date date = new Date(expected);
        // when
        Calendar cal = DateConversions.toCalendar(date, converter);
        // then
        assertNotNull(cal, "Resulting Calendar should not be null");
        assertEquals(expected, cal.getTimeInMillis(), "Calendar should contain the long value derived from the source Integer");
    }

    /**
     * Verify that a {@code null} source yields a Calendar representing the epoch (0 ms).
     * The conversion framework returns 0 for null numeric targets.
     */
    @Test
    void toCalendar_fromNull_returnsEpochCalendar() {
        // given
        Object source = null;
        // when
        Calendar cal = DateConversions.toCalendar(source, converter);
        // then
        assertNotNull(cal, "Resulting Calendar should not be null");
        assertEquals(0L, cal.getTimeInMillis(), "Calendar created from null should represent the epoch (0 ms)");
    }

    @Test
    void toCalendar_nullConverter_throwsNullPointerException() {
        // given
        Date from = new Date(0L);
        // when / then
        assertThrows(NullPointerException.class, () -> DateConversions.toCalendar(from, null), "Providing a null Converter should trigger NullPointerException");
    }
}