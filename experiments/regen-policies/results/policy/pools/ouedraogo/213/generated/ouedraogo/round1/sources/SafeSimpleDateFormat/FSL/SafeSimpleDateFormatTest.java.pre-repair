package com.cedarsoftware.util;

import com.cedarsoftware.util.SafeSimpleDateFormat;
import org.junit.Test;

import java.text.DateFormat;
import java.text.DateFormatSymbols;
import java.text.FieldPosition;
import java.text.NumberFormat;
import java.text.ParsePosition;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Map;
import java.util.TimeZone;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.atomic.AtomicReference;

import static org.junit.Assert.*;

public class SafeSimpleDateFormatTest {

    // ----------------------------------------------------------------------
    // Helper methods
    // ----------------------------------------------------------------------
    private Date makeDate(int year, int monthZeroBased, int day, int hour, int minute, int second) {
        Calendar cal = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
        cal.clear();
        cal.set(year, monthZeroBased, day, hour, minute, second);
        return cal.getTime();
    }

    // ----------------------------------------------------------------------
    // Tests for the static cache (ThreadLocal) behavior
    // ----------------------------------------------------------------------
    @Test
    public void testGetDateFormatCachingSameThread() {
        SimpleDateFormat f1 = SafeSimpleDateFormat.getDateFormat("yyyy-MM-dd");
        SimpleDateFormat f2 = SafeSimpleDateFormat.getDateFormat("yyyy-MM-dd");
        assertSame("Same thread should receive the same SimpleDateFormat instance", f1, f2);
    }

    @Test
    public void testGetDateFormatCachingDifferentThreads() throws Exception {
        final AtomicReference<SimpleDateFormat> thread1Formatter = new AtomicReference<>();
        final AtomicReference<SimpleDateFormat> thread2Formatter = new AtomicReference<>();
        final CountDownLatch latch = new CountDownLatch(2);

        Runnable r1 = () -> {
            thread1Formatter.set(SafeSimpleDateFormat.getDateFormat("yyyy/MM/dd"));
            latch.countDown();
        };
        Runnable r2 = () -> {
            thread2Formatter.set(SafeSimpleDateFormat.getDateFormat("yyyy/MM/dd"));
            latch.countDown();
        };

        Thread t1 = new Thread(r1);
        Thread t2 = new Thread(r2);
        t1.start();
        t2.start();
        latch.await();

        assertNotNull(thread1Formatter.get());
        assertNotNull(thread2Formatter.get());
        assertNotSame("Different threads must have different SimpleDateFormat instances",
                thread1Formatter.get(), thread2Formatter.get());
    }

    // ----------------------------------------------------------------------
    // Basic format / parse round‑trip
    // ----------------------------------------------------------------------
    @Test
    public void testFormatAndParseRoundTrip() {
        String pattern = "yyyy-MM-dd HH:mm:ss";
        SafeSimpleDateFormat sdf = new SafeSimpleDateFormat(pattern);
        Date now = new Date();

        StringBuffer sb = new StringBuffer();
        sdf.format(now, sb, new FieldPosition(0));
        String formatted = sb.toString();

        // Verify that the formatted string matches a plain SimpleDateFormat
        SimpleDateFormat plain = new SimpleDateFormat(pattern);
        assertEquals("Formatted output must match SimpleDateFormat", plain.format(now), formatted);

        // Parse back
        ParsePosition pos = new ParsePosition(0);
        Date parsed = sdf.parse(formatted, pos);
        assertNotNull("Parse should succeed", parsed);
        assertEquals("Parsed date must be equal to original (to the second)", now.getTime() / 1000, parsed.getTime() / 1000);
        assertEquals("ParsePosition index must be at end of string", formatted.length(), pos.getIndex());
    }

    // ----------------------------------------------------------------------
    // TimeZone handling
    // ----------------------------------------------------------------------
    @Test
    public void testSetTimeZoneChangesOutput() {
        String pattern = "yyyy-MM-dd HH:mm:ss Z";
        SafeSimpleDateFormat sdf = new SafeSimpleDateFormat(pattern);
        Date sample = makeDate(2022, Calendar.JANUARY, 15, 12, 0, 0); // 2022‑01‑15 12:00:00 UTC

        // Default (UTC) formatting
        String utc = sdf.format(sample, new StringBuffer(), new FieldPosition(0)).toString();
        assertTrue("UTC string must contain +0000", utc.endsWith(" +0000"));

        // Change timezone to America/New_York (UTC‑5 in winter)
        sdf.setTimeZone(TimeZone.getTimeZone("America/New_York"));
        String ny = sdf.format(sample, new StringBuffer(), new FieldPosition(0)).toString();
        assertTrue("New York string must contain -0500", ny.endsWith(" -0500"));
        assertNotEquals("Timezone change must affect formatted output", utc, ny);
    }

    // ----------------------------------------------------------------------
    // Leniency handling
    // ----------------------------------------------------------------------
    @Test
    public void testSetLenientStrictParsing() {
        String pattern = "yyyy-MM-dd";
        SafeSimpleDateFormat sdf = new SafeSimpleDateFormat(pattern);
        sdf.setLenient(false); // strict mode

        ParsePosition pos = new ParsePosition(0);
        // February 30th is invalid
        Date result = sdf.parse("2020-02-30", pos);
        assertNull("Strict parsing must reject invalid date", result);
        assertEquals("ParsePosition index must not advance on failure", 0, pos.getIndex());
    }

    // ----------------------------------------------------------------------
    // DateFormatSymbols handling
    // ----------------------------------------------------------------------
    @Test
    public void testSetDateFormatSymbolsCustomMonths() {
        String pattern = "MMM dd, yyyy";
        SafeSimpleDateFormat sdf = new SafeSimpleDateFormat(pattern);

        // Create custom symbols where March is represented as "M3"
        DateFormatSymbols symbols = new DateFormatSymbols();
        String[] months = symbols.getMonths();
        months[2] = "M3"; // March is index 2 (zero‑based)
        symbols.setMonths(months);
        sdf.setDateFormatSymbols(symbols);

        Date marchFirst = makeDate(2021, Calendar.MARCH, 1, 0, 0, 0);
        String formatted = sdf.format(marchFirst, new StringBuffer(), new FieldPosition(0)).toString();
        assertTrue("Custom month name must appear in formatted output", formatted.startsWith("M3"));
    }

    // ----------------------------------------------------------------------
    // 2‑digit year start handling
    // ----------------------------------------------------------------------
    @Test
    public void testSet2DigitYearStartAffectsParsing() {
        String pattern = "MM/dd/yy";
        SafeSimpleDateFormat sdf = new SafeSimpleDateFormat(pattern);

        // Define the start of the 100‑year window as 2000‑01‑01
        Calendar startCal = Calendar.getInstance();
        startCal.clear();
        startCal.set(2000, Calendar.JANUARY, 1);
        sdf.set2DigitYearStart(startCal.getTime());

        // Parse "01/01/99" – with start 2000 this should become 2099
        ParsePosition pos = new ParsePosition(0);
        Date parsed = sdf.parse("01/01/99", pos);
        Calendar resultCal = Calendar.getInstance();
        resultCal.setTime(parsed);
        assertEquals("Year should be 2099 when start is 2000", 2099, resultCal.get(Calendar.YEAR));
    }

    // ----------------------------------------------------------------------
    // toString, equals, hashCode delegation
    // ----------------------------------------------------------------------
    @Test
    public void testToStringReturnsPattern() {
        String pattern = "dd/MM/yyyy";
        SafeSimpleDateFormat sdf = new SafeSimpleDateFormat(pattern);
        assertEquals("toString must return the original pattern", pattern, sdf.toString());
    }

    @Test
    public void testEqualsAndHashCodeDelegateToUnderlyingFormatter() {
        String pattern = "yyyyMMdd";
        SafeSimpleDateFormat sdf1 = new SafeSimpleDateFormat(pattern);
        SafeSimpleDateFormat sdf2 = new SafeSimpleDateFormat(pattern);
        SimpleDateFormat plain = new SimpleDateFormat(pattern);

        // Equality with another SafeSimpleDateFormat having the same pattern
        assertTrue("Two SafeSimpleDateFormat instances with same pattern should be equal", sdf1.equals(sdf2));
        assertEquals("Hash codes must be equal for equal objects", sdf1.hashCode(), sdf2.hashCode());

        // Equality with a plain SimpleDateFormat (delegated equals)
        assertTrue("SafeSimpleDateFormat should be equal to SimpleDateFormat with same pattern", sdf1.equals(plain));
        assertTrue("SimpleDateFormat should be equal to SafeSimpleDateFormat with same pattern", plain.equals(sdf1));
    }

    // ----------------------------------------------------------------------
    // Calendar handling – ensure setCalendar affects formatting
    // ----------------------------------------------------------------------
    @Test
    public void testSetCalendarChangesTimeZoneEffect() {
        String pattern = "yyyy-MM-dd HH:mm:ss Z";
        SafeSimpleDateFormat sdf = new SafeSimpleDateFormat(pattern);
        Date utcDate = makeDate(2022, Calendar.MARCH, 10, 15, 0, 0); // 15:00 UTC

        // Default formatting (UTC)
        String utc = sdf.format(utcDate, new StringBuffer(), new FieldPosition(0)).toString();
        assertTrue(utc.endsWith(" +0000"));

        // Create a calendar with a different timezone (Asia/Tokyo, UTC+9)
        Calendar tokyoCal = Calendar.getInstance(TimeZone.getTimeZone("Asia/Tokyo"));
        tokyoCal.setTime(utcDate);
        sdf.setCalendar(tokyoCal);

        String tokyo = sdf.format(utcDate, new StringBuffer(), new FieldPosition(0)).toString();
        assertTrue("Formatting after setCalendar must reflect new timezone", tokyo.endsWith(" +0900"));
        assertNotEquals("Timezone offset must have changed", utc, tokyo);
    }

    // ----------------------------------------------------------------------
    // NumberFormat handling – verify grouping is disabled
    // ----------------------------------------------------------------------
    @Test
    public void testNumberFormatGroupingDisabled() {
        String pattern = "yyyy-MM-dd";
        SafeSimpleDateFormat sdf = new SafeSimpleDateFormat(pattern);
        NumberFormat nf = NumberFormat.getNumberInstance();
        nf.setGroupingUsed(true);
        sdf.setNumberFormat(nf);

        // The underlying SimpleDateFormat should now have grouping disabled (as per constructor)
        // We cannot directly inspect the flag, but we can verify that formatting a date is unaffected.
        Date date = makeDate(2023, Calendar.APRIL, 5, 0, 0, 0);
        String formatted = sdf.format(date, new StringBuffer(), new FieldPosition(0)).toString();
        assertEquals("2023-04-05", formatted);
    }
}
