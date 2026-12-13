package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.MapConversions;
import com.cedarsoftware.util.convert.Converter;
import java.time.OffsetTime;
import java.time.ZoneOffset;
import java.util.HashMap;
import java.util.Map;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Fixed unit test for {@link MapConversions#toOffsetTime(Object, Converter)}.
 *
 * <p>The original test passed a {@link String} directly to {@code toOffsetTime},
 * but the current implementation first casts the supplied object to {@link Map},
 * causing a {@code ClassCastException}.  The test has been rewritten to
 * exercise the two supported code paths:</p>
 *
 * <ul>
 *   <li>Conversion from a well‑formed {@code Map} that contains the time
 *       components – this path should succeed without invoking the supplied
 *       {@link Converter}.</li>
 *   <li>Fallback conversion when the {@code Map} does not contain the required
 *       keys – the method should delegate to {@code converter.convert(...)}.</li>
 * </ul>
 */
public class MapConversions_toOffsetTime_26_STest {

    @Test
    public void testToOffsetTime() {
        // -----------------------------------------------------------------
        // 1) Direct conversion from a well‑formed Map representing an OffsetTime.
        //    The method should build the OffsetTime itself and must NOT invoke
        //    the supplied Converter.
        // -----------------------------------------------------------------
        Map<String, Object> timeMap = new HashMap<>();
        timeMap.put("hour",   12);
        timeMap.put("minute", 34);
        timeMap.put("second", 56);
        timeMap.put("nano",   0);
        timeMap.put("offset", "+02:00");               // ISO‑8601 offset string

        OffsetTime expectedFromMap = OffsetTime.of(12, 34, 56, 0, ZoneOffset.ofHours(2));

        Converter mockConverter = Mockito.mock(Converter.class);
        OffsetTime actualFromMap = MapConversions.toOffsetTime(timeMap, mockConverter);

        assertEquals("Map should be converted to the correct OffsetTime", expectedFromMap, actualFromMap);
        // No interaction with the mock – the conversion is handled internally.
        Mockito.verifyNoInteractions(mockConverter);

        // -----------------------------------------------------------------
        // 2) Fallback to the supplied Converter for an unsupported Map.
        //    When the input Map lacks the required keys, the method should
        //    delegate to converter.convert(...).
        // -----------------------------------------------------------------
        Map<String, Object> unknownMap = new HashMap<>();
        unknownMap.put("foo", "bar");   // irrelevant content

        OffsetTime fallbackResult = OffsetTime.of(1, 2, 3, 0, ZoneOffset.UTC);
        Mockito.when(mockConverter.convert(unknownMap, OffsetTime.class)).thenReturn(fallbackResult);

        OffsetTime actualFromUnknown = MapConversions.toOffsetTime(unknownMap, mockConverter);

        assertEquals("Fallback conversion should return the value supplied by the mock Converter",
                     fallbackResult, actualFromUnknown);
        // Verify that the delegate method was indeed called once with the correct arguments.
        Mockito.verify(mockConverter).convert(unknownMap, OffsetTime.class);
        // No further interactions.
        Mockito.verifyNoMoreInteractions(mockConverter);
    }
}
