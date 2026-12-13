package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.TimeZoneConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import java.time.ZoneOffset;
import java.util.TimeZone;

public class TimeZoneConversions_toZoneOffset_4_STest {

    @Test
    public void testToZoneOffset() {
        // 1. Direct ZoneOffset instance should be returned unchanged
        ZoneOffset offset = ZoneOffset.ofHoursMinutes(5, 30);
        Object result = TimeZoneConversions.toZoneOffset(offset, null);
        assertSame("When a ZoneOffset is supplied it should be returned unchanged", offset, result);

        // 2. Simple string representation "+02:00"
        ZoneOffset result2 = (ZoneOffset) TimeZoneConversions.toZoneOffset("+02:00", null);
        assertEquals("String '+02:00' should convert to ZoneOffset +02:00", ZoneOffset.ofHours(2), result2);

        // 3. java.util.TimeZone instance (GMT-04:00)
        TimeZone tz = TimeZone.getTimeZone("GMT-04:00");
        ZoneOffset result3 = (ZoneOffset) TimeZoneConversions.toZoneOffset(tz, null);
        assertEquals("TimeZone GMT-04:00 should convert to ZoneOffset -04:00", ZoneOffset.ofHours(-4), result3);

        // 4. String with UTC prefix "UTC+5:45"
        ZoneOffset result4 = (ZoneOffset) TimeZoneConversions.toZoneOffset("UTC+5:45", null);
        assertEquals("String 'UTC+5:45' should convert to ZoneOffset +05:45", ZoneOffset.ofHoursMinutes(5, 45), result4);
    }
}
