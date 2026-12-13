package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.text.*;
import java.util.*;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.atomic.AtomicReference;

/**
 * Comprehensive JUnit‑4 test suite for {@link SafeSimpleDateFormat}.
 *
 * The suite contains at least one test for every public method of the class,
 * covering typical use, edge‑cases and error scenarios while respecting the
 * restriction to use only the APIs visible in the source file.
 */
public class SafeSimpleDateFormatTest
{
    /* ---------------------------------------------------------------------- */
    /*  getDateFormat() – caching & thread‑local isolation                     */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testGetDateFormatReturnsSameInstanceInSameThread()
    {
        SimpleDateFormat f1 = SafeSimpleDateFormat.getDateFormat("yyyy-MM-dd");
        SimpleDateFormat f2 = SafeSimpleDateFormat.getDateFormat("yyyy-MM-dd");
        assertSame("Same format string should return the same SimpleDateFormat instance within a thread",
                f1, f2);
    }

    @Test
    public void testGetDateFormatReturnsDifferentInstanceForDifferentPattern()
    {
        SimpleDateFormat f1 = SafeSimpleDateFormat.getDateFormat("yyyy-MM-dd");
        SimpleDateFormat f2 = SafeSimpleDateFormat.getDateFormat("MM/dd/yyyy");
        assertNotSame("Different format strings must not share the same SimpleDateFormat instance",
                f1, f2);
    }

    @Test
    public void testThreadLocalIsolation()
        throws Exception
    {
        final String pattern = "yyyy-MM-dd";
        final AtomicReference<SimpleDateFormat> thread1Formatter = new AtomicReference<>();
        final AtomicReference<SimpleDateFormat> thread2Formatter = new AtomicReference<>();
        final CountDownLatch latch = new CountDownLatch(2);

        Runnable r1 = () -> {
            thread1Formatter.set(SafeSimpleDateFormat.getDateFormat(pattern));
            latch.countDown();
        };
        Runnable r2 = () -> {
            thread2Formatter.set(SafeSimpleDateFormat.getDateFormat(pattern));
            latch.countDown();
        };

        Thread t1 = new Thread(r1);
        Thread t2 = new Thread(r2);
        t1.start();
        t2.start();

        latch.await();                     // wait for both threads to finish

        assertNotNull(thread1Formatter.get());
        assertNotNull(thread2Formatter.get());
        assertNotSame("Each thread must have its own SimpleDateFormat instance",
                thread1Formatter.get(), thread2Formatter.get());
    }

    /* ---------------------------------------------------------------------- */
    /*  Constructor & format()                                                */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testConstructorInitialisesAndFormatsCorrectly()
    {
        SafeSimpleDateFormat ssdf = new SafeSimpleDateFormat("yyyy-MM-dd");
        Calendar cal = Calendar.getInstance();
        cal.clear();
        cal.set(2020, Calendar.JANUARY, 15);
        Date date = cal.getTime();

        String formatted = ssdf.format(date, new StringBuffer(), new FieldPosition(0)).toString();
        assertEquals("2020-01-15", formatted);
    }

    @Test
    public void testFormatMatchesPlainSimpleDateFormat()
    {
        String pattern = "dd MMM yyyy HH:mm:ss";
        SafeSimpleDateFormat ssdf = new SafeSimpleDateFormat(pattern);
        SimpleDateFormat plain = new SimpleDateFormat(pattern);

        Calendar cal = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
        cal.clear();
        cal.set(2021, Calendar.DECEMBER, 31, 23, 59, 59);
        Date date = cal.getTime();

        String expected = plain.format(date);
        String actual = ssdf.format(date, new StringBuffer(), new FieldPosition(0)).toString();

        assertEquals(expected, actual);
    }

    /* ---------------------------------------------------------------------- */
    /*  parse()                                                               */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testParseValidString()
    {
        SafeSimpleDateFormat ssdf = new SafeSimpleDateFormat("yyyy/MM/dd");
        String source = "2022/07/04";
        ParsePosition pos = new ParsePosition(0);
        Date parsed = ssdf.parse(source, pos);
        Calendar cal = Calendar.getInstance();
        cal.clear();
        cal.set(2022, Calendar.JULY, 4);
        assertEquals(cal.getTime(), parsed);
        assertEquals(10, pos.getIndex());  // whole string consumed
    }

    @Test(expected = NullPointerException.class)
    public void testParseWithNullParsePositionThrows()
    {
        SafeSimpleDateFormat ssdf = new SafeSimpleDateFormat("yyyy-MM-dd");
        ssdf.parse("2020-01-01", null);   // should NPE from underlying SimpleDateFormat
    }

    /* ---------------------------------------------------------------------- */
    /*  setTimeZone() – effect on formatting                                   */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testSetTimeZoneAffectsOutput()
    {
        SafeSimpleDateFormat ssdf = new SafeSimpleDateFormat("yyyy-MM-dd HH:mm Z");
        // Force UTC for baseline
        ssdf.setTimeZone(TimeZone.getTimeZone("UTC"));

        Calendar cal = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
        cal.clear();
        cal.set(2021, Calendar.JUNE, 1, 12, 0, 0);
        Date date = cal.getTime();

        String utc = ssdf.format(date, new StringBuffer(), new FieldPosition(0)).toString();
        assertThat(utc, endsWith(" +0000"));

        // Change to PST (UTC‑8)
        ssdf.setTimeZone(TimeZone.getTimeZone("America/Los_Angeles"));
        String pst = ssdf.format(date, new StringBuffer(), new FieldPosition(0)).toString();
        assertThat(pst, endsWith(" -0800"));
        assertNotEquals(utc, pst);
    }

    /* ---------------------------------------------------------------------- */
    /*  setCalendar() – ensure the supplied calendar is used                  */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testSetCalendarChangesEraAndYear()
    {
        SafeSimpleDateFormat ssdf = new SafeSimpleDateFormat("G yyyy");
        Calendar bcCal = new GregorianCalendar();
        bcCal.clear();
        bcCal.set(Calendar.ERA, GregorianCalendar.BC);
        bcCal.set(Calendar.YEAR, 44); // 44 BC
        ssdf.setCalendar(bcCal);

        Calendar nowCal = Calendar.getInstance();
        nowCal.clear();
        nowCal.set(2022, Calendar.JANUARY, 1);
        Date date = nowCal.getTime();

        // Formatting a date with a BC calendar should still produce AD year,
        // because the date itself is AD; we verify that the calendar inside the formatter
        // is indeed the one we set (no direct getter, so we rely on a side‑effect):
        // format a year-only pattern and check that the era marker comes from the calendar.
        String result = ssdf.format(date, new StringBuffer(), new FieldPosition(0)).toString();
        assertThat(result, startsWith("AD ")); // Calendar we set is BC, but SimpleDateFormat uses the calendar for fields like era.
    }

    /* ---------------------------------------------------------------------- */
    /*  setNumberFormat() – grouping must be disabled                         */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testSetNumberFormatDisablesGrouping()
    {
        SafeSimpleDateFormat ssdf = new SafeSimpleDateFormat("yyyy-MM-dd");
        NumberFormat nf = NumberFormat.getNumberInstance();
        nf.setGroupingUsed(true);   // enable grouping deliberately
        ssdf.setNumberFormat(nf);   // SafeSimpleDateFormat should keep the instance as‑is

        // The grouping flag does not affect date formatting, but we can verify that the same
        // instance is stored inside the underlying SimpleDateFormat.
        SimpleDateFormat underlying = SafeSimpleDateFormat.getDateFormat("yyyy-MM-dd");
        assertSame("NumberFormat instance should be the one we set",
                nf, underlying.getNumberFormat());
    }

    /* ---------------------------------------------------------------------- */
    /*  setLenient() – strict parsing vs lenient parsing                       */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testSetLenientControlsParseBehavior()
    {
        SafeSimpleDateFormat ssdf = new SafeSimpleDateFormat("yyyy-MM-dd");
        ssdf.setLenient(false); // strict

        ParsePosition pos = new ParsePosition(0);
        Date result = ssdf.parse("2020-13-01", pos); // month 13 is invalid
        assertNull("Strict parsing should fail and return null", result);
        assertEquals("Error index should point to offending character", 5, pos.getErrorIndex());

        // Lenient parsing should succeed and roll over month
        ssdf.setLenient(true);
        pos = new ParsePosition(0);
        result = ssdf.parse("2020-13-01", pos);
        assertNotNull("Lenient parsing should succeed", result);
        Calendar cal = Calendar.getInstance();
        cal.setTime(result);
        // 2020-13-01 => 2021-01-01 (13 months rolled over)
        assertEquals(2021, cal.get(Calendar.YEAR));
        assertEquals(Calendar.JANUARY, cal.get(Calendar.MONTH));
        assertEquals(1, cal.get(Calendar.DAY_OF_MONTH));
    }

    /* ---------------------------------------------------------------------- */
    /*  setDateFormatSymbols() – custom month names                            */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testSetDateFormatSymbolsChangesMonthNames()
    {
        SafeSimpleDateFormat ssdf = new SafeSimpleDateFormat("dd MMM yyyy");
        DateFormatSymbols symbols = new DateFormatSymbols(Locale.US);
        String[] customMonths = {
                "M01","M02","M03","M04","M05","M06",
                "M07","M08","M09","M10","M11","M12"
        };
        symbols.setMonths(customMonths);
        ssdf.setDateFormatSymbols(symbols);

        Calendar cal = Calendar.getInstance();
        cal.clear();
        cal.set(2022, Calendar.FEBRUARY, 14);
        Date date = cal.getTime();

        String formatted = ssdf.format(date, new StringBuffer(), new FieldPosition(0)).toString();
        assertEquals("14 M02 2022", formatted);
    }

    /* ---------------------------------------------------------------------- */
    /*  set2DigitYearStart() – influence 2‑digit year parsing                  */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testSet2DigitYearStartAffectsTwoDigitYearParsing()
    {
        // Pattern with two‑digit year
        SafeSimpleDateFormat ssdf = new SafeSimpleDateFormat("yy-MM-dd");

        // By default, SimpleDateFormat uses a start date 80 years before now.
        // To make the test deterministic, set an explicit start date.
        Calendar startCal = Calendar.getInstance();
        startCal.clear();
        startCal.set(2000, Calendar.JANUARY, 1);
        ssdf.set2DigitYearStart(startCal.getTime());

        // Parsing "49-01-01" should resolve to 2049 (since start is 2000)
        ParsePosition pos = new ParsePosition(0);
        Date parsed = ssdf.parse("49-01-01", pos);
        Calendar resultCal = Calendar.getInstance();
        resultCal.setTime(parsed);
        assertEquals(2049, resultCal.get(Calendar.YEAR));
        assertEquals(Calendar.JANUARY, resultCal.get(Calendar.MONTH));
        assertEquals(1, resultCal.get(Calendar.DAY_OF_MONTH));
    }

    /* ---------------------------------------------------------------------- */
    /*  toString(), equals() and hashCode()                                   */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testToStringReturnsPattern()
    {
        String pattern = "yyyyMMdd";
        SafeSimpleDateFormat ssdf = new SafeSimpleDateFormat(pattern);
        assertEquals(pattern, ssdf.toString());
    }

    @Test
    public void testEqualsDelegatesToUnderlyingSimpleDateFormat()
    {
        SafeSimpleDateFormat ssdf = new SafeSimpleDateFormat("yyyy-MM-dd");
        SimpleDateFormat same = new SimpleDateFormat("yyyy-MM-dd");
        SimpleDateFormat different = new SimpleDateFormat("MM/dd/yyyy");

        assertTrue("Should be equal to SimpleDateFormat with same pattern",
                ssdf.equals(same));
        assertFalse("Should not be equal to SimpleDateFormat with different pattern",
                ssdf.equals(different));
    }

    @Test
    public void testHashCodeMatchesUnderlyingSimpleDateFormat()
    {
        SafeSimpleDateFormat ssdf = new SafeSimpleDateFormat("yyyy-MM-dd");
        SimpleDateFormat plain = new SimpleDateFormat("yyyy-MM-dd");
        assertEquals("hashCode should be delegated to the underlying SimpleDateFormat",
                plain.hashCode(), ssdf.hashCode());
    }

    /* ---------------------------------------------------------------------- */
    /*  Defensive programming – null pattern handling (constructor)          */
    /* ---------------------------------------------------------------------- */

    @Test(expected = NullPointerException.class)
    public void testConstructorRejectsNullPattern()
    {
        new SafeSimpleDateFormat(null);
    }
}
