package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.lang.reflect.Method;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.Date;

/**
 * Comprehensive JUnit‑4 test suite for {@link DateUtilities}.
 *
 * The tests are organised by the public API first, then by the
 * private helpers that are exercised via reflection.  Each test
 * method targets a single logical scenario (valid input,
 * edge‑case, or expected failure) as described in the
 * class‑level Javadoc of {@code DateUtilities}.
 */
public class DateUtilitiesTest {

    /* --------------------------------------------------------------------- *
     *  Public API tests – parseDate(String)                                 *
     * --------------------------------------------------------------------- */

    @Test
    public void parseDate_nullOrEmpty_returnsNull() {
        assertNull(DateUtilities.parseDate(null));
        assertNull(DateUtilities.parseDate(""));
        assertNull(DateUtilities.parseDate("   "));
    }

    @Test
    public void parseDate_numericEpoch_parsesCorrectly() {
        // epoch 0 → 1970‑01‑01T00:00:00Z
        Date epochZero = DateUtilities.parseDate("0");
        assertEquals(Instant.ofEpochMilli(0L), epochZero.toInstant());

        // a non‑zero epoch (example: 1 600 000 000 000 ms ≈ 2020‑09‑13T12:26:40Z)
        String ms = "1600000000000";
        Date date = DateUtilities.parseDate(ms);
        assertEquals(Instant.ofEpochMilli(Long.parseLong(ms)), date.toInstant());
    }

    @Test
    public void parseDate_isoYMD_parsesCorrectly() {
        ZonedDateTime expected = ZonedDateTime.of(2024, 1, 21, 0, 0, 0, 0, ZoneId.systemDefault());
        ZonedDateTime actual = DateUtilities.parseDate("2024-01-21", ZoneId.systemDefault(), true);
        assertEquals(expected, actual);
    }

    @Test
    public void parseDate_isoMDY_parsesCorrectly() {
        ZonedDateTime expected = ZonedDateTime.of(2024, 12, 31, 0, 0, 0, 0, ZoneId.systemDefault());
        ZonedDateTime actual = DateUtilities.parseDate("12/31/2024", ZoneId.systemDefault(), true);
        assertEquals(expected, actual);
    }

    @Test
    public void parseDate_alphaMonth_formats() {
        // Jan 21, 2024
        ZonedDateTime z1 = DateUtilities.parseDate("January 21, 2024", ZoneId.of("UTC"), true);
        assertEquals(ZonedDateTime.of(2024, 1, 21, 0, 0, 0, 0, ZoneId.of("UTC")), z1);

        // 21 Jan 2024
        ZonedDateTime z2 = DateUtilities.parseDate("21 Jan 2024", ZoneId.of("UTC"), true);
        assertEquals(ZonedDateTime.of(2024, 1, 21, 0, 0, 0, 0, ZoneId.of("UTC")), z2);

        // 2024 Jan 21
        ZonedDateTime z3 = DateUtilities.parseDate("2024 January 21", ZoneId.of("UTC"), true);
        assertEquals(ZonedDateTime.of(2024, 1, 21, 0, 0, 0, 0, ZoneId.of("UTC")), z3);
    }

    @Test
    public void parseDate_unixStyleWithDayOfWeekAndZoneAbbreviation() {
        // “Sat Jan 6 11:06:10 EST 2024”
        ZonedDateTime expected = ZonedDateTime.of(2024, 1, 6, 11, 6, 10, 0,
                ZoneId.of("America/New_York")); // EST maps to America/New_York
        ZonedDateTime actual = DateUtilities.parseDate("Sat Jan 6 11:06:10 EST 2024",
                ZoneId.of("UTC"), true);
        assertEquals(expected, actual);
    }

    @Test
    public void parseDate_timeWithOffsetAndFractionalSeconds() {
        // “2024-03-15 12:34:56.789+02:00”
        String input = "2024-03-15 12:34:56.789+02:00";
        ZonedDateTime actual = DateUtilities.parseDate(input, ZoneId.of("UTC"), true);
        ZonedDateTime expected = ZonedDateTime.of(2024, 3, 15,
                12, 34, 56, 789_000_000, ZoneOffset.ofHours(2));
        assertEquals(expected, actual);
    }

    @Test
    public void parseDate_timeOnlyWithOffset() {
        // Time before date, allowed by the parser
        String input = "12:00+01:00 2024-01-01";
        ZonedDateTime actual = DateUtilities.parseDate(input, ZoneId.of("UTC"), true);
        ZonedDateTime expected = ZonedDateTime.of(2024, 1, 1,
                12, 0, 0, 0, ZoneOffset.ofHours(1));
        assertEquals(expected, actual);
    }

    @Test
    public void parseDate_ensureDateTimeAlone_extraGarbage_throws() {
        String input = "2024-01-01 abc";
        try {
            DateUtilities.parseDate(input, ZoneId.of("UTC"), true);
            fail("Expected IllegalArgumentException due to extra garbage");
        } catch (IllegalArgumentException e) {
            assertThat(e.getMessage(), containsString("Issue parsing date-time"));
        }
    }

    @Test
    public void parseDate_ensureDateTimeAlone_extraGarbage_ignoredWhenFlagFalse() {
        // When ensureDateTimeAlone is false the extra text is ignored.
        String input = "2024-01-01 abc";
        ZonedDateTime zdt = DateUtilities.parseDate(input, ZoneId.of("UTC"), false);
        assertEquals(ZonedDateTime.of(2024, 1, 1, 0, 0, 0, 0, ZoneId.of("UTC")), zdt);
    }

    @Test
    public void parseDate_invalidMonth_throws() {
        try {
            DateUtilities.parseDate("2024-13-01", ZoneId.of("UTC"), true);
            fail("Expected IllegalArgumentException for month 13");
        } catch (IllegalArgumentException e) {
            assertThat(e.getMessage(), containsString("Month must be between 1 and 12"));
        }
    }

    @Test
    public void parseDate_invalidDay_throws() {
        try {
            DateUtilities.parseDate("2024-02-30", ZoneId.of("UTC"), true);
            fail("Expected IllegalArgumentException for day 30 in February");
        } catch (IllegalArgumentException e) {
            // The method validates day range only (1‑31) – it does not check month‑day combos.
            // Hence the exception is about day range, not calendar validity.
            assertThat(e.getMessage(), containsString("Day must be between 1 and 31"));
        }
    }

    @Test
    public void parseDate_invalidHour_throws() {
        try {
            DateUtilities.parseDate("2024-01-01 25:00", ZoneId.of("UTC"), true);
            fail("Expected IllegalArgumentException for hour 25");
        } catch (IllegalArgumentException e) {
            assertThat(e.getMessage(), containsString("Hour must be between 0 and 23"));
        }
    }

    /* --------------------------------------------------------------------- *
     *  Private helper tests – accessed via reflection                        *
     * --------------------------------------------------------------------- */

    /** Helper to invoke a private static method. */
    private static Object invokePrivateStatic(String methodName, Class<?>[] paramTypes, Object... args) throws Exception {
        Method m = DateUtilities.class.getDeclaredMethod(methodName, paramTypes);
        m.setAccessible(true);
        return m.invoke(null, args);
    }

    @Test
    public void getTimeZone_offsetString_returnsZoneOffset() throws Exception {
        ZoneId zone = (ZoneId) invokePrivateStatic("getTimeZone",
                new Class[]{String.class}, "+05:30");
        assertEquals(ZoneOffset.ofHoursMinutes(5, 30), zone);
    }

    @Test
    public void getTimeZone_namedZoneString_returnsZoneId() throws Exception {
        ZoneId zone = (ZoneId) invokePrivateStatic("getTimeZone",
                new Class[]{String.class}, "Europe/Paris");
        assertEquals(ZoneId.of("Europe/Paris"), zone);
    }

    @Test
    public void getTimeZone_abbreviationMapped_returnsMappedZone() throws Exception {
        ZoneId zone = (ZoneId) invokePrivateStatic("getTimeZone",
                new Class[]{String.class}, "EST");
        assertEquals(ZoneId.of("America/New_York"), zone);
    }

    @Test
    public void getTimeZone_unknownAbbreviation_throws() throws Exception {
        try {
            invokePrivateStatic("getTimeZone",
                    new Class[]{String.class}, "XYZ");
            fail("Expected exception for unknown abbreviation");
        } catch (Exception e) {
            // The reflection wrapper throws InvocationTargetException; unwrap the cause.
            Throwable cause = e.getCause();
            assertTrue(cause instanceof IllegalArgumentException ||
                       cause instanceof java.time.DateTimeException);
        }
    }

    @Test
    public void stripBrackets_removesLeadingAndTrailingBrackets() throws Exception {
        String result = (String) invokePrivateStatic("stripBrackets",
                new Class[]{String.class}, "[America/New_York]");
        assertEquals("America/New_York", result);
    }

    @Test
    public void stripBrackets_noBrackets_returnsOriginal() throws Exception {
        String input = "UTC";
        String result = (String) invokePrivateStatic("stripBrackets",
                new Class[]{String.class}, input);
        assertEquals(input, result);
    }

    @Test
    public void convertFractionToNanos_viaReflection() throws Exception {
        // ".789" → 0.789 seconds → 789,000,000 nanoseconds
        long nanos = (Long) invokePrivateStatic("convertFractionToNanos",
                new Class[]{String.class}, ".789");
        assertEquals(789_000_000L, nanos);
    }

    @Test
    public void verifyNoGarbageLeft_acceptsOnlyTCommaOrWhitespace() throws Exception {
        // Should pass silently
        invokePrivateStatic("verifyNoGarbageLeft",
                new Class[]{String.class}, "   T ,  ");
    }

    @Test
    public void verifyNoGarbageLeft_throwsOnRemainingCharacters() throws Exception {
        try {
            invokePrivateStatic("verifyNoGarbageLeft",
                    new Class[]{String.class}, "abc");
            fail("Expected IllegalArgumentException for leftover characters");
        } catch (Exception e) {
            Throwable cause = e.getCause(); // unwrap InvocationTargetException
            assertTrue(cause instanceof IllegalArgumentException);
            assertThat(cause.getMessage(), containsString("Issue parsing date-time"));
        }
    }

    @Test
    public void getDate_withoutTime_returnsMidnight() throws Exception {
        // Use reflection to call private getDate directly.
        ZonedDateTime result = (ZonedDateTime) invokePrivateStatic("getDate",
                new Class[]{String.class, ZoneId.class, String.class, int.class,
                        String.class, String.class, String.class, String.class, String.class},
                "2024-05-10", ZoneId.of("UTC"),
                "2024", 5, "10", null, null, null, null);
        ZonedDateTime expected = ZonedDateTime.of(2024, 5, 10,
                0, 0, 0, 0, ZoneId.of("UTC"));
        assertEquals(expected, result);
    }

    @Test
    public void getDate_withFractionalSeconds_setsNanosCorrectly() throws Exception {
        ZonedDateTime result = (ZonedDateTime) invokePrivateStatic("getDate",
                new Class[]{String.class, ZoneId.class, String.class, int.class,
                        String.class, String.class, String.class, String.class, String.class},
                "2024-05-10 12:34:56.123", ZoneId.of("UTC"),
                "2024", 5, "10", "12", "34", "56", ".123");
        ZonedDateTime expected = ZonedDateTime.of(2024, 5, 10,
                12, 34, 56, 123_000_000, ZoneId.of("UTC"));
        assertEquals(expected, result);
    }
}
