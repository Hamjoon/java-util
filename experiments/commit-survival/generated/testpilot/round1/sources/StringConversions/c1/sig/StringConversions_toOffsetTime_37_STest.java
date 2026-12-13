package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.StringConversions;
import com.cedarsoftware.util.convert.Converter;
import java.time.OffsetTime;
import java.time.ZoneOffset;
import org.junit.Test;
import static org.junit.Assert.*;

public class StringConversions_toOffsetTime_37_STest {

    @Test
    public void testToOffsetTime() {
        // null input should return null
        assertNull(StringConversions.toOffsetTime(null, null));

        // String input should be parsed correctly
        String timeStr = "12:34:56+02:00";
        OffsetTime expected = OffsetTime.of(12, 34, 56, 0, ZoneOffset.ofHours(2));
        OffsetTime fromString = StringConversions.toOffsetTime(timeStr, null);
        assertEquals("String should be converted to the expected OffsetTime", expected, fromString);

        // Passing an OffsetTime should return an equal OffsetTime
        OffsetTime now = OffsetTime.now();
        OffsetTime fromOffsetTime = StringConversions.toOffsetTime(now, null);
        assertEquals("OffsetTime input should be returned unchanged (equal)", now, fromOffsetTime);
    }
}
