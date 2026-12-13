package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.CalendarConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.util.Calendar;
import java.util.GregorianCalendar;
import java.time.ZoneId;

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
        // The ConverterOptions must be non‑null because CalendarConversions accesses it.
        ConverterOptions mockOptions = Mockito.mock(ConverterOptions.class);
        Mockito.when(mockConverter.getOptions()).thenReturn(mockOptions);
        // Provide a ZoneId so that getZoneId() does not throw NPE.
        Mockito.when(mockOptions.getZoneId()).thenReturn(ZoneId.systemDefault());

        // The actual conversion that CalendarConversions delegates to.
        Mockito.when(mockConverter.convert(Mockito.any(), Mockito.eq(String.class)))
               .thenReturn("converted");

        // Act – invoke the method under test
        String result = CalendarConversions.toString(cal, mockConverter);

        // Assert – the result should be the value supplied by the mock Converter
        assertEquals("converted", result);
    }
}
