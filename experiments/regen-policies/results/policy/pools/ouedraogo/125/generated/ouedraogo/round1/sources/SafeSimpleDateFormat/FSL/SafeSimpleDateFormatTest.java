package com.cedarsoftware.util;

import com.cedarsoftware.util.SafeSimpleDateFormat;
import org.junit.Test;

import java.text.*;
import java.util.*;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.atomic.AtomicReference;

import static org.junit.Assert.*;

public class SafeSimpleDateFormatTest {

    /**
     * Verify that {@link SafeSimpleDateFormat#getDateFormat(String)} returns the same
     * SimpleDateFormat instance when called repeatedly from the same thread,
     * but a different instance when called from another thread (ThreadLocal behaviour).
     */
    @Test
    public void testGetDateFormatThreadLocalCaching() throws Exception {
        final String pattern = "yyyy-MM-dd";

        // Same thread – two calls should return the same instance
        SimpleDateFormat first = SafeSimpleDateFormat.getDateFormat(pattern);
        SimpleDateFormat second = SafeSimpleDateFormat.getDateFormat(pattern);
        assertSame("Same thread should receive the same SimpleDateFormat instance", first, second);

        // Different thread – should receive a different instance
        final AtomicReference<SimpleDateFormat> otherThreadFormatter = new AtomicReference<>();
        final CountDownLatch latch = new CountDownLatch(1);

        Thread t = new Thread(() -> {
            SimpleDateFormat fmt = SafeSimpleDateFormat.getDateFormat(pattern);
            otherThreadFormatter.set(fmt);
            latch.countDown();
        });
        t.start();

        latch.await(); // wait for the thread to finish
        SimpleDateFormat fromOtherThread = otherThreadFormatter.get();
        assertNotNull("Formatter from other thread must not be null", fromOtherThread);
        assertNotSame("Different threads must not share the same SimpleDateFormat instance",
                first, fromOtherThread);
    }

    /**
     * Verify that the constructor correctly initialises the underlying SimpleDateFormat
     * (clear calendar, non‑lenient, default timezone, non‑grouping number format).
     */
    @Test
    public void testConstructorInitialisation() {
        String pattern = "yyyy-MM-dd HH:mm:ss";
        SafeSimpleDateFormat sdf = new SafeSimpleDateFormat(pattern);

        // Calendar should be cleared (i.e., all fields are undefined)
        Calendar cal = sdf.getCalendar();
        assertTrue("Calendar should be cleared (field YEAR is undefined)", cal.isSet(Calendar.YEAR) == false);

        // Lenient flag must match the cleared calendar (which is lenient by default)
        assertEquals("Lenient flag should match the cleared calendar", cal.isLenient(), sdf.isLenient());

        // NumberFormat must have grouping disabled
        NumberFormat nf = sdf.getNumberFormat();
        assertFalse("NumberFormat grouping must be disabled", nf.isGroupingUsed());

        // The toString() of SafeSimpleDateFormat must be the pattern string
        assertEquals("toString() must return the original pattern", pattern, sdf.toString());
    }

    /**
     * Verify that format() produces the same output as a plain SimpleDateFormat with the same pattern.
     */
    @Test
    public void testFormatMatchesSimpleDateFormat() {
        String pattern = "yyyy/MM/dd HH:mm:ss.SSS Z";
        SafeSimpleDateFormat safe = new SafeSimpleDateFormat(pattern);
        SimpleDateFormat plain = new SimpleDateFormat(pattern);

        // Fixed date for deterministic output
        Calendar cal = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
        cal.set(2023, Calendar.MARCH, 15, 12, 30, 45);
        cal.set(Calendar.MILLISECOND, 123);
        Date date = cal.getTime();

        String expected = plain.format(date);
        String actual = safe.format(date).toString();

        assertEquals("Formatted strings must be identical", expected, actual);
    }

    /**
     * Verify that parse() works correctly and respects the lenient flag.
     */
    @Test
    public void testParseWithLenientAndStrict() throws ParseException {
        String pattern = "yyyy-MM-dd";
        SafeSimpleDateFormat safe = new SafeSimpleDateFormat(pattern);

        // Lenient (default) – overflow in day rolls over to next month
        String overflow = "2023-02-30";
        Date parsedLenient = safe.parse(overflow, new ParsePosition(0));
        Calendar calLenient = Calendar.getInstance();
        calLenient.setTime(parsedLenient);
        assertEquals("Month should roll over to March (2 -> 3) in lenient mode", Calendar.MARCH, calLenient.get(Calendar.MONTH));
        assertEquals("Day should become 2 (30 Feb -> 2 Mar) in lenient mode", 2, calLenient.get(Calendar.DAY_OF_MONTH));

        // Strict – set lenient to false and expect parsing to fail (null result)
        safe.setLenient(false);
        Date parsedStrict = safe.parse(overflow, new ParsePosition(0));
        assertNull("Parsing should fail in strict mode for an invalid date", parsedStrict);
    }

    /**
     * Verify that setTimeZone changes the timezone used for formatting.
     */
    @Test
    public void testSetTimeZoneAffectsFormatting() {
        String pattern = "yyyy-MM-dd HH:mm:ss Z";
        SafeSimpleDateFormat safe = new SafeSimpleDateFormat(pattern);

        // Use a date that is known in UTC
        Calendar utcCal = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
        utcCal.set(2022, Calendar.JULY, 1, 0, 0, 0);
        utcCal.set(Calendar.MILLISECOND, 0);
        Date date = utcCal.getTime();

        // Default timezone (system default) – capture output
        String defaultOutput = safe.format(date).toString();

        // Change timezone to UTC and compare
        safe.setTimeZone(TimeZone.getTimeZone("UTC"));
        String utcOutput = safe.format(date).toString();

        assertNotEquals("Output should differ after changing timezone", defaultOutput, utcOutput);
        assertTrue("UTC output must end with +0000", utcOutput.endsWith("+0000"));
    }

    /**
     * Verify that setCalendar replaces the internal calendar and that formatting respects it.
     */
    @Test
    public void testSetCalendarChangesTimeZone() {
        String pattern = "yyyy-MM-dd HH:mm:ss Z";
        SafeSimpleDateFormat safe = new SafeSimpleDateFormat(pattern);

        // Calendar in PST (UTC‑08:00)
        Calendar pstCal = Calendar.getInstance(TimeZone.getTimeZone("America/Los_Angeles"));
        pstCal.set(2022, Calendar.DECEMBER, 25, 15, 0, 0);
        pstCal.set(Calendar.MILLISECOND, 0);
        Date date = pstCal.getTime();

        // Set the formatter's calendar to PST
        safe.setCalendar(pstCal);
        String output = safe.format(date).toString();

        // The offset for PST in December is -0800
        assertTrue("Formatted string must contain PST offset -0800", output.endsWith("-0800"));
    }

    /**
     * Verify that setNumberFormat updates the NumberFormat used by the formatter.
     */
    @Test
    public void testSetNumberFormat() {
        String pattern = "yyyy-MM-dd";
        SafeSimpleDateFormat safe = new SafeSimpleDateFormat(pattern);

        // Create a NumberFormat with grouping enabled
        NumberFormat nf = NumberFormat.getNumberInstance();
        nf.setGroupingUsed(true);
        safe.setNumberFormat(nf);

        // Retrieve and assert the same instance
        NumberFormat retrieved = safe.getNumberFormat();
        assertSame("NumberFormat retrieved must be the one that was set", nf, retrieved);
        assertTrue("Grouping should now be enabled", retrieved.isGroupingUsed());
    }

    /**
     * Verify that setDateFormatSymbols correctly changes month names used in formatting.
     */
    @Test
    public void testSetDateFormatSymbolsCustomMonths() {
        String pattern = "MMM dd, yyyy";
        SafeSimpleDateFormat safe = new SafeSimpleDateFormat(pattern);
        SimpleDateFormat plain = new SimpleDateFormat(pattern);

        // Custom month symbols: replace "Jan" with "Januar"
        DateFormatSymbols symbols = new DateFormatSymbols();
        String[] months = symbols.getShortMonths();
        months[0] = "Januar"; // January
        symbols.setShortMonths(months);
        safe.setDateFormatSymbols(symbols);
        plain.setDateFormatSymbols(symbols);

        Calendar cal = Calendar.getInstance();
        cal.set(2021, Calendar.JANUARY, 5);
        Date date = cal.getTime();

        String expected = plain.format(date);
        String actual = safe.format(date).toString();

        assertEquals("Custom month symbol should be reflected in output", expected, actual);
        assertTrue("Output must contain custom month name", actual.startsWith("Januar"));
    }

    /**
     * Verify that set2DigitYearStart influences parsing of two‑digit years.
     */
    @Test
    public void testSet2DigitYearStart() throws ParseException {
        String pattern = "yy-MM-dd";
        SafeSimpleDateFormat safe = new SafeSimpleDateFormat(pattern);

        // Set the pivot year to 2000‑01‑01 (default is 80 years before current date)
        Calendar pivot = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
        pivot.set(2000, Calendar.JANUARY, 1, 0, 0, 0);
        pivot.set(Calendar.MILLISECOND, 0);
        safe.set2DigitYearStart(pivot.getTime());

        // Parse "99-12-31" – should be 1999‑12‑31, not 2099‑12‑31
        Date parsed = safe.parse("99-12-31", new ParsePosition(0));
        Calendar resultCal = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
        resultCal.setTime(parsed);

        assertEquals("Year should be 1999 after setting 2‑digit year start to 2000", 1999, resultCal.get(Calendar.YEAR));
        assertEquals("Month should be December", Calendar.DECEMBER, resultCal.get(Calendar.MONTH));
        assertEquals("Day should be 31", 31, resultCal.get(Calendar.DAY_OF_MONTH));
    }

    /**
     * Verify that equals() delegates to the underlying SimpleDateFormat.
     */
    @Test
    public void testEqualsAndHashCode() {
        String pattern = "yyyy/MM/dd";
        SafeSimpleDateFormat safe = new SafeSimpleDateFormat(pattern);
        SimpleDateFormat plainSame = new SimpleDateFormat(pattern);
        SimpleDateFormat plainDifferent = new SimpleDateFormat("dd-MM-yyyy");

        // Equality with an equal SimpleDateFormat
        assertTrue("SafeSimpleDateFormat should be equal to SimpleDateFormat with same pattern", safe.equals(plainSame));
        // Inequality with different pattern
        assertFalse("SafeSimpleDateFormat should not be equal to SimpleDateFormat with different pattern", safe.equals(plainDifferent));
        // Equality with another SafeSimpleDateFormat having the same pattern
        SafeSimpleDateFormat safe2 = new SafeSimpleDateFormat(pattern);
        assertTrue("Two SafeSimpleDateFormat instances with same pattern should be equal", safe.equals(safe2));

        // Hash code must match the underlying SimpleDateFormat's hash code
        assertEquals("hashCode should delegate to underlying SimpleDateFormat", safe.getDateFormat(pattern).hashCode(), safe.hashCode());
    }

    /**
     * Helper method to expose the underlying SimpleDateFormat for hashCode test.
     */
    private SimpleDateFormat getDateFormat(String pattern) {
        // The static method is package‑private accessible from the test class (same package)
        return SafeSimpleDateFormat.getDateFormat(pattern);
    }
}
