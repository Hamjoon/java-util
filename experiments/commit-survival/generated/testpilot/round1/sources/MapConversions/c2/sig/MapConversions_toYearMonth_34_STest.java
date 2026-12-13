package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.MapConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import java.time.YearMonth;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Date;

/**
 * Tests for {@link MapConversions#toYearMonth(Object, Converter)}.
 */
public class MapConversions_toYearMonth_34_STest {

    @Test
    public void testToYearMonth() {
        // 1. Null input should return null
        assertNull("Null source should produce null", MapConversions.toYearMonth(null, null));

        // 2. Passing a YearMonth should return the same instance (or an equal one)
        YearMonth original = YearMonth.of(2020, 5);
        YearMonth resultFromYearMonth = MapConversions.toYearMonth(original, null);
        assertNotNull("Result should not be null for a YearMonth input", resultFromYearMonth);
        assertEquals("YearMonth should be unchanged", original, resultFromYearMonth);
        // The method may return the same instance; if not, equality is sufficient
        // (assertSame would be too strict for some implementations)

        // 3. String in ISO‑8601 format should be parsed correctly
        String isoString = "2021-07";
        YearMonth expectedFromString = YearMonth.of(2021, 7);
        YearMonth resultFromString = MapConversions.toYearMonth(isoString, null);
        assertEquals("String '2021-07' should be parsed to YearMonth 2021-07", expectedFromString, resultFromString);

        // 4. java.util.Date should be converted to the YearMonth of its instant
        LocalDate localDate = LocalDate.of(2022, 3, 15);
        Date date = Date.from(localDate.atStartOfDay(ZoneId.systemDefault()).toInstant());
        YearMonth expectedFromDate = YearMonth.of(2022, 3);
        YearMonth resultFromDate = MapConversions.toYearMonth(date, null);
        assertEquals("Date representing 2022‑03‑15 should be converted to YearMonth 2022-03", expectedFromDate, resultFromDate);
    }
}
