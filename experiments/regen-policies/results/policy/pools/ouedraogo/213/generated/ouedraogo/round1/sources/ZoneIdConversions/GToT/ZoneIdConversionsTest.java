package com.cedarsoftware.util.convert;

import org.junit.Test;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.time.Instant;
import java.util.Map;
import java.util.TimeZone;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class ZoneIdConversionsTest {

    /* -----------------------------------------------------------------
     *  Public method signatures extracted from ZoneIdConversions
     * -----------------------------------------------------------------
     *
     * 1. static Map<String, Object> toMap(Object from, Converter converter)
     * 2. static TimeZone toTimeZone(Object from, Converter converter)
     * 3. static ZoneOffset toZoneOffset(Object from, Converter converter)
     *
     * All three methods ignore the Converter argument; a null value can be
     * safely supplied in the tests.
     */

    /* -----------------------------------------------------------------
     *  Basic functionality tests (typical use‑cases)
     * ----------------------------------------------------------------- */

    @Test
    public void testToMap_WithValidZoneId_ReturnsCorrectMap() {
        ZoneId zone = ZoneId.of("America/New_York");
        Map<String, Object> result = ZoneIdConversions.toMap(zone, null);

        assertNotNull("Result map must not be null", result);
        assertEquals("Map must contain exactly one entry", 1, result.size());
        assertTrue("Map must contain key 'zone'", result.containsKey("zone"));
        assertEquals("Map value must be the ZoneId string representation",
                "America/New_York", result.get("zone"));
    }

    @Test
    public void testToTimeZone_WithValidZoneId_ReturnsMatchingTimeZone() {
        ZoneId zone = ZoneId.of("Europe/Paris");
        TimeZone tz = ZoneIdConversions.toTimeZone(zone, null);

        assertNotNull("Returned TimeZone must not be null", tz);
        assertEquals("TimeZone ID must match ZoneId ID",
                zone.getId(), tz.getID());
    }

    @Test
    public void testToZoneOffset_WithUtcZone_ReturnsUtcOffset() {
        ZoneId utc = ZoneId.of("UTC");
        ZoneOffset offset = ZoneIdConversions.toZoneOffset(utc, null);

        assertNotNull("Returned ZoneOffset must not be null", offset);
        assertEquals("UTC ZoneId should always produce ZoneOffset.UTC",
                ZoneOffset.UTC, offset);
    }

    /* -----------------------------------------------------------------
     *  Edge‑case / exception handling tests
     * ----------------------------------------------------------------- */

    @Test(expected = NullPointerException.class)
    public void testToMap_NullInput_ThrowsNPE() {
        ZoneIdConversions.toMap(null, null);
    }

    @Test(expected = NullPointerException.class)
    public void testToTimeZone_NullInput_ThrowsNPE() {
        ZoneIdConversions.toTimeZone(null, null);
    }

    @Test(expected = NullPointerException.class)
    public void testToZoneOffset_NullInput_ThrowsNPE() {
        ZoneIdConversions.toZoneOffset(null, null);
    }

    @Test
    public void testToMap_WithFixedOffsetZone_ReturnsExactString() {
        // ZoneOffset.ofHours(5) corresponds to +05:00, but there is no
        // named ZoneId for a pure offset, so we use the prefix format.
        ZoneId offsetZone = ZoneId.of("+05:00");
        Map<String, Object> result = ZoneIdConversions.toMap(offsetZone, null);

        assertThat(result, hasEntry("zone", "+05:00"));
    }

    @Test
    public void testToTimeZone_WithFixedOffsetZone_ReturnsEquivalentTimeZone() {
        ZoneId offsetZone = ZoneId.of("-03:00");
        TimeZone tz = ZoneIdConversions.toTimeZone(offsetZone, null);

        assertNotNull(tz);
        // TimeZone IDs for offset zones are of the form GMT+hh:mm or GMT-hh:mm
        assertThat(tz.getID(), anyOf(equalTo("GMT-03:00"), equalTo("GMT-03")));
    }

    @Test
    public void testToZoneOffset_WithDstZone_ReturnsNonNullOffset() {
        // Choose a zone that has DST; the exact offset depends on the current instant.
        ZoneId ny = ZoneId.of("America/New_York");
        ZoneOffset offset = ZoneIdConversions.toZoneOffset(ny, null);

        assertNotNull("Offset must not be null for a valid ZoneId", offset);
        // The offset should be either -05:00 or -04:00 depending on DST.
        assertThat(offset, anyOf(equalTo(ZoneOffset.ofHours(-5)), equalTo(ZoneOffset.ofHours(-4))));
    }

    /* -----------------------------------------------------------------
     *  Additional sanity checks (ensuring no hidden state leakage)
     * ----------------------------------------------------------------- */

    @Test
    public void testMultipleCalls_DoNot interfereWithEachOther() {
        ZoneId zone1 = ZoneId.of("UTC");
        ZoneId zone2 = ZoneId.of("Asia/Tokyo");

        Map<String, Object> map1 = ZoneIdConversions.toMap(zone1, null);
        Map<String, Object> map2 = ZoneIdConversions.toMap(zone2, null);

        assertEquals("UTC", map1.get("zone"));
        assertEquals("Asia/Tokyo", map2.get("zone"));

        TimeZone tz1 = ZoneIdConversions.toTimeZone(zone1, null);
        TimeZone tz2 = ZoneIdConversions.toTimeZone(zone2, null);

        assertEquals("UTC", tz1.getID());
        assertEquals("Asia/Tokyo", tz2.getID());

        ZoneOffset off1 = ZoneIdConversions.toZoneOffset(zone1, null);
        ZoneOffset off2 = ZoneIdConversions.toZoneOffset(zone2, null);

        assertEquals(ZoneOffset.UTC, off1);
        // Tokyo is always +09:00 (no DST)
        assertEquals(ZoneOffset.ofHours(9), off2);
    }
}
