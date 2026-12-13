package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.BigDecimalConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import org.mockito.Mockito;

import java.math.BigDecimal;
import java.util.Calendar;
import java.util.TimeZone;

import static org.junit.Assert.*;

public class BigDecimalConversions_toCalendar_1_STest {

    @Test
    public void testToCalendar() {
        // Epoch milliseconds for 2021‑01‑01T00:00:00Z
        BigDecimal epochMillis = new BigDecimal("1609459200000");

        // A mock Converter – the conversion should not need to delegate to it
        Converter mockConverter = Mockito.mock(Converter.class);

        // Invoke the method under test
        Calendar cal = BigDecimalConversions.toCalendar(epochMillis, mockConverter);

        // Basic sanity checks
        assertNotNull("Resulting Calendar must not be null", cal);

        // Force UTC to make the test independent of the host default time‑zone
        cal.setTimeZone(TimeZone.getTimeZone("UTC"));

        // Verify the fields correspond to the expected instant
        assertEquals(2021, cal.get(Calendar.YEAR));
        assertEquals(Calendar.JANUARY, cal.get(Calendar.MONTH));
        assertEquals(1, cal.get(Calendar.DAY_OF_MONTH));
        assertEquals(0, cal.get(Calendar.HOUR_OF_DAY));
        assertEquals(0, cal.get(Calendar.MINUTE));
        assertEquals(0, cal.get(Calendar.SECOND));

        // Ensure the converter was never consulted
        Mockito.verifyZeroInteractions(mockConverter);
    }
}
