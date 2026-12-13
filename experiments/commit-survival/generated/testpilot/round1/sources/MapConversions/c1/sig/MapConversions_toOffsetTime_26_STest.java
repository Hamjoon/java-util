package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.MapConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.time.OffsetTime;
import java.time.ZoneOffset;

/**
 * Tests for {@link MapConversions#toOffsetTime(Object, Converter)}.
 */
public class MapConversions_toOffsetTime_26_STest {

    @Test
    public void testToOffsetTime() {
        // 1. Convert a well‑formed ISO‑8601 offset‑time string.
        String timeString = "12:34:56+02:00";
        OffsetTime expectedFromString = OffsetTime.of(12, 34, 56, 0, ZoneOffset.ofHours(2));
        OffsetTime actualFromString = MapConversions.toOffsetTime(timeString, Mockito.mock(Converter.class));
        assertEquals("String should be converted to the correct OffsetTime", expectedFromString, actualFromString);

        // 2. Pass an OffsetTime instance – the method should return the same instance (or an equal one).
        OffsetTime now = OffsetTime.now();
        OffsetTime actualFromOffsetTime = MapConversions.toOffsetTime(now, null);
        assertEquals("OffsetTime input should be returned unchanged", now, actualFromOffsetTime);

        // 3. Null input should yield null output.
        assertNull("Null input must produce null output", MapConversions.toOffsetTime(null, null));
    }
}
