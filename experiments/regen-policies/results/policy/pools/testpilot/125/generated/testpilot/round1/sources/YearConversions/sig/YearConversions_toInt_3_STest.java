package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.YearConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import java.time.Year;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Calendar;
import java.util.Date;

/**
 * Tests for {@link YearConversions#toInt(Object, Converter)}.
 * The test covers several typical input types that the conversion logic should handle:
 * <ul>
 *   <li>{@link Year} – direct extraction of the year value.</li>
 *   <li>{@link LocalDate} – extraction of the year component.</li>
 *   <li>{@link Date} – conversion via a {@link Calendar} to obtain the calendar year.</li>
 * </ul>
 * All assertions are performed inside a single @Test method as required.
 */
public class YearConversions_toInt_3_STest {

    @Test
    public void testToInt() {
        // 1. Year instance
        Year year = Year.of(2025);
        int resultYear = YearConversions.toInt(year, null);
        assertEquals("Year.of(2025) should convert to 2025", 2025, resultYear);

        // 2. LocalDate instance
        LocalDate localDate = LocalDate.of(1999, 12, 31);
        int resultLocalDate = YearConversions.toInt(localDate, null);
        assertEquals("LocalDate.of(1999,12,31) should convert to 1999", 1999, resultLocalDate);

        // 3. java.util.Date instance (using Calendar to set a known year)
        Calendar cal = Calendar.getInstance();
        cal.clear();
        cal.set(2010, Calendar.JULY, 15); // 2010‑07‑15
        Date date = cal.getTime();
        int resultDate = YearConversions.toInt(date, null);
        assertEquals("Date representing 2010‑07‑15 should convert to 2010", 2010, resultDate);

        // 4. java.util.Date created from a LocalDate (to ensure timezone handling does not affect the year)
        LocalDate ld = LocalDate.of(2022, 1, 1);
        Date dateFromLocal = Date.from(ld.atStartOfDay(ZoneId.systemDefault()).toInstant());
        int resultDateFromLocal = YearConversions.toInt(dateFromLocal, null);
        assertEquals("Date derived from LocalDate 2022‑01‑01 should convert to 2022", 2022, resultDateFromLocal);
    }
}
