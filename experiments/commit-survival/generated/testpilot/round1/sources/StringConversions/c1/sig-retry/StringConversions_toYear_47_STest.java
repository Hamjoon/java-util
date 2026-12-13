package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.StringConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.time.Year;
import java.util.Calendar;
import java.util.Date;

/**
 * Tests for {@link StringConversions#toYear(Object, Converter)}.
 */
public class StringConversions_toYear_47_STest {

    @Test
    public void testToYear() {
        // 1. null input should return null
        assertNull(StringConversions.toYear(null, null));

        // 2. Already a Year instance should be returned unchanged
        Year year2021 = Year.of(2021);
        assertSame("Year instance should be returned as‑is", year2021,
                StringConversions.toYear(year2021, null));

        // 3. String representation of a year
        assertEquals("String \"1999\" should be parsed to Year.of(1999)",
                Year.of(1999), StringConversions.toYear("1999", null));

        // 4. Numeric input (Integer)
        assertEquals("Integer 2005 should be converted to Year.of(2005)",
                Year.of(2005), StringConversions.toYear(Integer.valueOf(2005), null));

        // 5. java.util.Date input – the year part of the date is used
        Calendar cal = Calendar.getInstance();
        cal.set(2010, Calendar.JANUARY, 15, 0, 0, 0);
        cal.set(Calendar.MILLISECOND, 0);
        Date date2010 = cal.getTime();
        assertEquals("Date representing 2010 should be converted to Year.of(2010)",
                Year.of(2010), StringConversions.toYear(date2010, null));

        // 6. Delegation to a provided Converter for an otherwise unsupported type
        Converter mockConverter = Mockito.mock(Converter.class);
        Mockito.when(mockConverter.convert(Mockito.eq("2022"), Mockito.eq(Year.class)))
               .thenReturn(Year.of(2022));

        Year result = StringConversions.toYear("2022", mockConverter);
        assertEquals("Mocked converter should supply Year.of(2022)", Year.of(2022), result);
        Mockito.verify(mockConverter).convert(Mockito.eq("2022"), Mockito.eq(Year.class));
    }
}
