package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.CompactMap;
import org.junit.Test;

import java.time.Instant;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.util.Map;
import java.util.TimeZone;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class ZoneIdConversionsTest {

    // -----------------------------------------------------------------------
    // 1.  List of public (package‑private static) methods in ZoneIdConversions
    // -----------------------------------------------------------------------
    //
    //   static Map<String, Object> toMap(Object from, Converter converter)
    //   static TimeZone           toTimeZone(Object from, Converter converter)
    //   static ZoneOffset         toZoneOffset(Object from, Converter converter)
    //
    // All three methods are package‑private static; they are reachable from the
    // test class because the test resides in the same package.

    // -----------------------------------------------------------------------
    // 2.  Basic functionality tests
    // -----------------------------------------------------------------------

    @Test
    public void testToMap_basic() {
        ZoneId zoneId = ZoneId.of("Europe/Paris");
        Map<String, Object> result = ZoneIdConversions.toMap(zoneId, null);

        // result should be a CompactMap (builder creates a CompactMap)
        assertThat(result, instanceOf(CompactMap.class));

        // map must contain exactly one entry with key "zone"
        assertEquals(1, result.size());
        assertTrue(result.containsKey("zone"));
        assertEquals("Europe/Paris", result.get("zone"));
    }

    @Test
    public void testToTimeZone_basic() {
        ZoneId zoneId = ZoneId.of("UTC");
        TimeZone tz = ZoneIdConversions.toTimeZone(zoneId, null);

        // TimeZone id must match the ZoneId string representation
        assertEquals("UTC", tz.getID());
    }

    @Test
    public void testToZoneOffset_basic_UTC() {
        ZoneId zoneId = ZoneId.of("UTC");
        ZoneOffset offset = ZoneIdConversions.toZoneOffset(zoneId, null);

        // UTC always has a zero offset
        assertEquals(ZoneOffset.UTC, offset);
    }

    @Test
    public void testToZoneOffset_basic_fixedOffset() {
        ZoneId zoneId = ZoneOffset.ofHoursMinutes(5, 30); // +05:30
        ZoneOffset offset = ZoneIdConversions.toZoneOffset(zoneId, null);

        assertEquals(ZoneOffset.ofHoursMinutes(5, 30), offset);
    }

    // -----------------------------------------------------------------------
    // 3.  Edge‑case and exception handling tests
    // -----------------------------------------------------------------------

    @Test(expected = NullPointerException.class)
    public void testToMap_nullZoneId() {
        ZoneIdConversions.toMap(null, null);
    }

    @Test(expected = NullPointerException.class)
    public void testToTimeZone_nullZoneId() {
        ZoneIdConversions.toTimeZone(null, null);
    }

    @Test(expected = NullPointerException.class)
    public void testToZoneOffset_nullZoneId() {
        ZoneIdConversions.toZoneOffset(null, null);
    }

    @Test
    public void testToTimeZone_differentZoneIds() {
        // ZoneId with DST – the returned TimeZone must have the same ID string
        ZoneId ny = ZoneId.of("America/New_York");
        TimeZone tz = ZoneIdConversions.toTimeZone(ny, null);
        assertEquals("America/New_York", tz.getID());

        // Verify that the TimeZone reports the same raw offset as the ZoneId at the current instant
        ZoneOffset expectedOffset = ny.getRules().getOffset(Instant.now());
        int expectedMillis = expectedOffset.getTotalSeconds() * 1000;
        assertEquals(expectedMillis, tz.getRawOffset());
    }

    @Test
    public void testToZoneOffset_dstSensitiveZone() {
        // New York can be -04:00 or -05:00 depending on the date.
        ZoneId ny = ZoneId.of("America/New_York");
        ZoneOffset offset = ZoneIdConversions.toZoneOffset(ny, null);
        // Accept either of the two possible offsets
        assertThat(offset, anyOf(equalTo(ZoneOffset.ofHours(-4)),
                                 equalTo(ZoneOffset.ofHours(-5))));
    }

    @Test
    public void testToMap_preservesInsertionOrder() {
        // Builder creates a map with insertion order – verify that the iterator order is as expected.
        ZoneId zoneId = ZoneId.of("Asia/Tokyo");
        Map<String, Object> map = ZoneIdConversions.toMap(zoneId, null);
        assertThat(map.keySet(), contains("zone"));
    }

    // -----------------------------------------------------------------------
    // 4.  Combined comprehensive test (covers normal flow, edge cases and
    //     verifies that the unused Converter argument truly has no effect)
    // -----------------------------------------------------------------------

    @Test
    public void testAllConversionsWithNonNullConverter() {
        // Create a dummy Converter – its methods are never called by the conversion logic.
        Converter dummyConverter = new Converter(new ConverterOptions());

        ZoneId zoneId = ZoneId.of("Europe/London");

        // toMap
        Map<String, Object> map = ZoneIdConversions.toMap(zoneId, dummyConverter);
        assertEquals("Europe/London", map.get("zone"));

        // toTimeZone
        TimeZone tz = ZoneIdConversions.toTimeZone(zoneId, dummyConverter);
        assertEquals("Europe/London", tz.getID());

        // toZoneOffset – London is either UTC or UTC+1 (BST) now.
        ZoneOffset offset = ZoneIdConversions.toZoneOffset(zoneId, dummyConverter);
        ZoneOffset utc = ZoneOffset.UTC;
        ZoneOffset bst = ZoneOffset.ofHours(1);
        assertThat(offset, anyOf(equalTo(utc), equalTo(bst)));
    }
}
