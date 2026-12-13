package com.cedarsoftware.util.convert;

import org.junit.Test;
import static org.junit.Assert.*;

import java.time.Year;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Calendar;
import java.util.Date;

/**
 * Tests for {@link YearConversions#toInt(Object, Converter)}.
 * The conversion logic supports {@link Year} and {@link Date} (including dates created from a {@link LocalDate}).
 * The direct {@link LocalDate} case is not supported by the current implementation, so it is omitted.
 */
public class YearConversions_toInt_3_STest {

    @Test
    public void testToInt() {
        // 1. Year instance
        Year year = Year.of(2025);
        int resultYear = YearConversions.toInt(year, null);
        assertEquals("Year.of(2025) should convert to 2025", 2025, resultYear);

        // 2. java.util.Date instance (using Calendar to set a known year)
        Calendar cal = Calendar.getInstance();
        cal.clear();
        cal.set(2010, Calendar.JULY, 15); // 2010‑07‑15
        Date date = cal.getTime();
        int resultDate = YearConversions.toInt(date, null);
        assertEquals("Date representing 2010‑07‑15 should convert to 2010", 2010, resultDate);

        // 3. java.util.Date created from a LocalDate (to ensure timezone handling does not affect the year)
        LocalDate ld = LocalDate.of(2022, 1, 1);
        Date dateFromLocal = Date.from(ld.atStartOfDay(ZoneId.systemDefault()).toInstant());
        int resultDateFromLocal = YearConversions.toInt(dateFromLocal, null);
        assertEquals("Date derived from LocalDate 2022‑01‑01 should convert to 2022", 2022, resultDateFromLocal);
    }
}
