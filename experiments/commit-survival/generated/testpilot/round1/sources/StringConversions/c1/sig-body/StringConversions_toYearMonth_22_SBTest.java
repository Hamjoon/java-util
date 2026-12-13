package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.StringConversions;
import com.cedarsoftware.util.convert.Converter;
import java.time.YearMonth;
import java.time.ZoneId;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class StringConversions_toYearMonth_22_SBTest {

    @Test
    public void testToYearMonth() {
        // Mock a Converter that returns a known ZoneId (UTC) via its options.
        Converter converter = Mockito.mock(Converter.class, Mockito.RETURNS_DEEP_STUBS);
        Mockito.when(converter.getOptions().getZoneId()).thenReturn(ZoneId.of("UTC"));

        // 1. Direct YearMonth string should be parsed correctly.
        YearMonth ymDirect = StringConversions.toYearMonth("2023-07", converter);
        assertEquals(YearMonth.of(2023, 7), ymDirect);

        // 2. A full date string should fall back to DateUtilities parsing and yield the same YearMonth.
        YearMonth ymFallback = StringConversions.toYearMonth("2023-07-15", converter);
        assertEquals(YearMonth.of(2023, 7), ymFallback);

        // 3. An invalid string should result in an IllegalArgumentException.
        try {
            StringConversions.toYearMonth("not-a-date", converter);
            fail("Expected IllegalArgumentException for unparsable input");
        } catch (IllegalArgumentException e) {
            assertThat(e.getMessage(), Matchers.containsString("Unable to extract Year-Month"));
        }
    }
}
