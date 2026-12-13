package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.ZoneOffsetConversions;
import org.junit.Test;
import static org.junit.Assert.*;

import java.time.ZoneId;
import java.time.ZoneOffset;

/**
 * Tests for {@link ZoneOffsetConversions#toZoneId(Object, Converter)}.
 */
public class ZoneOffsetConversions_toZoneId_2_SBTest {

    @Test
    public void testToZoneId() {
        // 1. Pass a ZoneId – should be returned unchanged.
        ZoneId utc = ZoneId.of("UTC");
        assertSame("ZoneId should be returned unchanged", utc,
                ZoneOffsetConversions.toZoneId(utc, null));

        // 2. Pass a String – should be converted to the corresponding ZoneId.
        String nyString = "America/New_York";
        ZoneId nyFromString = ZoneOffsetConversions.toZoneId(nyString, null);
        assertEquals("String should be converted to ZoneId", ZoneId.of(nyString), nyFromString);

        // 3. Pass a ZoneOffset – should be converted to a ZoneId with that offset.
        ZoneOffset offset = ZoneOffset.ofHours(-5);
        ZoneId offsetZone = ZoneOffsetConversions.toZoneId(offset, null);
        assertEquals("ZoneOffset should be converted to a ZoneId with the same offset",
                ZoneId.ofOffset("UTC", offset), offsetZone);

        // 4. Pass an unsupported type – should throw a ClassCastException (as per the stub implementation).
        try {
            ZoneOffsetConversions.toZoneId(Integer.valueOf(42), null);
            fail("Expected ClassCastException for unsupported input type");
        } catch (ClassCastException expected) {
            // Expected path – test passes.
        }
    }
}
