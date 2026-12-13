package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.CompactLinkedMap;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.util.Map;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class ZoneOffsetConversionsTest {

    /* ----------------------------------------------------------------------
     * Helper to create a dummy Converter – the ZoneOffsetConversions methods do
     * not actually use the Converter instance, but the signature requires it.
     * ---------------------------------------------------------------------- */
    private static Converter dummyConverter() {
        // ConverterOptions has a public no‑arg constructor in the library.
        return new Converter(new ConverterOptions());
    }

    /* ----------------------------------------------------------------------
     * Tests for toMap(...)
     * ---------------------------------------------------------------------- */

    @Test
    public void testToMap_PositiveOffset_NoSeconds() {
        ZoneOffset offset = ZoneOffset.ofHoursMinutes(3, 15); // +03:15:00
        Map<String, Object> map = ZoneOffsetConversions.toMap(offset, dummyConverter());

        assertThat(map, allOf(
                hasEntry(MapConversions.HOURS, 3),
                hasEntry(MapConversions.MINUTES, 15),
                not(hasKey(MapConversions.SECONDS))   // seconds omitted when zero
        ));
    }

    @Test
    public void testToMap_PositiveOffset_WithSeconds() {
        ZoneOffset offset = ZoneOffset.ofHoursMinutesSeconds(1, 2, 30); // +01:02:30
        Map<String, Object> map = ZoneOffsetConversions.toMap(offset, dummyConverter());

        assertThat(map, allOf(
                hasEntry(MapConversions.HOURS, 1),
                hasEntry(MapConversions.MINUTES, 2),
                hasEntry(MapConversions.SECONDS, 30)
        ));
    }

    @Test
    public void testToMap_NegativeOffset_NoSeconds() {
        ZoneOffset offset = ZoneOffset.ofHoursMinutes(-5, -30); // -05:30:00
        Map<String, Object> map = ZoneOffsetConversions.toMap(offset, dummyConverter());

        assertThat(map, allOf(
                hasEntry(MapConversions.HOURS, -5),
                hasEntry(MapConversions.MINUTES, -30),
                not(hasKey(MapConversions.SECONDS))
        ));
    }

    @Test
    public void testToMap_NegativeOffset_WithSeconds() {
        // -05:30:45 expressed via total seconds
        ZoneOffset offset = ZoneOffset.ofTotalSeconds((-5 * 3600) + (-30 * 60) + (-45));
        Map<String, Object> map = ZoneOffsetConversions.toMap(offset, dummyConverter());

        assertThat(map, allOf(
                hasEntry(MapConversions.HOURS, -5),
                hasEntry(MapConversions.MINUTES, -30),
                hasEntry(MapConversions.SECONDS, -45)
        ));
    }

    @Test
    public void testToMap_ZeroOffset() {
        ZoneOffset offset = ZoneOffset.UTC; // +00:00
        Map<String, Object> map = ZoneOffsetConversions.toMap(offset, dummyConverter());

        assertThat(map, allOf(
                hasEntry(MapConversions.HOURS, 0),
                hasEntry(MapConversions.MINUTES, 0),
                not(hasKey(MapConversions.SECONDS))
        ));
    }

    @Test
    public void testToMap_MaxPositiveOffset() {
        ZoneOffset offset = ZoneOffset.ofHours(18); // maximum +18:00
        Map<String, Object> map = ZoneOffsetConversions.toMap(offset, dummyConverter());

        assertThat(map, allOf(
                hasEntry(MapConversions.HOURS, 18),
                hasEntry(MapConversions.MINUTES, 0),
                not(hasKey(MapConversions.SECONDS))
        ));
    }

    @Test
    public void testToMap_NullFrom_ThrowsClassCastException() {
        try {
            ZoneOffsetConversions.toMap(null, dummyConverter());
            fail("Expected ClassCastException when 'from' is null");
        } catch (ClassCastException e) {
            // expected
        }
    }

    @Test
    public void testToMap_WrongType_ThrowsClassCastException() {
        try {
            ZoneOffsetConversions.toMap("not a ZoneOffset", dummyConverter());
            fail("Expected ClassCastException when 'from' is of wrong type");
        } catch (ClassCastException e) {
            // expected
        }
    }

    /* ----------------------------------------------------------------------
     * Tests for toZoneId(...)
     * ---------------------------------------------------------------------- */

    @Test
    public void testToZoneId_Basic() {
        ZoneId zoneId = ZoneId.of("America/New_York");
        ZoneId result = ZoneOffsetConversions.toZoneId(zoneId, dummyConverter());

        assertEquals(zoneId, result);
    }

    @Test
    public void testToZoneId_NullFrom_ThrowsClassCastException() {
        try {
            ZoneOffsetConversions.toZoneId(null, dummyConverter());
            fail("Expected ClassCastException when 'from' is null");
        } catch (ClassCastException e) {
            // expected
        }
    }

    @Test
    public void testToZoneId_WrongType_ThrowsClassCastException() {
        try {
            ZoneOffsetConversions.toZoneId(Integer.valueOf(5), dummyConverter());
            fail("Expected ClassCastException when 'from' is not a ZoneId");
        } catch (ClassCastException e) {
            // expected
        }
    }

    /* ----------------------------------------------------------------------
     * Additional sanity check: the converter argument is truly ignored.
     * ---------------------------------------------------------------------- */

    @Test
    public void testToMap_IgnoresConverterArgument() {
        ZoneOffset offset = ZoneOffset.ofHours(2);
        // Pass null as the converter – should behave exactly like with a real one.
        Map<String, Object> map = ZoneOffsetConversions.toMap(offset, null);
        assertThat(map, hasEntry(MapConversions.HOURS, 2));
    }

    @Test
    public void testToZoneId_IgnoresConverterArgument() {
        ZoneId zoneId = ZoneId.of("UTC");
        ZoneId result = ZoneOffsetConversions.toZoneId(zoneId, null);
        assertEquals(zoneId, result);
    }
}
