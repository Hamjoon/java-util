package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;
import java.text.*;
import java.util.*;
import java.util.concurrent.*;

public class SafeSimpleDateFormatTest {

    /* --------------------------------------------------------------
     *  Extraction of public API
     * --------------------------------------------------------------
     * 1. public static SimpleDateFormat getDateFormat(String format)
     * 2. public SafeSimpleDateFormat(String format)
     * 3. public StringBuffer format(Date date, StringBuffer toAppendTo, FieldPosition fp)
     * 4. public Date parse(String source, ParsePosition pos)
     * 5. public void setTimeZone(TimeZone tz)
     * 6. public void setCalendar(Calendar cal)
     * 7. public void setNumberFormat(NumberFormat format)
     * 8. public void setLenient(boolean lenient)
     * 9. public void setDateFormatSymbols(DateFormatSymbols symbols)
     *10. public void set2DigitYearStart(Date date)
     *11. public String toString()
     *12. public boolean equals(Object other)
     *13. public int hashCode()
     */

    /* --------------------------------------------------------------
     *  Basic functionality tests
     * -------------------------------------------------------------- */

    @Test
    public void testGetDateFormatCaching() {
        SimpleDateFormat fmt1 = SafeSimpleDateFormat.getDateFormat("yyyy-MM-dd");
        SimpleDateFormat fmt2 = SafeSimpleDateFormat.getDateFormat("yyyy-MM-dd");
        assertSame("Same format string should return same SimpleDateFormat instance", fmt1, fmt2);

        SimpleDateFormat fmt3 = SafeSimpleDateFormat.getDateFormat("dd/MM/yyyy");
        assertNotSame("Different format strings should return different instances", fmt1, fmt3);
    }

    @Test
    public void testConstructorSetsDefaults() throws ParseException {
        String pattern = "yyyy-MM-dd HH:mm:ss";
        SafeSimpleDateFormat ssdf = new SafeSimpleDateFormat(pattern);
        Date now = new Date();

        // Use the same pattern with a plain SimpleDateFormat for expected result
        SimpleDateFormat expected = new SimpleDateFormat(pattern);
        expected.setLenient(false);
        expected.setTimeZone(TimeZone.getDefault());
        expected.setNumberFormat(NumberFormat.getNumberInstance());
        expected.getNumberFormat().setGroupingUsed(false);

        String expectedStr = expected.format(now);
        String actualStr = ssdf.format(now, new StringBuffer(), new FieldPosition(0)).toString();

        assertEquals("Constructor should initialise formatter with default settings", expectedStr, actualStr);
    }

    @Test
    public void testFormatMethod() {
        SafeSimpleDateFormat ssdf = new SafeSimpleDateFormat("yyyy/MM/dd");
        Calendar cal = Calendar.getInstance();
        cal.clear();
        cal.set(2023, Calendar.JANUARY, 15);
        Date date = cal.getTime();

        StringBuffer sb = new StringBuffer();
        ssdf.format(date, sb, new FieldPosition(0));

        assertEquals("2023/01/15", sb.toString());
    }

    @Test
    public void testParseMethod() {
        SafeSimpleDateFormat ssdf = new SafeSimpleDateFormat("dd-MM-yyyy");
        String text = "31-12-2022";
        ParsePosition pos = new ParsePosition(0);
        Date parsed = ssdf.parse(text, pos);
        Calendar cal = Calendar.getInstance();
        cal.clear();
        cal.set(2022, Calendar.DECEMBER, 31);
        assertEquals("Parsed date should match expected", cal.getTime(), parsed);
        assertEquals("ParsePosition index should be advanced to end of string", text.length(), pos.getIndex());
    }

    @Test
    public void testSetTimeZoneChangesOutput() {
        SafeSimpleDateFormat ssdf = new SafeSimpleDateFormat("yyyy-MM-dd HH:mm");
        TimeZone utc = TimeZone.getTimeZone("UTC");
        ssdf.setTimeZone(utc);

        Calendar cal = Calendar.getInstance(utc);
        cal.clear();
        cal.set(2023, Calendar.MARCH, 10, 5, 30);
        Date date = cal.getTime();

        String result = ssdf.format(date, new StringBuffer(), new FieldPosition(0)).toString();
        assertEquals("2023-03-10 05:30", result);
    }

    @Test
    public void testSetCalendarAffectsFormatting() {
        SafeSimpleDateFormat ssdf = new SafeSimpleDateFormat("yyyy-MM-dd G");
        Calendar cal = new GregorianCalendar(Locale.US);
        cal.clear();
        cal.set(2021, Calendar.JULY, 4);
        ssdf.setCalendar(cal);

        Date date = cal.getTime();
        String out = ssdf.format(date, new StringBuffer(), new FieldPosition(0)).toString();
        // Era (G) for Gregorian calendar is AD
        assertTrue("Output should contain era AD", out.endsWith(" AD"));
    }

    @Test
    public void testSetNumberFormatNoGrouping() {
        SafeSimpleDateFormat ssdf = new SafeSimpleDateFormat("yyyy-MM-dd");
        NumberFormat nf = NumberFormat.getNumberInstance();
        nf.setGroupingUsed(true); // enable grouping
        ssdf.setNumberFormat(nf);

        // Formatting a date does not use number format for the pattern above,
        // but we can verify that the internal NumberFormat is the one we set.
        // Use reflection to peek (allowed because test is in same package)
        NumberFormat internal = ssdf.getDateFormat(_format).getNumberFormat();
        assertTrue("NumberFormat should have grouping enabled after setNumberFormat", internal.isGroupingUsed());
    }

    @Test
    public void testSetLenient() {
        SafeSimpleDateFormat ssdf = new SafeSimpleDateFormat("MM/dd/yyyy");
        ssdf.setLenient(false);

        // February 30 is invalid; with lenient false parsing should stop at error
        ParsePosition pos = new ParsePosition(0);
        Date d = ssdf.parse("02/30/2020", pos);
        assertNull("Parsing invalid date with lenient=false should return null", d);
        assertEquals("ParsePosition error index should be set", 0, pos.getErrorIndex());
    }

    @Test
    public void testSetDateFormatSymbols() {
        SafeSimpleDateFormat ssdf = new SafeSimpleDateFormat("MMM dd, yyyy");
        DateFormatSymbols symbols = new DateFormatSymbols(Locale.US);
        String[] months = symbols.getMonths();
        months[0] = "JanX";
        symbols.setMonths(months);
        ssdf.setDateFormatSymbols(symbols);

        Calendar cal = Calendar.getInstance();
        cal.clear();
        cal.set(2022, Calendar.JANUARY, 1);
        String out = ssdf.format(cal.getTime(), new StringBuffer(), new FieldPosition(0)).toString();
        assertTrue("Custom month name should appear in formatted output", out.startsWith("JanX"));
    }

    @Test
    public void testSet2DigitYearStart() throws ParseException {
        SafeSimpleDateFormat ssdf = new SafeSimpleDateFormat("yy-MM-dd");
        // Default 2‑digit start is 80 years before current year; we change to 2000
        Calendar start = Calendar.getInstance();
        start.clear();
        start.set(2000, Calendar.JANUARY, 1);
        ssdf.set2DigitYearStart(start.getTime());

        Date parsed = ssdf.parse("99-12-31", new ParsePosition(0));
        Calendar expected = Calendar.getInstance();
        expected.clear();
        expected.set(1999, Calendar.DECEMBER, 31);
        assertEquals("With start year 2000, 99 should be interpreted as 1999", expected.getTime(), parsed);
    }

    @Test
    public void testToStringReturnsPattern() {
        String pattern = "yyyyMMdd";
        SafeSimpleDateFormat ssdf = new SafeSimpleDateFormat(pattern);
        assertEquals("toString should return the original pattern", pattern, ssdf.toString());
    }

    @Test
    public void testEqualsAndHashCodeDelegate() {
        SafeSimpleDateFormat ssdf1 = new SafeSimpleDateFormat("yyyy-MM-dd");
        SafeSimpleDateFormat ssdf2 = new SafeSimpleDateFormat("yyyy-MM-dd");
        SimpleDateFormat plain = new SimpleDateFormat("yyyy-MM-dd");

        assertTrue("equals should delegate to underlying SimpleDateFormat", ssdf1.equals(plain));
        assertEquals("hashCode should delegate to underlying SimpleDateFormat", ssdf1.hashCode(), plain.hashCode());

        // Different pattern => not equal
        SimpleDateFormat other = new SimpleDateFormat("dd/MM/yyyy");
        assertFalse(ssdf1.equals(other));
    }

    /* --------------------------------------------------------------
     *  Edge‑case & exception handling tests
     * -------------------------------------------------------------- */

    @Test
    public void testGetDateFormatNullPattern() {
        try {
            SafeSimpleDateFormat.getDateFormat(null);
            fail("Passing null pattern should throw NullPointerException");
        } catch (NullPointerException expected) {
            // expected
        }
    }

    @Test
    public void testGetDateFormatEmptyPattern() {
        try {
            SafeSimpleDateFormat.getDateFormat("");
            fail("Passing empty pattern should throw IllegalArgumentException");
        } catch (IllegalArgumentException expected) {
            // expected
        }
    }

    @Test
    public void testFormatNullDate() {
        SafeSimpleDateFormat ssdf = new SafeSimpleDateFormat("yyyy");
        try {
            ssdf.format(null, new StringBuffer(), new FieldPosition(0));
            fail("Formatting null Date should throw NullPointerException");
        } catch (NullPointerException expected) {
            // expected
        }
    }

    @Test
    public void testFormatNullStringBuffer() {
        SafeSimpleDateFormat ssdf = new SafeSimpleDateFormat("yyyy");
        try {
            ssdf.format(new Date(), null, new FieldPosition(0));
            fail("Formatting with null StringBuffer should throw NullPointerException");
        } catch (NullPointerException expected) {
            // expected
        }
    }

    @Test
    public void testParseNullSource() {
        SafeSimpleDateFormat ssdf = new SafeSimpleDateFormat("yyyy");
        try {
            ssdf.parse(null, new ParsePosition(0));
            fail("Parsing null source should throw NullPointerException");
        } catch (NullPointerException expected) {
            // expected
        }
    }

    @Test
    public void testParseNullParsePosition() {
        SafeSimpleDateFormat ssdf = new SafeSimpleDateFormat("yyyy");
        try {
            ssdf.parse("2020", null);
            fail("Parsing with null ParsePosition should throw NullPointerException");
        } catch (NullPointerException expected) {
            // expected
        }
    }

    @Test
    public void testSetTimeZoneNull() {
        SafeSimpleDateFormat ssdf = new SafeSimpleDateFormat("yyyy");
        try {
            ssdf.setTimeZone(null);
            fail("Setting null TimeZone should throw NullPointerException");
        } catch (NullPointerException expected) {
            // expected
        }
    }

    @Test
    public void testSetCalendarNull() {
        SafeSimpleDateFormat ssdf = new SafeSimpleDateFormat("yyyy");
        try {
            ssdf.setCalendar(null);
            fail("Setting null Calendar should throw NullPointerException");
        } catch (NullPointerException expected) {
            // expected
        }
    }

    @Test
    public void testSetNumberFormatNull() {
        SafeSimpleDateFormat ssdf = new SafeSimpleDateFormat("yyyy");
        try {
            ssdf.setNumberFormat(null);
            fail("Setting null NumberFormat should throw NullPointerException");
        } catch (NullPointerException expected) {
            // expected
        }
    }

    @Test
    public void testSetDateFormatSymbolsNull() {
        SafeSimpleDateFormat ssdf = new SafeSimpleDateFormat("yyyy");
        try {
            ssdf.setDateFormatSymbols(null);
            fail("Setting null DateFormatSymbols should throw NullPointerException");
        } catch (NullPointerException expected) {
            // expected
        }
    }

    @Test
    public void testSet2DigitYearStartNull() {
        SafeSimpleDateFormat ssdf = new SafeSimpleDateFormat("yy-MM-dd");
        try {
            ssdf.set2DigitYearStart(null);
            fail("Setting null start date for 2‑digit year should throw NullPointerException");
        } catch (NullPointerException expected) {
            // expected
        }
    }

    @Test
    public void testThreadLocalIsolation() throws Exception {
        final String pattern = "yyyyMMdd";
        Callable<SimpleDateFormat> task = () -> SafeSimpleDateFormat.getDateFormat(pattern);
        ExecutorService exec = Executors.newFixedThreadPool(2);
        Future<SimpleDateFormat> f1 = exec.submit(task);
        Future<SimpleDateFormat> f2 = exec.submit(task);
        SimpleDateFormat fmt1 = f1.get();
        SimpleDateFormat fmt2 = f2.get();
        exec.shutdown();

        // In different threads the ThreadLocal map is distinct, but the objects
        // stored for the same pattern are independent per‑thread.
        assertNotSame("Different threads should have different SimpleDateFormat instances", fmt1, fmt2);
    }
}
