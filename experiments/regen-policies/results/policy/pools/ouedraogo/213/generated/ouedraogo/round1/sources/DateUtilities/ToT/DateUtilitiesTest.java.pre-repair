package com.cedarsoftware.util;

import org.junit.Test;
import org.junit.Before;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.Date;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class DateUtilitiesTest {

    // -------------------------------------------------------------------------
    // Helper to invoke private static methods via reflection
    // -------------------------------------------------------------------------
    private static Object invokePrivateStatic(String methodName, Class<?>[] paramTypes, Object... args) throws Exception {
        Method m = DateUtilities.class.getDeclaredMethod(methodName, paramTypes);
        assertTrue("Method " + methodName + " should be static", Modifier.isStatic(m.getModifiers()));
        m.setAccessible(true);
        return m.invoke(null, args);
    }

    // -------------------------------------------------------------------------
    // 1. Tests for public parseDate(String)
    // -------------------------------------------------------------------------
    @Test
    public void testParseDate_NullOrEmpty_ReturnsNull() {
        assertNull(DateUtilities.parseDate(null));
        assertNull(DateUtilities.parseDate(""));
        assertNull(DateUtilities.parseDate("   "));
    }

    @Test
    public void testParseDate_EpochMillis_ParsesCorrectly() {
        long epoch = 1_640_995_200_000L; // 2022-01-01T00:00:00Z
        ZonedDateTime zdt = DateUtilities.parseDate(String.valueOf(epoch), ZoneId.of("UTC"), true);
        assertEquals(2022, zdt.getYear());
        assertEquals(1, zdt.getMonthValue());
        assertEquals(1, zdt.getDayOfMonth());
        assertEquals(0, zdt.getHour());
        assertEquals(0, zdt.getMinute());
        assertEquals(0, zdt.getSecond());
        assertEquals(ZoneOffset.UTC, zdt.getOffset());
    }

    @Test
    public void testParseDate_IsoFormat_WithDefaultZone() {
        // System default zone may vary; use explicit default for deterministic test
        ZoneId defaultZone = ZoneId.of("America/New_York");
        ZonedDateTime zdt = DateUtilities.parseDate("2024-03-15", defaultZone, true);
        assertEquals(2024, zdt.getYear());
        assertEquals(3, zdt.getMonthValue());
        assertEquals(15, zdt.getDayOfMonth());
        assertEquals(0, zdt.getHour());
        assertEquals(0, zdt.getMinute());
        assertEquals(0, zdt.getSecond());
        assertEquals(defaultZone, zdt.getZone());
    }

    @Test
    public void testParseDate_AlphaMonth_WithOrdinalAndTimeAndZoneAbbreviation() {
        // "Jan 21st, 2024 13:45:30 EST"
        ZonedDateTime zdt = DateUtilities.parseDate("Jan 21st, 2024 13:45:30 EST",
                ZoneId.of("UTC"), true);
        assertEquals(2024, zdt.getYear());
        assertEquals(1, zdt.getMonthValue());
        assertEquals(21, zdt.getDayOfMonth());
        assertEquals(13, zdt.getHour());
        assertEquals(45, zdt.getMinute());
        assertEquals(30, zdt.getSecond());
        // EST maps to America/New_York (UTC‑05:00 in standard time)
        assertEquals(ZoneId.of("America/New_York"), zdt.getZone());
    }

    @Test
    public void testParseDate_UnixStyle_WithDayOfWeekAndOffset() {
        // "Tue Jan 15 14:30:00 -05:00 2024"
        ZonedDateTime zdt = DateUtilities.parseDate("Tue Jan 15 14:30:00 -05:00 2024",
                ZoneId.of("UTC"), true);
        assertEquals(2024, zdt.getYear());
        assertEquals(1, zdt.getMonthValue());
        assertEquals(15, zdt.getDayOfMonth());
        assertEquals(14, zdt.getHour());
        assertEquals(30, zdt.getMinute());
        assertEquals(0, zdt.getSecond());
        // Offset -05:00 should be represented as a fixed offset zone
        assertEquals(ZoneOffset.of("-05:00"), zdt.getOffset());
    }

    @Test
    public void testParseDate_WithFractionalSeconds() {
        // "2024-04-01T12:30:45.123456789"
        ZonedDateTime zdt = DateUtilities.parseDate("2024-04-01T12:30:45.123456789",
                ZoneId.of("UTC"), true);
        assertEquals(2024, zdt.getYear());
        assertEquals(4, zdt.getMonthValue());
        assertEquals(1, zdt.getDayOfMonth());
        assertEquals(12, zdt.getHour());
        assertEquals(30, zdt.getMinute());
        assertEquals(45, zdt.getSecond());
        // nanos should be 123,456,789
        assertEquals(123_456_789, zdt.getNano());
    }

    @Test(expected = IllegalArgumentException.class)
    public void testParseDate_StrictMode_ExtraGarbage_Throws() {
        // Extra text "foobar" after a valid date should cause an exception in strict mode
        DateUtilities.parseDate("2024-01-01 foobar", ZoneId.of("UTC"), true);
    }

    @Test
    public void testParseDate_NonStrictMode_IgnoresGarbage() {
        // Same string as above but with ensureDateTimeAlone = false
        ZonedDateTime zdt = DateUtilities.parseDate("2024-01-01 foobar",
                ZoneId.of("UTC"), false);
        assertEquals(2024, zdt.getYear());
        assertEquals(1, zdt.getMonthValue());
        assertEquals(1, zdt.getDayOfMonth());
        // time defaults to midnight
        assertEquals(0, zdt.getHour());
    }

    // -------------------------------------------------------------------------
    // 2. Tests for private getTimeZone (via reflection)
    // -------------------------------------------------------------------------
    @Test
    public void testGetTimeZone_Offset() throws Exception {
        ZoneId zid = (ZoneId) invokePrivateStatic("getTimeZone",
                new Class[]{String.class}, "+02:30");
        assertEquals(ZoneOffset.of("+02:30"), zid.getRules().getOffset(Instant.now()));
    }

    @Test
    public void testGetTimeZone_GMT() throws Exception {
        ZoneId zid = (ZoneId) invokePrivateStatic("getTimeZone",
                new Class[]{String.class}, "GMT");
        assertEquals(ZoneId.of("Etc/GMT"), zid);
    }

    @Test
    public void testGetTimeZone_AbbreviationMapped() throws Exception {
        ZoneId zid = (ZoneId) invokePrivateStatic("getTimeZone",
                new Class[]{String.class}, "EST");
        assertEquals(ZoneId.of("America/New_York"), zid);
    }

    @Test
    public void testGetTimeZone_FullRegionId() throws Exception {
        ZoneId zid = (ZoneId) invokePrivateStatic("getTimeZone",
                new Class[]{String.class}, "Europe/Paris");
        assertEquals(ZoneId.of("Europe/Paris"), zid);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testGetTimeZone_InvalidAbbreviation_StrictFails() throws Exception {
        // In strict mode parseDate will rethrow; we call the private method directly,
        // which throws the underlying exception from ZoneId.of.
        invokePrivateStatic("getTimeZone", new Class[]{String.class}, "XYZ");
    }

    // -------------------------------------------------------------------------
    // 3. Tests for private convertFractionToNanos (via reflection)
    // -------------------------------------------------------------------------
    @Test
    public void testConvertFractionToNanos_VariousPrecisions() throws Exception {
        // ".1" => 100_000_000 ns
        long nanos1 = (Long) invokePrivateStatic("convertFractionToNanos",
                new Class[]{String.class}, ".1");
        assertEquals(100_000_000L, nanos1);

        // ".12" => 120_000_000 ns
        long nanos2 = (Long) invokePrivateStatic("convertFractionToNanos",
                new Class[]{String.class}, ".12");
        assertEquals(120_000_000L, nanos2);

        // ".123456789" => 123_456_789 ns
        long nanos3 = (Long) invokePrivateStatic("convertFractionToNanos",
                new Class[]{String.class}, ".123456789");
        assertEquals(123_456_789L, nanos3);
    }

    // -------------------------------------------------------------------------
    // 4. Tests for private stripBrackets (via reflection)
    // -------------------------------------------------------------------------
    @Test
    public void testStripBrackets_RemovesLeadingAndTrailing() throws Exception {
        String input = "[GMT+02:00]";
        String result = (String) invokePrivateStatic("stripBrackets",
                new Class[]{String.class}, input);
        assertEquals("GMT+02:00", result);
    }

    @Test
    public void testStripBrackets_NoBracketsUnchanged() throws Exception {
        String input = "America/New_York";
        String result = (String) invokePrivateStatic("stripBrackets",
                new Class[]{String.class}, input);
        assertEquals(input, result);
    }

    // -------------------------------------------------------------------------
    // 5. Tests for private verifyNoGarbageLeft (via reflection)
    // -------------------------------------------------------------------------
    @Test
    public void testVerifyNoGarbageLeft_OnlyDayOfWeekIsIgnored() throws Exception {
        // Day name should be stripped and not cause an exception
        invokePrivateStatic("verifyNoGarbageLeft",
                new Class[]{String.class}, "Monday");
        // No exception means pass
    }

    @Test(expected = IllegalArgumentException.class)
    public void testVerifyNoGarbageLeft_ExtraCharacters_Throws() throws Exception {
        // The string "2024-01-01XYZ" after date parsing would be garbage
        invokePrivateStatic("verifyNoGarbageLeft",
                new Class[]{String.class}, "XYZ");
    }

    // -------------------------------------------------------------------------
    // 6. Tests for public parseDate(String) that returns java.util.Date
    // -------------------------------------------------------------------------
    @Test
    public void testParseDate_ReturnsDateObject() {
        Date date = DateUtilities.parseDate("2024-12-31");
        assertNotNull(date);
        // Convert back to ZonedDateTime in system default zone for verification
        ZonedDateTime zdt = ZonedDateTime.ofInstant(date.toInstant(), ZoneId.systemDefault());
        assertEquals(2024, zdt.getYear());
        assertEquals(12, zdt.getMonthValue());
        assertEquals(31, zdt.getDayOfMonth());
        assertEquals(0, zdt.getHour());
    }

    // -------------------------------------------------------------------------
    // 7. Additional edge cases
    // -------------------------------------------------------------------------
    @Test(expected = IllegalArgumentException.class)
    public void testParseDate_InvalidMonth_Throws() {
        // Month 13 is invalid
        DateUtilities.parseDate("2024-13-01", ZoneId.of("UTC"), true);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testParseDate_InvalidDay_Throws() {
        // Day 32 is invalid
        DateUtilities.parseDate("2024-12-32", ZoneId.of("UTC"), true);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testParseDate_InvalidHour_Throws() {
        // Hour 25 is invalid
        DateUtilities.parseDate("2024-01-01 25:00", ZoneId.of("UTC"), true);
    }

    @Test
    public void testParseDate_TimeBeforeDate() {
        // "13:45 2024-02-20"
        ZonedDateTime zdt = DateUtilities.parseDate("13:45 2024-02-20",
                ZoneId.of("UTC"), true);
        assertEquals(2024, zdt.getYear());
        assertEquals(2, zdt.getMonthValue());
        assertEquals(20, zdt.getDayOfMonth());
        assertEquals(13, zdt.getHour());
        assertEquals(45, zdt.getMinute());
    }

    @Test
    public void testParseDate_AlphaMonth_DayFirst_WithSuffix() {
        // "21st Jan, 2025"
        ZonedDateTime zdt = DateUtilities.parseDate("21st Jan, 2025",
                ZoneId.of("UTC"), true);
        assertEquals(2025, zdt.getYear());
        assertEquals(1, zdt.getMonthValue());
        assertEquals(21, zdt.getDayOfMonth());
    }

    @Test
    public void testParseDate_YearFirst_AlphaMonth() {
        // "2026 March 3rd"
        ZonedDateTime zdt = DateUtilities.parseDate("2026 March 3rd",
                ZoneId.of("UTC"), true);
        assertEquals(2026, zdt.getYear());
        assertEquals(3, zdt.getMonthValue());
        assertEquals(3, zdt.getDayOfMonth());
    }
}
