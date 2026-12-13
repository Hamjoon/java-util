package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.text.*;
import java.util.*;
import java.util.concurrent.*;

public class SafeSimpleDateFormatTest {

    /***=====================================================================
     *  List of public methods (including constructor) in SafeSimpleDateFormat
     *=====================================================================*/
    // public static SimpleDateFormat getDateFormat(String format)
    // public SafeSimpleDateFormat(String format)
    // public StringBuffer format(Date date, StringBuffer toAppendTo, FieldPosition fieldPosition)
    // public Date parse(String source, ParsePosition pos)
    // public void setTimeZone(TimeZone tz)
    // public void setCalendar(Calendar cal)
    // public void setNumberFormat(NumberFormat format)
    // public void setLenient(boolean lenient)
    // public void setDateFormatSymbols(DateFormatSymbols symbols)
    // public void set2DigitYearStart(Date date)
    // public String toString()
    // public boolean equals(Object other)
    // public int hashCode()

    /***=====================================================================
     *  Basic functionality tests
     *=====================================================================*/

    @Test
    public void testGetDateFormatReturnsSameInstanceWithinThread() {
        SimpleDateFormat f1 = SafeSimpleDateFormat.getDateFormat("yyyy-MM-dd");
        SimpleDateFormat f2 = SafeSimpleDateFormat.getDateFormat("yyyy-MM-dd");
        assertSame("Same thread should reuse formatter instance", f1, f2);
    }

    @Test
    public void testGetDateFormatCreatesNewInstanceForDifferentPattern() {
        SimpleDateFormat f1 = SafeSimpleDateFormat.getDateFormat("yyyy-MM-dd");
        SimpleDateFormat f2 = SafeSimpleDateFormat.getDateFormat("dd/MM/yyyy");
        assertNotSame("Different patterns should yield different formatter instances", f1, f2);
    }

    @Test(expected = NullPointerException.class)
    public void testGetDateFormatNullPatternThrowsNPE() {
        SafeSimpleDateFormat.getDateFormat(null);
    }

    @Test
    public void testConstructorInitializesFields() {
        SafeSimpleDateFormat sdf = new SafeSimpleDateFormat("yyyy-MM-dd");
        // The constructor does not expose internal state, but we can verify that formatting works
        Date date = new GregorianCalendar(2021, Calendar.MARCH, 5).getTime();
        String result = sdf.format(date, new StringBuffer(), new FieldPosition(0)).toString();
        assertEquals("2021-03-05", result);
    }

    @Test
    public void testFormatProducesExpectedString() {
        SafeSimpleDateFormat sdf = new SafeSimpleDateFormat("yyyy/MM/dd");
        Date date = new GregorianCalendar(2020, Calendar.JANUARY, 15).getTime();
        StringBuffer sb = new StringBuffer();
        sdf.format(date, sb, new FieldPosition(0));
        assertEquals("2020/01/15", sb.toString());
    }

    @Test(expected = NullPointerException.class)
    public void testFormatNullDateThrowsNPE() {
        SafeSimpleDateFormat sdf = new SafeSimpleDateFormat("yyyy-MM-dd");
        sdf.format(null, new StringBuffer(), new FieldPosition(0));
    }

    @Test
    public void testParseValidString() {
        SafeSimpleDateFormat sdf = new SafeSimpleDateFormat("yyyy-MM-dd");
        ParsePosition pos = new ParsePosition(0);
        Date date = sdf.parse("2022-12-31", pos);
        Calendar cal = Calendar.getInstance();
        cal.setTime(date);
        assertEquals(2022, cal.get(Calendar.YEAR));
        assertEquals(Calendar.DECEMBER, cal.get(Calendar.MONTH));
        assertEquals(31, cal.get(Calendar.DAY_OF_MONTH));
        assertEquals(0, pos.getIndex()); // SimpleDateFormat does not update index on successful parse in JDK 8+, but we just ensure no error
    }

    @Test(expected = NullPointerException.class)
    public void testParseNullSourceThrowsNPE() {
        SafeSimpleDateFormat sdf = new SafeSimpleDateFormat("yyyy-MM-dd");
        sdf.parse(null, new ParsePosition(0));
    }

    @Test
    public void testSetTimeZoneAffectsFormatting() {
        SafeSimpleDateFormat sdf = new SafeSimpleDateFormat("yyyy-MM-dd HH:mm:ss Z");
        TimeZone utc = TimeZone.getTimeZone("UTC");
        sdf.setTimeZone(utc);
        Calendar cal = Calendar.getInstance(utc);
        cal.set(2021, Calendar.JUNE, 1, 12, 30, 0);
        cal.set(Calendar.MILLISECOND, 0);
        String result = sdf.format(cal.getTime(), new StringBuffer(), new FieldPosition(0)).toString();
        assertThat(result, endsWith(" +0000"));
    }

    @Test(expected = NullPointerException.class)
    public void testSetTimeZoneNullThrowsNPE() {
        SafeSimpleDateFormat sdf = new SafeSimpleDateFormat("yyyy-MM-dd");
        sdf.setTimeZone(null);
    }

    @Test
    public void testSetCalendar() {
        SafeSimpleDateFormat sdf = new SafeSimpleDateFormat("yyyy-MM-dd");
        Calendar cal = Calendar.getInstance();
        cal.set(1999, Calendar.DECEMBER, 31);
        sdf.setCalendar(cal);
        String result = sdf.format(cal.getTime(), new StringBuffer(), new FieldPosition(0)).toString();
        assertEquals("1999-12-31", result);
    }

    @Test(expected = NullPointerException.class)
    public void testSetCalendarNullThrowsNPE() {
        SafeSimpleDateFormat sdf = new SafeSimpleDateFormat("yyyy-MM-dd");
        sdf.setCalendar(null);
    }

    @Test
    public void testSetNumberFormat() {
        SafeSimpleDateFormat sdf = new SafeSimpleDateFormat("yyyy-MM-dd");
        NumberFormat nf = NumberFormat.getInstance(Locale.US);
        nf.setGroupingUsed(true);
        sdf.setNumberFormat(nf);
        // No direct observable effect on date formatting, just ensure no exception
        Date date = new GregorianCalendar(2022, Calendar.JANUARY, 1).getTime();
        String result = sdf.format(date, new StringBuffer(), new FieldPosition(0)).toString();
        assertEquals("2022-01-01", result);
    }

    @Test(expected = NullPointerException.class)
    public void testSetNumberFormatNullThrowsNPE() {
        SafeSimpleDateFormat sdf = new SafeSimpleDateFormat("yyyy-MM-dd");
        sdf.setNumberFormat(null);
    }

    @Test
    public void testSetLenient() {
        SafeSimpleDateFormat sdf = new SafeSimpleDateFormat("yyyy-MM-dd");
        sdf.setLenient(false);
        // Parsing an invalid date should now fail (position index unchanged)
        ParsePosition pos = new ParsePosition(0);
        Date d = sdf.parse("2020-02-30", pos);
        assertNull("Lenient false should reject invalid date", d);
        assertEquals(0, pos.getErrorIndex());
    }

    @Test
    public void testSetDateFormatSymbols() {
        SafeSimpleDateFormat sdf = new SafeSimpleDateFormat("EEE, MMM d, yyyy");
        DateFormatSymbols symbols = new DateFormatSymbols(Locale.US);
        symbols.setMonths(new String[]{"JanX", "FebX", "MarX", "AprX", "MayX", "JunX", "JulX", "AugX", "SepX", "OctX", "NovX", "DecX"});
        sdf.setDateFormatSymbols(symbols);
        Calendar cal = Calendar.getInstance();
        cal.set(2021, Calendar.FEBRUARY, 15);
        String result = sdf.format(cal.getTime(), new StringBuffer(), new FieldPosition(0)).toString();
        assertThat(result, startsWith("Mon, FebX"));
    }

    @Test(expected = NullPointerException.class)
    public void testSetDateFormatSymbolsNullThrowsNPE() {
        SafeSimpleDateFormat sdf = new SafeSimpleDateFormat("yyyy-MM-dd");
        sdf.setDateFormatSymbols(null);
    }

    @Test
    public void testSet2DigitYearStart() throws ParseException {
        SafeSimpleDateFormat sdf = new SafeSimpleDateFormat("yy-MM-dd");
        // Set start to 2000-01-01, so "99-12-31" should be interpreted as 1999
        Calendar startCal = Calendar.getInstance();
        startCal.set(2000, Calendar.JANUARY, 1, 0, 0, 0);
        startCal.set(Calendar.MILLISECOND, 0);
        sdf.set2DigitYearStart(startCal.getTime());

        Date parsed = sdf.parse("99-12-31", new ParsePosition(0));
        Calendar resultCal = Calendar.getInstance();
        resultCal.setTime(parsed);
        assertEquals(1999, resultCal.get(Calendar.YEAR));
    }

    @Test(expected = NullPointerException.class)
    public void testSet2DigitYearStartNullThrowsNPE() {
        SafeSimpleDateFormat sdf = new SafeSimpleDateFormat("yy-MM-dd");
        sdf.set2DigitYearStart(null);
    }

    @Test
    public void testToStringReturnsPattern() {
        SafeSimpleDateFormat sdf = new SafeSimpleDateFormat("dd/MM/yyyy");
        assertEquals("dd/MM/yyyy", sdf.toString());
    }

    @Test
    public void testEqualsAndHashCode() {
        SafeSimpleDateFormat sdf1 = new SafeSimpleDateFormat("yyyy-MM-dd");
        SafeSimpleDateFormat sdf2 = new SafeSimpleDateFormat("yyyy-MM-dd");
        // Underlying SimpleDateFormat objects are equal, so equals should be true
        assertTrue(sdf1.equals(sdf2));
        assertEquals(sdf1.hashCode(), sdf2.hashCode());

        SafeSimpleDateFormat sdf3 = new SafeSimpleDateFormat("dd/MM/yyyy");
        assertFalse(sdf1.equals(sdf3));
    }

    /***=====================================================================
     *  Concurrency / ThreadLocal isolation test
     *=====================================================================*/
    @Test
    public void testThreadLocalIsolation() throws Exception {
        final String pattern = "yyyy-MM-dd";
        Callable<SimpleDateFormat> task = () -> SafeSimpleDateFormat.getDateFormat(pattern);
        ExecutorService exec = Executors.newFixedThreadPool(2);
        Future<SimpleDateFormat> f1 = exec.submit(task);
        Future<SimpleDateFormat> f2 = exec.submit(task);
        SimpleDateFormat fmt1 = f1.get();
        SimpleDateFormat fmt2 = f2.get();

        // In different threads the underlying instances should be different objects
        assertNotSame("ThreadLocal should provide distinct formatter instances per thread", fmt1, fmt2);
        exec.shutdownNow();
    }
}
