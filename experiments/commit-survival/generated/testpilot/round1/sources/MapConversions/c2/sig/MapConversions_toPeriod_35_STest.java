package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.CompactLinkedMap;
import java.time.Period;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link MapConversions#toPeriod(Object, Converter)}.
 */
public class MapConversions_toPeriod_35_STest {

    @Test
    public void testToPeriod() {
        // Arrange – a mock Converter that simply returns the supplied value unchanged.
        Converter mockConverter = Mockito.mock(Converter.class);
        Mockito.when(mockConverter.convert(Mockito.any(), Mockito.eq(Integer.class)))
               .thenAnswer(invocation -> invocation.getArgument(0));

        // 1️⃣ Convert from an ISO‑8601 period string.
        String isoString = "P1Y2M3D";
        Period fromString = MapConversions.toPeriod(isoString, mockConverter);
        assertEquals("Period parsed from ISO‑8601 string is incorrect",
                     Period.of(1, 2, 3), fromString);

        // 2️⃣ Convert from a map containing year/month/day entries.
        CompactLinkedMap map = new CompactLinkedMap();
        map.put("years", 1);
        map.put("months", 2);
        map.put("days", 3);

        Period fromMap = MapConversions.toPeriod(map, mockConverter);
        assertEquals("Period built from map entries is incorrect",
                     Period.of(1, 2, 3), fromMap);
    }
}
