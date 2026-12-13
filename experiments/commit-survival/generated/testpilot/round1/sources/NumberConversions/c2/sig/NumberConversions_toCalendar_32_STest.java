package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.NumberConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.util.Calendar;
import java.util.Date;

/**
 * Tests for {@link NumberConversions#toCalendar(Object, Converter)}.
 */
public class NumberConversions_toCalendar_32_STest {

    @Test
    public void testToCalendar() {
        // Arrange
        Converter mockConverter = Mockito.mock(Converter.class);
        Date now = new Date();

        // Act & Assert – conversion from java.util.Date
        Calendar calFromDate = NumberConversions.toCalendar(now, mockConverter);
        assertNotNull("Calendar should not be null when converting from Date", calFromDate);
        assertEquals("Calendar time should match Date time", now.getTime(), calFromDate.getTimeInMillis());

        // Act & Assert – conversion from Long (epoch milliseconds)
        Long epochMillis = now.getTime();
        Calendar calFromLong = NumberConversions.toCalendar(epochMillis, mockConverter);
        assertNotNull("Calendar should not be null when converting from Long", calFromLong);
        assertEquals("Calendar time should match Long epoch millis", epochMillis.longValue(), calFromLong.getTimeInMillis());

        // Act & Assert – conversion from an existing Calendar (should return the same instance)
        Calendar originalCal = Calendar.getInstance();
        originalCal.setTime(now);
        Calendar calFromCalendar = NumberConversions.toCalendar(originalCal, mockConverter);
        assertNotNull("Calendar should not be null when converting from Calendar", calFromCalendar);
        assertEquals("Converted Calendar should have the same time as the original", originalCal.getTimeInMillis(), calFromCalendar.getTimeInMillis());
        assertSame("When a Calendar is supplied, the same instance should be returned", originalCal, calFromCalendar);
    }
}
