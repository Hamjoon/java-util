package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.MapConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.Calendar;
import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;

public class MapConversions_toCalendar_24_SBTest {

    @Test
    public void testToCalendar() {
        // Prepare a map that contains the typical calendar fields
        Map<String, Object> source = new HashMap<>();
        source.put("year", 2023);
        source.put("month", Calendar.JUNE);          // Calendar months are zero‑based
        source.put("day", 15);
        source.put("hour", 13);
        source.put("minute", 45);
        source.put("second", 30);
        source.put("millisecond", 123);

        // Mock a Converter that simply returns the supplied value (or coerces Numbers to the requested type)
        Converter converter = Mockito.mock(Converter.class);
        Mockito.when(converter.convert(Mockito.any(), Mockito.any(Class.class)))
                .thenAnswer(invocation -> {
                    Object value = invocation.getArgument(0);
                    Class<?> target = invocation.getArgument(1);
                    if (target == Integer.class || target == int.class) {
                        return ((Number) value).intValue();
                    }
                    if (target == Long.class || target == long.class) {
                        return ((Number) value).longValue();
                    }
                    // For any other type just return the value unchanged
                    return value;
                });

        // Execute the method under test
        Calendar cal = MapConversions.toCalendar(source, converter);

        // Verify that the Calendar was populated correctly
        assertNotNull("Resulting Calendar should not be null", cal);
        assertEquals(2023, cal.get(Calendar.YEAR));
        assertEquals(Calendar.JUNE, cal.get(Calendar.MONTH));
        assertEquals(15, cal.get(Calendar.DAY_OF_MONTH));
        assertEquals(13, cal.get(Calendar.HOUR_OF_DAY));
        assertEquals(45, cal.get(Calendar.MINUTE));
        assertEquals(30, cal.get(Calendar.SECOND));
        assertEquals(123, cal.get(Calendar.MILLISECOND));
    }
}
