package com.cedarsoftware.util;

import org.junit.Test;
import org.junit.Rule;
import org.junit.rules.ExpectedException;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.Instant;
import java.util.Date;

import static org.junit.Assert.*;

public class DateUtilitiesTest {

    @Rule
    public ExpectedException thrown = ExpectedException.none();

    /**
     * Helper to invoke private static methods via reflection.
     */
    private static Object invokePrivateStatic(String methodName, Class<?>[] paramTypes, Object... args) throws Exception {
        Method m = DateUtilities.class.getDeclaredMethod(methodName, paramTypes);
        m.setAccessible(true);
        return m.invoke(null, args);
    }

    @Test
    public void testParseDate_NullOrEmpty_ReturnsNull() {
        assertNull(DateUtilities.parseDate(null));
        assertNull(DateUtilities.parseDate(""));
        assertNull(DateUtilities.parseDate("   "));
    }

    @Test
    public void testParseDate_EpochNumericString() {
        // epoch 0 = 1970-01-01T00:00:00Z
        ZonedDateTime zdt = DateUtilities.parseDate("0", ZoneId.of("UTC"), true);
        assertEquals(1970, zdt.getYear());
        assertEquals(1, zdt.getMonthValue());
        assertEquals(1, zdt.getDayOfMonth());
        assertEquals(0, zdt.getHour());
        assertEquals(0, zdt.getMinute());
        assertEquals(0, zdt.getSecond());
        assertEquals(ZoneId.of("UTC"), zdt.getZone());

        // a non‑zero epoch, e.g. 1_000_000 ms = 1970-01-01T00:16:40Z
        ZonedDateTime zdt2 = DateUtilities.parseDate("1000000", ZoneId.of("UTC"), true);
        assertEquals(1970, zdt2.getYear());
        assertEquals(1, zdt2.getMonthValue());
        assertEquals(1, zdt2.getDayOfMonth());
        assertEquals(0, zdt2.getHour());
        assertEquals(16, zdt2.getMinute());
        assertEquals(40, zdt2.getSecond());
    }

    @Test
    public void testParseDate_IsoDate_YearMonthDay() {
        ZonedDateTime zdt = DateUtilities.parseDate("2023-12-31", ZoneId.of("UTC"), true);
        assertEquals(2023, zdt.getYear());
        assertEquals(12, zdt.getMonthValue());
        assertEquals(31, zdt.getDayOfMonth());
        assertEquals(0, zdt.getHour());
        assertEquals(0, zdt.getMinute());
        assertEquals(0, zdt.getSecond());
        assertEquals(ZoneId.of("UTC"), zdt.getZone());
    }

    @Test
    public void testParseDate_IsoDate_MonthDayYear_WithDifferentSeparators() {
        // Using '/' separator
        ZonedDateTime zdt = DateUtilities.parseDate("01/02/2024", ZoneId.of("UTC"), true);
        assertEquals(2024, zdt.getYear());
        assertEquals(1, zdt.getMonthValue());
        assertEquals(2, zdt.getDayOfMonth());

        // Using '.' separator
        ZonedDateTime zdt2 = DateUtilities.parseDate("01.02.2024", ZoneId.of("UTC"), true);
        assertEquals(2024, zdt2.getYear());
        assertEquals(1, zdt2.getMonthValue());
        assertEquals(2, zdt2.getDayOfMonth());
    }

    @Test
    public void testParseDate_AlphaMonthPattern_FullMonthName() {
        ZonedDateTime zdt = DateUtilities.parseDate("January 6, 2024", ZoneId.of("UTC"), true);
        assertEquals(2024, zdt.getYear());
        assertEquals(1, zdt.getMonthValue());
        assertEquals(6, zdt.getDayOfMonth());
    }

    @Test
    public void testParseDate_AlphaMonthPattern_DayFirstWithOrdinal() {
        ZonedDateTime zdt = DateUtilities.parseDate("6th Jan 2024", ZoneId.of("UTC"), true);
        assertEquals(2024, zdt.getYear());
        assertEquals(1, zdt.getMonthValue());
        assertEquals(6, zdt.getDayOfMonth());
    }

    @Test
    public void testParseDate_AlphaMonthPattern_YearFirst() {
        ZonedDateTime zdt = DateUtilities.parseDate("2024 Jan 6", ZoneId.of("UTC"), true);
        assertEquals(2024, zdt.getYear());
        assertEquals(1, zdt.getMonthValue());
        assertEquals(6, zdt.getDayOfMonth());
    }

    @Test
    public void testParseDate_UnixStyle_WithNamedTimeZone() {
        // "Sat Jan 6 11:06:10 EST 2024"
        ZonedDateTime zdt = DateUtilities.parseDate("Sat Jan 6 11:06:10 EST 2024", ZoneId.of("UTC"), true);
        // EST maps to America/New_York (UTC‑05:00 in winter)
        assertEquals(ZoneId.of("America/New_York"), zdt.getZone());
        assertEquals(2024, zdt.getYear());
        assertEquals(1, zdt.getMonthValue());
        assertEquals(6, zdt.getDayOfMonth());
        assertEquals(11, zdt.getHour());
        assertEquals(6, zdt.getMinute());
        assertEquals(10, zdt.getSecond());
    }

    @Test
    public void testParseDate_TimeWithOffset() {
        // Date + time + offset (+02:00)
        ZonedDateTime zdt = DateUtilities.parseDate("2023-03-04 12:34+02:00", ZoneId.of("UTC"), true);
        assertEquals(ZoneId.ofOffset("GMT", java.time.ZoneOffset.ofHours(2)), zdt.getZone());
        assertEquals(2023, zdt.getYear());
        assertEquals(3, zdt.getMonthValue());
        assertEquals(4, zdt.getDayOfMonth());
        assertEquals(12, zdt.getHour());
        assertEquals(34, zdt.getMinute());
        assertEquals(0, zdt.getSecond());
        assertEquals(0, zdt.getNano());
    }

    @Test
    public void testParseDate_TimeWithNamedZoneAndFraction() throws Exception {
        // Fractional seconds .123456789 -> 123,456,789 nanoseconds
        ZonedDateTime zdt = DateUtilities.parseDate("2023-03-04 12:34:56.123456789 PST", ZoneId.of("UTC"), true);
        assertEquals(ZoneId.of("America/Los_Angeles"), zdt.getZone());
        assertEquals(12, zdt.getHour());
        assertEquals(34, zdt.getMinute());
        assertEquals(56, zdt.getSecond());
        assertEquals(123_456_789, zdt.getNano());

        // Verify the private convertFractionToNanos works the same way
        long nanos = (Long) invokePrivateStatic("convertFractionToNanos",
                new Class[]{String.class}, ".123456789");
        assertEquals(123_456_789L, nanos);
    }

    @Test
    public void testParseDate_EnsureDateTimeAlone_GarbageThrows() {
        thrown.expect(IllegalArgumentException.class);
        thrown.expectMessage("Issue parsing date-time, other characters present");
        DateUtilities.parseDate("2023-01-01 abc", ZoneId.of("UTC"), true);
    }

    @Test
    public void testParseDate_EnsureDateTimeAlone_AllowedGarbageWhenFlagFalse() {
        // When ensureDateTimeAlone is false, extra garbage is ignored after verification step.
        ZonedDateTime zdt = DateUtilities.parseDate("2023-01-01 abc", ZoneId.of("UTC"), false);
        assertEquals(2023, zdt.getYear());
        assertEquals(1, zdt.getMonthValue());
        assertEquals(1, zdt.getDayOfMonth());
    }

    @Test
    public void testGetTimeZone_OffsetFormats() {
        ZoneId zid1 = DateUtilities.parseDate("2023-01-01 00:00+02", ZoneId.of("UTC"), false).getZone();
        assertEquals(ZoneId.ofOffset("GMT", java.time.ZoneOffset.ofHours(2)), zid1);

        ZoneId zid2 = DateUtilities.parseDate("2023-01-01 00:00-0230", ZoneId.of("UTC"), false).getZone();
        assertEquals(ZoneId.ofOffset("GMT", java.time.ZoneOffset.of("-02:30")), zid2);
    }

    @Test
    public void testGetTimeZone_NamedZoneIdDirect() {
        ZonedDateTime zdt = DateUtilities.parseDate("2023-01-01 00:00 Europe/Paris", ZoneId.of("UTC"), true);
        assertEquals(ZoneId.of("Europe/Paris"), zdt.getZone());
    }

    @Test
    public void testGetTimeZone_AbbreviationMapping() {
        // EST should be mapped to America/New_York via the ABBREVIATION_TO_TIMEZONE map
        ZonedDateTime zdt = DateUtilities.parseDate("2023-01-01 00:00 EST", ZoneId.of("UTC"), true);
        assertEquals(ZoneId.of("America/New_York"), zdt.getZone());
    }

    @Test
    public void testGetTimeZone_UnknownAbbreviationThrows() {
        thrown.expect(IllegalArgumentException.class);
        // "XYZ" is not a known abbreviation nor a valid ZoneId
        DateUtilities.parseDate("2023-01-01 00:00 XYZ", ZoneId.of("UTC"), true);
    }

    @Test
    public void testStripBrackets_PrivateMethod() throws Exception {
        String input = "[America/New_York]";
        String result = (String) invokePrivateStatic("stripBrackets",
                new Class[]{String.class}, input);
        assertEquals("America/New_York", result);

        // No brackets – should return unchanged
        String unchanged = (String) invokePrivateStatic("stripBrackets",
                new Class[]{String.class}, "Europe/London");
        assertEquals("Europe/London", unchanged);
    }

    @Test
    public void testVerifyNoGarbageLeft_PrivateMethod() throws Exception {
        // No garbage – should pass silently
        invokePrivateStatic("verifyNoGarbageLeft",
                new Class[]{String.class}, "");

        // Only allowed characters (comma, 'T') – should pass
        invokePrivateStatic("verifyNoGarbageLeft",
                new Class[]{String.class}, "T,  ");

        // Unexpected characters – should throw
        thrown.expect(IllegalArgumentException.class);
        thrown.expectMessage("Issue parsing date-time, other characters present");
        invokePrivateStatic("verifyNoGarbageLeft",
                new Class[]{String.class}, "xyz");
    }

    @Test
    public void testParseDate_ReturnsDateViaOriginalApi() {
        // The original parseDate(String) returns java.util.Date
        Date date = DateUtilities.parseDate("2023-01-01");
        assertNotNull(date);
        // Convert back to Instant for easy comparison
        Instant instant = date.toInstant();
        ZonedDateTime zdt = instant.atZone(ZoneId.systemDefault());
        assertEquals(2023, zdt.getYear());
        assertEquals(1, zdt.getMonthValue());
        assertEquals(1, zdt.getDayOfMonth());
    }

    @Test
    public void testParseDate_DayOfWeekIgnoredInIsoPattern() {
        // Day of week before date should be ignored
        ZonedDateTime zdt = DateUtilities.parseDate("Tue 2023-03-07", ZoneId.of("UTC"), true);
        assertEquals(2023, zdt.getYear());
        assertEquals(3, zdt.getMonthValue());
        assertEquals(7, zdt.getDayOfMonth());
    }

    @Test
    public void testParseDate_DayOfWeekIgnoredInAlphaPattern() {
        // Day of week after date should be ignored
        ZonedDateTime zdt = DateUtilities.parseDate("March 8 2023 Wed", ZoneId.of("UTC"), true);
        assertEquals(2023, zdt.getYear());
        assertEquals(3, zdt.getMonthValue());
        assertEquals(8, zdt.getDayOfMonth());
    }
}
