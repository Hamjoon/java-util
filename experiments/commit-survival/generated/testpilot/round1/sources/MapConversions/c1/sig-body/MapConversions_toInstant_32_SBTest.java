package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.CompactLinkedMap;
import org.junit.Test;
import org.mockito.Mockito;

import java.time.Instant;
import java.util.Map;

import static org.junit.Assert.*;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

public class MapConversions_toInstant_32_SBTest {

    @Test
    public void testToInstant() throws Exception {
        // ----- arrange -------------------------------------------------------
        // mock the Converter used by MapConversions
        Converter converter = Mockito.mock(Converter.class);

        // create a map that contains the required SECONDS and NANOS entries
        Map<String, Object> map = new CompactLinkedMap<>();

        // obtain the private static key constants from MapConversions via reflection
        String secondsKey = (String) MapConversions.class
                .getDeclaredField("SECONDS")
                .get(null);
        String nanosKey = (String) MapConversions.class
                .getDeclaredField("NANOS")
                .get(null);

        // values that will be stored in the map (they can be any Object, the
        // converter will turn them into longs)
        Object rawSeconds = "12345";
        Object rawNanos   = "67890";

        map.put(secondsKey, rawSeconds);
        map.put(nanosKey, rawNanos);

        // define what the mock converter should return when asked to convert the
        // raw values to long
        long expectedSeconds = 1_234_567L;
        long expectedNanos   = 890L;

        when(converter.convert(eq(rawSeconds), eq(long.class))).thenReturn(expectedSeconds);
        when(converter.convert(eq(rawNanos),   eq(long.class))).thenReturn(expectedNanos);

        // ----- act -----------------------------------------------------------
        Instant result = MapConversions.toInstant(map, converter);

        // ----- assert --------------------------------------------------------
        Instant expected = Instant.ofEpochSecond(expectedSeconds, expectedNanos);
        assertEquals("Instant produced from map does not match expected value", expected, result);

        // verify that the converter was called exactly as we expect
        verify(converter, times(1)).convert(eq(rawSeconds), eq(long.class));
        verify(converter, times(1)).convert(eq(rawNanos),   eq(long.class));
        verifyNoMoreInteractions(converter);
    }
}
