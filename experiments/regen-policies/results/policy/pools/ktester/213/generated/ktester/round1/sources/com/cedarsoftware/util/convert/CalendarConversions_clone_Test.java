package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.Calendar;
import java.util.TimeZone;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.Mock;
import java.util.GregorianCalendar;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CalendarConversions_clone_Test {

    /**
     * The Converter used for all tests – it does not need any special configuration.
     */
    private static Converter converter;

    // UTC+9
    private static final TimeZone TOKYO = TimeZone.getTimeZone("Asia/Tokyo");

    // UTC+1/+2
    private static final TimeZone PARIS = TimeZone.getTimeZone("Europe/Paris");

    // UTC‑5/‑4
    private static final TimeZone NEW_YORK = TimeZone.getTimeZone("America/New_York");

    /**
     * Common time‑zones used throughout the tests.
     */
    private static final TimeZone UTC = TimeZone.getTimeZone("UTC");

    private static final TimeZone LOS_ANGELES = TimeZone.getTimeZone("America/Los_Angeles");

    /**
     * Custom Calendar subclass that deliberately throws {@link AssertionError}
     * from its {@code clone()} implementation. This mimics the situation where
     * {@link Calendar#clone()} would catch a {@link CloneNotSupportedException}
     * and re‑throw an {@code AssertionError}.
     */
    private static final class NonCloneableCalendar extends GregorianCalendar {

        @Override
        public Object clone() {
            throw new AssertionError("Simulated clone failure");
        }
    }

    /**
     * Custom Calendar subclass whose {@code clone()} throws an unchecked exception.
     * The test verifies that such an exception is propagated unchanged.
     */
    private static final class ThrowingCloneCalendar extends GregorianCalendar {

        @Override
        public Object clone() {
            throw new IllegalStateException("Clone deliberately failed");
        }
    }

    @BeforeAll
    static void setupBeforeAll() {
        // Initialise a shared Converter instance for the whole test suite.
        converter = new Converter(new DefaultConverterOptions());
        converter = new Converter(new DefaultConverterOptions());
    }

    @AfterAll
    static void teardownAfterAll() {
        // Release the shared Converter reference.
        converter = null;
        converter = null;
    }

    /**
     * Helper that creates a {@link Calendar} with the supplied fields and time‑zone.
     * The month argument follows the conventional 1‑based month numbering used by the
     * existing test suite (i.e. January = 1). Internally the method adjusts it to the
     * 0‑based value required by {@link Calendar#set(int, int, int, int, int, int)}.
     */
    private Calendar createCalendar(int year, // 1‑based
    int month, int day, int hour, int minute, int second, int millis, TimeZone tz) {
        Calendar cal = Calendar.getInstance(tz);
        cal.clear();
        cal.set(year, month - 1, day, hour, minute, second);
        cal.set(Calendar.MILLISECOND, millis);
        return cal;
    }

    @Test
    void testCloneReturnsEqualButDistinctCalendar() {
        Calendar original = createCalendar(2022, 3, 14, 15, 9, 26, 123, TOKYO);
        // The method under test – note that we pass the Calendar as an Object.
        Calendar cloned = CalendarConversions.clone(original, converter);
        // The clone must be a different object.
        assertNotSame(original, cloned, "clone() should return a new Calendar instance");
        // All fields must be equal. Calendar overrides equals to compare the instant
        // and the time‑zone, which is sufficient for our purpose.
        assertEquals(original, cloned, "Cloned calendar should be equal to the original");
        // Verify that the time‑zone objects are also equal (they may be the same instance,
        // but the contract of Calendar.equals includes the zone).
        assertEquals(original.getTimeZone(), cloned.getTimeZone(), "TimeZone of the cloned calendar must match the original");
    }

    @Test
    void testCloneIsIndependentFromOriginal() {
        Calendar original = createCalendar(1999, 12, 31, 23, 59, 59, 999, NEW_YORK);
        Calendar cloned = CalendarConversions.clone(original, converter);
        // Mutate the original after cloning.
        // 2000
        original.add(Calendar.YEAR, 1);
        // roll over to next second
        original.add(Calendar.MILLISECOND, 1);
        // The cloned instance must retain the original values.
        Calendar expected = createCalendar(1999, 12, 31, 23, 59, 59, 999, NEW_YORK);
        assertEquals(expected, cloned, "Changes to the original calendar after cloning must not affect the cloned instance");
    }

    @Test
    void testCloneHandlesDifferentTimeZones() {
        Calendar originalTokyo = createCalendar(2021, 7, 1, 0, 0, 0, 0, TOKYO);
        Calendar clonedTokyo = CalendarConversions.clone(originalTokyo, converter);
        assertEquals(TOKYO, clonedTokyo.getTimeZone(), "Cloned calendar should preserve the original time‑zone (Tokyo)");
        Calendar originalParis = createCalendar(2021, 7, 1, 0, 0, 0, 0, PARIS);
        Calendar clonedParis = CalendarConversions.clone(originalParis, converter);
        assertEquals(PARIS, clonedParis.getTimeZone(), "Cloned calendar should preserve the original time‑zone (Paris)");
    }

    @Test
    void testClonePreservesLenientFlag() {
        Calendar original = createCalendar(2023, 3, 15, 10, 20, 30, 0, LOS_ANGELES);
        original.setLenient(false);
        Calendar cloned = CalendarConversions.clone(original, converter);
        assertNotSame(original, cloned);
        assertEquals(original.isLenient(), cloned.isLenient(), "Lenient flag must be copied to the clone");
        assertEquals(original, cloned, "Cloned calendar should be equal to the original");
    }

    @Test
    void testCloneClearedCalendar() {
        Calendar original = new GregorianCalendar(UTC);
        // all fields become undefined
        original.clear();
        Calendar cloned = CalendarConversions.clone(original, converter);
        assertNotSame(original, cloned);
        // Verify that no field is considered set in the clone.
        for (int field = Calendar.ERA; field <= Calendar.ZONE_OFFSET; field++) {
            assertFalse(cloned.isSet(field), "Field " + field + " should not be set in the cloned cleared calendar");
        }
    }

    @Test
    void testCloneExtremeFutureDate() {
        Calendar original = createCalendar(9999, 12, 31, 23, 59, 59, 999, UTC);
        Calendar cloned = CalendarConversions.clone(original, converter);
        assertEquals(original, cloned);
        assertNotSame(original, cloned);
    }

    @Test
    void testCloneExtremePastDate() {
        Calendar original = createCalendar(1, 1, 1, 0, 0, 0, 0, UTC);
        Calendar cloned = CalendarConversions.clone(original, converter);
        assertEquals(original, cloned);
        assertNotSame(original, cloned);
    }

    @Test
    void testCloneIgnoresConverterArgument(@Mock Converter mockConverter) {
        Calendar original = createCalendar(2023, 3, 15, 10, 20, 30, 0, LOS_ANGELES);
        Calendar cloned = CalendarConversions.clone(original, mockConverter);
        assertEquals(original, cloned);
        assertNotSame(original, cloned);
        // The clone method does not interact with the Converter – verify zero interactions.
        verifyNoInteractions(mockConverter);
    }

    @Test
    void testCloneThrowsClassCastExceptionWhenSourceIsNotCalendar() {
        // not a Calendar
        Object notACalendar = new java.util.Date();
        assertThrows(ClassCastException.class, () -> CalendarConversions.clone(notACalendar, converter), "Passing a non‑Calendar object must result in ClassCastException");
    }

    @Test
    void testCloneThrowsNullPointerExceptionWhenSourceIsNull() {
        assertThrows(NullPointerException.class, () -> CalendarConversions.clone(null, converter), "Passing null as the source should throw NullPointerException");
    }

    @Test
    void testCloneRethrowsAssertionErrorFromNonCloneableCalendar() {
        Calendar bad = new NonCloneableCalendar();
        assertThrows(AssertionError.class, () -> CalendarConversions.clone(bad, converter), "A Calendar whose clone() throws AssertionError should propagate that error");
    }

    @Test
    void testClonePropagatesUncheckedExceptionFromClone() {
        Calendar throwing = new ThrowingCloneCalendar();
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> CalendarConversions.clone(throwing, converter), "Unchecked exception from clone() must be propagated");
        assertEquals("Clone deliberately failed", ex.getMessage());
    }

    @Test
    void testClonePreservesTimeZoneAmericaLosAngeles() {
        Calendar original = createCalendar(2023, 3, 15, 10, 20, 30, 0, LOS_ANGELES);
        Calendar cloned = CalendarConversions.clone(original, converter);
        assertEquals(LOS_ANGELES, cloned.getTimeZone(), "Cloned calendar must retain the America/Los_Angeles time‑zone");
        assertEquals(original, cloned);
    }
}
