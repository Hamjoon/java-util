package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;
import java.text.*;
import java.util.*;
import java.util.concurrent.*;

public class SafeSimpleDateFormatTest {

    // -----------------------------------------------------------------
    // 1.  Public API extraction (for reference only)
    // -----------------------------------------------------------------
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

    // -----------------------------------------------------------------
    // 2.  Basic functional tests for each method
    // -----------------------------------------------------------------

    @Test
    public void testGetDateFormat_returnsSameInstanceWithinThread() {
        SimpleDateFormat fmt1 = SafeSimpleDateFormat.getDateFormat("yyyy-MM-dd");
        SimpleDateFormat fmt2 = SafeSimpleDateFormat.getDateFormat("yyyy-MM-dd");
        assertSame("Same format string should yield same SimpleDateFormat instance in the same thread", fmt1, fmt2);
    }

    @Test
    public void testConstructorInitialisesWithPattern() {
        SafeSimpleDateFormat safe = new SafeSimpleDateFormat("yyyy/MM/dd");
        String result = safe.format(new Date(0L), new StringBuffer(), new FieldPosition(0)).toString();
        // 0L is 1970‑01‑01 UTC, but SimpleDateFormat uses the default TimeZone.
        // We just verify that formatting does not throw and produces a non‑empty string.
        assertNotNull(result);
        assertFalse(result.isEmpty());
    }

    @Test
    public void testFormatDelegatesToSimpleDateFormat() throws Exception {
        SafeSimpleDateFormat safe = new SafeSimpleDateFormat("yyyyMMdd");
        Date date = new GregorianCalendar(2023, Calendar.MARCH, 15).getTime();
        StringBuffer sb = new StringBuffer();
        FieldPosition fp = new FieldPosition(0);
        safe.format(date, sb, fp);
        assertEquals("20230315", sb.toString());
    }

    @Test
    public void testParseDelegatesToSimpleDateFormat() {
        SafeSimpleDateFormat safe = new SafeSimpleDateFormat("dd-MM-yyyy");
        ParsePosition pos = new ParsePosition(0);
        Date d = safe.parse("01-12-2025", pos);
        Calendar cal = Calendar.getInstance();
        cal.clear();
        cal.set(2025, Calendar.DECEMBER, 1);
        assertEquals(cal.getTime(), d);
        assertEquals(10, pos.getIndex()); // full string consumed
    }

    @Test
    public void testSetTimeZoneAffectsFormatting() {
        SafeSimpleDateFormat safe = new SafeSimpleDateFormat("yyyy-MM-dd HH:mm");
        TimeZone tz = TimeZone.getTimeZone("UTC");
        safe.setTimeZone(tz);
        Calendar cal = Calendar.getInstance(tz);
        cal.clear();
        cal.set(2022, Calendar.JANUARY, 2, 3, 4);
        Date date = cal.getTime();
        String formatted = safe.format(date, new StringBuffer(), new FieldPosition(0)).toString();
        assertTrue("Formatted string should contain UTC hour 03", formatted.contains("03:"));
    }

    @Test
    public void testSetCalendarAffectsParsing() {
        SafeSimpleDateFormat safe = new SafeSimpleDateFormat("yyyy-MM-dd");
        Calendar cal = Calendar.getInstance();
        cal.clear();
        cal.set(2000, Calendar.JANUARY, 1);
        safe.setCalendar(cal);
        ParsePosition pos = new ParsePosition(0);
        Date d = safe.parse("1999-12-31", pos);
        cal.setTime(d);
        assertEquals(1999, cal.get(Calendar.YEAR));
        assertEquals(Calendar.DECEMBER, cal.get(Calendar.MONTH));
        assertEquals(31, cal.get(Calendar.DAY_OF_MONTH));
    }

    @Test
    public void testSetNumberFormatDisablesGrouping() {
        SafeSimpleDateFormat safe = new SafeSimpleDateFormat("yyyyMMdd");
        NumberFormat nf = NumberFormat.getInstance();
        nf.setGroupingUsed(true);
        safe.setNumberFormat(nf);
        // The grouping flag is stored inside SimpleDateFormat; we verify that it does not affect date formatting.
        Date date = new GregorianCalendar(2021, Calendar.AUGUST, 9).getTime();
        String formatted = safe.format(date, new StringBuffer(), new FieldPosition(0)).toString();
        assertEquals("20210809", formatted);
    }

    @Test
    public void testSetLenientChangesParsingBehaviour() {
        SafeSimpleDateFormat safe = new SafeSimpleDateFormat("yyyy-MM-dd");
        safe.setLenient(false);
        ParsePosition pos = new ParsePosition(0);
        Date d = safe.parse("2021-02-30", pos); // invalid date
        assertNull("Strict parsing should return null for impossible date", d);
        assertEquals(0, pos.getErrorIndex());

        safe.setLenient(true);
        pos = new ParsePosition(0);
        d = safe.parse("2021-02-30", pos);
        assertNotNull("Lenient parsing should roll over to next month", d);
    }

    @Test
    public void testSetDateFormatSymbolsAffectsMonthNames() {
        SafeSimpleDateFormat safe = new SafeSimpleDateFormat("MMM dd, yyyy");
        DateFormatSymbols symbols = new DateFormatSymbols(Locale.US);
        String[] shortMonths = symbols.getShortMonths();
        shortMonths[0] = "Jnn"; // corrupt January abbreviation
        symbols.setShortMonths(shortMonths);
        safe.setDateFormatSymbols(symbols);
        Calendar cal = Calendar.getInstance();
        cal.clear();
        cal.set(2022, Calendar.JANUARY, 15);
        String formatted = safe.format(cal.getTime(), new StringBuffer(), new FieldPosition(0)).toString();
        assertTrue("Custom month abbreviation should appear", formatted.startsWith("Jnn"));
    }

    @Test
    public void testSet2DigitYearStartChangesCenturyInterpretation() {
        SafeSimpleDateFormat safe = new SafeSimpleDateFormat("yyMMdd");
        Calendar start = Calendar.getInstance();
        start.clear();
        start.set(1950, Calendar.JANUARY, 1);
        safe.set2DigitYearStart(start.getTime());

        ParsePosition pos = new ParsePosition(0);
        Date d = safe.parse("49-12-31", pos); // 49 should be interpreted as 2049 because start is 1950
        Calendar cal = Calendar.getInstance();
        cal.setTime(d);
        assertEquals(2049, cal.get(Calendar.YEAR));
    }

    @Test
    public void testToStringReturnsPattern() {
        SafeSimpleDateFormat safe = new SafeSimpleDateFormat("dd/MM/yyyy");
        assertEquals("dd/MM/yyyy", safe.toString());
    }

    @Test
    public void testEqualsAndHashCodeDelegateToSimpleDateFormat() {
        SafeSimpleDateFormat safe1 = new SafeSimpleDateFormat("yyyyMMdd");
        SafeSimpleDateFormat safe2 = new SafeSimpleDateFormat("yyyyMMdd");
        SimpleDateFormat sdf = new SimpleDateFormat("yyyyMMdd");

        // equals should be false when comparing SafeSimpleDateFormat to another SafeSimpleDateFormat
        // because SimpleDateFormat.equals expects a SimpleDateFormat, not a SafeSimpleDateFormat.
        assertFalse(safe1.equals(safe2));

        // equals should be true when comparing to the underlying SimpleDateFormat instance.
        assertTrue(safe1.equals(sdf));

        // hashCode should match the underlying SimpleDateFormat's hashCode
        assertEquals(sdf.hashCode(), safe1.hashCode());
    }

    // -----------------------------------------------------------------
    // 3.  Edge‑case and exception handling tests
    // -----------------------------------------------------------------

    @Test(expected = NullPointerException.class)
    public void testGetDateFormat_NullPatternThrowsNPE() {
        SafeSimpleDateFormat.getDateFormat(null);
    }

    @Test(expected = NullPointerException.class)
    public void testConstructor_NullPatternThrowsNPE() {
        new SafeSimpleDateFormat(null);
    }

    @Test(expected = NullPointerException.class)
    public void testFormat_NullDateThrowsNPE() {
        SafeSimpleDateFormat safe = new SafeSimpleDateFormat("yyyy");
        safe.format(null, new StringBuffer(), new FieldPosition(0));
    }

    @Test(expected = NullPointerException.class)
    public void testParse_NullSourceThrowsNPE() {
        SafeSimpleDateFormat safe = new SafeSimpleDateFormat("yyyy");
        safe.parse(null, new ParsePosition(0));
    }

    @Test(expected = NullPointerException.class)
    public void testSetTimeZone_NullThrowsNPE() {
        SafeSimpleDateFormat safe = new SafeSimpleDateFormat("yyyy");
        safe.setTimeZone(null);
    }

    @Test(expected = NullPointerException.class)
    public void testSetCalendar_NullThrowsNPE() {
        SafeSimpleDateFormat safe = new SafeSimpleDateFormat("yyyy");
        safe.setCalendar(null);
    }

    @Test(expected = NullPointerException.class)
    public void testSetNumberFormat_NullThrowsNPE() {
        SafeSimpleDateFormat safe = new SafeSimpleDateFormat("yyyy");
        safe.setNumberFormat(null);
    }

    @Test(expected = NullPointerException.class)
    public void testSetDateFormatSymbols_NullThrowsNPE() {
        SafeSimpleDateFormat safe = new SafeSimpleDateFormat("yyyy");
        safe.setDateFormatSymbols(null);
    }

    @Test(expected = NullPointerException.class)
    public void testSet2DigitYearStart_NullThrowsNPE() {
        SafeSimpleDateFormat safe = new SafeSimpleDateFormat("yyyy");
        safe.set2DigitYearStart(null);
    }

    @Test
    public void testThreadLocalIsolation() throws Exception {
        Callable<SimpleDateFormat> task = () -> SafeSimpleDateFormat.getDateFormat("yyyyMMdd");
        ExecutorService exec = Executors.newFixedThreadPool(2);
        Future<SimpleDateFormat> f1 = exec.submit(task);
        Future<SimpleDateFormat> f2 = exec.submit(task);
        SimpleDateFormat fmt1 = f1.get();
        SimpleDateFormat fmt2 = f2.get();

        // In different threads the underlying SimpleDateFormat instances should NOT be the same object
        assertNotSame("Different threads must have distinct SimpleDateFormat instances", fmt1, fmt2);
        exec.shutdownNow();
    }

    @Test
    public void testRepeatedCallsSameThreadReturnSameInstanceEvenAfterMutations() {
        SimpleDateFormat fmt1 = SafeSimpleDateFormat.getDateFormat("yyyyMMdd");
        fmt1.setLenient(false);
        SimpleDateFormat fmt2 = SafeSimpleDateFormat.getDateFormat("yyyyMMdd");
        assertSame("Same thread should still return the same instance after mutation", fmt1, fmt2);
        assertFalse(fmt2.isLenient());
    }
}
