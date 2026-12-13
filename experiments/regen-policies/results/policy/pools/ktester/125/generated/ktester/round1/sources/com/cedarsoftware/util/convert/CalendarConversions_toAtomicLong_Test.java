import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import java.util.Calendar;
import java.util.Date;
import java.util.GregorianCalendar;
import java.util.TimeZone;
import java.util.concurrent.atomic.AtomicLong;
import java.util.stream.Stream;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.ConverterOptions;
// import com.cedarsoftware.util.convert.CalendarConversions;

@ExtendWith(MockitoExtension.class)
class CalendarConversions_toAtomicLong_Test {

    private Converter converter;

    /**
     * A {@link Date} that throws when {@code getTime()} is called.
     */
    class BadDate extends Date {

        @Override
        public long getTime() {
            throw new IllegalStateException("BadDate.getTime() invoked");
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // The method under test does not use the Converter, but we provide a real instance
        // to satisfy the signature for the majority of tests.
//         converter = new Converter(new ConverterOptions());
    }

    @AfterEach
    void teardownAfterEach() {
        converter = null;
    }

    private static Stream<Arguments> validCalendarProvider() {
        // 2023‑01‑01T00:00:00Z
        Calendar utc2023 = new GregorianCalendar(TimeZone.getTimeZone("UTC"));
        utc2023.setTimeInMillis(1672531200000L);
        // Sub‑class (anonymous) – epoch milli = 123
        Calendar subclass = new GregorianCalendar() {

            {
                setTimeInMillis(123L);
            }
        };
        // Current system time snapshot test
        Calendar now = new GregorianCalendar();
        long nowMillis = System.currentTimeMillis();
        now.setTimeInMillis(nowMillis);
        return Stream.of(Arguments.of("Standard GregorianCalendar (2023‑01‑01T00:00:00Z)", utc2023, 1672531200000L), Arguments.of("GregorianCalendar subclass with epochMilli=123", subclass, 123L), Arguments.of("Calendar set to current system time", now, nowMillis));
    }

    private static Stream<Arguments> boundaryEpochProvider() {
        Calendar beforeEpoch = new GregorianCalendar(TimeZone.getTimeZone("UTC"));
        // 1960‑01‑01T00:00:00Z
        beforeEpoch.setTimeInMillis(-315619200000L);
        Calendar max = new GregorianCalendar(TimeZone.getTimeZone("UTC"));
        max.setTimeInMillis(Long.MAX_VALUE);
        Calendar min = new GregorianCalendar(TimeZone.getTimeZone("UTC"));
        min.setTimeInMillis(Long.MIN_VALUE);
        return Stream.of(Arguments.of("Date before Unix epoch (1960‑01‑01T00:00:00Z)", beforeEpoch, -315619200000L), Arguments.of("Maximum epoch milli (Long.MAX_VALUE)", max, Long.MAX_VALUE), Arguments.of("Minimum epoch milli (Long.MIN_VALUE)", min, Long.MIN_VALUE));
    }

    private static Stream<Arguments> timezoneProvider() {
        // UTC calendar at 2023‑01‑01T12:00:00Z
        Calendar utc = new GregorianCalendar(TimeZone.getTimeZone("UTC"));
        utc.setTimeInMillis(1673572800000L);
        // America/Los_Angeles calendar set to the same *local* time (04:00) which is 12:00 UTC
        Calendar la = new GregorianCalendar(TimeZone.getTimeZone("America/Los_Angeles"));
        la.set(Calendar.YEAR, 2023);
        la.set(Calendar.MONTH, Calendar.JANUARY);
        la.set(Calendar.DAY_OF_MONTH, 1);
        la.set(Calendar.HOUR_OF_DAY, 4);
        la.set(Calendar.MINUTE, 0);
        la.set(Calendar.SECOND, 0);
        la.set(Calendar.MILLISECOND, 0);
        // force internal recompute
        la.getTimeInMillis();
        return Stream.of(Arguments.of("UTC calendar representing 2023‑01‑01T12:00:00Z", utc, 1673572800000L), Arguments.of("America/Los_Angeles calendar representing same instant", la, 1673572800000L));
    }

//     @Test
//     void testToAtomicLongWithValidCalendar() {
//         Calendar calendar = new GregorianCalendar();
//         long expectedMillis = 1617283945123L;
//         calendar.setTimeInMillis(expectedMillis);
//         AtomicLong result = CalendarConversions.toAtomicLong(calendar, converter);
//         assertNotNull(result, "Resulting AtomicLong should not be null");
//         assertEquals(expectedMillis, result.get(), "AtomicLong should contain the calendar's epoch milliseconds");
//     }

//     @Test
//     void testToAtomicLongWithNullCalendar() {
//         assertThrows(NullPointerException.class, () -> CalendarConversions.toAtomicLong(null, converter), "Passing null should throw NullPointerException");
//     }

//     @Test
//     void testToAtomicLongWithInvalidType() {
//         Object notACalendar = "I am not a calendar";
//         assertThrows(ClassCastException.class, () -> CalendarConversions.toAtomicLong(notACalendar, converter), "Passing a non‑Calendar object should throw ClassCastException");
//     }

    /* -------------------------------------------------------------
     Valid Calendar conversions – parameterized
    -------------------------------------------------------------
     */
//     @ParameterizedTest(name = "[{index}] {0}")
//     @MethodSource("validCalendarProvider")
//     void testValidCalendars(String description, Calendar calendar, long expectedMillis) {
//         AtomicLong result = CalendarConversions.toAtomicLong(calendar, converter);
//         assertNotNull(result, "Resulting AtomicLong should not be null");
//         assertEquals(expectedMillis, result.get(), () -> "AtomicLong should contain the expected epoch milliseconds for: " + description);
//     }

//     @Test
//     void testAtomicLongSnapshotIsIndependentOfLaterCalendarChanges() {
//         Calendar calendar = new GregorianCalendar();
//         calendar.setTimeInMillis(1_000_000L);
//         AtomicLong result = CalendarConversions.toAtomicLong(calendar, converter);
//         assertEquals(1_000_000L, result.get());
//         // Change the calendar after conversion – the AtomicLong must stay unchanged
//         calendar.setTimeInMillis(9_999_999L);
//         assertNotEquals(result.get(), calendar.getTimeInMillis(), "AtomicLong must retain the original value, not reflect later calendar changes");
//     }

//     @Test
//     void testToAtomicLongWithInvalidType_String() {
//         Object notACalendar = "I am not a calendar";
//         assertThrows(ClassCastException.class, () -> CalendarConversions.toAtomicLong(notACalendar, converter), "Passing a non‑Calendar object should throw ClassCastException");
//     }

//     @Test
//     void testToAtomicLongWithInvalidType_Date() {
//         Date date = new Date();
//         assertThrows(ClassCastException.class, () -> CalendarConversions.toAtomicLong(date, converter), "Passing a Date (not a Calendar) should throw ClassCastException");
//     }

    /* -------------------------------------------------------------
     Boundary epoch values
    -------------------------------------------------------------
     */
//     @ParameterizedTest(name = "[{index}] {0}")
//     @MethodSource("boundaryEpochProvider")
//     void testBoundaryEpochValues(String description, Calendar calendar, long expected) {
//         AtomicLong result = CalendarConversions.toAtomicLong(calendar, converter);
//         assertEquals(expected, result.get(), () -> "Boundary test failed for: " + description);
//     }

    /* -------------------------------------------------------------
     Timezone handling
    -------------------------------------------------------------
     */
//     @ParameterizedTest(name = "[{index}] {0}")
//     @MethodSource("timezoneProvider")
//     void testTimezoneHandling(String description, Calendar calendar, long expectedMillis) {
//         AtomicLong result = CalendarConversions.toAtomicLong(calendar, converter);
//         assertEquals(expectedMillis, result.get(), () -> "Timezone handling failed for: " + description);
//     }

    /* -------------------------------------------------------------
     Non‑null, misbehaving Converter
    -------------------------------------------------------------
     */
//     @Test
//     void testMethodIgnoresConverterEvenIfItMisbehaves() {
//         Converter badConverter = mock(Converter.class);
//         doThrow(new RuntimeException("Should not be called")).when(badConverter).convert(any(), any());
//         Calendar calendar = new GregorianCalendar(TimeZone.getTimeZone("UTC"));
//         // 2023‑01‑01T00:00:00Z
//         calendar.setTimeInMillis(1672531200000L);
//         AtomicLong result = CalendarConversions.toAtomicLong(calendar, badConverter);
//         assertEquals(1672531200000L, result.get(), "Result must be correct even when the supplied Converter misbehaves");
//     }

    /* -------------------------------------------------------------
     Custom Calendar implementations – exceptional scenarios
    -------------------------------------------------------------
     */
//     @Test
//     void testCustomCalendarGetTimeReturnsNull() {
//         // Use a Mockito mock to return null from getTime()
//         Calendar broken = mock(Calendar.class);
//         when(broken.getTime()).thenReturn(null);
//         assertThrows(NullPointerException.class, () -> CalendarConversions.toAtomicLong(broken, converter), "A Calendar whose getTime() returns null should cause NullPointerException");
//     }

//     @Test
//     void testCustomCalendarDateThrowsIllegalStateException() {
//         // Use a Mockito mock to return a BadDate that throws on getTime()
//         Calendar broken = mock(Calendar.class);
//         when(broken.getTime()).thenReturn(new BadDate());
//         IllegalStateException ex = assertThrows(IllegalStateException.class, () -> CalendarConversions.toAtomicLong(broken, converter), "Exception from Date.getTime() should propagate");
//         assertEquals("BadDate.getTime() invoked", ex.getMessage(), "Propagation of the original IllegalStateException message");
//     }
}