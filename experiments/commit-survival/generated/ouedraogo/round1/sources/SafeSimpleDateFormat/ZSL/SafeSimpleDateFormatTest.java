package com.cedarsoftware.util;

import com.cedarsoftware.util.SafeSimpleDateFormat;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.text.*;
import java.util.*;
import java.util.concurrent.*;

public class SafeSimpleDateFormatTest {

    @Test
    public void testGetDateFormatCreatesAndCachesWithinSameThread() {
        String fmt = "yyyy-MM-dd";
        SimpleDateFormat sdf1 = SafeSimpleDateFormat.getDateFormat(fmt);
        SimpleDateFormat sdf2 = SafeSimpleDateFormat.getDateFormat(fmt);
        // Same thread -> same instance
        assertSame("Same format string should return the same SimpleDateFormat instance in a thread", sdf1, sdf2);

        // Different format -> different instance
        SimpleDateFormat sdfOther = SafeSimpleDateFormat.getDateFormat("dd/MM/yyyy");
        assertNotSame("Different format strings should produce different SimpleDateFormat instances", sdf1, sdfOther);
    }

    @Test
    public void testThreadLocalCachingIsPerThread() throws Exception {
        final String fmt = "yyyy-MM-dd";
        Callable<SimpleDateFormat> task = () -> SafeSimpleDateFormat.getDateFormat(fmt);
        ExecutorService exec = Executors.newFixedThreadPool(2);
        Future<SimpleDateFormat> f1 = exec.submit(task);
        Future<SimpleDateFormat> f2 = exec.submit(task);
        SimpleDateFormat s1 = f1.get();
        SimpleDateFormat s2 = f2.get();
        exec.shutdownNow();

        // Different threads have different map entries, thus different instances
        assertNotSame("Instances from different threads should not be the same (ThreadLocal isolation)", s1, s2);
    }

    @Test
    public void testConstructorInitializesDefaults() {
        String fmt = "yyyy-MM-dd";
        SafeSimpleDateFormat safeFmt = new SafeSimpleDateFormat(fmt);
        // The toString should return the format string
        assertEquals("toString should return the format pattern", fmt, safeFmt.toString());

        // Verify that formatting works with default settings
        Calendar cal = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
        cal.clear();
        cal.set(2023, Calendar.MARCH, 15, 12, 30, 45);
        Date date = cal.getTime();

        String formatted = safeFmt.format(date, new StringBuffer(), new FieldPosition(0)).toString();
        assertEquals("2023-03-15", formatted);
    }

    @Test
    public void testFormatAndParseRoundTrip() throws Exception {
        String fmt = "yyyy/MM/dd HH:mm:ss";
        SafeSimpleDateFormat safeFmt = new SafeSimpleDateFormat(fmt);
        Calendar cal = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
        cal.clear();
        cal.set(2021, Calendar.DECEMBER, 31, 23, 59, 59);
        Date original = cal.getTime();

        String formatted = safeFmt.format(original, new StringBuffer(), new FieldPosition(0)).toString();
        assertEquals("2021/12/31 23:59:59", formatted);

        ParsePosition pos = new ParsePosition(0);
        Date parsed = safeFmt.parse(formatted, pos);
        assertNotNull("Parsed date should not be null", parsed);
        assertEquals("Parsed date must equal original", original, parsed);
        assertEquals("ParsePosition index should be at end of string", formatted.length(), pos.getIndex());
    }

    @Test
    public void testSetTimeZoneAffectsFormatting() {
        String fmt = "yyyy-MM-dd HH:mm:ss Z";
        SafeSimpleDateFormat safeFmt = new SafeSimpleDateFormat(fmt);
        safeFmt.setTimeZone(TimeZone.getTimeZone("GMT+2"));

        Calendar cal = Calendar.getInstance(TimeZone.getTimeZone("GMT"));
        cal.clear();
        cal.set(2022, Calendar.JANUARY, 1, 0, 0, 0);
        Date date = cal.getTime();

        String formatted = safeFmt.format(date, new StringBuffer(), new FieldPosition(0)).toString();
        // 00:00 GMT is 02:00 GMT+2, same instant, offset +0200
        assertThat(formatted, startsWith("2022-01-01 02:00:00"));
        assertThat(formatted, endsWith("+0200"));
    }

    @Test
    public void testSetCalendarChangesInterpretation() {
        String fmt = "yyyy-MM-dd";
        SafeSimpleDateFormat safeFmt = new SafeSimpleDateFormat(fmt);

        // Calendar with a different locale/timezone should not affect the output string for pure date pattern
        Calendar cal = Calendar.getInstance(TimeZone.getTimeZone("America/New_York"));
        cal.clear();
        cal.set(2020, Calendar.FEBRUARY, 29);
        safeFmt.setCalendar(cal);

        Date date = cal.getTime();
        String formatted = safeFmt.format(date, new StringBuffer(), new FieldPosition(0)).toString();
        assertEquals("2020-02-29", formatted);
    }

    @Test
    public void testSetNumberFormatDisablesGrouping() {
        String fmt = "M";
        SafeSimpleDateFormat safeFmt = new SafeSimpleDateFormat(fmt);
        NumberFormat nf = NumberFormat.getNumberInstance();
        nf.setGroupingUsed(true); // enable grouping (though month number won't be grouped)
        safeFmt.setNumberFormat(nf);

        Calendar cal = Calendar.getInstance();
        cal.clear();
        cal.set(2021, Calendar.NOVEMBER, 10);
        Date date = cal.getTime();

        String formatted = safeFmt.format(date, new StringBuffer(), new FieldPosition(0)).toString();
        // Month November = 11, grouping has no effect on a single number, just ensure no exception
        assertEquals("11", formatted);
    }

    @Test
    public void testSetLenientControlsParsingBehavior() {
        String fmt = "yyyy-MM-dd";
        SafeSimpleDateFormat safeFmt = new SafeSimpleDateFormat(fmt);
        safeFmt.setLenient(false);

        // Invalid date: April 31st does not exist
        String invalid = "2021-04-31";
        ParsePosition pos = new ParsePosition(0);
        Date parsed = safeFmt.parse(invalid, pos);
        assertNull("Parsing should fail when lenient is false for an invalid date", parsed);
        assertEquals("Error index should point to the offending character", 8, pos.getErrorIndex());
    }

    @Test
    public void testSetDateFormatSymbolsChangesMonthNames() {
        String fmt = "MMM";
        SafeSimpleDateFormat safeFmt = new SafeSimpleDateFormat(fmt);

        DateFormatSymbols symbols = new DateFormatSymbols(Locale.US);
        // Replace month names with short codes like "X1", "X2", ...
        String[] shortMonths = new String[12];
        for (int i = 0; i < 12; i++) {
            shortMonths[i] = "X" + (i + 1);
        }
        symbols.setShortMonths(shortMonths);
        safeFmt.setDateFormatSymbols(symbols);

        Calendar cal = Calendar.getInstance();
        cal.clear();
        cal.set(2022, Calendar.MAY, 1); // May -> index 4
        String formatted = safeFmt.format(cal.getTime(), new StringBuffer(), new FieldPosition(0)).toString();
        assertEquals("X5", formatted);
    }

    @Test
    public void testSet2DigitYearStartAffectsTwoDigitYearParsing() {
        String fmt = "yy-MM-dd";
        SafeSimpleDateFormat safeFmt = new SafeSimpleDateFormat(fmt);

        // Set start to 1950-01-01 so that "49" maps to 2049 and "50" maps to 1950
        Calendar startCal = Calendar.getInstance();
        startCal.clear();
        startCal.set(1950, Calendar.JANUARY, 1);
        safeFmt.set2DigitYearStart(startCal.getTime());

        // Parse "49-12-31" -> should be 2049-12-31
        Date date49 = safeFmt.parse("49-12-31", new ParsePosition(0));
        Calendar cal49 = Calendar.getInstance();
        cal49.setTime(date49);
        assertEquals(2049, cal49.get(Calendar.YEAR));

        // Parse "50-01-01" -> should be 1950-01-01
        Date date50 = safeFmt.parse("50-01-01", new ParsePosition(0));
        Calendar cal50 = Calendar.getInstance();
        cal50.setTime(date50);
        assertEquals(1950, cal50.get(Calendar.YEAR));
    }

    @Test
    public void testEqualsAndHashCodeDelegateToUnderlyingSimpleDateFormat() {
        String fmt = "yyyyMMdd";
        SafeSimpleDateFormat safeFmt = new SafeSimpleDateFormat(fmt);
        SimpleDateFormat plain = new SimpleDateFormat(fmt);

        // Equality should work when comparing to the underlying SimpleDateFormat
        assertTrue("SafeSimpleDateFormat should be equal to a SimpleDateFormat with same pattern", safeFmt.equals(plain));
        assertEquals("Hash codes should be equal", plain.hashCode(), safeFmt.hashCode());

        // Different pattern should not be equal
        SimpleDateFormat other = new SimpleDateFormat("ddMMyyyy");
        assertFalse("SafeSimpleDateFormat should not be equal to a SimpleDateFormat with different pattern", safeFmt.equals(other));
    }
}
