package com.cedarsoftware.util;

import com.cedarsoftware.util.DateUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.Calendar;
import java.util.Date;
import java.util.Locale;
import java.util.TimeZone;

/**
 * Tests for {@link DateUtilities#parseDate(String)}.
 * The test covers a variety of supported date formats.
 */
public class DateUtilities_parseDate_1_SUTest {

    @Test
    public void testParseDate() {
        // Prepare expected dates
        Calendar cal = Calendar.getInstance();
        cal.setLenient(false);
        cal.setTimeZone(TimeZone.getDefault());

        // 12-31-2023  (MM-dd-yyyy)
        cal.clear();
        cal.set(2023, Calendar.DECEMBER, 31, 0, 0, 0);
        Date expMdY = cal.getTime();

        // 2023/12/31  (yyyy/MM/dd)
        cal.clear();
        cal.set(2023, Calendar.DECEMBER, 31, 0, 0, 0);
        Date expYmd = cal.getTime();

        // January 6th, 2024  (Month Day, Year)
        cal.clear();
        cal.set(2024, Calendar.JANUARY, 6, 0, 0, 0);
        Date expMonthDayYear = cal.getTime();

        // 17 Jan 2024  (Day Month Year)
        cal.clear();
        cal.set(2024, Calendar.JANUARY, 17, 0, 0, 0);
        Date expDayMonthYear = cal.getTime();

        // 2024 Jan 31  (Year Month Day)
        cal.clear();
        cal.set(2024, Calendar.JANUARY, 31, 0, 0, 0);
        Date expYearMonthDay = cal.getTime();

        // Sat Jan 6 11:06:10 EST 2024  (full Unix format)
        cal.clear();
        cal.setTimeZone(TimeZone.getTimeZone("EST"));
        cal.set(2024, Calendar.JANUARY, 6, 11, 6, 10);
        Date expFullUnix = cal.getTime();

        // Input strings mapped to their expected Date objects
        Object[][] cases = {
                {"12-31-2023", expMdY},
                {"12/31/2023", expMdY},
                {"12.31.2023", expMdY},
                {"2023-12-31", expYmd},
                {"2023/12/31", expYmd},
                {"2023.12.31", expYmd},
                {"January 6th, 2024", expMonthDayYear},
                {"Jan 6, 2024", expMonthDayYear},
                {"17th January 2024", expDayMonthYear},
                {"17 Jan 2024", expDayMonthYear},
                {"2024 January 31st", expYearMonthDay},
                {"2024 Jan 31", expYearMonthDay},
                {"Sat Jan 6 11:06:10 EST 2024", expFullUnix}
        };

        for (Object[] c : cases) {
            String input = (String) c[0];
            Date expected = (Date) c[1];
            Date actual = DateUtilities.parseDate(input);
            assertNotNull("parseDate returned null for input: " + input, actual);
            assertEquals("Mismatch for input: " + input,
                    expected.getTime(), actual.getTime());
        }
    }
}
