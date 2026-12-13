package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.MapConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

/**
 * Tests for {@link MapConversions#toLocalDateTime(Object, Converter)}.
 */
public class MapConversions_toLocalDateTime_28_STest {

    @Test
    public void testToLocalDateTime() {
        // Create a mock Converter – it will not be used for the cases we test.
        Converter converter = Mockito.mock(Converter.class);

        // 1. Null input should return null.
        assertNull("Converting null should yield null",
                MapConversions.toLocalDateTime(null, converter));

        // 2. Passing a LocalDateTime should return the same instance (no conversion needed).
        LocalDateTime now = LocalDateTime.now();
        assertSame("Passing a LocalDateTime should return the same instance",
                now, MapConversions.toLocalDateTime(now, converter));

        // 3. Converting a Map representation of a date‑time should produce the expected LocalDateTime.
        //    The Map must contain the keys used by MapConversions: year, month, day, hour, minute, second, nano.
        Map<String, Object> dateMap = new HashMap<>();
        dateMap.put("year",   1970);
        dateMap.put("month",  1);
        dateMap.put("day",    1);
        dateMap.put("hour",   0);
        dateMap.put("minute", 0);
        dateMap.put("second", 0);
        dateMap.put("nano",   0);

        LocalDateTime expected = LocalDateTime.of(1970, 1, 1, 0, 0, 0, 0);
        LocalDateTime actual   = MapConversions.toLocalDateTime(dateMap, converter);

        assertEquals("Map should be converted to the correct LocalDateTime", expected, actual);
    }
}
