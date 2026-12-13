package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import org.mockito.Mockito;

import java.sql.Date;
import java.util.Calendar;
import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;

/**
 * Tests for {@link MapConversions#toSqlDate(Object, Converter)}.
 *
 * The original test passed a {@code java.util.Date} directly to {@code toSqlDate},
 * but the implementation expects a {@code Map} representation of the value.
 * This fixed version supplies the appropriate {@code Map} structures.
 */
public class MapConversions_toSqlDate_18_STest {

    @Test
    public void testToSqlDateFromMapWithTime() {
        // -----------------------------------------------------------------
        // 1. Direct conversion from a Map containing a "time" entry (milliseconds)
        // -----------------------------------------------------------------
        Calendar cal = Calendar.getInstance();
        cal.set(2020, Calendar.JANUARY, 15, 0, 0, 0);
        cal.set(Calendar.MILLISECOND, 0);
        java.util.Date utilDate = cal.getTime();

        // Map representation expected by MapConversions.toSqlDate
        Map<String, Object> map = new HashMap<>();
        map.put("time", utilDate.getTime());

        Date sqlDate = MapConversions.toSqlDate(map, null);
        assertNotNull("Resulting java.sql.Date should not be null", sqlDate);
        // java.sql.Date stores the same millisecond value as java.util.Date (date part only)
        assertEquals("The epoch millisecond value should be preserved",
                utilDate.getTime(), sqlDate.getTime());
    }

    @Test
    public void testToSqlDateFromMapWithStringUsingConverter() {
        // -----------------------------------------------------------------
        // 2. Conversion via a supplied Converter when the source is a String
        //    wrapped inside a Map (the MapConversions implementation extracts the
        //    value and then delegates to the Converter).
        // -----------------------------------------------------------------
        String dateString = "2021-03-10";
        Date expectedSqlDate = Date.valueOf(dateString);

        // Mock a Converter that knows how to turn the String into a java.sql.Date
        Converter mockConverter = Mockito.mock(Converter.class);
        Mockito.when(mockConverter.convert(dateString, Date.class)).thenReturn(expectedSqlDate);

        // Map representation expected by MapConversions.toSqlDate
        Map<String, Object> map = new HashMap<>();
        map.put("value", dateString);

        Date convertedDate = MapConversions.toSqlDate(map, mockConverter);
        assertSame("The method should return the Date supplied by the Converter",
                expectedSqlDate, convertedDate);

        // Verify that the mock Converter was actually invoked with the correct arguments
        Mockito.verify(mockConverter).convert(dateString, Date.class);
    }
}
