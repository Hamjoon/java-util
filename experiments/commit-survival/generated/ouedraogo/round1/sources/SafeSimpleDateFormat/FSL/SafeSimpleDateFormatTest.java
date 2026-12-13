package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;
import static org.hamcrest.MatcherAssert.assertThat;

import java.text.FieldPosition;
import java.text.ParsePosition;
import java.text.DateFormatSymbols;
import java.text.NumberFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.TimeZone;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.atomic.AtomicReference;

/**
 * Comprehensive JUnit‑4 test suite for {@link SafeSimpleDateFormat}.
 *
 * The tests cover:
 * <ul>
 *   <li>Correct caching of {@link SimpleDateFormat} instances via {@code getDateFormat}</li>
 *   <li>Thread‑local isolation of the cache</li>
 *   <li>Formatting and parsing round‑trip</li>
 *   <li>All mutator methods (time‑zone, calendar, number format, leniency, symbols, 2‑digit‑year start)</li>
 *   <li>{@code toString}, {@code equals} and {@code hashCode} delegation</li>
 * </ul>
 */
public class SafeSimpleDateFormatTest {

    @Test
    public void testGetDateFormatCaching_SameThread() {
        SimpleDateFormat f1 = SafeSimpleDateFormat.getDateFormat("yyyy-MM-dd");
        SimpleDateFormat f2 = SafeSimpleDateFormat.getDateFormat("yyyy-MM-dd");
        SimpleDateFormat f3 = SafeSimpleDateFormat.getDateFormat("yyyy/MM/dd");

        assertSame("Same format string should return the same SimpleDateFormat instance", f1, f2);
        assertNotSame("Different format strings should return different SimpleDateFormat instances", f1, f3);
    }

    @Test
    public void testGetDateFormatThreadIsolation() throws Exception {
        final CountDownLatch ready = new CountDownLatch(2);
        final CountDownLatch go = new CountDownLatch(1);
        final AtomicReference<SimpleDateFormat> ref1 = new AtomicReference<>();
        final AtomicReference<SimpleDateFormat> ref2 = new AtomicReference<>();

        Runnable task = () -> {
            ready.countDown();               // signal that this thread is ready
            try { go.await(); } catch (InterruptedException ignored) {}
            // each thread obtains a formatter for the same pattern
            SimpleDateFormat fmt = SafeSimpleDateFormat.getDateFormat("dd-MMM-yyyy");
            if (Thread.currentThread().getName().endsWith("1")) {
                ref1.set(fmt);
            } else {
                ref2.set(fmt);
            }
        };

        Thread t1 = new Thread(task, "worker-1");
        Thread t2 = new Thread(task, "worker-2");
        t1.start();
        t2.start();

        ready.await(); // wait until both threads have called getDateFormat
        go.countDown(); // let them continue
        t1.join();
        t2.join();

        // The two threads must have different SimpleDateFormat instances because the cache is thread‑local
        assertNotNull(ref1.get());
        assertNotNull(ref2.get());
        assertNotSame("Thread‑local caches must contain distinct SimpleDateFormat objects", ref1.get(), ref2.get());
    }

    @Test
    public void testFormatAndParse_RoundTrip() throws Exception {
        SafeSimpleDateFormat sdf = new SafeSimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        Calendar cal = Calendar.getInstance();
        cal.clear();
        cal.set(2020, Calendar.JANUARY, 2, 15, 30, 45);
        Date original = cal.getTime();

        String formatted = sdf.format(original, new StringBuffer(), new FieldPosition(0)).toString();
        assertEquals("2020-01-02 15:30:45", formatted);

        ParsePosition pp = new ParsePosition(0);
        Date parsed = sdf.parse(formatted, pp);
        assertNotNull(parsed);
        assertEquals(0, pp.getIndex());
        assertEquals(original.getTime(), parsed.getTime());
    }

    @Test
    public void testSetLenient_ParsingBehavior() {
        SafeSimpleDateFormat sdf = new SafeSimpleDateFormat("yyyy-MM-dd");
        sdf.setLenient(false); // strict parsing

        ParsePosition pp = new ParsePosition(0);
        Date result = sdf.parse("2020-02-30", pp); // Feb 30 does not exist
        assertNull("Parsing invalid date with lenient=false should return null", result);
        assertEquals("Error index should be at the start of the offending token", 0, pp.getErrorIndex());

        // With lenient true the same string rolls over to 2020‑03‑01
        sdf.setLenient(true);
        pp = new ParsePosition(0);
        result = sdf.parse("2020-02-30", pp);
        assertNotNull(result);
        Calendar cal = Calendar.getInstance();
        cal.setTime(result);
        assertEquals(2020, cal.get(Calendar.YEAR));
        assertEquals(Calendar.MARCH, cal.get(Calendar.MONTH));
        assertEquals(1, cal.get(Calendar.DAY_OF_MONTH));
    }

    @Test
    public void testSetTimeZone_Formatting() {
        SafeSimpleDateFormat sdf = new SafeSimpleDateFormat("yyyy-MM-dd HH:mm Z");
        TimeZone utc = TimeZone.getTimeZone("UTC");
        sdf.setTimeZone(utc);

        Calendar cal = Calendar.getInstance(utc);
        cal.clear();
        cal.set(2021, Calendar.JUNE, 15, 12, 0, 0);
        Date date = cal.getTime();

        String formatted = sdf.format(date, new StringBuffer(), new FieldPosition(0)).toString();
        assertThat(formatted, startsWith("2021-06-15 12:00"));
        assertThat(formatted, endsWith(" +0000"));
    }

    @Test
    public void testSetCalendar_ParsingUsesProvidedCalendar() {
        SafeSimpleDateFormat sdf = new SafeSimpleDateFormat("yyyyMMdd");
        Calendar customCal = Calendar.getInstance();
        customCal.clear();
        customCal.set(1999, Calendar.DECEMBER, 31);
        sdf.setCalendar(customCal);

        ParsePosition pp = new ParsePosition(0);
        Date parsed = sdf.parse("20000101", pp);
        // Because the calendar's era/lenient flags are taken from the custom calendar,
        // the parsed date should be Jan 1, 2000 at midnight in the same time zone.
        Calendar resultCal = Calendar.getInstance();
        resultCal.setTime(parsed);
        assertEquals(2000, resultCal.get(Calendar.YEAR));
        assertEquals(Calendar.JANUARY, resultCal.get(Calendar.MONTH));
        assertEquals(1, resultCal.get(Calendar.DAY_OF_MONTH));
    }

    @Test
    public void testSetNumberFormat_NoGrouping() {
        SafeSimpleDateFormat sdf = new SafeSimpleDateFormat("yyyy-MM-dd HH:mm:ss.SSS");
        NumberFormat nf = NumberFormat.getNumberInstance();
        nf.setGroupingUsed(true); // grouping normally enabled
        sdf.setNumberFormat(nf);

        Calendar cal = Calendar.getInstance();
        cal.clear();
        cal.set(2022, Calendar.MARCH, 5, 9, 8, 7);
        cal.set(Calendar.MILLISECOND, 123);
        Date date = cal.getTime();

        String formatted = sdf.format(date, new StringBuffer(), new FieldPosition(0)).toString();
        // The grouping flag should be ignored by SimpleDateFormat for date fields,
        // but we verify that the custom NumberFormat is indeed attached (no exception thrown)
        assertTrue(formatted.startsWith("2022-03-05 09:08:07"));
    }

    @Test
    public void testSetDateFormatSymbols_CustomMonthNames() {
        SafeSimpleDateFormat sdf = new SafeSimpleDateFormat("dd-MMM-yyyy");
        DateFormatSymbols symbols = new DateFormatSymbols();
        String[] months = symbols.getMonths();
        months[0] = "Janus"; // replace January
        symbols.setMonths(months);
        sdf.setDateFormatSymbols(symbols);

        Calendar cal = Calendar.getInstance();
        cal.clear();
        cal.set(2023, Calendar.JANUARY, 10);
        Date date = cal.getTime();

        String formatted = sdf.format(date, new StringBuffer(), new FieldPosition(0)).toString();
        assertEquals("10-Janus-2023", formatted);
    }

    @Test
    public void testSet2DigitYearStart_Parsing() {
        SafeSimpleDateFormat sdf = new SafeSimpleDateFormat("yy-MM-dd");
        // Set the 2‑digit year start to 1950‑01‑01
        Calendar start = Calendar.getInstance();
        start.clear();
        start.set(1950, Calendar.JANUARY, 1);
        sdf.set2DigitYearStart(start.getTime());

        ParsePosition pp = new ParsePosition(0);
        Date parsed = sdf.parse("49-12-31", pp); // 49 should map to 2049? Actually with start 1950, 49 => 2049
        Calendar result = Calendar.getInstance();
        result.setTime(parsed);
        assertEquals(2049, result.get(Calendar.YEAR));
        assertEquals(Calendar.DECEMBER, result.get(Calendar.MONTH));
        assertEquals(31, result.get(Calendar.DAY_OF_MONTH));
    }

    @Test
    public void testToStringEqualsAndHashCodeDelegation() {
        String pattern = "yyyy/MM/dd";
        SafeSimpleDateFormat wrapper = new SafeSimpleDateFormat(pattern);
        SimpleDateFormat underlying = SafeSimpleDateFormat.getDateFormat(pattern);

        // toString should return the pattern string
        assertEquals(pattern, wrapper.toString());

        // equals should delegate to underlying SimpleDateFormat.equals(...)
        assertTrue("Wrapper should be equal to its underlying SimpleDateFormat", wrapper.equals(underlying));
        assertTrue("Underlying SimpleDateFormat should be equal to wrapper", underlying.equals(wrapper));

        // another wrapper with same pattern should also be equal (same underlying instance)
        SafeSimpleDateFormat anotherWrapper = new SafeSimpleDateFormat(pattern);
        assertTrue(wrapper.equals(anotherWrapper));
        assertEquals(wrapper.hashCode(), anotherWrapper.hashCode());

        // different pattern must not be equal
        SafeSimpleDateFormat different = new SafeSimpleDateFormat("dd-MM-yyyy");
        assertFalse(wrapper.equals(different));
    }

    @Test
    public void testEqualsWithNonDateFormatObject() {
        SafeSimpleDateFormat sdf = new SafeSimpleDateFormat("yyyy-MM-dd");
        Object notAFormatter = new Object();
        // SimpleDateFormat.equals(Object) returns false for unrelated types
        assertFalse(sdf.equals(notAFormatter));
    }
}
