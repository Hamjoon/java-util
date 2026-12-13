package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.ZoneOffsetConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import java.time.ZoneId;
import java.time.ZoneOffset;

public class ZoneOffsetConversions_toZoneId_2_SBTest {

    @Test
    public void testToZoneId() {
        // 1. Converting a ZoneOffset should return the same instance (ZoneOffset is a ZoneId)
        ZoneOffset offset = ZoneOffset.ofHoursMinutes(2, 30);
        ZoneId resultFromOffset = ZoneOffsetConversions.toZoneId(offset, null);
        assertSame("ZoneOffset should be returned unchanged as a ZoneId", offset, resultFromOffset);

        // 2. Converting a ZoneId (that is not a ZoneOffset) should also return the same instance
        ZoneId zone = ZoneId.of("America/New_York");
        ZoneId resultFromZone = ZoneOffsetConversions.toZoneId(zone, null);
        assertSame("ZoneId should be returned unchanged", zone, resultFromZone);

        // 3. Passing an incompatible type should result in a ClassCastException
        Object notAZone = new Object();
        try {
            ZoneOffsetConversions.toZoneId(notAZone, null);
            fail("Expected ClassCastException when converting a non‑ZoneId object");
        } catch (ClassCastException e) {
            // expected – verify the message mentions the source object's class
            assertTrue(e.getMessage().contains("java.lang.Object"));
        }
    }
}
