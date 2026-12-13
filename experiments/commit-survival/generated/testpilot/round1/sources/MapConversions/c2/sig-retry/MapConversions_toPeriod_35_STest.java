package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.CompactLinkedMap;
import java.time.Period;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link MapConversions#toPeriod(Object, Converter)}.
 *
 * The original test attempted to convert an ISO‑8601 string directly via
 * {@code MapConversions.toPeriod}.  The current implementation of
 * {@code MapConversions.toPeriod} only supports conversion from a {@code Map}
 * representation (or a {@code Period} instance) and therefore throws a
 * {@code ClassCastException} when a {@code String} is supplied.  This test
 * has been adjusted to verify the supported map‑based conversion path.
 */
public class MapConversions_toPeriod_35_STest {

    @Test
    public void testToPeriodFromMap() {
        // Arrange – a mock Converter that simply returns the supplied value unchanged.
        Converter mockConverter = Mockito.mock(Converter.class);
        Mockito.when(mockConverter.convert(Mockito.any(), Mockito.eq(Integer.class)))
               .thenAnswer(invocation -> invocation.getArgument(0));

        // Build a map containing year/month/day entries.
        CompactLinkedMap map = new CompactLinkedMap();
        map.put("years", 1);
        map.put("months", 2);
        map.put("days", 3);

        // Act – convert the map to a Period.
        Period fromMap = MapConversions.toPeriod(map, mockConverter);

        // Assert – the resulting Period matches the expected values.
        assertEquals("Period built from map entries is incorrect",
                     Period.of(1, 2, 3), fromMap);
    }
}
