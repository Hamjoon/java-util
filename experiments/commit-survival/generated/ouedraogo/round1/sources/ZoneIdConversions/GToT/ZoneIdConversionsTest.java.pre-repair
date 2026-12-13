package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.CompactLinkedMap;
import java.time.ZoneId;
import java.util.Map;
import java.util.TimeZone;
import org.junit.Test;
import static org.junit.Assert.*;

public class ZoneIdConversionsTest {

    // -----------------------------------------------------------------------
    // Basic functionality tests
    // -----------------------------------------------------------------------

    @Test
    public void testToMap_BasicConversion() {
        ZoneId zoneId = ZoneId.of("America/New_York");
        // `converter` is not used inside the method – we can safely pass null
        Map<String, Object> result = ZoneIdConversions.toMap(zoneId, null);

        // The concrete implementation should be CompactLinkedMap
        assertTrue("Result map should be a CompactLinkedMap",
                result instanceof CompactLinkedMap);

        // Must contain exactly one entry with key "zone"
        assertEquals("Map should contain exactly one entry", 1, result.size());
        assertTrue("Map should contain key 'zone'", result.containsKey("zone"));
        assertEquals("Stored zone string must match zoneId.toString()",
                zoneId.toString(), result.get("zone"));
    }

    @Test
    public void testToTimeZone_BasicConversion() {
        ZoneId zoneId = ZoneId.of("UTC");
        TimeZone tz = ZoneIdConversions.toTimeZone(zoneId, null);

        assertNotNull("TimeZone must not be null", tz);
        // TimeZone#getID returns the same string as ZoneId#getId()
        assertEquals("TimeZone ID must equal ZoneId ID", zoneId.getId(), tz.getID());
    }

    // -----------------------------------------------------------------------
    // Edge‑case / exception tests for toMap
    // -----------------------------------------------------------------------

    @Test(expected = NullPointerException.class)
    public void testToMap_NullArgument() {
        ZoneIdConversions.toMap(null, null);
    }

    @Test(expected = ClassCastException.class)
    public void testToMap_WrongTypeArgument() {
        ZoneIdConversions.toMap("not a ZoneId", null);
    }

    // -----------------------------------------------------------------------
    // Edge‑case / exception tests for toTimeZone
    // -----------------------------------------------------------------------

    @Test(expected = NullPointerException.class)
    public void testToTimeZone_NullArgument() {
        ZoneIdConversions.toTimeZone(null, null);
    }

    @Test(expected = ClassCastException.class)
    public void testToTimeZone_WrongTypeArgument() {
        ZoneIdConversions.toTimeZone(Integer.valueOf(42), null);
    }

    @Test
    public void testToTimeZone_FixedOffsetZoneId() {
        // ZoneId with a fixed offset (no region name)
        ZoneId offsetZone = ZoneId.of("+02:00");
        TimeZone tz = ZoneIdConversions.toTimeZone(offsetZone, null);

        assertNotNull("TimeZone must not be null for fixed‑offset ZoneId", tz);
        // Expected ID format used by TimeZone for fixed offsets: GMT+02:00
        assertEquals("GMT+02:00", tz.getID());
    }
}
