package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.YearConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import java.time.Year;
import java.time.LocalDate;
import java.util.Calendar;
import java.util.Date;
import org.mockito.Mockito;

public class YearConversions_toLong_1_STest {

    @Test
    public void testToLong() {
        // Arrange – a mock Converter (not used for the simple cases we test)
        Converter mockConverter = Mockito.mock(Converter.class);

        // 1. Number input
        assertEquals(2022L, YearConversions.toLong(Integer.valueOf(2022), mockConverter));

        // 2. String input (numeric)
        assertEquals(1999L, YearConversions.toLong("1999", mockConverter));

        // 3. java.time.Year input
        assertEquals(2005L, YearConversions.toLong(Year.of(2005), mockConverter));

        // 4. java.time.LocalDate input
        assertEquals(2010L, YearConversions.toLong(LocalDate.of(2010, 5, 15), mockConverter));

        // 5. java.util.Date input – construct a Date representing 2021‑03‑04
        Calendar cal = Calendar.getInstance();
        cal.setLenient(false);
        cal.clear();
        cal.set(2021, Calendar.MARCH, 4);
        Date date = cal.getTime();
        assertEquals(2021L, YearConversions.toLong(date, mockConverter));

        // 6. Unsupported type should result in IllegalArgumentException
        try {
            YearConversions.toLong(new Object(), mockConverter);
            fail("Expected IllegalArgumentException for unsupported type");
        } catch (IllegalArgumentException expected) {
            // expected exception
        }
    }
}
