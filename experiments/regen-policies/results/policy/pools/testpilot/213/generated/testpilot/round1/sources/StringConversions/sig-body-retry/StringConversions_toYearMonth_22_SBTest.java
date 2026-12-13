package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.StringConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;

import java.time.YearMonth;

import static org.junit.Assert.*;

public class StringConversions_toYearMonth_22_SBTest {

    @Test
    public void testToYearMonth() {
        // Use a real Converter instance – no need for Options in this test
        Converter converter = new Converter();

        // 1. Direct YearMonth parsing – valid ISO‑8601 year‑month string
        YearMonth ymDirect = StringConversions.toYearMonth("2023-07", converter);
        assertEquals(YearMonth.of(2023, 7), ymDirect);

        // 2. Fallback to DateUtilities – full ISO‑8601 date‑time string
        YearMonth ymFallback = StringConversions.toYearMonth("2023-07-15T12:34:56Z", converter);
        assertEquals(YearMonth.of(2023, 7), ymFallback);

        // 3. Unparseable string – DateUtilities returns null, method should return null
        YearMonth ymNull = StringConversions.toYearMonth("not-a-date", converter);
        assertNull(ymNull);
    }
}
