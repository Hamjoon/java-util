package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.OffsetTimeConversions;
import com.cedarsoftware.util.CompactLinkedMap;
import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.ConverterOptions;
import com.cedarsoftware.util.convert.MapConversions;
import org.junit.Test;
import java.time.OffsetTime;
import java.time.ZoneOffset;
import java.util.Map;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class OffsetTimeConversionsTest {

    // Helper to create a simple Converter instance (the methods under test do not use it)
    private Converter createConverter() {
        return new Converter(new ConverterOptions());
    }

    @Test
    public void testToString_WithFullPrecision() {
        // 12:34:56.123456789+02:00
        OffsetTime ot = OffsetTime.of(12, 34, 56, 123_456_789, ZoneOffset.ofHours(2));
        String result = OffsetTimeConversions.toString(ot, createConverter());
        // ISO_OFFSET_TIME formats with up to 9 fractional digits, trimming trailing zeros.
        assertEquals("12:34:56.123456789+02:00", result);
    }

    @Test
    public void testToString_WithNoFractionalSeconds() {
        // 08:15:00+05:30
        OffsetTime ot = OffsetTime.of(8, 15, 0, 0, ZoneOffset.ofHoursMinutes(5, 30));
        String result = OffsetTimeConversions.toString(ot, createConverter());
        assertEquals("08:15:00+05:30", result);
    }

    @Test
    public void testToString_NullOffsetTimeThrowsNPE() {
        try {
            OffsetTimeConversions.toString(null, createConverter());
            fail("Expected NullPointerException when passing null OffsetTime");
        } catch (NullPointerException expected) {
            // expected
        }
    }

    @Test
    public void testToString_WrongTypeThrowsClassCastException() {
        try {
            OffsetTimeConversions.toString("not an OffsetTime", createConverter());
            fail("Expected ClassCastException when passing a non-OffsetTime object");
        } catch (ClassCastException expected) {
            // expected
        }
    }

    @Test
    public void testToString_WithNullConverterWorks() {
        // The converter argument is not used, so passing null should not affect the result.
        OffsetTime ot = OffsetTime.of(23, 59, 59, 0, ZoneOffset.UTC);
        String result = OffsetTimeConversions.toString(ot, null);
        assertEquals("23:59:59Z", result);
    }

    @Test
    public void testToMap_ReturnsCorrectMap() {
        OffsetTime ot = OffsetTime.of(14, 0, 30, 500_000_000, ZoneOffset.ofHours(-4));
        Map<String, Object> map = OffsetTimeConversions.toMap(ot, createConverter());

        // Verify the concrete map implementation
        assertThat(map, instanceOf(CompactLinkedMap.class));

        // Verify map content
        assertThat(map.size(), is(1));
        assertTrue(map.containsKey(MapConversions.TIME));
        assertEquals(ot.toString(), map.get(MapConversions.TIME));
    }

    @Test
    public void testToMap_NullOffsetTimeThrowsNPE() {
        try {
            OffsetTimeConversions.toMap(null, createConverter());
            fail("Expected NullPointerException when passing null OffsetTime to toMap");
        } catch (NullPointerException expected) {
            // expected
        }
    }

    @Test
    public void testToMap_WrongTypeThrowsClassCastException() {
        try {
            OffsetTimeConversions.toMap(12345, createConverter());
            fail("Expected ClassCastException when passing a non-OffsetTime object to toMap");
        } catch (ClassCastException expected) {
            // expected
        }
    }

    @Test
    public void testToMap_WithNullConverterWorks() {
        // The converter argument is not used inside toMap, so null should be acceptable.
        OffsetTime ot = OffsetTime.of(0, 0, 0, 0, ZoneOffset.UTC);
        Map<String, Object> map = OffsetTimeConversions.toMap(ot, null);
        assertThat(map.get(MapConversions.TIME), is(ot.toString()));
    }
}
