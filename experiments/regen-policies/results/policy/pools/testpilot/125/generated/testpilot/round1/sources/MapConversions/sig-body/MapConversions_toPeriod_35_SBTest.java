package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.MapConversions;
import org.junit.Test;
import org.mockito.Mockito;

import java.time.Period;
import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.assertEquals;

/**
 * Tests for {@link MapConversions#toPeriod(Object, Converter)}.
 */
public class MapConversions_toPeriod_35_SBTest {

    @Test
    public void testToPeriod() {
        // Mock a Converter that simply returns the supplied Number unchanged when converting to int.class
        Converter converter = Mockito.mock(Converter.class);
        Mockito.when(converter.convert(Mockito.any(), Mockito.eq(int.class)))
                .thenAnswer(invocation -> {
                    Object arg = invocation.getArgument(0);
                    // The method expects a Number; the test supplies Numbers, so just return it.
                    return (Number) arg;
                });

        // -----------------------------------------------------------------
        // 1. Normal map with explicit years, months and days
        // -----------------------------------------------------------------
        Map<String, Object> map = new HashMap<>();
        map.put("years", 2);
        map.put("months", 3);
        map.put("days", 5);

        Period result = MapConversions.toPeriod(map, converter);
        assertEquals(Period.of(2, 3, 5), result);

        // -----------------------------------------------------------------
        // 2. Empty map – defaults should be used (0 years, 0 months, 0 days)
        // -----------------------------------------------------------------
        Map<String, Object> emptyMap = new HashMap<>();
        Period defaultResult = MapConversions.toPeriod(emptyMap, converter);
        assertEquals(Period.of(0, 0, 0), defaultResult);
    }
}
