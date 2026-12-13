package com.cedarsoftware.util.convert;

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

        // 2. Convert from a YearMonth expressed as a String (the method expects a String, not a YearMonth instance)
        YearMonth original = YearMonth.of(1999, 12);
        YearMonth fromYearMonthString = StringConversions.toYearMonth(original.toString(), null);
        assertEquals("When a YearMonth string is supplied it should be parsed back to the same value",
                     original, fromYearMonthString);

        // 3. Convert from a LocalDate (year and month should be extracted)
        LocalDate localDate = LocalDate.of(2020, 5, 15);
        YearMonth fromLocalDate = StringConversions.toYearMonth(localDate, null);
        assertEquals(YearMonth.of(2020, 5), fromLocalDate);

        // 4. Null input should yield null output
        assertNull("Null input must produce null output", StringConversions.toYearMonth(null, null));
    }
}
