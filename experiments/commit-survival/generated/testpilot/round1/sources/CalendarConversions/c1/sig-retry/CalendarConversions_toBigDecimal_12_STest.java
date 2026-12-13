package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.CalendarConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.math.BigDecimal;
import java.util.Calendar;
import java.util.GregorianCalendar;
import java.util.TimeZone;

public class CalendarConversions_toBigDecimal_12_STest {

    @Test
    public void testToBigDecimal() {
        // ----- Scenario 1: converting a Calendar instance -----
        // Use a fixed instant (e.g., 2021-01-01T00:00:00Z) for reproducibility
        Calendar cal = new GregorianCalendar(TimeZone.getTimeZone("UTC"));
        cal.setTimeInMillis(1_610_000_000_000L); // arbitrary epoch millis

        // CalendarConversions.toBigDecimal returns epoch seconds, not milliseconds
        BigDecimal expectedFromCalendar = BigDecimal.valueOf(cal.getTimeInMillis() / 1000L);

        BigDecimal actualFromCalendar = CalendarConversions.toBigDecimal(cal, null);
        assertEquals("BigDecimal conversion from Calendar should match its epoch seconds",
                     expectedFromCalendar, actualFromCalendar);

        // ----- Scenario 2: delegating to a Converter for non‑Calendar objects -----
        Converter mockConverter = Mockito.mock(Converter.class);
        String nonCalendarInput = "not-a-calendar";
        BigDecimal converterResult = new BigDecimal("42.5");

        // Configure the mock to return a known BigDecimal when asked to convert the string
        Mockito.when(mockConverter.convert(Mockito.eq(nonCalendarInput), Mockito.eq(BigDecimal.class)))
               .thenReturn(converterResult);

        BigDecimal actualFromConverter = CalendarConversions.toBigDecimal(nonCalendarInput, mockConverter);
        assertEquals("BigDecimal conversion should be delegated to the provided Converter",
                     converterResult, actualFromConverter);

        // Verify that the mock was invoked exactly once with the expected arguments
        Mockito.verify(mockConverter, Mockito.times(1))
               .convert(Mockito.eq(nonCalendarInput), Mockito.eq(BigDecimal.class));
    }
}
