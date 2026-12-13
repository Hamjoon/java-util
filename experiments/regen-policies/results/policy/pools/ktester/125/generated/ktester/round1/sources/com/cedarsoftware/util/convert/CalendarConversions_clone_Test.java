package com.cedarsoftware.util.convert;

import java.lang.reflect.Field;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import java.time.Instant;
import java.util.Calendar;
import java.util.GregorianCalendar;
import java.util.Locale;
import java.util.TimeZone;
import java.util.stream.Stream;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class CalendarConversions_clone_Test {

    /**
     * Shared Converter instance used by all tests.
     */
    private static Converter converter;

    //     @BeforeAll
    static void setupBeforeAll() {
        // Converter does not affect the clone logic, but we need a non‑null instance.
        // ConverterOptions is abstract, so we instantiate an anonymous subclass.
        converter = new Converter(new ConverterOptions() {
        });
    }

    //     @AfterAll
    static void teardownAfterAll() {
        // Release the static reference.
        converter = null;
    }

    /* ---------------------------------------------------------
     *  Valid cloning scenarios
     * ------------------------------------------------------- */
    static Stream<Arguments> validCloningScenarios() {
        return Stream.of(Arguments.of(new GregorianCalendar(TimeZone.getTimeZone("UTC"), Locale.US) {

            {
                setTimeInMillis(Instant.parse("2023-01-01T12:34:56Z").toEpochMilli());
            }
        }, GregorianCalendar.class, "UTC calendar should be cloned preserving class and epoch millis"), Arguments.of(new GregorianCalendar(TimeZone.getTimeZone("America/New_York"), Locale.US) {

            {
                setTimeInMillis(Instant.parse("2022-06-15T08:00:00-04:00").toEpochMilli());
            }
        }, GregorianCalendar.class, "New York calendar should be cloned preserving class and epoch millis"));
    }

    /* ---------------------------------------------------------
     *  Time‑zone and locale preservation scenarios
     * ------------------------------------------------------- */
    static Stream<Arguments> timezoneAndLocaleScenarios() {
        return Stream.of(Arguments.of(new GregorianCalendar(TimeZone.getTimeZone("Asia/Tokyo"), Locale.JAPAN) {

            {
                setTimeInMillis(Instant.parse("2021-12-31T23:59:59+09:00").toEpochMilli());
            }
        }, "Asia/Tokyo", Locale.JAPAN, "Clone must retain Asia/Tokyo zone and JAPAN locale"), Arguments.of(new GregorianCalendar(TimeZone.getTimeZone("Europe/Paris")) {

            {
                setTimeInMillis(Instant.parse("2022-03-27T01:30:00Z").toEpochMilli());
            }
        }, "Europe/Paris", null, "Clone must retain Europe/Paris zone and exact instant across DST change"));
    }

    /* ---------------------------------------------------------
     *  Helper: reflection to fetch private 'locale' field of GregorianCalendar
     * ------------------------------------------------------- */
    private static Object getFieldValue(Object target, String fieldName) {
        try {
            Field field = target.getClass().getDeclaredField(fieldName);
            field.setAccessible(true);
            return field.get(target);
        } catch (ReflectiveOperationException e) {
            fail("Unable to access field '" + fieldName + "' via reflection", e);
            // unreachable
            return null;
        }
    }

    @Test
    void cloneReturnsNewCalendarInstanceWithSameState() {
        // GIVEN
        Calendar original = new GregorianCalendar();
        // deterministic instant
        original.setTimeInMillis(123_456_789L);
        // WHEN
        Calendar cloned = CalendarConversions.clone(original, converter);
        // THEN
        assertNotSame(original, cloned, "clone() should return a different Calendar instance");
        assertEquals(original.getTimeInMillis(), cloned.getTimeInMillis(), "Cloned calendar must have the same epoch milliseconds");
        assertEquals(original.getTimeZone(), cloned.getTimeZone(), "Cloned calendar must preserve the original time zone");
        // Changing the original must not affect the clone
        original.setTimeInMillis(987_654_321L);
        assertNotEquals(original.getTimeInMillis(), cloned.getTimeInMillis(), "Modifying the original after cloning must not change the cloned instance");
    }

    @Test
    void cloneThrowsClassCastExceptionWhenSourceIsNotCalendar() {
        // GIVEN
        Object notACalendar = "I am not a Calendar";
        // WHEN / THEN
        assertThrows(ClassCastException.class, () -> CalendarConversions.clone(notACalendar, converter), "clone() should throw ClassCastException when the source object is not a Calendar");
    }

    @ParameterizedTest(name = "{2}")
    @MethodSource("validCloningScenarios")
    void cloneValidScenarios(Calendar original, Class<?> expectedClass, String description) {
        Calendar clone = CalendarConversions.clone(original, converter);
        assertNotSame(original, clone, "Clone must be a different instance");
        assertEquals(expectedClass, clone.getClass(), "Clone must keep the original concrete class");
        assertEquals(original.getTimeInMillis(), clone.getTimeInMillis(), "Clone must preserve the exact epoch millisecond value");
        assertEquals(original.getTimeZone(), clone.getTimeZone(), "Clone must preserve the original time‑zone");
    }

    @Test
    void cloneThrowsNullPointerExceptionWhenSourceIsNull() {
        assertThrows(NullPointerException.class, () -> CalendarConversions.clone(null, converter), "Passing null should result in NullPointerException when clone() is invoked");
    }

    @ParameterizedTest(name = "{3}")
    @MethodSource("timezoneAndLocaleScenarios")
    void clonePreservesTimezoneAndLocale(Calendar original, String expectedZoneId, Locale expectedLocale, String description) {
        Calendar clone = CalendarConversions.clone(original, converter);
        assertEquals(TimeZone.getTimeZone(expectedZoneId), clone.getTimeZone(), "Time‑zone must be preserved");
        assertEquals(original.getTimeInMillis(), clone.getTimeInMillis(), "Instant (epoch millis) must be preserved");
        // Locale is not directly accessible via Calendar API, but the concrete class
        // (GregorianCalendar) stores it. We can compare via reflection safely.
        if (expectedLocale != null) {
            Locale originalLocale = (Locale) getFieldValue(original, "locale");
            Locale cloneLocale = (Locale) getFieldValue(clone, "locale");
            assertEquals(originalLocale, cloneLocale, "Locale must be preserved");
        }
    }

    @Test
    void clonePreservesLeniencyAndCustomFields() {
        GregorianCalendar original = new GregorianCalendar(TimeZone.getTimeZone("UTC"), Locale.US);
        original.setLenient(false);
        original.setFirstDayOfWeek(Calendar.MONDAY);
        original.setMinimalDaysInFirstWeek(4);
        original.set(Calendar.WEEK_OF_YEAR, 10);
        original.setTimeInMillis(Instant.parse("2022-01-01T00:00:00Z").toEpochMilli());
        Calendar clone = CalendarConversions.clone(original, converter);
        GregorianCalendar gClone = (GregorianCalendar) clone;
        assertFalse(gClone.isLenient(), "Lenient flag must be copied");
        assertEquals(Calendar.MONDAY, gClone.getFirstDayOfWeek(), "firstDayOfWeek must be copied");
        assertEquals(4, gClone.getMinimalDaysInFirstWeek(), "minimalDaysInFirstWeek must be copied");
        assertEquals(10, gClone.get(Calendar.WEEK_OF_YEAR), "Custom field WEEK_OF_YEAR must be copied");
        assertEquals(original.getTimeInMillis(), gClone.getTimeInMillis(), "Epoch millis must be identical");
    }

    @Test
    void clonePreserves12HourFields() {
        GregorianCalendar original = new GregorianCalendar(TimeZone.getTimeZone("UTC"), Locale.US);
        original.set(Calendar.AM_PM, Calendar.PM);
        // 5 PM
        original.set(Calendar.HOUR, 5);
        // set a known date to avoid ambiguity
        original.set(2022, Calendar.JANUARY, 1);
        // normalize fields
        original.setTimeInMillis(original.getTimeInMillis());
        Calendar clone = CalendarConversions.clone(original, converter);
        GregorianCalendar gClone = (GregorianCalendar) clone;
        assertEquals(Calendar.PM, gClone.get(Calendar.AM_PM), "AM_PM field must be preserved");
        assertEquals(5, gClone.get(Calendar.HOUR), "HOUR field must be preserved");
        assertEquals(original.getTimeInMillis(), gClone.getTimeInMillis(), "Resulting absolute time must be identical");
    }

    @Test
    void cloneIgnoresConverterArgument() {
        // real calendar
        Calendar original = new GregorianCalendar(TimeZone.getTimeZone("UTC"), Locale.US);
        original.setTimeInMillis(Instant.parse("2020-05-15T10:20:30Z").toEpochMilli());
        // a mock Converter – we verify that no interaction occurs
        Converter mockConverter = mock(Converter.class);
        Calendar clone = CalendarConversions.clone(original, mockConverter);
        // No method on Converter should have been called
        verifyNoInteractions(mockConverter);
        // Clone must be identical to the one produced with a real (or null) converter
        assertEquals(original.getTimeInMillis(), clone.getTimeInMillis(), "Epoch millis must match");
        assertEquals(original.getTimeZone(), clone.getTimeZone(), "Time‑zone must match");
        assertNotSame(original, clone, "Clone must be a different instance");
    }
}
