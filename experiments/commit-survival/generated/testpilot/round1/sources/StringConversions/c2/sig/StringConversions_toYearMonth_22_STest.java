package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.StringConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import java.time.YearMonth;
import java.time.LocalDate;

public class StringConversions_toYearMonth_22_STest {

    @Test
    public void testToYearMonth() {
        // 1. Convert from a correctly formatted String
        YearMonth fromString = StringConversions.toYearMonth("2022-03", null);
        assertEquals(YearMonth.of(2022, 3), fromString);

        // 2. Pass a YearMonth instance directly (should be returned unchanged)
        YearMonth original = YearMonth.of(1999, 12);
        YearMonth fromYearMonth = StringConversions.toYearMonth(original, null);
        assertSame("When a YearMonth is supplied it should be returned as‑is", original, fromYearMonth);

        // 3. Convert from a LocalDate (year and month should be extracted)
        LocalDate localDate = LocalDate.of(2020, 5, 15);
        YearMonth fromLocalDate = StringConversions.toYearMonth(localDate, null);
        assertEquals(YearMonth.of(2020, 5), fromLocalDate);

        // 4. Null input should yield null output
        assertNull("Null input must produce null output", StringConversions.toYearMonth(null, null));
    }
}
