package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.NumberConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.util.Calendar;
import java.util.Date;

public class NumberConversions_toCalendar_32_STest {

    @Test
    public void testToCalendar() {
        // Arrange – a mock Converter (not used for the cases we test)
        Converter mockConverter = Mockito.mock(Converter.class);

        // 1. Convert a java.util.Date to Calendar
        Date now = new Date();
        Calendar calFromDate = NumberConversions.toCalendar(now, mockConverter);
        assertNotNull("Calendar should not be null when converting from Date", calFromDate);
        assertEquals("Calendar time must match the Date time", now.getTime(), calFromDate.getTimeInMillis());

        // 2. Convert a Long (epoch milliseconds) to Calendar
        Long epoch = now.getTime();
        Calendar calFromLong = NumberConversions.toCalendar(epoch, mockConverter);
        assertNotNull("Calendar should not be null when converting from Long", calFromLong);
        assertEquals("Calendar time must match the epoch milliseconds", epoch.longValue(), calFromLong.getTimeInMillis());

        // 3. Convert an existing Calendar (should preserve the same instant)
        Calendar originalCal = Calendar.getInstance();
        originalCal.setTime(now);
        Calendar calFromCal = NumberConversions.toCalendar(originalCal, mockConverter);
        assertNotNull("Calendar should not be null when converting from Calendar", calFromCal);
        assertEquals("Converted Calendar must have the same instant as the original",
                     originalCal.getTimeInMillis(), calFromCal.getTimeInMillis());

        // The implementation may return the same instance or a new one with the same time.
        // Accept either behaviour.
        assertTrue("Result should be the same instance or an equal Calendar",
                   calFromCal == originalCal || calFromCal.equals(originalCal));
    }
}
