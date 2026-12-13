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
        // Build a Calendar with the expected values so we can obtain the epoch millis.
        Calendar expected = Calendar.getInstance();
        expected.set(Calendar.YEAR, 2023);
        expected.set(Calendar.MONTH, Calendar.JUNE);          // Calendar months are zero‑based
        expected.set(Calendar.DAY_OF_MONTH, 15);
        expected.set(Calendar.HOUR_OF_DAY, 13);
        expected.set(Calendar.MINUTE, 45);
        expected.set(Calendar.SECOND, 30);
        expected.set(Calendar.MILLISECOND, 123);
        long epochMillis = expected.getTimeInMillis();

        // Prepare a map that contains the key that MapConversions.toCalendar expects.
        Map<String, Object> source = new HashMap<>();
        source.put("epochMillis", epochMillis);

        // Mock a Converter that can turn a Number (epoch millis) into a Calendar.
        Converter converter = Mockito.mock(Converter.class);
        Mockito.when(converter.convert(Mockito.any(), Mockito.any(Class.class)))
                .thenAnswer(invocation -> {
                    Object value = invocation.getArgument(0);
                    Class<?> target = invocation.getArgument(1);

                    // Convert to Calendar when requested.
                    if (target == Calendar.class) {
                        Calendar cal = Calendar.getInstance();
                        if (value instanceof Number) {
                            cal.setTimeInMillis(((Number) value).longValue());
                        } else if (value instanceof Calendar) {
                            cal.setTimeInMillis(((Calendar) value).getTimeInMillis());
                        }
                        return cal;
                    }

                    // Simple numeric conversions used elsewhere.
                    if (target == Integer.class || target == int.class) {
                        return ((Number) value).intValue();
                    }
                    if (target == Long.class || target == long.class) {
                        return ((Number) value).longValue();
                    }

                    // For any other type just return the value unchanged.
                    return value;
                });

        // Execute the method under test.
        Calendar cal = MapConversions.toCalendar(source, converter);

        // Verify that the Calendar was populated correctly.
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
