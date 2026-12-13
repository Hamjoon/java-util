package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

import java.text.*;
import java.util.*;
import java.util.concurrent.*;

public class SafeSimpleDateFormatTest {

    /* ----------------------------------------------------------------------
     * Helper methods
     * ---------------------------------------------------------------------- */
    private Date makeDate(int year, int month, int day, int hour, int minute, int second) {
        Calendar cal = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
        cal.clear();
        cal.set(year, month, day, hour, minute, second);
        return cal.getTime();
    }

    /* ----------------------------------------------------------------------
     * 1. getDateFormat(String)
     * ---------------------------------------------------------------------- */
    @Test
    public void testGetDateFormatCreatesAndCachesFormatter() {
        String pattern = "yyyy-MM-dd";
        SimpleDateFormat sdf1 = SafeSimpleDateFormat.getDateFormat(pattern);
        SimpleDateFormat sdf2 = SafeSimpleDateFormat.getDateFormat(pattern);
        assertNotNull(sdf1);
        assertSame("Same pattern should return the same instance per thread",
                sdf1, sdf2);
        assertEquals(pattern, sdf1.toPattern());
    }

    @Test(expected = NullPointerException.class)
    public void testGetDateFormatNullPatternThrowsNPE() {
        SafeSimpleDateFormat.getDateFormat(null);
    }

    /* ----------------------------------------------------------------------
     * 2. Constructor SafeSimpleDateFormat(String)
     * ---------------------------------------------------------------------- */
    @Test
    public void testConstructorInitializesUnderlyingFormatter() {
        String pattern = "dd/MM/yyyy";
        SafeSimpleDateFormat ssdf = new SafeSimpleDateFormat(pattern);
        // The toString() method returns the pattern, confirming constructor stored it.
        assertEquals(pattern, ssdf.toString());
    }

    @Test(expected = NullPointerException.class)
    public void testConstructorNullPatternThrowsNPE() {
        new SafeSimpleDateFormat(null);
    }

    /* ----------------------------------------------------------------------
     * 3. format(Date, StringBuffer, FieldPosition)
     * ---------------------------------------------------------------------- */
    @Test
    public void testFormatProducesExpectedString() {
        String pattern = "yyyy/MM/dd HH:mm:ss";
        SafeSimpleDateFormat ssdf = new SafeSimpleDateFormat(pattern);
        Date date = makeDate(2023, Calendar.MARCH, 15, 13, 45, 30);
        StringBuffer sb = new StringBuffer();
        FieldPosition fp = new FieldPosition(DateFormat.YEAR_FIELD);
        ssdf.format(date, sb, fp);
        assertEquals("2023/03/15 13:45:30", sb.toString());
    }

    @Test(expected = NullPointerException.class)
    public void testFormatNullDateThrowsNPE() {
        SafeSimpleDateFormat ssdf = new SafeSimpleDateFormat("yyyy");
        ssdf.format(null, new StringBuffer(), new FieldPosition(0));
    }

    /* ----------------------------------------------------------------------
     * 4. parse(String, ParsePosition)
     * ---------------------------------------------------------------------- */
    @Test
    public void testParseValidStringReturnsCorrectDate() throws ParseException {
        String pattern = "yyyy-MM-dd";
        SafeSimpleDateFormat ssdf = new SafeSimpleDateFormat(pattern);
        String text = "2021-12-31";
        ParsePosition pos = new ParsePosition(0);
        Date parsed = ssdf.parse(text, pos);
        Calendar cal = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
        cal.clear();
        cal.set(2021, Calendar.DECEMBER, 31);
        assertEquals(cal.getTime(), parsed);
        assertEquals(text.length(), pos.getIndex());
    }

    @Test
    public void testParseInvalidStringLeavesParsePositionUnchangedAndReturnsNull() {
        SafeSimpleDateFormat ssdf = new SafeSimpleDateFormat("yyyy-MM-dd");
        ParsePosition pos = new ParsePosition(0);
        Date result = ssdf.parse("invalid-date", pos);
        assertNull(result);
        assertEquals(0, pos.getErrorIndex());
    }

    @Test(expected = NullPointerException.class)
    public void testParseNullSourceThrowsNPE() {
        SafeSimpleDateFormat ssdf = new SafeSimpleDateFormat("yyyy");
        ssdf.parse(null, new ParsePosition(0));
    }

    /* ----------------------------------------------------------------------
     * 5. setTimeZone(TimeZone)
     * ---------------------------------------------------------------------- */
    @Test
    public void testSetTimeZoneAffectsFormatting() {
        SafeSimpleDateFormat ssdf = new SafeSimpleDateFormat("yyyy-MM-dd HH:mm Z");
        TimeZone tz = TimeZone.getTimeZone("America/New_York");
        ssdf.setTimeZone(tz);
        Date date = makeDate(2022, Calendar.JANUARY, 1, 12, 0, 0);
        String formatted = ssdf.format(date, new StringBuffer(), new FieldPosition(0)).toString();
        // The offset for EST (UTC-5) at that date is -0500
        assertThat(formatted, endsWith(" -0500"));
    }

    @Test(expected = NullPointerException.class)
    public void testSetTimeZoneNullThrowsNPE() {
        SafeSimpleDateFormat ssdf = new SafeSimpleDateFormat("yyyy");
        ssdf.setTimeZone(null);
    }

    /* ----------------------------------------------------------------------
     * 6. setCalendar(Calendar)
     * ---------------------------------------------------------------------- */
    @Test
    public void testSetCalendarChangesLeniency() {
        SafeSimpleDateFormat ssdf = new SafeSimpleDateFormat("yyyy-MM-dd");
        Calendar cal = Calendar.getInstance();
        cal.setLenient(false);
        ssdf.setCalendar(cal);
        // Parsing an invalid date should now fail (return null) because lenient is false.
        ParsePosition pos = new ParsePosition(0);
        Date result = ssdf.parse("2021-02-30", pos); // Feb 30 is invalid
        assertNull(result);
        assertThat(pos.getErrorIndex(), greaterThanOrEqualTo(0));
    }

    @Test(expected = NullPointerException.class)
    public void testSetCalendarNullThrowsNPE() {
        SafeSimpleDateFormat ssdf = new SafeSimpleDateFormat("yyyy");
        ssdf.setCalendar(null);
    }

    /* ----------------------------------------------------------------------
     * 7. setNumberFormat(NumberFormat)
     * ---------------------------------------------------------------------- */
    @Test
    public void testSetNumberFormatDisablesGrouping() {
        SafeSimpleDateFormat ssdf = new SafeSimpleDateFormat("yyyy-MM-dd");
        NumberFormat nf = NumberFormat.getInstance();
        nf.setGroupingUsed(true); // grouping on by default
        ssdf.setNumberFormat(nf);
        // Formatting a date should ignore grouping (no effect on date format, just ensure no exception)
        String out = ssdf.format(makeDate(2020, Calendar.JUNE, 5, 0, 0, 0), new StringBuffer(), new FieldPosition(0)).toString();
        assertEquals("2020-06-05", out);
    }

    @Test(expected = NullPointerException.class)
    public void testSetNumberFormatNullThrowsNPE() {
        SafeSimpleDateFormat ssdf = new SafeSimpleDateFormat("yyyy");
        ssdf.setNumberFormat(null);
    }

    /* ----------------------------------------------------------------------
     * 8. setLenient(boolean)
     * ---------------------------------------------------------------------- */
    @Test
    public void testSetLenientAffectsParsingOfInvalidDate() {
        SafeSimpleDateFormat ssdf = new SafeSimpleDateFormat("yyyy-MM-dd");
        ssdf.setLenient(true);
        ParsePosition pos = new ParsePosition(0);
        Date d = ssdf.parse("2021-02-30", pos); // Feb 30 rolls over to Mar 2 when lenient
        assertNotNull(d);
        Calendar cal = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
        cal.clear();
        cal.set(2021, Calendar.MARCH, 2);
        assertEquals(cal.getTime(), d);
    }

    /* ----------------------------------------------------------------------
     * 9. setDateFormatSymbols(DateFormatSymbols)
     * ---------------------------------------------------------------------- */
    @Test
    public void testSetDateFormatSymbolsChangesMonthNames() {
        SafeSimpleDateFormat ssdf = new SafeSimpleDateFormat("MMM dd, yyyy");
        DateFormatSymbols symbols = new DateFormatSymbols();
        String[] shortMonths = {"J","F","M","A","M","J","J","A","S","O","N","D"};
        symbols.setShortMonths(shortMonths);
        ssdf.setDateFormatSymbols(symbols);
        Date date = makeDate(2021, Calendar.JUNE, 15, 0, 0, 0);
        String formatted = ssdf.format(date, new StringBuffer(), new FieldPosition(0)).toString();
        assertEquals("J 15, 2021", formatted);
    }

    @Test(expected = NullPointerException.class)
    public void testSetDateFormatSymbolsNullThrowsNPE() {
        SafeSimpleDateFormat ssdf = new SafeSimpleDateFormat("yyyy");
        ssdf.setDateFormatSymbols(null);
    }

    /* ----------------------------------------------------------------------
     * 10. set2DigitYearStart(Date)
     * ---------------------------------------------------------------------- */
    @Test
    public void testSet2DigitYearStartInfluencesTwoDigitParsing() {
        SafeSimpleDateFormat ssdf = new SafeSimpleDateFormat("yy-MM-dd");
        // Set start to Jan 1 2000 => 00-99 maps to 2000-2099
        Calendar startCal = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
        startCal.clear();
        startCal.set(2000, Calendar.JANUARY, 1);
        ssdf.set2DigitYearStart(startCal.getTime());

        ParsePosition pos = new ParsePosition(0);
        Date d = ssdf.parse("99-12-31", pos);
        Calendar expected = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
        expected.clear();
        expected.set(2099, Calendar.DECEMBER, 31);
        assertEquals(expected.getTime(), d);
    }

    @Test(expected = NullPointerException.class)
    public void testSet2DigitYearStartNullThrowsNPE() {
        SafeSimpleDateFormat ssdf = new SafeSimpleDateFormat("yy-MM-dd");
        ssdf.set2DigitYearStart(null);
    }

    /* ----------------------------------------------------------------------
     * 11. toString()
     * ---------------------------------------------------------------------- */
    @Test
    public void testToStringReturnsPattern() {
        String pattern = "EEE, d MMM yyyy HH:mm:ss Z";
        SafeSimpleDateFormat ssdf = new SafeSimpleDateFormat(pattern);
        assertEquals(pattern, ssdf.toString());
    }

    /* ----------------------------------------------------------------------
     * 12. equals(Object) and hashCode()
     * ---------------------------------------------------------------------- */
    @Test
    public void testEqualsAndHashCodeDelegateToUnderlyingFormatter() {
        String pattern = "yyyyMMdd";
        SafeSimpleDateFormat ssdf1 = new SafeSimpleDateFormat(pattern);
        SafeSimpleDateFormat ssdf2 = new SafeSimpleDateFormat(pattern);
        SimpleDateFormat sdf = new SimpleDateFormat(pattern);

        // Equality with another SafeSimpleDateFormat with same pattern
        assertTrue(ssdf1.equals(ssdf2));
        assertEquals(ssdf1.hashCode(), ssdf2.hashCode());

        // Equality with a SimpleDateFormat having the same pattern
        assertTrue(ssdf1.equals(sdf));
        assertEquals(ssdf1.hashCode(), sdf.hashCode());

        // Different pattern => not equal
        SafeSimpleDateFormat ssdfDiff = new SafeSimpleDateFormat("dd/MM/yyyy");
        assertFalse(ssdf1.equals(ssdfDiff));
    }

    @Test
    public void testEqualsWithNonDateFormatObjectReturnsFalse() {
        SafeSimpleDateFormat ssdf = new SafeSimpleDateFormat("yyyy");
        assertFalse(ssdf.equals("some string"));
    }

    /* ----------------------------------------------------------------------
     * 13. Thread‑local caching behaviour (additional edge case)
     * ---------------------------------------------------------------------- */
    @Test
    public void testThreadLocalCacheIsPerThread() throws Exception {
        final String pattern = "yyyy-MM-dd";
        final Set<SimpleDateFormat> thread1Set = ConcurrentHashMap.newKeySet();
        final Set<SimpleDateFormat> thread2Set = ConcurrentHashMap.newKeySet();

        Runnable task1 = () -> {
            for (int i = 0; i < 5; i++) {
                thread1Set.add(SafeSimpleDateFormat.getDateFormat(pattern));
            }
        };
        Runnable task2 = () -> {
            for (int i = 0; i < 5; i++) {
                thread2Set.add(SafeSimpleDateFormat.getDateFormat(pattern));
            }
        };

        Thread t1 = new Thread(task1);
        Thread t2 = new Thread(task2);
        t1.start(); t2.start();
        t1.join(); t2.join();

        // Each thread should have exactly one instance, but the two instances are NOT the same (different thread locals)
        assertEquals(1, thread1Set.size());
        assertEquals(1, thread2Set.size());
        assertNotSame(thread1Set.iterator().next(), thread2Set.iterator().next());
    }
}
