package com.cedarsoftware.util;

import com.cedarsoftware.util.SafeSimpleDateFormat;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;

/**
 * Tests for {@link SafeSimpleDateFormat#getDateFormat(String)}.
 * The method is expected to return a cached {@link SimpleDateFormat}
 * instance for a given pattern, returning the same instance on repeated
 * calls with the same pattern and different instances for different patterns.
 */
public class SafeSimpleDateFormat_getDateFormat_1_STest {

    @Test
    public void testGetDateFormat() throws ParseException {
        // Obtain a formatter for a specific pattern
        SimpleDateFormat fmt1a = SafeSimpleDateFormat.getDateFormat("yyyy-MM-dd");
        SimpleDateFormat fmt1b = SafeSimpleDateFormat.getDateFormat("yyyy-MM-dd");

        // The same pattern should yield the same cached instance
        assertSame("Same pattern should return the same SimpleDateFormat instance", fmt1a, fmt1b);

        // A different pattern must produce a different instance
        SimpleDateFormat fmt2 = SafeSimpleDateFormat.getDateFormat("MM/dd/yyyy");
        assertNotSame("Different pattern should return a different SimpleDateFormat instance", fmt1a, fmt2);

        // Verify that the formatter works as expected
        Date now = new Date();
        String formatted = fmt1a.format(now);
        // Parsing the formatted string should give back the same instant (to the day precision)
        Date parsed = fmt1a.parse(formatted);
        // Since the pattern does not include time-of-day, we compare only the date part
        SimpleDateFormat dayOnly = new SimpleDateFormat("yyyy-MM-dd");
        assertEquals("Parsed date should match original date (day precision)",
                dayOnly.format(now), dayOnly.format(parsed));

        // Ensure the second formatter parses its own pattern correctly
        String formatted2 = fmt2.format(now);
        Date parsed2 = fmt2.parse(formatted2);
        SimpleDateFormat monthDayYear = new SimpleDateFormat("MM/dd/yyyy");
        assertEquals("Parsed date should match original date (month/day/year pattern)",
                monthDayYear.format(now), monthDayYear.format(parsed2));
    }
}
