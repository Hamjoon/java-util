package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.YearConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.time.Year;
import java.util.Calendar;
import java.util.GregorianCalendar;

/**
 * Tests for {@link YearConversions#toShort(Object, Converter)}.
 */
public class YearConversions_toShort_2_STest {

    @Test
    public void testToShort() {
        // direct conversion from java.time.Year
        assertEquals((short) 2021, YearConversions.toShort(Year.of(2021), null));

        // direct conversion from Number
        assertEquals((short) 1999, YearConversions.toShort(Integer.valueOf(1999), null));

        // direct conversion from String
        assertEquals((short) 2005, YearConversions.toShort("2005", null));

        // direct conversion from Calendar
        Calendar cal = new GregorianCalendar();
        cal.set(Calendar.YEAR, 2010);
        assertEquals((short) 2010, YearConversions.toShort(cal, null));

        // null input should yield the default primitive value (0)
        assertEquals((short) 0, YearConversions.toShort(null, null));

        // when the value cannot be converted directly, the supplied Converter should be used
        Converter mockConverter = Mockito.mock(Converter.class);
        Mockito.when(mockConverter.convert("abc", short.class)).thenReturn((short) 123);
        assertEquals((short) 123, YearConversions.toShort("abc", mockConverter));
        Mockito.verify(mockConverter).convert("abc", short.class);
    }
}
