package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.MapConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.sql.Date;
import java.util.Calendar;

/**
 * Tests for {@link MapConversions#toSqlDate(Object, Converter)}.
 */
public class MapConversions_toSqlDate_18_STest {

    @Test
    public void testToSqlDate() {
        // -----------------------------------------------------------------
        // 1. Direct conversion from java.util.Date to java.sql.Date
        // -----------------------------------------------------------------
        Calendar cal = Calendar.getInstance();
        cal.set(2020, Calendar.JANUARY, 15, 0, 0, 0);
        cal.set(Calendar.MILLISECOND, 0);
        java.util.Date utilDate = cal.getTime();

        Date sqlDate = MapConversions.toSqlDate(utilDate, null);
        assertNotNull("Resulting java.sql.Date should not be null", sqlDate);
        // java.sql.Date stores the same millisecond value as java.util.Date (date part only)
        assertEquals("The epoch millisecond value should be preserved", utilDate.getTime(), sqlDate.getTime());

        // -----------------------------------------------------------------
        // 2. Conversion via a supplied Converter when the source is a String
        // -----------------------------------------------------------------
        String dateString = "2021-03-10";
        Date expectedSqlDate = Date.valueOf(dateString);

        // Mock a Converter that knows how to turn the String into a java.sql.Date
        Converter mockConverter = Mockito.mock(Converter.class);
        Mockito.when(mockConverter.convert(dateString, Date.class)).thenReturn(expectedSqlDate);

        Date convertedDate = MapConversions.toSqlDate(dateString, mockConverter);
        assertSame("The method should return the Date supplied by the Converter", expectedSqlDate, convertedDate);

        // Verify that the mock Converter was actually invoked with the correct arguments
        Mockito.verify(mockConverter).convert(dateString, Date.class);
    }
}
