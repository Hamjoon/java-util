package com.cedarsoftware.util;

import com.cedarsoftware.util.SafeSimpleDateFormat;
import org.junit.Test;
import java.text.*;
import java.util.*;
import static org.junit.Assert.*;

public class SafeSimpleDateFormatTest {

    /* -------------------------------------------------------------
     *  getDateFormat() – caching and thread‑local isolation
     * ------------------------------------------------------------- */
    @Test
    public void testGetDateFormatCachingSameThread() {
        SimpleDateFormat sdf1 = SafeSimpleDateFormat.getDateFormat("yyyy-MM-dd");
        SimpleDateFormat sdf2 = SafeSimpleDateFormat.getDateFormat("yyyy-MM-dd");
        assertSame("Same thread should receive the same SimpleDateFormat instance", sdf1, sdf2);
    }

    @Test
    public void testGetDateFormatThreadIsolation() throws Exception {
        final SimpleDateFormat[] otherThreadFormatter = new SimpleDateFormat[1];
        Thread t = new Thread(() -> otherThreadFormatter[0] = SafeSimpleDateFormat.getDateFormat("yyyy-MM-dd"));
        t.start();
        t.join();

        SimpleDateFormat mainThreadFormatter = SafeSimpleDateFormat.getDateFormat("yyyy-MM-dd");
        assertNotSame("Different threads must have distinct SimpleDateFormat instances", mainThreadFormatter, otherThreadFormatter[0]);
    }

    /* -------------------------------------------------------------
     *  Constructor – internal SimpleDateFormat is correctly initialised
     * ------------------------------------------------------------- */
    @Test
    public void testConstructorInitialisesUnderlyingFormatter() {
        SafeSimpleDateFormat ssdf = new SafeSimpleDateFormat("yyyy-MM-dd");
        Calendar cal = Calendar.getInstance();
        cal.clear();
        cal.set(2023, Calendar.JANUARY, 15);
        Date date = cal.getTime();

        // Expected using a plain SimpleDateFormat with default settings
        SimpleDateFormat plain = new SimpleDateFormat("yyyy-MM-dd");
        String expected = plain.format(date);

        String actual = ssdf.format(date, new StringBuffer(), new FieldPosition(0)).toString();
        assertEquals("Formatted output must match a regular SimpleDateFormat", expected, actual);
    }

    /* -------------------------------------------------------------
     *  format(Date, StringBuffer, FieldPosition)
     * ------------------------------------------------------------- */
    @Test
    public void testFormatProducesCorrectString() {
        SafeSimpleDateFormat ssdf = new SafeSimpleDateFormat("dd MMM yyyy");
        Calendar cal = Calendar.getInstance();
        cal.clear();
        cal.set(2021, Calendar.AUGUST, 9);
        Date date = cal.getTime();

        String result = ssdf.format(date, new StringBuffer(), new FieldPosition(0)).toString();
        assertEquals("09 Aug 2021", result);
    }

    @Test(expected = NullPointerException.class)
    public void testFormatWithNullDateThrowsNPE() {
        SafeSimpleDateFormat ssdf = new SafeSimpleDateFormat("yyyy");
        ssdf.format(null, new StringBuffer(), new FieldPosition(0));
    }

    /* -------------------------------------------------------------
     *  parse(String, ParsePosition)
     * ------------------------------------------------------------- */
    @Test
    public void testParseValidString() {
        SafeSimpleDateFormat ssdf = new SafeSimpleDateFormat("yyyy-MM-dd");
        String source = "2022-12-31";
        ParsePosition pos = new ParsePosition(0);
        Date parsed = ssdf.parse(source, pos);

        Calendar expected = Calendar.getInstance();
        expected.clear();
        expected.set(2022, Calendar.DECEMBER, 31);
        assertEquals(expected.getTime(), parsed);
        assertEquals("ParsePosition index should be advanced to end of parsed text", source.length(), pos.getIndex());
    }

    @Test
    public void testParseInvalidStringLeavesParsePositionUnchanged() {
        SafeSimpleDateFormat ssdf = new SafeSimpleDateFormat("yyyy-MM-dd");
        String source = "not-a-date";
        ParsePosition pos = new ParsePosition(0);
        Date parsed = ssdf.parse(source, pos);
        assertNull("Parsing an invalid date string must return null", parsed);
        assertEquals("Error index should be set to the point of failure (0 for this case)", 0, pos.getErrorIndex());
    }

    @Test
    public void testSetLenientFalsePreventsInvalidDateParsing() {
        SafeSimpleDateFormat ssdf = new SafeSimpleDateFormat("yyyy-MM-dd");
        ssdf.setLenient(false);
        ParsePosition pos = new ParsePosition(0);
        Date parsed = ssdf.parse("2020-02-30", pos); // Feb 30 is invalid
        assertNull("With lenient=false, invalid dates must not be parsed", parsed);
        assertEquals("Error index should point to the start of the failure", 0, pos.getErrorIndex());
    }

    /* -------------------------------------------------------------
     *  setTimeZone(TimeZone)
     * ------------------------------------------------------------- */
    @Test
    public void testSetTimeZoneAffectsFormatting() {
        SafeSimpleDateFormat ssdf = new SafeSimpleDateFormat("yyyy-MM-dd HH:mm");
        TimeZone utc = TimeZone.getTimeZone("UTC");
        ssdf.setTimeZone(utc);

        Calendar cal = Calendar.getInstance(utc);
        cal.clear();
        cal.set(2023, Calendar.MARCH, 10, 15, 30);
        Date date = cal.getTime();

        String result = ssdf.format(date, new StringBuffer(), new FieldPosition(0)).toString();

        SimpleDateFormat plain = new SimpleDateFormat("yyyy-MM-dd HH:mm");
        plain.setTimeZone(utc);
        assertEquals("Formatted string must respect the supplied TimeZone", plain.format(date), result);
    }

    /* -------------------------------------------------------------
     *  setCalendar(Calendar)
     * ------------------------------------------------------------- */
    @Test
    public void testSetCalendarChangesFirstDayOfWeek() {
        SafeSimpleDateFormat ssdf = new SafeSimpleDateFormat("w"); // week in year
        Calendar cal = Calendar.getInstance();
        cal.setFirstDayOfWeek(Calendar.MONDAY);
        ssdf.setCalendar(cal);

        Date now = new Date();
        String result = ssdf.format(now, new StringBuffer(), new FieldPosition(0)).toString();

        SimpleDateFormat plain = new SimpleDateFormat("w");
        plain.setCalendar(cal);
        assertEquals("Week number must be computed using the supplied Calendar", plain.format(now), result);
    }

    /* -------------------------------------------------------------
     *  setNumberFormat(NumberFormat)
     * ------------------------------------------------------------- */
    @Test
    public void testSetNumberFormatIsHonoured() {
        SafeSimpleDateFormat ssdf = new SafeSimpleDateFormat("yyyy");
        NumberFormat custom = new NumberFormat() {
            @Override
            public StringBuffer format(double number, StringBuffer toAppendTo, FieldPosition pos) {
                return toAppendTo.append("YY");
            }
            @Override
            public StringBuffer format(long number, StringBuffer toAppendTo, FieldPosition pos) {
                return toAppendTo.append("YY");
            }
            @Override
            public Number parse(String source, ParsePosition parsePosition) {
                return 0;
            }
        };
        ssdf.setNumberFormat(custom);

        Calendar cal = Calendar.getInstance();
        cal.clear();
        cal.set(1999, Calendar.JANUARY, 1);
        Date date = cal.getTime();

        String result = ssdf.format(date, new StringBuffer(), new FieldPosition(0)).toString();
        assertEquals("Custom NumberFormat should replace the year with its formatted output", "YY", result);
    }

    /* -------------------------------------------------------------
     *  setDateFormatSymbols(DateFormatSymbols)
     * ------------------------------------------------------------- */
    @Test
    public void testSetDateFormatSymbolsChangesMonthNames() {
        SafeSimpleDateFormat ssdf = new SafeSimpleDateFormat("MMMM dd, yyyy");
        DateFormatSymbols symbols = new DateFormatSymbols();
        String[] months = symbols.getMonths();
        months[0] = "Janus"; // replace January
        symbols.setMonths(months);
        ssdf.setDateFormatSymbols(symbols);

        Calendar cal = Calendar.getInstance();
        cal.clear();
        cal.set(2021, Calendar.JANUARY, 5);
        String result = ssdf.format(cal.getTime(), new StringBuffer(), new FieldPosition(0)).toString();
        assertTrue("Month name must reflect the custom DateFormatSymbols", result.startsWith("Janus"));
    }

    /* -------------------------------------------------------------
     *  set2DigitYearStart(Date)
     * ------------------------------------------------------------- */
    @Test
    public void testSet2DigitYearStartAffectsParsing() {
        SafeSimpleDateFormat ssdf = new SafeSimpleDateFormat("yy-MM-dd");
        Calendar start = Calendar.getInstance();
        start.clear();
        start.set(2000, Calendar.JANUARY, 1);
        ssdf.set2DigitYearStart(start.getTime());

        ParsePosition pos = new ParsePosition(0);
        Date parsed = ssdf.parse("99-12-31", pos);

        Calendar expected = Calendar.getInstance();
        expected.clear();
        expected.set(2099, Calendar.DECEMBER, 31);
        assertEquals("Parsing with a custom 2‑digit year start must map '99' to 2099", expected.getTime(), parsed);
    }

    /* -------------------------------------------------------------
     *  toString()
     * ------------------------------------------------------------- */
    @Test
    public void testToStringReturnsPattern() {
        SafeSimpleDateFormat ssdf = new SafeSimpleDateFormat("dd/MM/yyyy");
        assertEquals("toString() must return the original pattern string", "dd/MM/yyyy", ssdf.toString());
    }

    /* -------------------------------------------------------------
     *  equals(Object) and hashCode()
     * ------------------------------------------------------------- */
    @Test
    public void testEqualsAndHashCodeDelegateToUnderlyingFormatter() {
        SafeSimpleDateFormat ssdf = new SafeSimpleDateFormat("yyyy-MM-dd");
        SimpleDateFormat plain = new SimpleDateFormat("yyyy-MM-dd");

        assertTrue("SafeSimpleDateFormat should be equal to an equivalent SimpleDateFormat", ssdf.equals(plain));
        assertEquals("hashCode must be delegated to the underlying SimpleDateFormat", plain.hashCode(), ssdf.hashCode());

        SimpleDateFormat different = new SimpleDateFormat("MM/dd/yyyy");
        assertFalse("Different patterns must not be equal", ssdf.equals(different));
    }

    @Test
    public void testEqualsWithNullReturnsFalse() {
        SafeSimpleDateFormat ssdf = new SafeSimpleDateFormat("yyyy");
        assertFalse("equals(null) must return false", ssdf.equals(null));
    }
}
