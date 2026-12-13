package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.LocalDateTimeConversions;
import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.ConverterOptions;
import org.junit.Test;

import java.time.LocalDateTime;
import java.util.Calendar;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class LocalDateTimeConversions_toCalendar_11_STest {

    @Test
    public void testToCalendar() {
        // ----- Part 1: Convert a LocalDateTime using a mocked Converter -----
        LocalDateTime ldt = LocalDateTime.of(2023, 5, 15, 10, 30, 45);
        Calendar expectedCal = Calendar.getInstance();
        expectedCal.clear();
        expectedCal.set(2023, Calendar.MAY, 15, 10, 30, 45);

        @SuppressWarnings("unchecked")
        Converter mockConverter1 = mock(Converter.class);
        // Stub the options to avoid NPE inside the conversion method
        ConverterOptions mockOptions1 = mock(ConverterOptions.class);
        when(mockConverter1.getOptions()).thenReturn(mockOptions1);
        when(mockOptions1.getZoneId()).thenReturn(null); // zone not needed for this test
        when(mockConverter1.convert(ldt, Calendar.class)).thenReturn(expectedCal);

        Calendar actualCal = LocalDateTimeConversions.toCalendar(ldt, mockConverter1);
        assertSame("The returned Calendar should be the one supplied by the Converter", expectedCal, actualCal);
        verify(mockConverter1, times(1)).convert(ldt, Calendar.class);
        verify(mockConverter1, times(1)).getOptions();

        // ----- Part 2: Pass an already‑a Calendar instance – Converter must not be used -----
        Calendar inputCal = Calendar.getInstance();
        inputCal.clear();
        inputCal.set(2022, Calendar.JANUARY, 1, 0, 0, 0);

        @SuppressWarnings("unchecked")
        Converter mockConverter2 = mock(Converter.class);
        // Stub options again to keep the method safe, even though it shouldn't be called
        ConverterOptions mockOptions2 = mock(ConverterOptions.class);
        when(mockConverter2.getOptions()).thenReturn(mockOptions2);
        when(mockOptions2.getZoneId()).thenReturn(null);

        Calendar resultCal = LocalDateTimeConversions.toCalendar(inputCal, mockConverter2);
        assertSame("When the source object is already a Calendar, the same instance should be returned", inputCal, resultCal);
        verifyNoInteractions(mockConverter2);
    }
}
