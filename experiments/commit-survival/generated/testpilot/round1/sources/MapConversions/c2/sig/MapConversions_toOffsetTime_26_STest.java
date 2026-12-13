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
        // Create a mock Converter – the method under test does not need any
        // conversion assistance for the cases we are exercising.
        Converter converter = Mockito.mock(Converter.class);

        // 1. Null input should yield null.
        assertNull("Null source must return null", MapConversions.toOffsetTime(null, converter));

        // 2. A correctly formatted ISO‑8601 string should be parsed into an OffsetTime.
        String isoString = "10:15:30+01:00";
        OffsetTime expected = OffsetTime.of(10, 15, 30, 0, ZoneOffset.ofHours(1));
        OffsetTime fromString = MapConversions.toOffsetTime(isoString, converter);
        assertEquals("String should be converted to the expected OffsetTime", expected, fromString);

        // 3. An existing OffsetTime instance should be returned unchanged (same reference).
        OffsetTime now = OffsetTime.now();
        OffsetTime fromOffsetTime = MapConversions.toOffsetTime(now, converter);
        assertSame("Already an OffsetTime – the same instance must be returned", now, fromOffsetTime);
    }
}
