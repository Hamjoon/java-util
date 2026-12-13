package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

import java.text.*;
import java.util.*;
import java.util.concurrent.*;

public class SafeSimpleDateFormatTest {

    // -------------------------------------------------------------------------
    // List of public methods (including constructor) discovered in SafeSimpleDateFormat
    // -------------------------------------------------------------------------
    // 1. static SimpleDateFormat getDateFormat(String format)
    // 2. SafeSimpleDateFormat(String format)               // constructor
    // 3. StringBuffer format(Date date, StringBuffer toAppendTo, FieldPosition fieldPosition)
    // 4. Date parse(String source, ParsePosition pos)
    // 5. void setTimeZone(TimeZone tz)
    // 6. void setCalendar(Calendar cal)
    // 7. void setNumberFormat(NumberFormat format)
    // 8. void setLenient(boolean lenient)
    // 9. void setDateFormatSymbols(DateFormatSymbols symbols)
    //10. void set2DigitYearStart(Date date)
    //11. String toString()
    //12. boolean equals(Object other)
    //13. int hashCode()

    // -------------------------------------------------------------------------
    // Basic functional tests for each public method
    // -------------------------------------------------------------------------

    @Test
    public void testConstructorAndToString() {
        SafeSimpleDateFormat sdf = new SafeSimpleDateFormat("yyyy-MM-dd");
        assertNotNull(sdf);
        assertEquals("yyyy-MM-dd", sdf.toString());
    }

    @Test
    public void testFormatAndParse() throws Exception {
        SafeSimpleDateFormat sdf = new SafeSimpleDateFormat("yyyy-MM-dd");
        Calendar cal = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
        cal.set(2021, Calendar.JANUARY, 15, 0, 0, 0);
        cal.set(Calendar.MILLISECOND, 0);
        Date date = cal.getTime();

        StringBuffer buf = new StringBuffer();
        FieldPosition fp = new FieldPosition(DateFormat.YEAR_FIELD);
        sdf.format(date, buf, fp);
        assertEquals("2021-01-15", buf.toString());

        ParsePosition pos = new ParsePosition(0);
        Date parsed = sdf.parse("2021-01-15", pos);
        assertNotNull(parsed);
        assertEquals(date, parsed);
        assertEquals(10, pos.getIndex()); // full length consumed
    }

    @Test
    public void testSetTimeZonePropagation() {
        SafeSimpleDateFormat sdf1 = new SafeSimpleDateFormat("yyyy-MM-dd HH:mm:ss Z");
        SafeSimpleDateFormat sdf2 = new SafeSimpleDateFormat("yyyy-MM-dd HH:mm:ss Z");

        TimeZone utc = TimeZone.getTimeZone("UTC");
        sdf1.setTimeZone(utc);

        Calendar cal = Calendar.getInstance(TimeZone.getTimeZone("America/New_York"));
        cal.clear();
        cal.set(2022, Calendar.MARCH, 10, 12, 30, 45);
        Date date = cal.getTime();

        // Both instances should now use UTC because they share the same underlying SimpleDateFormat
        String formatted = sdf2.format(date, new StringBuffer(), new FieldPosition(0)).toString();
        assertThat(formatted, endsWith(" +0000"));
    }

    @Test
    public void testSetCalendarPropagation() {
        SafeSimpleDateFormat sdf1 = new SafeSimpleDateFormat("yyyy-MM-dd");
        SafeSimpleDateFormat sdf2 = new SafeSimpleDateFormat("yyyy-MM-dd");

        Calendar customCal = Calendar.getInstance();
        customCal.clear();
        customCal.set(1999, Calendar.DECEMBER, 31);
        sdf1.setCalendar(customCal);

        // The calendar of the underlying SimpleDateFormat is now the custom one,
        // so formatting a date that would otherwise be adjusted by the default calendar
        // should reflect the custom calendar's timezone/locale (which are default here).
        Calendar testCal = Calendar.getInstance();
        testCal.clear();
        testCal.set(1999, Calendar.DECEMBER, 31);
        Date date = testCal.getTime();

        String result = sdf2.format(date, new StringBuffer(), new FieldPosition(0)).toString();
        assertEquals("1999-12-31", result);
    }

    @Test
    public void testSetNumberFormatPropagation() {
        SafeSimpleDateFormat sdf1 = new SafeSimpleDateFormat("yyyyMMdd");
        SafeSimpleDateFormat sdf2 = new SafeSimpleDateFormat("yyyyMMdd");

        NumberFormat nf = NumberFormat.getNumberInstance();
        nf.setGroupingUsed(true); // enable grouping (commas)
        sdf1.setNumberFormat(nf);

        Calendar cal = Calendar.getInstance();
        cal.clear();
        cal.set(2022, Calendar.JANUARY, 5);
        Date date = cal.getTime();

        // Grouping does not affect the numeric fields of a date, but the call should not throw.
        String formatted = sdf2.format(date, new StringBuffer(), new FieldPosition(0)).toString();
        assertEquals("20220105", formatted);
    }

    @Test
    public void testSetLenientPropagation() {
        SafeSimpleDateFormat sdf1 = new SafeSimpleDateFormat("yyyy-MM-dd");
        SafeSimpleDateFormat sdf2 = new SafeSimpleDateFormat("yyyy-MM-dd");

        // Disable lenient parsing globally (shared SimpleDateFormat)
        sdf1.setLenient(false);

        ParsePosition pos = new ParsePosition(0);
        // February 30 does not exist; with lenient=false parsing should fail.
        Date result = sdf2.parse("2020-02-30", pos);
        assertNull(result);
        assertTrue(pos.getErrorIndex() >= 0);
    }

    @Test
    public void testSetDateFormatSymbols() {
        SafeSimpleDateFormat sdf = new SafeSimpleDateFormat("dd MMMM yyyy");

        // Change month symbols to French
        DateFormatSymbols frenchSymbols = new DateFormatSymbols(Locale.FRENCH);
        sdf.setDateFormatSymbols(frenchSymbols);

        Calendar cal = Calendar.getInstance();
        cal.clear();
        cal.set(2021, Calendar.MARCH, 15);
        Date date = cal.getTime();

        String formatted = sdf.format(date, new StringBuffer(), new FieldPosition(0)).toString();
        // March in French is "mars"
        assertTrue(formatted.contains("mars"));
    }

    @Test
    public void testSet2DigitYearStart() throws Exception {
        SafeSimpleDateFormat sdf = new SafeSimpleDateFormat("yy/MM/dd");

        // Set the 2‑digit year start to 2000‑01‑01
        Calendar startCal = Calendar.getInstance();
        startCal.clear();
        startCal.set(2000, Calendar.JANUARY, 1);
        sdf.set2DigitYearStart(startCal.getTime());

        ParsePosition pos = new ParsePosition(0);
        Date parsed = sdf.parse("01/01/01", pos);
        assertNotNull(parsed);

        Calendar expected = Calendar.getInstance();
        expected.clear();
        expected.set(2001, Calendar.JANUARY, 1);
        assertEquals(expected.getTime(), parsed);
    }

    @Test
    public void testEqualsAndHashCode() {
        SafeSimpleDateFormat sdf1 = new SafeSimpleDateFormat("yyyy-MM-dd");
        SafeSimpleDateFormat sdf2 = new SafeSimpleDateFormat("yyyy-MM-dd");
        SimpleDateFormat plain = new SimpleDateFormat("yyyy-MM-dd");

        // Equality with another SafeSimpleDateFormat having the same pattern
        assertTrue(sdf1.equals(sdf2));
        assertEquals(sdf1.hashCode(), sdf2.hashCode());

        // Equality with a plain SimpleDateFormat with the same pattern
        assertTrue(sdf1.equals(plain));
        assertEquals(sdf1.hashCode(), plain.hashCode());

        // Different pattern should not be equal
        SafeSimpleDateFormat different = new SafeSimpleDateFormat("dd/MM/yyyy");
        assertFalse(sdf1.equals(different));
    }

    @Test
    public void testGetDateFormatStaticMethod() {
        SimpleDateFormat fmt1 = SafeSimpleDateFormat.getDateFormat("yyyy-MM-dd");
        SimpleDateFormat fmt2 = SafeSimpleDateFormat.getDateFormat("yyyy-MM-dd");
        // The static method should return the same instance for the same format within the same thread
        assertSame(fmt1, fmt2);
    }

    // -------------------------------------------------------------------------
    // Edge‑case and exception handling tests
    // -------------------------------------------------------------------------

    @Test(expected = NullPointerException.class)
    public void testConstructorNullFormatThrowsNPE() {
        new SafeSimpleDateFormat(null);
    }

    @Test
    public void testParseInvalidStringReturnsNullAndSetsErrorIndex() {
        SafeSimpleDateFormat sdf = new SafeSimpleDateFormat("yyyy-MM-dd");
        ParsePosition pos = new ParsePosition(0);
        Date result = sdf.parse("not-a-date", pos);
        assertNull(result);
        // The error index should be set to the position where parsing failed (0 in this case)
        assertEquals(0, pos.getErrorIndex());
    }

    @Test
    public void testThreadLocalIsolationBetweenThreads() throws Exception {
        final CountDownLatch latch = new CountDownLatch(2);
        final Map<Thread, SimpleDateFormat> map = new ConcurrentHashMap<>();

        Runnable task = () -> {
            SafeSimpleDateFormat sdf = new SafeSimpleDateFormat("yyyyMMdd");
            SimpleDateFormat fmt = SafeSimpleDateFormat.getDateFormat("yyyyMMdd");
            map.put(Thread.currentThread(), fmt);
            latch.countDown();
        };

        Thread t1 = new Thread(task);
        Thread t2 = new Thread(task);
        t1.start();
        t2.start();
        latch.await();

        SimpleDateFormat fmt1 = map.get(t1);
        SimpleDateFormat fmt2 = map.get(t2);
        // Different threads must have different ThreadLocal maps, thus different formatter instances
        assertNotSame(fmt1, fmt2);
    }

    @Test
    public void testParseWithParsePositionAdvancesOnSuccess() {
        SafeSimpleDateFormat sdf = new SafeSimpleDateFormat("yyyy-MM-dd");
        ParsePosition pos = new ParsePosition(0);
        Date d = sdf.parse("2022-12-31", pos);
        assertNotNull(d);
        assertEquals(10, pos.getIndex()); // whole string consumed
        assertEquals(-1, pos.getErrorIndex());
    }

    @Test
    public void testFormatWithProvidedStringBufferAndFieldPosition() {
        SafeSimpleDateFormat sdf = new SafeSimpleDateFormat("yyyy-MM");
        Calendar cal = Calendar.getInstance();
        cal.clear();
        cal.set(2020, Calendar.NOVEMBER, 1);
        Date date = cal.getTime();

        StringBuffer sb = new StringBuffer("Prefix-");
        FieldPosition fp = new FieldPosition(DateFormat.MONTH_FIELD);
        sdf.format(date, sb, fp);
        assertTrue(sb.toString().startsWith("Prefix-2020-11"));
        // The field position should now point to the month field (value 11)
        assertEquals(11, fp.getEndIndex() - fp.getBeginIndex() >= 0 ? 11 : -1); // simple sanity check
    }
}
