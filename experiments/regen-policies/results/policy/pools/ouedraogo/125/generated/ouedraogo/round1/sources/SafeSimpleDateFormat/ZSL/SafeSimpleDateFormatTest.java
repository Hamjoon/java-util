package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.text.*;
import java.util.*;
import java.util.concurrent.*;

public class SafeSimpleDateFormatTest {

    @Test
    public void testGetDateFormatCachingSameThread() {
        SimpleDateFormat f1 = SafeSimpleDateFormat.getDateFormat("yyyy-MM-dd");
        SimpleDateFormat f2 = SafeSimpleDateFormat.getDateFormat("yyyy-MM-dd");
        assertSame("Same format string should return the same SimpleDateFormat instance within a thread", f1, f2);
    }

    @Test
    public void testGetDateFormatDifferentPatterns() {
        SimpleDateFormat f1 = SafeSimpleDateFormat.getDateFormat("yyyy-MM-dd");
        SimpleDateFormat f2 = SafeSimpleDateFormat.getDateFormat("MM/dd/yyyy");
        assertNotSame("Different pattern strings should produce different SimpleDateFormat instances", f1, f2);
    }

    @Test
    public void testThreadLocalIsolation() throws Exception {
        final CountDownLatch latch = new CountDownLatch(2);
        final SimpleDateFormat[] refs = new SimpleDateFormat[2];

        Runnable task = () -> {
            refs[Thread.currentThread().getName().equals("t0") ? 0 : 1] = SafeSimpleDateFormat.getDateFormat("yyyy-MM-dd");
            latch.countDown();
        };

        Thread t0 = new Thread(task, "t0");
        Thread t1 = new Thread(task, "t1");
        t0.start();
        t1.start();
        latch.await();

        assertNotNull(refs[0]);
        assertNotNull(refs[1]);
        assertNotSame("ThreadLocal should isolate SimpleDateFormat instances per thread", refs[0], refs[1]);
    }

    @Test
    public void testFormatAndParseRoundTrip() throws Exception {
        SafeSimpleDateFormat sdf = new SafeSimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss'Z'");
        sdf.setTimeZone(TimeZone.getTimeZone("UTC"));
        Calendar cal = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
        cal.clear();
        cal.set(2021, Calendar.MARCH, 15, 12, 30, 45);
        Date original = cal.getTime();

        String formatted = sdf.format(original, new StringBuffer(), new FieldPosition(0)).toString();
        assertEquals("2021-03-15T12:30:45Z", formatted);

        ParsePosition pos = new ParsePosition(0);
        Date parsed = sdf.parse(formatted, pos);
        assertNotNull(parsed);
        assertEquals(0, pos.getIndex());
        assertEquals(original, parsed);
    }

    @Test
    public void testSetTimeZoneAffectsFormatting() {
        SafeSimpleDateFormat sdf = new SafeSimpleDateFormat("yyyy-MM-dd HH:mm:ss Z");
        sdf.setTimeZone(TimeZone.getTimeZone("UTC"));
        Date epoch = new Date(0L); // 1970-01-01 00:00:00 UTC
        String result = sdf.format(epoch, new StringBuffer(), new FieldPosition(0)).toString();
        assertThat(result, startsWith("1970-01-01 00:00:00"));
        assertThat(result, endsWith("+0000"));
    }

    @Test
    public void testSetLenientParsing() throws Exception {
        SafeSimpleDateFormat sdf = new SafeSimpleDateFormat("yyyy-MM-dd");
        sdf.setLenient(true);
        ParsePosition posLenient = new ParsePosition(0);
        Date dLenient = sdf.parse("2020-02-30", posLenient);
        assertNotNull(dLenient);
        Calendar cal = Calendar.getInstance();
        cal.setTime(dLenient);
        // 2020-02-30 with lenient rolls over to 2020-03-01
        assertEquals(2020, cal.get(Calendar.YEAR));
        assertEquals(Calendar.MARCH, cal.get(Calendar.MONTH));
        assertEquals(1, cal.get(Calendar.DAY_OF_MONTH));

        sdf.setLenient(false);
        ParsePosition posStrict = new ParsePosition(0);
        Date dStrict = sdf.parse("2020-02-30", posStrict);
        assertNull(dStrict);
        assertTrue("Error index should be set for non‑lenient parse failure", posStrict.getErrorIndex() > 0);
    }

    @Test
    public void testSetDateFormatSymbols() throws Exception {
        DateFormatSymbols symbols = new DateFormatSymbols();
        String[] customMonths = new String[]{
                "Zero", "One", "Two", "Three", "Four", "Five",
                "Six", "Seven", "Eight", "Nine", "Ten", "Eleven"
        };
        symbols.setMonths(customMonths);
        SafeSimpleDateFormat sdf = new SafeSimpleDateFormat("MMMM dd, yyyy");
        sdf.setDateFormatSymbols(symbols);

        Calendar cal = Calendar.getInstance();
        cal.clear();
        cal.set(2021, Calendar.MARCH, 15); // month index 2 -> "Two"
        Date date = cal.getTime();

        String formatted = sdf.format(date, new StringBuffer(), new FieldPosition(0)).toString();
        assertEquals("Two 15, 2021", formatted);
    }

    @Test
    public void testSet2DigitYearStartParsing() throws Exception {
        SafeSimpleDateFormat sdf = new SafeSimpleDateFormat("yy-MM-dd");
        // Set start of 2‑digit year window to 2000‑01‑01
        SimpleDateFormat parser = new SimpleDateFormat("yyyy-MM-dd");
        Date start = parser.parse("2000-01-01");
        sdf.set2DigitYearStart(start);

        ParsePosition pos = new ParsePosition(0);
        Date parsed = sdf.parse("99-01-01", pos);
        assertNotNull(parsed);
        Calendar cal = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
        cal.setTime(parsed);
        assertEquals(2099, cal.get(Calendar.YEAR));
        assertEquals(Calendar.JANUARY, cal.get(Calendar.MONTH));
        assertEquals(1, cal.get(Calendar.DAY_OF_MONTH));
    }

    @Test
    public void testEqualsAndHashCode() {
        SafeSimpleDateFormat safe = new SafeSimpleDateFormat("yyyy-MM-dd");
        SimpleDateFormat plain = new SimpleDateFormat("yyyy-MM-dd");
        SimpleDateFormat different = new SimpleDateFormat("MM/dd/yyyy");

        assertTrue("SafeSimpleDateFormat should be equal to SimpleDateFormat with same pattern", safe.equals(plain));
        assertFalse("SafeSimpleDateFormat should not be equal to SimpleDateFormat with different pattern", safe.equals(different));

        assertEquals("Hash codes should be delegated to the underlying SimpleDateFormat", plain.hashCode(), safe.hashCode());
    }

    @Test
    public void testToStringReturnsPattern() {
        String pattern = "dd/MM/yyyy HH:mm";
        SafeSimpleDateFormat sdf = new SafeSimpleDateFormat(pattern);
        assertEquals(pattern, sdf.toString());
    }

    @Test
    public void testSetNumberFormatDoesNotBreakFormatting() {
        SafeSimpleDateFormat sdf = new SafeSimpleDateFormat("yyyy-MM-dd");
        NumberFormat nf = NumberFormat.getInstance();
        nf.setGroupingUsed(true); // enable grouping (should have no effect on date formatting)
        sdf.setNumberFormat(nf);

        Calendar cal = Calendar.getInstance();
        cal.clear();
        cal.set(2022, Calendar.JANUARY, 5);
        Date date = cal.getTime();

        String formatted = sdf.format(date, new StringBuffer(), new FieldPosition(0)).toString();
        assertEquals("2022-01-05", formatted);
    }
}
