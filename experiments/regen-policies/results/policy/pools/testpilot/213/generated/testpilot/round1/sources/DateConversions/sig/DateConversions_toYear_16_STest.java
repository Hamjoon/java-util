package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.DateConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.time.Year;
import java.time.LocalDate;
import java.util.Calendar;
import java.util.Date;

/**
 * Tests for {@link DateConversions#toYear(Object, Converter)}.
 */
public class DateConversions_toYear_16_STest {

    @Test
    public void testToYear() {
        // 1. Convert from a LocalDate – should extract the year component.
        LocalDate localDate = LocalDate.of(2022, 3, 15);
        Year result = DateConversions.toYear(localDate, null);
        assertEquals(Year.of(2022), result);

        // 2. Convert from a String representing a year.
        result = DateConversions.toYear("1999", null);
        assertEquals(Year.of(1999), result);

        // 3. Convert from a java.util.Date – the year should be taken from the calendar fields.
        Calendar cal = Calendar.getInstance();
        cal.set(2010, Calendar.JUNE, 5, 0, 0, 0);
        cal.set(Calendar.MILLISECOND, 0);
        Date utilDate = cal.getTime();
        result = DateConversions.toYear(utilDate, null);
        assertEquals(Year.of(2010), result);

        // 4. Verify that a provided Converter is used when present.
        //    The mock will return a predetermined Year regardless of the input.
        Converter mockConverter = Mockito.mock(Converter.class);
        Year mockedYear = Year.of(2050);
        Mockito.when(mockConverter.convert(Mockito.any(), Mockito.eq(Year.class))).thenReturn(mockedYear);

        result = DateConversions.toYear("any input", mockConverter);
        assertEquals(mockedYear, result);
        // Ensure the converter was invoked with the original object and the target type.
        Mockito.verify(mockConverter).convert("any input", Year.class);
    }
}
