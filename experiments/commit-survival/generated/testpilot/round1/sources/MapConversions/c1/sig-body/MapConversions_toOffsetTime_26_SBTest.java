package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.CompactLinkedMap;
import org.junit.Test;
import org.mockito.Mockito;

import java.time.OffsetTime;
import java.time.ZoneOffset;

import static com.cedarsoftware.util.convert.MapConversions.*;
import static org.junit.Assert.*;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.any;

/**
 * Tests for {@link MapConversions#toOffsetDateTime(Object, Converter)} (specifically the
 * {@code toOffsetTime(Object, Converter)} overload). The test covers the two main conversion
 * paths:
 * <ul>
 *   <li>Conversion from a map that contains hour/minute/second/nano and offset hour/minute.</li>
 *   <li>Conversion from a map that contains a {@code TIME} entry which is delegated to the
 *       {@link Converter}.</li>
 * </ul>
 */
public class MapConversions_toOffsetTime_26_SBTest {

    @Test
    public void testToOffsetTime() {
        // ------------------------------------------------------------
        // 1) Map with explicit hour/minute/second/nano + offset fields
        // ------------------------------------------------------------
        CompactLinkedMap map = new CompactLinkedMap();
        map.put(HOUR, 5);
        map.put(MINUTE, 30);
        map.put(SECOND, 15);
        map.put(NANOS, 123_456_789);
        map.put(OFFSET_HOUR, 2);
        map.put(OFFSET_MINUTE, 0);

        // Mock a Converter that simply returns the numeric value for int.class
        // and returns the supplied OffsetTime for OffsetTime.class.
        Converter converter = Mockito.mock(Converter.class);
        Mockito.when(converter.convert(any(), eq(int.class))).thenAnswer(invocation -> {
            Object arg = invocation.getArgument(0);
            return ((Number) arg).intValue();
        });

        OffsetTime expected = OffsetTime.of(5, 30, 15, 123_456_789,
                                            ZoneOffset.ofHoursMinutes(2, 0));
        OffsetTime result = MapConversions.toOffsetTime(map, converter);
        assertEquals("OffsetTime built from map fields does not match expected value", expected, result);

        // ------------------------------------------------------------
        // 2) Map with a TIME entry – conversion delegated to the Converter
        // ------------------------------------------------------------
        CompactLinkedMap timeMap = new CompactLinkedMap();
        String timeString = "10:20+01:00";
        timeMap.put(TIME, timeString);

        OffsetTime parsed = OffsetTime.parse(timeString);
        Mockito.when(converter.convert(timeString, OffsetTime.class)).thenReturn(parsed);

        OffsetTime timeResult = MapConversions.toOffsetTime(timeMap, converter);
        assertEquals("OffsetTime returned from TIME entry conversion does not match expected value",
                     parsed, timeResult);
    }
}
