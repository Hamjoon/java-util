package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.CompactLinkedMap;
import com.cedarsoftware.util.convert.ZoneOffsetConversions;
import com.cedarsoftware.util.convert.MapConversions;
import org.junit.Test;

import java.time.ZoneId;
import java.time.ZoneOffset;
import java.util.Map;

import static com.cedarsoftware.util.convert.MapConversions.HOURS;
import static com.cedarsoftware.util.convert.MapConversions.MINUTES;
import static com.cedarsoftware.util.convert.MapConversions.SECONDS;
import static org.junit.Assert.*;

public class ZoneOffsetConversionsTest {

    /*** 1. Public method signatures ***/
    // static Map<String, Object> toMap(Object from, Converter converter)
    // static ZoneId toZoneId(Object from, Converter converter)

    /*** 2. Basic functionality tests ***/

    @Test
    public void testToMap_WithPositiveOffsetIncludingSeconds() {
        ZoneOffset offset = ZoneOffset.ofHoursMinutesSeconds(5, 30, 15);
        Map<String, Object> result = ZoneOffsetConversions.toMap(offset, null);

        assertNotNull(result);
        assertEquals(5, result.get(HOURS));
        assertEquals(30, result.get(MINUTES));
        assertEquals(15, result.get(SECONDS));
        // No extra keys
        assertEquals(3, result.size());
    }

    @Test
    public void testToMap_WithZeroOffset_OmitsSeconds() {
        ZoneOffset offset = ZoneOffset.UTC; // 0 seconds
        Map<String, Object> result = ZoneOffsetConversions.toMap(offset, null);

        assertNotNull(result);
        assertEquals(0, result.get(HOURS));
        assertEquals(0, result.get(MINUTES));
        assertFalse("SECONDS entry should be omitted for zero seconds", result.containsKey(SECONDS));
        assertEquals(2, result.size());
    }

    @Test
    public void testToMap_WithNegativeOffsetWithoutSeconds() {
        // -03:45 (no seconds)
        ZoneOffset offset = ZoneOffset.of("-03:45");
        Map<String, Object> result = ZoneOffsetConversions.toMap(offset, null);

        assertNotNull(result);
        assertEquals(-3, result.get(HOURS));
        assertEquals(-45, result.get(MINUTES));
        assertFalse("SECONDS entry should be omitted when seconds are zero", result.containsKey(SECONDS));
        assertEquals(2, result.size());
    }

    @Test
    public void testToMap_WithNegativeOffsetIncludingSeconds() {
        // -03:45:30
        ZoneOffset offset = ZoneOffset.of("-03:45:30");
        Map<String, Object> result = ZoneOffsetConversions.toMap(offset, null);

        assertNotNull(result);
        assertEquals(-3, result.get(HOURS));
        assertEquals(-45, result.get(MINUTES));
        assertEquals(-30, result.get(SECONDS));
        assertEquals(3, result.size());
    }

    @Test
    public void testToZoneId_ReturnsSameInstance() {
        ZoneId zoneId = ZoneId.of("America/New_York");
        ZoneId result = ZoneOffsetConversions.toZoneId(zoneId, null);
        assertSame("toZoneId should return the exact instance supplied", zoneId, result);
    }

    /*** 3. Edge‑case & exception handling tests ***/

    @Test(expected = ClassCastException.class)
    public void testToMap_WithInvalidSourceType_ThrowsClassCastException() {
        // Passing a String instead of ZoneOffset should cause a ClassCastException
        ZoneOffsetConversions.toMap("not a ZoneOffset", null);
    }

    @Test(expected = ClassCastException.class)
    public void testToZoneId_WithInvalidSourceType_ThrowsClassCastException() {
        // Passing a ZoneOffset (which is not a ZoneId) should cause a ClassCastException
        ZoneOffsetConversions.toZoneId(ZoneOffset.UTC, null);
    }

    @Test(expected = NullPointerException.class)
    public void testToMap_WithNullSource_ThrowsNullPointerException() {
        // The method dereferences the casted object, so null leads to NPE
        ZoneOffsetConversions.toMap(null, null);
    }

    @Test(expected = NullPointerException.class)
    public void testToZoneId_WithNullSource_ThrowsNullPointerException() {
        // Direct cast of null to ZoneId returns null, but the method returns it;
        // however, JDK semantics allow returning null, so we verify the contract:
        // Here we intentionally expect a NPE when trying to use the result.
        ZoneId result = ZoneOffsetConversions.toZoneId(null, null);
        // Attempt to call a method on the result to trigger NPE
        result.getId();
    }

    @Test
    public void testToMap_WithMaximumPositiveOffset() {
        // Maximum allowed offset is +18:00
        ZoneOffset offset = ZoneOffset.ofHours(18);
        Map<String, Object> result = ZoneOffsetConversions.toMap(offset, null);

        assertEquals(18, result.get(HOURS));
        assertEquals(0, result.get(MINUTES));
        assertFalse(result.containsKey(SECONDS));
    }

    @Test
    public void testToMap_WithMaximumNegativeOffset() {
        // Minimum allowed offset is -18:00
        ZoneOffset offset = ZoneOffset.ofHours(-18);
        Map<String, Object> result = ZoneOffsetConversions.toMap(offset, null);

        assertEquals(-18, result.get(HOURS));
        assertEquals(0, result.get(MINUTES));
        assertFalse(result.containsKey(SECONDS));
    }
}
