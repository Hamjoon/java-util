package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.CalendarConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.util.Calendar;
import java.util.TimeZone;

public class CalendarConversions_toString_16_STest {

    @Test
    public void testToString() {
        // Create a deterministic Calendar instance (UTC) with known fields
        Calendar cal = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
        cal.set(2021, Calendar.JULY, 15, 13, 45, 30);
        cal.set(Calendar.MILLISECOND, 123);

        // Invoke the method under test
        String result = CalendarConversions.toString(cal, null);

        // Verify that a non‑null string is returned
        assertNotNull("Result should not be null", result);

        // Verify that the string follows the typical ISO‑8601 pattern used by CalendarConversions
        // Example expected format: 2021-07-15T13:45:30.123+0000 (or with Z for UTC)
        assertThat("Result should match ISO‑8601 date‑time pattern",
                result,
                Matchers.matchesPattern("\\d{4}-\\d{2}-\\d{2}T\\d{2}:\\d{2}:\\d{2}\\.\\d{3}.*"));
    }
}
