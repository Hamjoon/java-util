package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.CalendarConversions;
import com.cedarsoftware.util.convert.MapConversions;
import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.ConverterOptions;
import com.cedarsoftware.util.convert.ConverterFunction;
import org.junit.Test;

import java.util.Calendar;
import java.util.GregorianCalendar;
import java.util.Map;

import static org.junit.Assert.*;

public class CalendarConversions_toMap_21_SBTest {

    /**
     * Verify that {@code CalendarConversions.toMap(Object, Converter)} returns a map
     * containing a single entry whose key is {@link MapConversions#CALENDAR} and whose
     * value is the result of delegating to the supplied {@link Converter}.
     */
    @Test
    public void testToMap() {
        // Arrange – a deterministic Calendar instance
        Calendar calendar = new GregorianCalendar(2020, Calendar.JANUARY, 1, 12, 0, 0);
        calendar.setLenient(false);

        // Build a real Converter (it is final) and register a simple conversion
        // that always returns the constant string "converted" for Calendar objects.
        ConverterOptions options = new ConverterOptions();
        Converter converter = new Converter(options);
        converter.addConverter(
                Calendar.class,
                Object.class,
                (ConverterFunction<Calendar, Object>) from -> "converted"
        );

        // Act – invoke the method under test
        Map<String, Object> result = CalendarConversions.toMap(calendar, converter);

        // Assert – the map must contain exactly one entry with the expected key/value
        assertNotNull("Resulting map should not be null", result);
        assertEquals("Map should contain exactly one entry", 1, result.size());
        assertTrue("Map should contain the CALENDAR key",
                result.containsKey(MapConversions.CALENDAR));
        assertEquals("Converter's output should be stored as the map value",
                "converted", result.get(MapConversions.CALENDAR));
    }
}
