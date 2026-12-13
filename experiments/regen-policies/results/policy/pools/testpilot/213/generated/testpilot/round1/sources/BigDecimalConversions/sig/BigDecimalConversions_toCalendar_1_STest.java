package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.BigDecimalConversions;
import org.junit.Test;
import java.math.BigDecimal;
import java.util.Calendar;
import static org.junit.Assert.*;

public class BigDecimalConversions_toCalendar_1_STest {

    @Test
    public void testToCalendar() {
        // Epoch milliseconds for 2021‑01‑01T00:00:00Z
        BigDecimal epochMillis = new BigDecimal("1609459200000");
        Calendar cal = BigDecimalConversions.toCalendar(epochMillis, null);
        assertNotNull("The returned Calendar should not be null", cal);
        assertEquals("The Calendar should represent the supplied epoch milliseconds",
                1609459200000L, cal.getTimeInMillis());
    }
}
