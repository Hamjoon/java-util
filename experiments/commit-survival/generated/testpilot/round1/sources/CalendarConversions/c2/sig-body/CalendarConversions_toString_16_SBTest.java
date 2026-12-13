package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.CalendarConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.util.Calendar;
import java.util.GregorianCalendar;

/**
 * Tests for {@link CalendarConversions#toString(Object, Converter)}.
 */
public class CalendarConversions_toString_16_SBTest {

    @Test
    public void testToString() {
        // Arrange – a known calendar instance
        Calendar cal = new GregorianCalendar(2023, Calendar.JANUARY, 15, 10, 30, 45);
        cal.set(Calendar.MILLISECOND, 123);

        // Arrange – a mock Converter that returns a predictable string for any Date→String conversion
        Converter mockConverter = Mockito.mock(Converter.class);
        Mockito.when(mockConverter.convert(Mockito.any(), Mockito.eq(String.class)))
               .thenReturn("converted");

        // Act – invoke the method under test
        String result = CalendarConversions.toString(cal, mockConverter);

        // Assert – the result should be the value supplied by the mock Converter
        assertEquals("converted", result);
    }
}
