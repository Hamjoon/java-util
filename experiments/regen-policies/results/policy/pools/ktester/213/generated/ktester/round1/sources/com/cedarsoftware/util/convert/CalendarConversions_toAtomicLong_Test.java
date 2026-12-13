package com.cedarsoftware.util.convert;

import java.util.Calendar;
import java.util.concurrent.atomic.AtomicLong;
import java.util.Date;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.util.stream.Stream;
import java.util.TimeZone;
import java.util.GregorianCalendar;

import org.junit.jupiter.params.provider.Arguments;
import static org.junit.jupiter.params.provider.Arguments.arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class CalendarConversions_toAtomicLong_Test {

    /**
     * Converter instance required only to satisfy the method signature.
     */
    private Converter converter;

    /**
     * Calendar subclass that throws a {@link NullPointerException} when its time value is queried.
     * This mimics a Calendar whose {@code getTime()} would have returned {@code null}.
     */
    private static final class NullDateCalendar extends GregorianCalendar {
        @Override
        public long getTimeInMillis() {
            // Simulate the NPE that would arise if getTime() returned null.
            throw new NullPointerException("forced null");
        }
    }

    /**
     * Calendar subclass whose time query throws an unchecked exception.
     */
    private static final class ExceptionCalendar extends GregorianCalendar {
        @Override
        public long getTimeInMillis() {
            throw new IllegalStateException("forced exception");
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // The Converter does not affect the toAtomicLong implementation,
        // but we provide a real instance for completeness.
        converter = new Converter(new DefaultConverterOptions());
    }

    /**
     * A reusable Calendar factory used by the tests.
     */
    private Calendar createCalendar(int year, int month, int day,
                                     int hour, int minute, int second,
                                     int millis, TimeZone tz) {
        Calendar cal = Calendar.getInstance(tz);
        cal.clear();
        // month is 1‑based in the test data, Calendar expects 0‑based.
        cal.set(year, month - 1, day, hour, minute, second);
        cal.set(Calendar.MILLISECOND, millis);
        return cal;
    }

    /**
     * Static counterpart used by the {@code @MethodSource}.
     */
    private static Calendar createCalendarStatic(int year, int month, int day,
                                                  int hour, int minute, int second,
                                                  int millis, TimeZone tz) {
        Calendar cal = Calendar.getInstance(tz);
        cal.clear();
        cal.set(year, month - 1, day, hour, minute, second);
        cal.set(Calendar.MILLISECOND, millis);
        return cal;
    }

    /**
     * Supplies the various Calendar instances together with the expected epoch millis.
     */
    private static Stream<Arguments> provideCalendarsForHappyPath() {
        return Stream.of(
                arguments(createCalendarStatic(1970, 1, 1, 0, 0, 0, 0,
                        TimeZone.getTimeZone("UTC")), 0L,
                        "Unix epoch (1970-01-01T00:00:00.000Z)"),
                arguments(createCalendarStatic(2023, 3, 15, 12, 34, 56, 789,
                        TimeZone.getTimeZone("UTC")), 1_678_887_296_789L,
                        "Typical recent timestamp (2023-03-15T12:34:56.789Z)"),
                arguments(createCalendarStatic(1960, 1, 1, 0, 0, 0, 0,
                        TimeZone.getTimeZone("UTC")), -315_619_200_000L,
                        "Date before Unix epoch (1960-01-01T00:00:00.000Z)"),
                arguments(createCalendarStatic(2023, 3, 15, 12, 34, 56, 789,
                        TimeZone.getTimeZone("GMT+05:00")), 1_678_870_096_789L,
                        "Non-UTC zone GMT+05:00 (2023-03-15T12:34:56.789+05:00)"),
                arguments(createCalendarStatic(2022, 12, 31, 23, 59, 59, 999,
                        TimeZone.getTimeZone("GMT-02:00")), 1_672_531_199_999L,
                        "Edge of day GMT-02:00 (2022-12-31T23:59:59.999-02:00)")
        );
    }

    @Test
    void testToAtomicLongReturnsCorrectEpochMillis() {
        // Arrange – create a Calendar with a known instant.
        TimeZone tz = TimeZone.getTimeZone("UTC");
        Calendar cal = createCalendar(2023, 6, 15, 12, 30, 45, 123, tz);
        long expectedMillis = cal.getTimeInMillis();

        // Act – invoke the method under test.
        AtomicLong result = CalendarConversions.toAtomicLong(cal, converter);

        // Assert – the AtomicLong should contain the same epoch milliseconds.
        assertNotNull(result, "Resulting AtomicLong must not be null");
        assertEquals(expectedMillis, result.get(),
                "AtomicLong value should match Calendar epoch milliseconds");
    }

    @Test
    void testToAtomicLongHandlesDifferentTimeZones() {
        // Arrange – same wall‑clock time in two different zones.
        Calendar utc = createCalendar(2022, 1, 1, 0, 0, 0, 0,
                TimeZone.getTimeZone("UTC"));
        Calendar tokyo = createCalendar(2022, 1, 1, 9, 0, 0, 0,
                TimeZone.getTimeZone("Asia/Tokyo"));

        // Act
        AtomicLong utcResult = CalendarConversions.toAtomicLong(utc, converter);
        AtomicLong tokyoResult = CalendarConversions.toAtomicLong(tokyo, converter);

        // Assert – both represent the same instant in time.
        assertEquals(utcResult.get(), tokyoResult.get(),
                "Different time zones representing the same instant must yield identical epoch millis");
    }

    @Test
    void testToAtomicLongNullArgumentThrowsNPE() {
        // Arrange
        Calendar nullCal = null;

        // Act & Assert
        assertThrows(NullPointerException.class,
                () -> CalendarConversions.toAtomicLong(nullCal, converter),
                "Passing null as the source Calendar should throw NullPointerException");
    }

    @Test
    void testToAtomicLongInvalidTypeThrowsClassCastException() {
        // Arrange – an object that is not a Calendar.
        Object notACalendar = new Object();

        // Act & Assert
        assertThrows(ClassCastException.class,
                () -> CalendarConversions.toAtomicLong(notACalendar, converter),
                "Passing a non‑Calendar object should result in ClassCastException");
    }

    /* -------------------------------------------------------------
     *  Parameterised happy‑path tests (covers most JSON cases)
     * ------------------------------------------------------------- */
    @ParameterizedTest(name = "{index}: {2}")
    @MethodSource("provideCalendarsForHappyPath")
    void testToAtomicLongHappyPath(Calendar calendar, long expectedEpochMillis, String description) {
        // Act
        AtomicLong result = CalendarConversions.toAtomicLong(calendar, converter);

        // Assert
        assertNotNull(result, "Result must not be null");
        assertEquals(expectedEpochMillis, result.get(),
                () -> "AtomicLong value mismatch for case: " + description);
    }

    @Test
    void testToAtomicLongCalendarWithNullDateThrowsNPE() {
        Calendar cal = new NullDateCalendar();

        // Act & Assert – the dereference of the null Date triggers NPE.
        assertThrows(NullPointerException.class,
                () -> CalendarConversions.toAtomicLong(cal, converter),
                "Calendar#getTimeInMillis() throwing NPE should propagate");
    }

    @Test
    void testToAtomicLongCalendarWithExceptionPropagates() {
        Calendar cal = new ExceptionCalendar();

        // Act & Assert – the IllegalStateException must propagate unchanged.
        IllegalStateException ex = assertThrows(IllegalStateException.class,
                () -> CalendarConversions.toAtomicLong(cal, converter),
                "Exception from Calendar#getTimeInMillis() should propagate");
        assertEquals("forced exception", ex.getMessage());
    }
}