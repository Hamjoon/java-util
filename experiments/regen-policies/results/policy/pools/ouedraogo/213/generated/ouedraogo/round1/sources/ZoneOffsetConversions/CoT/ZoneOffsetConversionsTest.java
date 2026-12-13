package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.ZoneOffsetConversions;
import com.cedarsoftware.util.convert.MapConversions;
import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.ConverterOptions;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

import java.time.ZoneId;
import java.time.ZoneOffset;
import java.util.Map;
import java.util.TimeZone;

/**
 * JUnit‑4 test suite for {@link ZoneOffsetConversions}.
 *
 * The tests cover:
 *  • Normal (happy‑path) behavior of each static method.
 *  • Edge cases such as {@code null} arguments, wrong argument types and UTC handling.
 *  • Verification that the generated {@link TimeZone} matches the supplied {@link ZoneOffset}
 *    (including offsets that contain seconds).
 *
 * NOTE: The {@code Converter} argument is not used by the implementation, therefore
 *       {@code null} is passed where a converter is required.
 */
public class ZoneOffsetConversionsTest {

    /* --------------------------------------------------------------------- */
    /*  List of public (package‑private static) methods under test              */
    /* --------------------------------------------------------------------- */
    // static Map<String,Object> toMap(Object from, Converter converter)
    // static ZoneId          toZoneId(Object from, Converter converter)
    // static TimeZone       toTimeZone(Object from, Converter converter)

    /* --------------------------------------------------------------------- */
    /*  Basic functional tests                                               */
    /* --------------------------------------------------------------------- */

    @Test
    public void testToMap_WithStandardOffset() {
        ZoneOffset offset = ZoneOffset.ofHoursMinutes(5, 30); // "+05:30"
        Map<String, Object> result = ZoneOffsetConversions.toMap(offset, null);

        assertNotNull("Result map must not be null", result);
        assertEquals("Map should contain exactly one entry", 1, result.size());
        assertEquals("Map must contain the ISO‑8601 id of the offset",
                offset.getId(), result.get(MapConversions.ZONE_OFFSET));
    }

    @Test
    public void testToMap_WithUTC() {
        ZoneOffset utc = ZoneOffset.UTC; // "Z"
        Map<String, Object> result = ZoneOffsetConversions.toMap(utc, null);

        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals(utc.getId(), result.get(MapConversions.ZONE_OFFSET));
    }

    @Test
    public void testToMap_WithSecondsPrecision() {
        ZoneOffset offset = ZoneOffset.ofHoursMinutesSeconds(2, 15, 45); // "+02:15:45"
        Map<String, Object> result = ZoneOffsetConversions.toMap(offset, null);

        assertEquals(offset.getId(), result.get(MapConversions.ZONE_OFFSET));
    }

    @Test
    public void testToZoneId_ReturnsSameInstance() {
        ZoneId zoneId = ZoneId.of("Europe/Paris");
        ZoneId result = ZoneOffsetConversions.toZoneId(zoneId, null);
        assertSame("The method should return the exact same ZoneId instance", zoneId, result);
    }

    @Test
    public void testToTimeZone_WithNonUtcOffset() {
        ZoneOffset offset = ZoneOffset.ofHours(3); // "+03:00"
        TimeZone tz = ZoneOffsetConversions.toTimeZone(offset, null);

        assertNotNull(tz);
        assertEquals("GMT" + offset.getId(), tz.getID());
        assertEquals(offset.getTotalSeconds() * 1000L, tz.getRawOffset());
    }

    @Test
    public void testToTimeZone_WithUTC() {
        ZoneOffset utc = ZoneOffset.UTC;
        TimeZone tz = ZoneOffsetConversions.toTimeZone(utc, null);

        assertNotNull(tz);
        assertEquals("GMT", tz.getID());               // special handling for UTC
        assertEquals(0, tz.getRawOffset());
    }

    @Test
    public void testToTimeZone_WithSecondsPrecision() {
        ZoneOffset offset = ZoneOffset.ofHoursMinutesSeconds(-4, 30, 15); // "-04:30:15"
        TimeZone tz = ZoneOffsetConversions.toTimeZone(offset, null);

        assertNotNull(tz);
        assertEquals("GMT" + offset.getId(), tz.getID());
        assertEquals(offset.getTotalSeconds() * 1000L, tz.getRawOffset());
    }

    /* --------------------------------------------------------------------- */
    /*  Edge‑case / exception tests                                         */
    /* --------------------------------------------------------------------- */

    @Test(expected = NullPointerException.class)
    public void testToMap_NullOffsetThrowsNPE() {
        // Casting null to ZoneOffset yields null; calling getId() on it throws NPE.
        ZoneOffsetConversions.toMap(null, null);
    }

    @Test(expected = ClassCastException.class)
    public void testToMap_WrongTypeThrowsCCE() {
        // Passing a String instead of ZoneOffset should cause a ClassCastException.
        ZoneOffsetConversions.toMap("not-a-zone-offset", null);
    }

    @Test(expected = NullPointerException.class)
    public void testToTimeZone_NullOffsetThrowsNPE() {
        ZoneOffsetConversions.toTimeZone(null, null);
    }

    @Test(expected = ClassCastException.class)
    public void testToTimeZone_WrongTypeThrowsCCE() {
        ZoneOffsetConversions.toTimeZone("bad-type", null);
    }

    @Test(expected = ClassCastException.class)
    public void testToZoneId_WrongTypeThrowsCCE() {
        ZoneOffsetConversions.toZoneId(12345, null);
    }

    @Test
    public void testToZoneId_NullReturnsNull() {
        // The implementation simply casts; casting null returns null without exception.
        assertNull("Casting null to ZoneId should yield null", ZoneOffsetConversions.toZoneId(null, null));
    }

    /* --------------------------------------------------------------------- */
    /*  Additional sanity checks (using a real Converter instance)          */
    /* --------------------------------------------------------------------- */

    @Test
    public void testMethods_WithRealConverterInstance() {
        // The Converter is not used internally, but we verify that passing a real instance
        // does not break anything.
        Converter converter = new Converter(new ConverterOptions());

        ZoneOffset offset = ZoneOffset.ofHoursMinutes(1, 0);
        Map<String, Object> map = ZoneOffsetConversions.toMap(offset, converter);
        assertThat(map, hasEntry(MapConversions.ZONE_OFFSET, (Object) offset.getId()));

        ZoneId zoneId = ZoneOffsetConversions.toZoneId(offset, converter);
        assertEquals(offset, zoneId);

        TimeZone tz = ZoneOffsetConversions.toTimeZone(offset, converter);
        assertEquals("GMT" + offset.getId(), tz.getID());
    }
}
