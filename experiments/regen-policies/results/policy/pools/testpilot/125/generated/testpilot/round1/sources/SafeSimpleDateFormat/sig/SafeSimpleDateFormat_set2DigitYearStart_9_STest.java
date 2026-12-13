package com.cedarsoftware.util;

import com.cedarsoftware.util.SafeSimpleDateFormat;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;

/**
 * Tests for {@link SafeSimpleDateFormat#set2DigitYearStart(Date)}.
 */
public class SafeSimpleDateFormat_set2DigitYearStart_9_STest {

    @Test
    public void testSet2DigitYearStart() throws ParseException {
        // Arrange: a SafeSimpleDateFormat that parses two‑digit years.
        SafeSimpleDateFormat sdf = new SafeSimpleDateFormat("yy-MM-dd");

        // Define the start of the 100‑year window as 2000‑01‑01.
        SimpleDateFormat iso = new SimpleDateFormat("yyyy-MM-dd");
        Date start2000 = iso.parse("2000-01-01");
        sdf.set2DigitYearStart(start2000);

        // Act: parse a date whose year is "99" (i.e. 2099 when the window starts at 2000).
        Date parsed = sdf.parse("99-12-31");

        // Assert: the parsed date should be 2099‑12‑31.
        Calendar cal = Calendar.getInstance();
        cal.setTime(parsed);
        int year = cal.get(Calendar.YEAR);
        int month = cal.get(Calendar.MONTH); // 0‑based
        int day = cal.get(Calendar.DAY_OF_MONTH);

        assertThat(year, Matchers.is(2099));
        assertThat(month, Matchers.is(Calendar.DECEMBER));
        assertThat(day, Matchers.is(31));
    }
}
