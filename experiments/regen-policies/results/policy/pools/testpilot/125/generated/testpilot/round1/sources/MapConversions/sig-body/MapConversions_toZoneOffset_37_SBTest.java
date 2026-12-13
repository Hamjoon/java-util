package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.MapConversions;
import org.junit.Test;
import org.mockito.Mockito;

import java.time.ZoneOffset;
import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.assertEquals;

/**
 * Tests for {@link MapConversions#toZoneOffset(Object, Converter)}.
 */
public class MapConversions_toZoneOffset_37_SBTest {

    @Test
    public void testToZoneOffset() {
        // ----- arrange -------------------------------------------------------
        // Build a map that contains the required keys.
        Map<String, Object> map = new HashMap<>();
        map.put("hours",   5);
        map.put("minutes", 30);
        map.put("seconds", 15);

        // Mock a Converter that simply returns the supplied integer values.
        Converter converter = Mockito.mock(Converter.class);
        Mockito.when(converter.convert(5, int.class)).thenReturn(5);
        Mockito.when(converter.convert(30, int.class)).thenReturn(30);
        Mockito.when(converter.convert(15, int.class)).thenReturn(15);

        // ----- act -----------------------------------------------------------
        ZoneOffset result = MapConversions.toZoneOffset(map, converter);

        // ----- assert --------------------------------------------------------
        ZoneOffset expected = ZoneOffset.ofHoursMinutesSeconds(5, 30, 15);
        assertEquals("The ZoneOffset produced from the map does not match the expected value.", 
                     expected, result);
    }
}
