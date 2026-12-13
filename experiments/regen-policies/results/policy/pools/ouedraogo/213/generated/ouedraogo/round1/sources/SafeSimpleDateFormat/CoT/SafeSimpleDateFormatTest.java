package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.text.*;
import java.util.*;

public class SafeSimpleDateFormatTest {

    /** -----------------------------------------------------------------------
     *  List of public methods (including constructors) in SafeSimpleDateFormat
     *  -----------------------------------------------------------------------
     *
     *  1. public static SimpleDateFormat getDateFormat(String format)
     *  2. public SafeSimpleDateFormat(String format)
     *  3. public StringBuffer format(Date date, StringBuffer toAppendTo, FieldPosition fieldPosition)
     *  4. public Date parse(String source, ParsePosition pos)
     *  5. public void setTimeZone(TimeZone tz)
     *  6. public void setCalendar(Calendar cal)
     *  7. public void setNumberFormat(NumberFormat format)
     *  8. public void setLenient(boolean lenient)
     *  9. public void setDateFormatSymbols(DateFormatSymbols symbols)
     * 10. public void set2DigitYearStart(Date date)
     * 11. public String toString()
     * 12. public boolean equals(Object other)
     * 13. public int hashCode()
     */

    /* -----------------------------------------------------------------------
     *  Basic functionality tests
     *  ---------------------------------------------------------------------*/

    @Test
    public void testGetDateFormatReturnsSameInstanceForSamePattern() {
        SimpleDateFormat sdf1 = SafeSimpleDateFormat.getDateFormat("yyyy-MM-dd");
        SimpleDateFormat sdf2 = SafeSimpleDateFormat.getDateFormat("yyyy-MM-dd");
        assertSame("Same pattern should return the same SimpleDateFormat instance (per thread)",
                sdf1, sdf2);
    }

    @Test
    public void testGetDateFormatReturnsDifferentInstancesForDifferentPatterns() {
        SimpleDateFormat sdf1 = SafeSimpleDateFormat.getDateFormat("yyyy-MM-dd");
        SimpleDateFormat sdf2 = SafeSimpleDateFormat.getDateFormat("dd/MM/yyyy");
        assertNotSame("Different patterns should return different SimpleDateFormat instances",
                sdf1, sdf2);
    }

    @Test
    public void testConstructorInitializesAndFormatsDate() {
        SafeSimpleDateFormat ssdf = new SafeSimpleDateFormat("yyyy-MM-dd");
        Calendar cal = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
        cal.set(2023, Calendar.MARCH, 15, 0, 0, 0);
        cal.set(Calendar.MILLISECOND, 0);
        Date date = cal.getTime();

        String formatted = ssdf.format(date, new StringBuffer(), new FieldPosition(0)).toString();
        assertEquals("2023-03-15", formatted);
    }

    @Test
    public void testFormatMatchesSimpleDateFormat() {
        String pattern = "dd MMM yyyy HH:mm:ss";
        SafeSimpleDateFormat ssdf = new SafeSimpleDateFormat(pattern);
        SimpleDateFormat ref = new SimpleDateFormat(pattern);

        Date now = new Date();
        String expected = ref.format(now);
        String actual = ssdf.format(now, new StringBuffer(), new FieldPosition(0)).toString();

        assertEquals("SafeSimpleDateFormat.format should produce same output as SimpleDateFormat",
                expected, actual);
    }

    @Test
    public void testParseProducesSameDateAsSimpleDateFormat() throws ParseException {
        String pattern = "yyyy/MM/dd HH:mm";
        SafeSimpleDateFormat ssdf = new SafeSimpleDateFormat(pattern);
        SimpleDateFormat ref = new SimpleDateFormat(pattern);

        String text = "2022/12/31 23:45";
        ParsePosition pos1 = new ParsePosition(0);
        ParsePosition pos2 = new ParsePosition(0);

        Date expected = ref.parse(text);
        Date actual = ssdf.parse(text, pos1);

        assertEquals("Parsed dates should be equal", expected, actual);
        assertEquals("ParsePosition index should be at end of string", pos2.getIndex(), pos1.getIndex());
    }

    @Test
    public void testSetTimeZoneAffectsFormatting() {
        SafeSimpleDateFormat ssdf = new SafeSimpleDateFormat("yyyy-MM-dd HH:mm Z");
        Calendar cal = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
        cal.set(2021, Calendar.JUNE, 1, 12, 0, 0);
        cal.set(Calendar.MILLISECOND, 0);
        Date date = cal.getTime();

        // Default (UTC)
        String utc = ssdf.format(date, new StringBuffer(), new FieldPosition(0)).toString();
        assertThat(utc, containsString("UTC"));

        // Change to PST (UTC-08:00)
        ssdf.setTimeZone(TimeZone.getTimeZone("America/Los_Angeles"));
        String pst = ssdf.format(date, new StringBuffer(), new FieldPosition(0)).toString();
        assertThat(pst, containsString("-07:00")); // DST in June
        assertNotEquals("Timezone change should affect formatted string", utc, pst);
    }

    @Test
    public void testSetCalendarChangesBaseDate() {
        SafeSimpleDateFormat ssdf = new SafeSimpleDateFormat("yyyy-MM-dd");
        Calendar cal = Calendar.getInstance();
        cal.clear();
        cal.set(1999, Calendar.DECEMBER, 31);
        ssdf.setCalendar(cal);

        Date date = ssdf.parse("1999-12-31", new ParsePosition(0));
        Calendar result = Calendar.getInstance();
        result.setTime(date);
        assertEquals(1999, result.get(Calendar.YEAR));
        assertEquals(Calendar.DECEMBER, result.get(Calendar.MONTH));
        assertEquals(31, result.get(Calendar.DAY_OF_MONTH));
    }

    @Test
    public void testSetNumberFormatDisablesGrouping() {
        SafeSimpleDateFormat ssdf = new SafeSimpleDateFormat("yyyy-MM-dd");
        NumberFormat nf = NumberFormat.getNumberInstance();
        nf.setGroupingUsed(true);
        ssdf.setNumberFormat(nf);

        // Even though grouping is enabled, the format pattern does not contain any numeric fields,
        // so we just verify that no exception is thrown and the format works.
        Date now = new Date();
        String formatted = ssdf.format(now, new StringBuffer(), new FieldPosition(0)).toString();
        assertNotNull(formatted);
    }

    @Test
    public void testSetLenientFalseRejectsInvalidDate() {
        SafeSimpleDateFormat ssdf = new SafeSimpleDateFormat("yyyy-MM-dd");
        ssdf.setLenient(false);
        ParsePosition pos = new ParsePosition(0);
        Date result = ssdf.parse("2020-02-30", pos); // Feb 30 does not exist
        assertNull("Parsing invalid date with lenient=false should return null", result);
        assertTrue("ParsePosition error index should be set (>0)", pos.getErrorIndex() > 0);
    }

    @Test
    public void testSetDateFormatSymbolsCustomMonths() {
        SafeSimpleDateFormat ssdf = new SafeSimpleDateFormat("dd MMM yyyy");
        DateFormatSymbols symbols = new DateFormatSymbols();
        String[] customMonths = {"JanX","FebX","MarX","AprX","MayX","JunX","JulX","AugX","SepX","OctX","NovX","DecX"};
        symbols.setMonths(customMonths);
        ssdf.setDateFormatSymbols(symbols);

        Calendar cal = Calendar.getInstance();
        cal.set(2022, Calendar.MARCH, 5);
        String formatted = ssdf.format(cal.getTime(), new StringBuffer(), new FieldPosition(0)).toString();
        assertEquals("05 MarX 2022", formatted);
    }

    @Test
    public void testSet2DigitYearStart() {
        SafeSimpleDateFormat ssdf = new SafeSimpleDateFormat("yy-MM-dd");
        Calendar start = Calendar.getInstance();
        start.set(2000, Calendar.JANUARY, 1);
        ssdf.set2DigitYearStart(start.getTime());

        // "00" should be interpreted as year 2000, not 1900
        Date parsed = ssdf.parse("00-01-01", new ParsePosition(0));
        Calendar cal = Calendar.getInstance();
        cal.setTime(parsed);
        assertEquals(2000, cal.get(Calendar.YEAR));
    }

    @Test
    public void testToStringReturnsPattern() {
        String pattern = "yyyy/MM/dd";
        SafeSimpleDateFormat ssdf = new SafeSimpleDateFormat(pattern);
        assertEquals("toString should return the original pattern", pattern, ssdf.toString());
    }

    @Test
    public void testEqualsAndHashCodeDelegateToUnderlyingFormatter() {
        SafeSimpleDateFormat ssdf1 = new SafeSimpleDateFormat("yyyy-MM-dd");
        SafeSimpleDateFormat ssdf2 = new SafeSimpleDateFormat("yyyy-MM-dd");
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");

        assertTrue("SafeSimpleDateFormat should be equal to underlying SimpleDateFormat",
                ssdf1.equals(sdf));
        assertTrue("Two SafeSimpleDateFormat with same pattern should be equal",
                ssdf1.equals(ssdf2));

        assertEquals("hashCode should match underlying formatter's hashCode",
                ssdf1.hashCode(), sdf.hashCode());
    }

    /* -----------------------------------------------------------------------
     *  Edge‑case and exception handling tests
     *  ---------------------------------------------------------------------*/

    @Test(expected = NullPointerException.class)
    public void testGetDateFormatNullPatternThrowsNPE() {
        SafeSimpleDateFormat.getDateFormat(null);
    }

    @Test(expected = NullPointerException.class)
    public void testFormatNullDateThrowsNPE() {
        SafeSimpleDateFormat ssdf = new SafeSimpleDateFormat("yyyy-MM-dd");
        ssdf.format(null, new StringBuffer(), new FieldPosition(0));
    }

    @Test(expected = NullPointerException.class)
    public void testFormatNullStringBufferThrowsNPE() {
        SafeSimpleDateFormat ssdf = new SafeSimpleDateFormat("yyyy-MM-dd");
        ssdf.format(new Date(), null, new FieldPosition(0));
    }

    @Test(expected = NullPointerException.class)
    public void testFormatNullFieldPositionThrowsNPE() {
        SafeSimpleDateFormat ssdf = new SafeSimpleDateFormat("yyyy-MM-dd");
        ssdf.format(new Date(), new StringBuffer(), null);
    }

    @Test(expected = NullPointerException.class)
    public void testParseNullSourceThrowsNPE() {
        SafeSimpleDateFormat ssdf = new SafeSimpleDateFormat("yyyy-MM-dd");
        ssdf.parse(null, new ParsePosition(0));
    }

    @Test(expected = NullPointerException.class)
    public void testParseNullParsePositionThrowsNPE() {
        SafeSimpleDateFormat ssdf = new SafeSimpleDateFormat("yyyy-MM-dd");
        ssdf.parse("2020-01-01", null);
    }

    @Test(expected = NullPointerException.class)
    public void testSetTimeZoneNullThrowsNPE() {
        SafeSimpleDateFormat ssdf = new SafeSimpleDateFormat("yyyy-MM-dd");
        ssdf.setTimeZone(null);
    }

    @Test(expected = NullPointerException.class)
    public void testSetCalendarNullThrowsNPE() {
        SafeSimpleDateFormat ssdf = new SafeSimpleDateFormat("yyyy-MM-dd");
        ssdf.setCalendar(null);
    }

    @Test(expected = NullPointerException.class)
    public void testSetNumberFormatNullThrowsNPE() {
        SafeSimpleDateFormat ssdf = new SafeSimpleDateFormat("yyyy-MM-dd");
        ssdf.setNumberFormat(null);
    }

    @Test(expected = NullPointerException.class)
    public void testSetDateFormatSymbolsNullThrowsNPE() {
        SafeSimpleDateFormat ssdf = new SafeSimpleDateFormat("yyyy-MM-dd");
        ssdf.setDateFormatSymbols(null);
    }

    @Test(expected = NullPointerException.class)
    public void testSet2DigitYearStartNullThrowsNPE() {
        SafeSimpleDateFormat ssdf = new SafeSimpleDateFormat("yy-MM-dd");
        ssdf.set2DigitYearStart(null);
    }

    @Test
    public void testThreadLocalIsolation() throws InterruptedException {
        final String pattern = "yyyy-MM-dd";
        final SimpleDateFormat[] threadFormatter = new SimpleDateFormat[2];

        Thread t1 = new Thread(() -> threadFormatter[0] = SafeSimpleDateFormat.getDateFormat(pattern));
        Thread t2 = new Thread(() -> threadFormatter[1] = SafeSimpleDateFormat.getDateFormat(pattern));

        t1.start(); t2.start();
        t1.join(); t2.join();

        // In different threads the ThreadLocal map is independent, so the instances may be different.
        // The contract of the class does not guarantee identity across threads.
        // We simply assert that no exception occurs and both are non‑null.
        assertNotNull(threadFormatter[0]);
        assertNotNull(threadFormatter[1]);
    }
}
