package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.*;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class CalendarConversions_clone_Test {

    private Calendar originalCalendar;

    @Mock
    private Converter mockConverter;

    @BeforeEach
    void setupBeforeEach() {
        // Use a deterministic timezone to avoid locale‑dependent failures
        TimeZone utc = TimeZone.getTimeZone("UTC");
        originalCalendar = new GregorianCalendar(utc);
        // Set a known instant: 2023‑01‑15 12:34:56.789 UTC
        originalCalendar.set(2023, Calendar.JANUARY, 15, 12, 34, 56);
        originalCalendar.set(Calendar.MILLISECOND, 789);
    }

    @AfterEach
    void teardownAfterEach() {
        originalCalendar = null;
        // mockConverter is managed by Mockito, no explicit cleanup required
    }

    private static Calendar gregorian(TimeZone tz, int year, int month, int day, int hour, int minute, int second, int milli) {
        Calendar cal = new GregorianCalendar(tz);
        cal.set(year, month, day, hour, minute, second);
        cal.set(Calendar.MILLISECOND, milli);
        return cal;
    }

    private static Stream<Arguments> basicCloneProvider() {
        return Stream.of(Arguments.of("UTC Gregorian", gregorian(TimeZone.getTimeZone("UTC"), 2023, Calendar.JANUARY, 15, 12, 34, 56, 789)), Arguments.of("Paris custom", customConfiguredParisCalendar()), Arguments.of("Gregorian (as Buddhist placeholder)", gregorianCalendarPlaceholder()));
    }

    private static Calendar customConfiguredParisCalendar() {
        Calendar cal = new GregorianCalendar(TimeZone.getTimeZone("Europe/Paris"));
        cal.setLenient(false);
        cal.setFirstDayOfWeek(Calendar.MONDAY);
        cal.setMinimalDaysInFirstWeek(4);
        cal.set(2022, Calendar.MARCH, 15, 8, 30, 0);
        cal.set(Calendar.MILLISECOND, 500);
        return cal;
    }

//     private static Calendar buddhistCalendarExample() {
//         Calendar cal = new BuddhistCalendar(TimeZone.getTimeZone("Asia/Bangkok"));
//         cal.set(2565, Calendar.JANUARY, 1, 0, 0, 0);
//         cal.set(Calendar.MILLISECOND, 0);
//         return cal;
//     }

    /**
     * A placeholder for the Buddhist calendar test – uses a plain GregorianCalendar.
     */
    private static Calendar gregorianCalendarPlaceholder() {
        Calendar cal = new GregorianCalendar(TimeZone.getTimeZone("Asia/Bangkok"));
        cal.set(2565, Calendar.JANUARY, 1, 0, 0, 0);
        cal.set(Calendar.MILLISECOND, 0);
        return cal;
    }

    @Test
    void clone_ShouldReturnDifferentInstanceWithSameState() {
        // GIVEN: a populated Calendar instance (setup in @BeforeEach)
        // WHEN
        Calendar cloned = CalendarConversions.clone(originalCalendar, mockConverter);
        // THEN
        assertNotNull(cloned, "Cloned calendar should not be null");
        assertNotSame(originalCalendar, cloned, "Cloned calendar must be a different object");
        assertEquals(originalCalendar.getTimeInMillis(), cloned.getTimeInMillis(), "Cloned calendar should have the same epoch milli as the original");
        assertEquals(originalCalendar.getTimeZone(), cloned.getTimeZone(), "Cloned calendar should retain the same time zone");
    }

    @Test
    void clone_ModifyingCloneShouldNotAffectOriginal() {
        // GIVEN
        Calendar cloned = CalendarConversions.clone(originalCalendar, mockConverter);
        long originalTime = originalCalendar.getTimeInMillis();
        // WHEN
        // change the clone
        cloned.add(Calendar.DAY_OF_MONTH, 5);
        // THEN
        assertNotEquals(originalTime, cloned.getTimeInMillis(), "Modifying the clone must change its time");
        assertEquals(originalTime, originalCalendar.getTimeInMillis(), "Original calendar must remain unchanged after clone is modified");
    }

    @Test
    void clone_NullInput_ShouldThrowNullPointerException() {
        // GIVEN a null source
        Object nullSource = null;
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> CalendarConversions.clone(nullSource, mockConverter), "Calling clone with a null source should throw NullPointerException");
    }

    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("basicCloneProvider")
    void clone_BasicScenarios_ShouldReturnDistinctCalendarWithIdenticalState(String description, Calendar source) {
        Calendar cloned = CalendarConversions.clone(source, mockConverter);
        assertNotNull(cloned, "Clone must not be null");
        assertNotSame(source, cloned, "Clone must be a different instance");
        assertEquals(source.getTimeInMillis(), cloned.getTimeInMillis(), "Epoch milliseconds must be identical");
        assertEquals(source.getTimeZone(), cloned.getTimeZone(), "Time zone must be preserved");
        assertEquals(source.getClass(), cloned.getClass(), "Calendar subclass must be preserved");
    }

    @Test
    void clone_CustomConfiguration_ShouldPreserveAllFlags() {
        Calendar source = customConfiguredParisCalendar();
        Calendar cloned = CalendarConversions.clone(source, mockConverter);
        assertEquals(source.isLenient(), cloned.isLenient(), "Lenient flag must be preserved");
        assertEquals(source.getFirstDayOfWeek(), cloned.getFirstDayOfWeek(), "First day of week must be preserved");
        assertEquals(source.getMinimalDaysInFirstWeek(), cloned.getMinimalDaysInFirstWeek(), "Minimal days in first week must be preserved");
        assertEquals(source.getTimeInMillis(), cloned.getTimeInMillis(), "Epoch milliseconds must match");
    }

    @Test
    void clone_ModifyingCloneTimeZone_ShouldNotAffectOriginal() {
        Calendar source = gregorian(TimeZone.getTimeZone("America/Los_Angeles"), 2022, Calendar.NOVEMBER, 6, 1, 30, 0, 0);
        Calendar cloned = CalendarConversions.clone(source, mockConverter);
        cloned.setTimeZone(TimeZone.getTimeZone("UTC"));
        assertEquals(TimeZone.getTimeZone("America/Los_Angeles"), source.getTimeZone(), "Original calendar's time zone must remain unchanged");
        assertEquals(TimeZone.getTimeZone("UTC"), cloned.getTimeZone(), "Clone's time zone should reflect the modification");
    }

    @Test
    void clone_OriginalModifiedAfterClone_ShouldNotAffectClone() {
        Calendar source = gregorian(TimeZone.getTimeZone("UTC"), 2023, Calendar.JULY, 4, 9, 15, 30, 250);
        Calendar cloned = CalendarConversions.clone(source, mockConverter);
        source.add(Calendar.DAY_OF_MONTH, 10);
        source.setTimeZone(TimeZone.getTimeZone("GMT"));
        assertEquals(2023, cloned.get(Calendar.YEAR));
        assertEquals(Calendar.JULY, cloned.get(Calendar.MONTH));
        assertEquals(4, cloned.get(Calendar.DAY_OF_MONTH));
        assertEquals(TimeZone.getTimeZone("UTC"), cloned.getTimeZone(), "Clone's time zone must stay as UTC");
    }

//     @Test
//     void clone_NullConverter_ShouldBehaveIdentically() {
//         Calendar source = gregorian(TimeZone.getTimeZone("UTC"), 2023, Calendar.JULY, 4, 9, 15, 30, 250);
//         // The real Converter requires a ConverterOptions instance.
//         Converter realConverter = new Converter(new ConverterOptions());
//         Calendar cloned = CalendarConversions.clone(source, realConverter);
//         assertNotSame(source, cloned);
//         assertEquals(source.getTimeInMillis(), cloned.getTimeInMillis());
//         assertEquals(source.getTimeZone(), cloned.getTimeZone());
//     }

    @Test
    void clone_NonCalendarInput_ShouldThrowClassCastException() {
        Date notACalendar = new Date();
        assertThrows(ClassCastException.class, () -> CalendarConversions.clone(notACalendar, mockConverter), "Providing a non‑Calendar object must result in ClassCastException");
    }
}