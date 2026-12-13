package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.MapConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import java.time.OffsetTime;
import java.time.ZoneOffset;

/**
 * Tests for {@link MapConversions#toOffsetTime(Object, Converter)}.
 */
public class MapConversions_toOffsetTime_29_STest {

    @Test
    public void testToOffsetTime() {
        // Case 1: the source object is already an OffsetTime – should be returned unchanged.
        OffsetTime now = OffsetTime.now();
        OffsetTime resultFromOffsetTime = MapConversions.toOffsetTime(now, null);
        assertSame("When the source is already an OffsetTime it should be returned unchanged", now, resultFromOffsetTime);

        // Case 2: the source object is a correctly formatted ISO‑8601 string.
        String isoString = "12:34:56+03:00";
        OffsetTime expected = OffsetTime.of(12, 34, 56, 0, ZoneOffset.ofHours(3));
        OffsetTime resultFromString = MapConversions.toOffsetTime(isoString, null);
        assertEquals("String should be parsed into the correct OffsetTime", expected, resultFromString);
    }
}
