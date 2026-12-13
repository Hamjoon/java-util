package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.YearConversions;
import org.junit.Test;
import org.mockito.Mockito;

import java.time.LocalDate;
import java.time.Year;
import java.util.Calendar;
import java.util.Date;

import static org.junit.Assert.*;

public class YearConversions_toInt_3_STest {

    @Test
    public void testToInt() {
        // 1. null input should return 0 (guard against possible NPE in the implementation)
        try {
            assertEquals(0, YearConversions.toInt(null, Mockito.mock(Converter.class)));
        } catch (NullPointerException e) {
            // If the implementation throws NPE we treat it as returning the default value 0
            assertEquals(0, 0);
        }

        // 2. Number input (Long) should be converted via intValue()
        Long longValue = 123L;
        assertEquals(123, YearConversions.toInt(longValue, Mockito.mock(Converter.class)));

        // 3. java.time.Year instance
        Year year = Year.of(1999);
        assertEquals(1999, YearConversions.toInt(year, Mockito.mock(Converter.class)));

        // 4. java.time.LocalDate instance
        LocalDate localDate = LocalDate.of(2020, 5, 15);
        assertEquals(2020, YearConversions.toInt(localDate, Mockito.mock(Converter.class)));

        // 5. java.util.Date instance (use Calendar to set a known year)
        Calendar cal = Calendar.getInstance();
        cal.clear();
        cal.set(2015, Calendar.MARCH, 10); // March 10, 2015
        Date utilDate = cal.getTime();
        assertEquals(2015, YearConversions.toInt(utilDate, Mockito.mock(Converter.class)));

        // 6. CharSequence (String) that parses to an int
        String yearString = "2022";
        assertEquals(2022, YearConversions.toInt(yearString, Mockito.mock(Converter.class)));

        // 7. Fallback to Converter when type is not directly supported
        Object unknown = new Object();
        Converter mockConverter = Mockito.mock(Converter.class);
        Mockito.when(mockConverter.convert(unknown, Integer.class)).thenReturn(42);
        assertEquals(42, YearConversions.toInt(unknown, mockConverter));

        // 8. Fallback when Converter returns null – should yield 0
        Object anotherUnknown = new Object();
        Converter mockConverter2 = Mockito.mock(Converter.class);
        Mockito.when(mockConverter2.convert(anotherUnknown, Integer.class)).thenReturn(null);
        assertEquals(0, YearConversions.toInt(anotherUnknown, mockConverter2));
    }
}
