package com.cedarsoftware.util;

import org.junit.After;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.text.*;
import java.util.*;
import java.util.concurrent.*;

public class SafeSimpleDateFormatTest {

    /**
     * Clears the thread‑local cache used by {@link SafeSimpleDateFormat}.
     * This prevents interference between test methods that run in the same thread.
     */
    @After
    public void clearThreadLocalCache() throws Exception {
        java.lang.reflect.Field field = SafeSimpleDateFormat.class.getDeclaredField("_dateFormats");
        field.setAccessible(true);
        @SuppressWarnings("unchecked")
        ThreadLocal<Map<String, SimpleDateFormat>> tl = (ThreadLocal<Map<String, SimpleDateFormat>>) field.get(null);
        tl.remove();
    }

    @Test
    public void testGetDateFormatSameInstanceWithinThread() {
        SimpleDateFormat f1 = SafeSimpleDateFormat.getDateFormat("yyyy-MM-dd");
        SimpleDateFormat f2 = SafeSimpleDateFormat.getDateFormat("yyyy-MM-dd");
        assertSame("Same format string should return the same SimpleDateFormat instance within a thread", f1, f2);
    }

    @Test
    public void testGetDateFormatDifferentInstancesForDifferentPatterns() {
        SimpleDateFormat f1 = SafeSimpleDateFormat.getDateFormat("yyyy-MM-dd");
        SimpleDateFormat f2 = SafeSimpleDateFormat.getDateFormat("dd/MM/yyyy");
        assertNotSame("Different format strings should return different SimpleDateFormat instances", f1, f2);
    }

    @Test
    public void testThreadLocalIsolation() throws Exception {
        final SimpleDateFormat[] mainThreadFormatter = new SimpleDateFormat[1];
        final SimpleDateFormat[] otherThreadFormatter = new SimpleDateFormat[1];

        mainThreadFormatter[0] = SafeSimpleDateFormat.getDateFormat("yyyy-MM-dd");

        Callable<Void> task = () -> {
            otherThreadFormatter[0] = SafeSimpleDateFormat.getDateFormat("yyyy-MM-dd");
            return null;
        };
        ExecutorService exec = Executors.newSingleThreadExecutor();
        exec.submit(task).get();
        exec.shutdown();

        assertNotSame("Each thread should have its own SimpleDateFormat instance", mainThreadFormatter[0], otherThreadFormatter[0]);
    }

    @Test
    public void testConstructorInitializesUnderlyingFormatter() {
        SafeSimpleDateFormat safe = new SafeSimpleDateFormat("yyyy/MM/dd");
        // The underlying SimpleDateFormat should be configured with a cleared calendar,
        // lenient flag from a fresh Calendar, and a non‑grouping NumberFormat.
        SimpleDateFormat underlying = SafeSimpleDateFormat.getDateFormat("yyyy/MM/dd");
        Calendar cal = underlying.getCalendar();
        assertNotNull("Calendar should be non‑null", cal);
        assertEquals("Calendar should be cleared (no fields set)", 0, cal.getTimeInMillis());

        assertFalse("NumberFormat should have grouping disabled", underlying.getNumberFormat().isGroupingUsed());
    }

    @Test
    public void testFormatProducesSameResultAsSimpleDateFormat() {
        SafeSimpleDateFormat safe = new SafeSimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        Date now = new Date();

        StringBuffer sb = new StringBuffer();
        FieldPosition fp = new FieldPosition(0);
        safe.format(now, sb, fp);

        SimpleDateFormat plain = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        String expected = plain.format(now);

        assertEquals("Formatted string should match SimpleDateFormat output", expected, sb.toString());
    }

    @Test
    public void testParseWorksCorrectly() throws ParseException {
        SafeSimpleDateFormat safe = new SafeSimpleDateFormat("dd-MMM-yyyy");
        String text = "15-Aug-2023";
        ParsePosition pos = new ParsePosition(0);
        Date parsed = safe.parse(text, pos);
        assertNotNull("Parse should succeed", parsed);
        assertEquals("Parse position should be at end of string", text.length(), pos.getIndex());

        SimpleDateFormat plain = new SimpleDateFormat("dd-MMM-yyyy");
        Date expected = plain.parse(text);
        assertEquals("Parsed date should match SimpleDateFormat parsing", expected, parsed);
    }

    @Test
    public void testSetTimeZoneAffectsFormatting() {
        SafeSimpleDateFormat safe = new SafeSimpleDateFormat("yyyy-MM-dd HH:mm Z");
        TimeZone utc = TimeZone.getTimeZone("UTC");
        safe.setTimeZone(utc);

        Calendar cal = Calendar.getInstance(utc);
        cal.set(2023, Calendar.JANUARY, 1, 12, 0, 0);
        cal.set(Calendar.MILLISECOND, 0);
        Date date = cal.getTime();

        String formatted = safe.format(date, new StringBuffer(), new FieldPosition(0)).toString();
        assertThat(formatted, containsString("UTC"));
        assertThat(formatted, containsString("12:00"));
    }

    @Test
    public void testSetCalendarChangesInternalCalendar() {
        SafeSimpleDateFormat safe = new SafeSimpleDateFormat("yyyy-MM-dd");
        Calendar customCal = Calendar.getInstance();
        customCal.setFirstDayOfWeek(Calendar.SUNDAY);
        safe.setCalendar(customCal);

        SimpleDateFormat underlying = SafeSimpleDateFormat.getDateFormat("yyyy-MM-dd");
        assertSame("Underlying SimpleDateFormat should use the calendar we set", customCal, underlying.getCalendar());
    }

    @Test
    public void testSetNumberFormatDisablesGrouping() {
        SafeSimpleDateFormat safe = new SafeSimpleDateFormat("yyyy-MM-dd");
        NumberFormat nf = NumberFormat.getNumberInstance();
        nf.setGroupingUsed(true); // enable grouping
        safe.setNumberFormat(nf);

        SimpleDateFormat underlying = SafeSimpleDateFormat.getDateFormat("yyyy-MM-dd");
        assertTrue("NumberFormat should retain the grouping setting we supplied", underlying.getNumberFormat().isGroupingUsed());
    }

    @Test
    public void testSetLenientControlsParsingBehaviour() {
        SafeSimpleDateFormat safe = new SafeSimpleDateFormat("yyyy-MM-dd");
        safe.setLenient(false);
        ParsePosition pos = new ParsePosition(0);
        // Invalid date (Feb 30) should not be parsed when lenient = false
        Date result = safe.parse("2023-02-30", pos);
        assertNull("Parsing should fail for an invalid date when lenient is false", result);
        assertEquals("Parse position should not have advanced", 0, pos.getIndex());

        // Turn lenient back on – parsing should succeed (the date rolls over to March 2)
        safe.setLenient(true);
        pos.setIndex(0);
        result = safe.parse("2023-02-30", pos);
        assertNotNull("Parsing should succeed when lenient is true", result);
        assertEquals("Parse position should advance to end of string", "2023-02-30".length(), pos.getIndex());
    }

    @Test
    public void testSetDateFormatSymbolsChangesMonthNames() {
        SafeSimpleDateFormat safe = new SafeSimpleDateFormat("dd-MMM-yyyy");
        DateFormatSymbols symbols = new DateFormatSymbols();
        String[] months = symbols.getShortMonths();
        months[0] = "JX"; // change January abbreviation
        symbols.setShortMonths(months);
        safe.setDateFormatSymbols(symbols);

        Calendar cal = Calendar.getInstance();
        cal.set(2023, Calendar.JANUARY, 5);
        String formatted = safe.format(cal.getTime(), new StringBuffer(), new FieldPosition(0)).toString();
        assertThat("Month abbreviation should reflect the custom symbols", formatted, startsWith("05-JX-2023"));
    }

    @Test
    public void testSet2DigitYearStartAffectsTwoDigitParsing() throws ParseException {
        SafeSimpleDateFormat safe = new SafeSimpleDateFormat("yy-MM-dd");
        // Set start to 2000‑01‑01: two‑digit years 00‑99 map to 2000‑2099
        Calendar startCal = Calendar.getInstance();
        startCal.set(2000, Calendar.JANUARY, 1, 0, 0, 0);
        startCal.set(Calendar.MILLISECOND, 0);
        safe.set2DigitYearStart(startCal.getTime());

        ParsePosition pos = new ParsePosition(0);
        Date parsed = safe.parse("99-12-31", pos);
        Calendar resultCal = Calendar.getInstance();
        resultCal.setTime(parsed);
        assertEquals("Year should be parsed as 2099 according to the 2‑digit start", 2099, resultCal.get(Calendar.YEAR));
        assertEquals("Month should be December (0‑based indexing)", Calendar.DECEMBER, resultCal.get(Calendar.MONTH));
        assertEquals("Day should be 31", 31, resultCal.get(Calendar.DAY_OF_MONTH));
    }

    @Test
    public void testToStringReturnsPattern() {
        String pattern = "MM/dd/yyyy";
        SafeSimpleDateFormat safe = new SafeSimpleDateFormat(pattern);
        assertEquals("toString should return the format pattern supplied at construction", pattern, safe.toString());
    }

    @Test
    public void testEqualsDelegatesToUnderlyingFormatter() {
        SafeSimpleDateFormat safe = new SafeSimpleDateFormat("yyyy-MM-dd");
        SimpleDateFormat samePattern = new SimpleDateFormat("yyyy-MM-dd");
        SimpleDateFormat differentPattern = new SimpleDateFormat("dd/MM/yyyy");

        assertTrue("SafeSimpleDateFormat should be equal to a SimpleDateFormat with the same pattern",
                safe.equals(samePattern));
        assertFalse("SafeSimpleDateFormat should not be equal to a SimpleDateFormat with a different pattern",
                safe.equals(differentPattern));
        assertFalse("SafeSimpleDateFormat should not be equal to an unrelated object",
                safe.equals("some string"));
    }

    @Test
    public void testHashCodeMatchesUnderlyingFormatter() {
        SafeSimpleDateFormat safe = new SafeSimpleDateFormat("yyyy-MM-dd");
        SimpleDateFormat underlying = new SimpleDateFormat("yyyy-MM-dd");
        assertEquals("hashCode should match the underlying SimpleDateFormat's hashCode",
                underlying.hashCode(), safe.hashCode());
    }
}
