package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.MapConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.time.Year;
import java.time.LocalDate;
import java.util.Calendar;
import java.util.Date;
import java.util.TimeZone;

public class MapConversions_toYear_38_STest {

    @Test
    public void testToYear() {
        // Create a mock Converter – it will be used only for the fallback case.
        Converter mockConverter = Mockito.mock(Converter.class);

        // 1. Direct conversion from a String
        assertEquals(Year.of(2020), MapConversions.toYear("2020", mockConverter));

        // 2. Direct conversion from a Number (Integer)
        assertEquals(Year.of(2021), MapConversions.toYear(2021, mockConverter));

        // 3. Direct conversion from a java.util.Date
        Calendar cal = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
        cal.set(2022, Calendar.MARCH, 4, 0, 0, 0);
        cal.set(Calendar.MILLISECOND, 0);
        Date date = cal.getTime();
        assertEquals(Year.of(2022), MapConversions.toYear(date, mockConverter));

        // 4. Direct conversion from a java.time.LocalDate
        LocalDate localDate = LocalDate.of(2023, 5, 6);
        assertEquals(Year.of(2023), MapConversions.toYear(localDate, mockConverter));

        // 5. When the object is already a Year, the same instance should be returned
        Year alreadyYear = Year.of(2025);
        assertSame(alreadyYear, MapConversions.toYear(alreadyYear, mockConverter));

        // 6. Fallback to the provided Converter for an unknown type
        Year expectedFromConverter = Year.of(1999);
        Mockito.when(mockConverter.convert(Mockito.any(), Mockito.eq(Year.class)))
               .thenReturn(expectedFromConverter);

        Object unknown = new Object();
        Year result = MapConversions.toYear(unknown, mockConverter);
        assertEquals(expectedFromConverter, result);
        Mockito.verify(mockConverter, Mockito.times(1)).convert(unknown, Year.class);
    }
}
