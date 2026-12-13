package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.DoubleConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import java.util.Calendar;
import static org.junit.Assert.*;

public class DoubleConversions_toCalendar_4_STest {

    @Test
    public void testToCalendar() {
        // Test conversion of 0.0 (epoch start)
        Double zero = 0.0;
        Calendar calZero = DoubleConversions.toCalendar(zero, (Converter) null);
        assertNotNull("Calendar should not be null for 0.0", calZero);
        assertEquals("Calendar time should be epoch start (0 ms)", 0L, calZero.getTimeInMillis());

        // Test conversion of a known epoch millisecond value (2021‑06‑01 00:00:00 UTC)
        Double epochMillis = 1622505600000.0;
        Calendar calEpoch = DoubleConversions.toCalendar(epochMillis, (Converter) null);
        assertNotNull("Calendar should not be null for a valid epoch value", calEpoch);
        assertEquals("Calendar time should match the supplied epoch milliseconds",
                1622505600000L, calEpoch.getTimeInMillis());

        // Verify that the Calendar fields correspond to the expected date (UTC)
        // Note: Calendar#getTimeInMillis is absolute, so timezone does not affect the value.
        assertEquals("Year should be 2021", 2021, calEpoch.get(Calendar.YEAR));
        assertEquals("Month should be June (Calendar months are zero‑based)", Calendar.JUNE, calEpoch.get(Calendar.MONTH));
        assertEquals("Day of month should be 1", 1, calEpoch.get(Calendar.DAY_OF_MONTH));
        assertEquals("Hour of day should be 0", 0, calEpoch.get(Calendar.HOUR_OF_DAY));
        assertEquals("Minute should be 0", 0, calEpoch.get(Calendar.MINUTE));
        assertEquals("Second should be 0", 0, calEpoch.get(Calendar.SECOND));
    }
}
