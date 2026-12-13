package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.text.*;
import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicReference;

/**
 * JUnit‑4 test suite for {@link SafeSimpleDateFormat}.
 *
 * The tests cover:
 * <ul>
 *   <li>Thread‑local caching of {@link SimpleDateFormat} instances.</li>
 *   <li>Correct propagation of configuration (calendar, lenient, time‑zone,
 *       number format, date‑format symbols, 2‑digit‑year start).</li>
 *   <li>Behaviour of the delegating methods {@code format}, {@code parse},
 *       {@code toString}, {@code equals} and {@code hashCode}.</li>
 *   <li>Edge cases such as a {@code null} pattern.</li>
 * </ul>
 */
public class SafeSimpleDateFormatTest
{
    /** A reusable date used by many tests. */
    private static final Date SAMPLE_DATE = new GregorianCalendar(2023, Calendar.JANUARY, 15, 13, 45, 30).getTime();

    /* --------------------------------------------------------------------- *
     *  Helper methods
     * --------------------------------------------------------------------- */

    /** Returns a new {@link SimpleDateFormat} that is configured exactly like a fresh {@code SafeSimpleDateFormat}. */
    private SimpleDateFormat baselineSimpleDateFormat(String pattern)
    {
        SimpleDateFormat sdf = new SimpleDateFormat(pattern);
        // The constructor of SafeSimpleDateFormat clears the calendar and copies its settings.
        Calendar cal = Calendar.getInstance();
        cal.clear();
        sdf.setCalendar(cal);
        sdf.setLenient(cal.isLenient());
        sdf.setTimeZone(cal.getTimeZone());

        NumberFormat nf = NumberFormat.getNumberInstance();
        nf.setGroupingUsed(false);
        sdf.setNumberFormat(nf);
        return sdf;
    }

    /* --------------------------------------------------------------------- *
     *  Tests for the static cache (getDateFormat)
     * --------------------------------------------------------------------- */

    @Test
    public void getDateFormat_returnsSameInstanceForSamePatternWithinThread()
    {
        SimpleDateFormat f1 = SafeSimpleDateFormat.getDateFormat("yyyy-MM-dd");
        SimpleDateFormat f2 = SafeSimpleDateFormat.getDateFormat("yyyy-MM-dd");
        assertSame("Same pattern in same thread should give same SimpleDateFormat instance", f1, f2);
    }

    @Test
    public void getDateFormat_returnsDifferentInstanceForDifferentPattern()
    {
        SimpleDateFormat f1 = SafeSimpleDateFormat.getDateFormat("yyyy-MM-dd");
        SimpleDateFormat f2 = SafeSimpleDateFormat.getDateFormat("dd/MM/yyyy");
        assertNotSame("Different patterns must not share the same SimpleDateFormat instance", f1, f2);
    }

    @Test
    public void getDateFormat_isThreadLocal()
    {
        final String pattern = "yyyyMMdd";
        final AtomicReference<SimpleDateFormat> thread1Formatter = new AtomicReference<>();
        final AtomicReference<SimpleDateFormat> thread2Formatter = new AtomicReference<>();

        CountDownLatch latch = new CountDownLatch(2);
        Runnable task = () -> {
            SimpleDateFormat fmt = SafeSimpleDateFormat.getDateFormat(pattern);
            if (Thread.currentThread().getName().contains("1")) {
                thread1Formatter.set(fmt);
            } else {
                thread2Formatter.set(fmt);
            }
            latch.countDown();
        };

        Thread t1 = new Thread(task, "worker-1");
        Thread t2 = new Thread(task, "worker-2");
        t1.start();
        t2.start();

        try {
            latch.await(2, TimeUnit.SECONDS);
        } catch (InterruptedException e) {
            fail("Test interrupted");
        }

        assertNotNull(thread1Formatter.get());
        assertNotNull(thread2Formatter.get());
        assertNotSame("Each thread must have its own SimpleDateFormat instance", thread1Formatter.get(), thread2Formatter.get());
    }

    @Test(expected = NullPointerException.class)
    public void getDateFormat_nullPattern_throwsException()
    {
        // SimpleDateFormat constructor throws NPE for null pattern; SafeSimpleDateFormat should propagate it.
        SafeSimpleDateFormat.getDateFormat(null);
    }

    /* --------------------------------------------------------------------- *
     *  Constructor behaviour
     * --------------------------------------------------------------------- */

    @Test
    public void constructor_initializesUnderlyingFormatterCorrectly()
    {
        String pattern = "yyyy/MM/dd HH:mm:ss.SSS";
        SafeSimpleDateFormat safe = new SafeSimpleDateFormat(pattern);
        SimpleDateFormat underlying = SafeSimpleDateFormat.getDateFormat(pattern);

        // Calendar must be cleared (all fields are zero)
        Calendar cal = underlying.getCalendar();
        assertTrue("Calendar should be cleared (no fields set)", cal.isSet(Calendar.YEAR) == false);

        // Lenient flag mirrors the cleared calendar's lenient state (default true)
        assertEquals("Lenient flag should be copied from cleared calendar", cal.isLenient(), underlying.isLenient());

        // Time zone must be the same as the cleared calendar's zone
        assertEquals("Time zone should be copied from cleared calendar", cal.getTimeZone(), underlying.getTimeZone());

        // Number format must have grouping disabled
        NumberFormat nf = underlying.getNumberFormat();
        assertFalse("NumberFormat grouping must be disabled", nf.isGroupingUsed());
    }

    /* --------------------------------------------------------------------- *
     *  format / parse delegations
     * --------------------------------------------------------------------- */

    @Test
    public void format_delegatesToUnderlyingSimpleDateFormat()
    {
        String pattern = "yyyy-MM-dd HH:mm";
        SafeSimpleDateFormat safe = new SafeSimpleDateFormat(pattern);
        StringBuffer sb = new StringBuffer();
        FieldPosition fp = new FieldPosition(0);
        safe.format(SAMPLE_DATE, sb, fp);

        SimpleDateFormat baseline = baselineSimpleDateFormat(pattern);
        String expected = baseline.format(SAMPLE_DATE);
        assertEquals("Formatted string must match SimpleDateFormat output", expected, sb.toString());
    }

    @Test
    public void parse_delegatesToUnderlyingSimpleDateFormat()
    {
        String pattern = "dd/MM/yyyy";
        SafeSimpleDateFormat safe = new SafeSimpleDateFormat(pattern);
        String text = "31/12/2025";

        ParsePosition pos = new ParsePosition(0);
        Date parsed = safe.parse(text, pos);
        assertNotNull("Parsed date must not be null", parsed);

        SimpleDateFormat baseline = baselineSimpleDateFormat(pattern);
        Date expected = baseline.parse(text, new ParsePosition(0));
        assertEquals("Parsed date must equal SimpleDateFormat result", expected, parsed);
    }

    /* --------------------------------------------------------------------- *
     *  Configuration setters – each should affect the underlying formatter
     * --------------------------------------------------------------------- */

    @Test
    public void setTimeZone_changesUnderlyingFormatter()
    {
        String pattern = "yyyyMMdd";
        SafeSimpleDateFormat safe = new SafeSimpleDateFormat(pattern);
        TimeZone utc = TimeZone.getTimeZone("UTC");
        safe.setTimeZone(utc);

        SimpleDateFormat underlying = SafeSimpleDateFormat.getDateFormat(pattern);
        assertEquals("Time zone must be updated on underlying formatter", utc, underlying.getTimeZone());
    }

    @Test
    public void setCalendar_changesUnderlyingFormatter()
    {
        String pattern = "yyyyMMdd";
        SafeSimpleDateFormat safe = new SafeSimpleDateFormat(pattern);
        Calendar cal = Calendar.getInstance(TimeZone.getTimeZone("GMT+2"));
        cal.set(2022, Calendar.FEBRUARY, 10);
        safe.setCalendar(cal);

        SimpleDateFormat underlying = SafeSimpleDateFormat.getDateFormat(pattern);
        assertSame("Calendar reference should be stored unchanged", cal, underlying.getCalendar());
    }

    @Test
    public void setNumberFormat_propagatesGroupingSetting()
    {
        String pattern = "yyyy";
        SafeSimpleDateFormat safe = new SafeSimpleDateFormat(pattern);
        NumberFormat nf = NumberFormat.getNumberInstance();
        nf.setGroupingUsed(true);
        safe.setNumberFormat(nf);

        SimpleDateFormat underlying = SafeSimpleDateFormat.getDateFormat(pattern);
        assertSame("NumberFormat reference must be stored unchanged", nf, underlying.getNumberFormat());
        assertTrue("Grouping flag must be true as set", underlying.getNumberFormat().isGroupingUsed());
    }

    @Test
    public void setLenient_propagatesToUnderlyingFormatter()
    {
        String pattern = "yyyyMMdd";
        SafeSimpleDateFormat safe = new SafeSimpleDateFormat(pattern);
        safe.setLenient(false);

        SimpleDateFormat underlying = SafeSimpleDateFormat.getDateFormat(pattern);
        assertFalse("Lenient flag must be false after setter", underlying.isLenient());
    }

    @Test
    public void setDateFormatSymbols_propagates()
    {
        String pattern = "MMM dd, yyyy";
        SafeSimpleDateFormat safe = new SafeSimpleDateFormat(pattern);
        DateFormatSymbols symbols = new DateFormatSymbols(Locale.GERMAN);
        safe.setDateFormatSymbols(symbols);

        SimpleDateFormat underlying = SafeSimpleDateFormat.getDateFormat(pattern);
        assertSame("DateFormatSymbols reference must be stored unchanged", symbols, underlying.getDateFormatSymbols());
    }

    @Test
    public void set2DigitYearStart_propagates()
    {
        String pattern = "yyMMdd";
        SafeSimpleDateFormat safe = new SafeSimpleDateFormat(pattern);
        Calendar cal = Calendar.getInstance();
        cal.set(1950, Calendar.JANUARY, 1);
        Date start = cal.getTime();
        safe.set2DigitYearStart(start);

        SimpleDateFormat underlying = SafeSimpleDateFormat.getDateFormat(pattern);
        assertEquals("2‑digit year start must be the date we set", start, underlying.get2DigitYearStart());
    }

    /* --------------------------------------------------------------------- *
     *  Object contract methods
     * --------------------------------------------------------------------- */

    @Test
    public void toString_returnsOriginalPattern()
    {
        String pattern = "MM-dd-yyyy";
        SafeSimpleDateFormat safe = new SafeSimpleDateFormat(pattern);
        assertEquals("toString must return the original format string", pattern, safe.toString());
    }

    @Test
    public void equals_delegatesToUnderlyingFormatter()
    {
        String pattern = "yyyyMMdd";
        SafeSimpleDateFormat safe = new SafeSimpleDateFormat(pattern);
        SimpleDateFormat other = new SimpleDateFormat(pattern);
        assertTrue("equals should delegate to underlying formatter", safe.equals(other));

        SimpleDateFormat different = new SimpleDateFormat("ddMMyyyy");
        assertFalse("Different pattern should not be equal", safe.equals(different));
    }

    @Test
    public void hashCode_delegatesToUnderlyingFormatter()
    {
        String pattern = "yyyyMMdd";
        SafeSimpleDateFormat safe = new SafeSimpleDateFormat(pattern);
        SimpleDateFormat underlying = SafeSimpleDateFormat.getDateFormat(pattern);
        assertEquals("hashCode must be that of the underlying formatter", underlying.hashCode(), safe.hashCode());
    }

    /* --------------------------------------------------------------------- *
     *  Integration style test – formatting & parsing after configuration changes
     * --------------------------------------------------------------------- */

    @Test
    public void fullCycle_formatParseAfterChangingConfiguration()
    {
        String pattern = "yyyy-MM-dd HH:mm:ss Z";
        SafeSimpleDateFormat safe = new SafeSimpleDateFormat(pattern);

        // Change time‑zone to UTC+5
        TimeZone tz = TimeZone.getTimeZone("GMT+05:00");
        safe.setTimeZone(tz);
        safe.setLenient(false);

        // Format
        String formatted = safe.format(SAMPLE_DATE, new StringBuffer(), new FieldPosition(0)).toString();

        // Parse back
        ParsePosition pos = new ParsePosition(0);
        Date parsed = safe.parse(formatted, pos);
        assertNotNull("Parsed date must not be null after full cycle", parsed);
        assertEquals("Parsed date must equal original date (epoch milliseconds)", SAMPLE_DATE.getTime(), parsed.getTime());
    }
}
