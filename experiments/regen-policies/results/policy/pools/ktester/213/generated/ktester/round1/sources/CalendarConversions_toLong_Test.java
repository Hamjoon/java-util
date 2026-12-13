package com.cedarsoftware.util.convert;

import java.util.Calendar;
import java.util.TimeZone;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import java.util.GregorianCalendar;
import java.util.stream.Stream;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.Mock;
import static org.mockito.Mockito.*;
import java.util.Date;

@ExtendWith(MockitoExtension.class)
class CalendarConversions_toLong_Test {

    private Converter converter;

    // UTC+9
    private static final TimeZone TOKYO = TimeZone.getTimeZone("Asia/Tokyo");

    // UTC+1/+2
    private static final TimeZone PARIS = TimeZone.getTimeZone("Europe/Paris");

    // UTC‑5/‑4
    private static final TimeZone NEW_YORK = TimeZone.getTimeZone("America/New_York");

    private static final TimeZone UTC = TimeZone.getTimeZone("UTC");

    /**
     * A {@link GregorianCalendar} that throws an {@link IllegalStateException}
     * from {@code computeTime()}, which is invoked by {@code getTimeInMillis()}
     * and {@code getTime()}. This allows us to test that {@code CalendarConversions.toLong}
     * propagates runtime exceptions coming from the calendar implementation.
     */
    private static class BrokenCalendar extends GregorianCalendar {

        @Override
        protected void computeTime() {
            throw new IllegalStateException("forced");
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // The converter is not used by toLong, but the method signature requires it.
        converter = new Converter(new DefaultConverterOptions());
    }

    /**
     * Helper that creates a {@link Calendar} with the supplied fields.
     */
    private Calendar createCalendar(int year, int month, int day, int hour, int minute, int second, int millis, TimeZone tz) {
        Calendar cal = Calendar.getInstance(tz);
        cal.clear();
        // month is 0‑based in Calendar, so subtract 1
        cal.set(year, month - 1, day, hour, minute, second);
        cal.set(Calendar.MILLISECOND, millis);
        return cal;
    }

    // -----------------------------------------------------------------
    private static Stream<Arguments> successProvider() {
        return Stream.of(// GregorianCalendar set to 2020-01-01T00:00:00Z
        Arguments.of(new GregorianCalendar(TimeZone.getTimeZone("UTC")) {

            {
                setTimeInMillis(1580515200000L);
            }
        }, 1580515200000L, "Convert a GregorianCalendar representing 2020‑01‑01 00:00:00 UTC"), // Calendar.getInstance() with current system time – we compare with getTimeInMillis()
        Arguments.of(Calendar.getInstance(), null, "Convert a freshly created Calendar instance to its epoch milliseconds"), // GregorianCalendar set to 2021-12-31T23:59:59Z with a dummy non‑null converter
        Arguments.of(new GregorianCalendar(TimeZone.getTimeZone("UTC")) {

            {
                setTimeInMillis(1640995199000L);
            }
        }, 1640995199000L, "Non‑null Converter should be ignored"));
    }

    // -----------------------------------------------------------------
    private static Stream<Arguments> boundaryProvider() {
        return Stream.of(// Epoch start
        Arguments.of(new GregorianCalendar(TimeZone.getTimeZone("UTC")) {

            {
                setTimeInMillis(0L);
            }
        }, 0L, "Epoch start should be 0"), // Leap day 2000-02-29T12:34:56Z
        Arguments.of(new GregorianCalendar(TimeZone.getTimeZone("UTC")) {

            {
                setTimeInMillis(951825296000L);
            }
        }, 951825296000L, "Leap‑year date handling"), // Far future 9999-12-31T23:59:59Z
        Arguments.of(new GregorianCalendar(TimeZone.getTimeZone("UTC")) {

            {
                setTimeInMillis(253402300799000L);
            }
        }, 253402300799000L, "Maximum representable date"));
    }

    // -----------------------------------------------------------------
    private static Stream<Arguments> timezoneProvider() {
        return Stream.of(// New York midnight 2020-01-01 local -> 2020-01-01T05:00:00Z
        Arguments.of(new GregorianCalendar(NEW_YORK) {

            {
                set(2020, Calendar.JANUARY, 1, 0, 0, 0);
                set(Calendar.MILLISECOND, 0);
            }
        }, 1580536800000L, "Midnight in New York (UTC‑5) corresponds to 2020‑01‑01T05:00:00Z"), // Tokyo midnight 2020-01-01 local -> 2019-12-31T15:00:00Z
        Arguments.of(new GregorianCalendar(TOKYO) {

            {
                set(2020, Calendar.JANUARY, 1, 0, 0, 0);
                set(Calendar.MILLISECOND, 0);
            }
        }, 1577835600000L, "Midnight in Tokyo (UTC+9) corresponds to 2019‑12‑31T15:00:00Z"), // Calendar built via setTimeInMillis – zone irrelevant
        Arguments.of(new GregorianCalendar(TimeZone.getTimeZone("America/Los_Angeles")) {

            {
                setTimeInMillis(1580515200000L);
            }
        }, 1580515200000L, "setTimeInMillis should ignore the calendar's zone"));
    }

    // -----------------------------------------------------------------
    private static Stream<Arguments> negativeProvider() {
        return Stream.of(// One second before epoch
        Arguments.of(new GregorianCalendar(TimeZone.getTimeZone("UTC")) {

            {
                setTimeInMillis(-1000L);
            }
        }, -1000L, "One second before epoch should be negative"), // Historic date 1960-01-01T00:00:00Z
        Arguments.of(new GregorianCalendar(TimeZone.getTimeZone("UTC")) {

            {
                setTimeInMillis(-315619200000L);
            }
        }, -315619200000L, "Historic date well before 1970"));
    }

    @Test
    void testToLongReturnsCorrectEpochMilli() {
        Calendar cal1 = createCalendar(1888, 1, 2, 12, 30, 45, 123, TOKYO);
        Calendar cal2 = createCalendar(1969, 12, 31, 23, 59, 59, 999, PARIS);
        Calendar cal3 = createCalendar(1970, 1, 1, 0, 0, 1, 1, NEW_YORK);
        Calendar cal4 = createCalendar(2023, 6, 15, 15, 30, 0, 500, TOKYO);
        assertEquals(cal1.getTimeInMillis(), CalendarConversions.toLong(cal1, converter), "Epoch milli for cal1 should match Calendar#getTimeInMillis()");
        assertEquals(cal2.getTimeInMillis(), CalendarConversions.toLong(cal2, converter), "Epoch milli for cal2 should match Calendar#getTimeInMillis()");
        assertEquals(cal3.getTimeInMillis(), CalendarConversions.toLong(cal3, converter), "Epoch milli for cal3 should match Calendar#getTimeInMillis()");
        assertEquals(cal4.getTimeInMillis(), CalendarConversions.toLong(cal4, converter), "Epoch milli for cal4 should match Calendar#getTimeInMillis()");
    }

    @Test
    void testToLongWithNullThrowsNPE() {
        // The implementation casts the argument to Calendar and then dereferences it,
        // so a null argument results in a NullPointerException.
        assertThrows(NullPointerException.class, () -> CalendarConversions.toLong(null, converter));
    }

    @Test
    void testToLongWithNonCalendarThrowsClassCastException() {
        // Passing an object that is not a Calendar should cause a ClassCastException.
        Object notACalendar = "I am not a calendar";
        assertThrows(ClassCastException.class, () -> CalendarConversions.toLong(notACalendar, converter));
    }

    @ParameterizedTest(name = "{2}")
    @MethodSource("successProvider")
    void testToLongSuccess(Calendar calendar, Long expected, String description) {
        // When expected is null we compare against the calendar's own value at runtime.
        long actual = CalendarConversions.toLong(calendar, converter);
        if (expected == null) {
            assertEquals(calendar.getTimeInMillis(), actual, "Returned value should match Calendar#getTimeInMillis()");
        } else {
            assertEquals(expected.longValue(), actual, "Returned value should match the expected epoch milliseconds");
        }
    }

    // -----------------------------------------------------------------
    @Test
    void testToLongFailure_NullFrom() {
        assertThrows(NullPointerException.class, () -> CalendarConversions.toLong(null, converter));
    }

    @Test
    void testToLongFailure_NonCalendarObject() {
        Object notCalendar = new java.util.Date();
        assertThrows(ClassCastException.class, () -> CalendarConversions.toLong(notCalendar, converter));
    }

    @ParameterizedTest(name = "{2}")
    @MethodSource("boundaryProvider")
    void testToLongBoundary(Calendar calendar, long expected, String description) {
        assertEquals(expected, CalendarConversions.toLong(calendar, converter), description);
    }

    @ParameterizedTest(name = "{2}")
    @MethodSource("timezoneProvider")
    void testToLongTimezone(Calendar calendar, long expected, String description) {
        assertEquals(expected, CalendarConversions.toLong(calendar, converter), description);
    }

    @ParameterizedTest(name = "{2}")
    @MethodSource("negativeProvider")
    void testToLongNegative(Calendar calendar, long expected, String description) {
        assertEquals(expected, CalendarConversions.toLong(calendar, converter), description);
    }

    // -----------------------------------------------------------------
    @Test
    void testToLongConverterIgnored_DummyThrowsIfUsed() {
        // Create a mock Converter that throws on any method call.
        Converter throwingConverter = mock(Converter.class, invocation -> {
            throw new IllegalStateException("Converter should not be invoked");
        });
        Calendar cal = new GregorianCalendar(TimeZone.getTimeZone("UTC")) {

            {
                setTimeInMillis(1652625600000L);
            }
        };
        // The method must succeed and never touch the converter.
        assertEquals(1652625600000L, CalendarConversions.toLong(cal, throwingConverter));
    }

    // -----------------------------------------------------------------
//     @Test
//     void testToLongCustomCalendar_NullDate() {
//         Calendar broken = new GregorianCalendar(TimeZone.getTimeZone("UTC")) {
// 
//             @Override
//             public Date getTime() {
//                 // deliberately returns null
//                 return null;
//             }
//         };
//         assertThrows(NullPointerException.class, () -> CalendarConversions.toLong(broken, converter));
//     }

    // -----------------------------------------------------------------
//     @Test
//     void testToLongCustomCalendar_RuntimeExceptionFromGetTime() {
//         Calendar broken = new GregorianCalendar(TimeZone.getTimeZone("UTC")) {
// 
//             @Override
//             public Date getTime() {
//                 throw new IllegalStateException("forced");
//             }
//         };
//         IllegalStateException ex = assertThrows(IllegalStateException.class, () -> CalendarConversions.toLong(broken, converter));
//         assertEquals("forced", ex.getMessage());
//     }

    // -----------------------------------------------------------------
    @Test
    void testToLongWithNullConverter() {
        Calendar cal = new GregorianCalendar(TimeZone.getTimeZone("UTC")) {

            {
                setTimeInMillis(1677672000000L);
            }
        };
        // Pass null as the converter; method should still succeed.
        assertEquals(1677672000000L, CalendarConversions.toLong(cal, null));
    }

    // -----------------------------------------------------------------
    @Test
    void testToLongWithNonNullUnusedConverter() {
        // Mock converter that would throw if any method were called.
        Converter throwingConverter = mock(Converter.class, invocation -> {
            throw new IllegalStateException("Should never be called");
        });
        Calendar cal = new GregorianCalendar(TimeZone.getTimeZone("UTC")) {

            {
                setTimeInMillis(1677672000000L);
            }
        };
        // The conversion must succeed regardless of the converter's behaviour.
        assertEquals(1677672000000L, CalendarConversions.toLong(cal, throwingConverter));
    }

    @Test
    void testToLongCustomCalendar_RuntimeExceptionFromComputeTime() {
        Calendar broken = new BrokenCalendar();
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> CalendarConversions.toLong(broken, converter));
        assertEquals("forced", ex.getMessage());
    }
}