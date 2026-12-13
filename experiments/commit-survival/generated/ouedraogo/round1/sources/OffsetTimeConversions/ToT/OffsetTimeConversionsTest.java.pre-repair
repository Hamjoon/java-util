package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.CompactLinkedMap;
import java.time.OffsetTime;
import java.time.ZoneOffset;
import java.time.LocalTime;
import java.util.Map;
import org.junit.Test;
import static org.junit.Assert.*;

public class OffsetTimeConversionsTest {

    // Helper to create a dummy Converter – the implementation is not used by OffsetTimeConversions
    private Converter dummyConverter() {
        return new Converter(new ConverterOptions());
    }

    /* -------------------------------------------------
       Tests for OffsetTimeConversions.toString(...)
       ------------------------------------------------- */

    @Test
    public void testToStringTypical() {
        OffsetTime ot = OffsetTime.of(13, 45, 30, 0, ZoneOffset.ofHoursMinutes(2, 0));
        String result = OffsetTimeConversions.toString(ot, dummyConverter());
        assertEquals("13:45:30+02:00", result);
    }

    @Test
    public void testToStringWithNanoseconds() {
        OffsetTime ot = OffsetTime.of(9, 15, 5, 123_456_789, ZoneOffset.ofHours(-5));
        String result = OffsetTimeConversions.toString(ot, dummyConverter());
        // ISO_OFFSET_TIME prints up to nanosecond precision, trimming trailing zeros
        assertEquals("09:15:05.123456789-05:00", result);
    }

    @Test(expected = NullPointerException.class)
    public void testToStringNullObject() {
        OffsetTimeConversions.toString(null, dummyConverter());
    }

    @Test(expected = ClassCastException.class)
    public void testToStringInvalidType() {
        // Pass a String instead of OffsetTime – should cause ClassCastException
        OffsetTimeConversions.toString("not an OffsetTime", dummyConverter());
    }

    /* -------------------------------------------------
       Tests for OffsetTimeConversions.toMap(...)
       ------------------------------------------------- */

    @Test
    public void testToMapTypical() {
        OffsetTime ot = OffsetTime.of(23, 59, 59, 0, ZoneOffset.UTC);
        Map<String, Object> map = OffsetTimeConversions.toMap(ot, dummyConverter());

        // Verify map implementation
        assertTrue(map instanceof CompactLinkedMap);

        // Verify single entry with the correct string representation
        assertEquals(1, map.size());
        assertEquals(ot.toString(), map.values().iterator().next());
    }

    @Test
    public void testToMapZeroOffset() {
        OffsetTime ot = OffsetTime.of(LocalTime.of(0, 0, 0, 0), ZoneOffset.ofHoursMinutes(0, 0));
        Map<String, Object> map = OffsetTimeConversions.toMap(ot, dummyConverter());

        assertEquals(1, map.size());
        assertEquals("00:00:00Z", map.values().iterator().next());
    }

    @Test
    public void testToMapNegativeOffset() {
        OffsetTime ot = OffsetTime.of(5, 30, 0, 0, ZoneOffset.ofHours(-3));
        Map<String, Object> map = OffsetTimeConversions.toMap(ot, dummyConverter());

        assertEquals(1, map.size());
        assertEquals("05:30:00-03:00", map.values().iterator().next());
    }

    @Test(expected = NullPointerException.class)
    public void testToMapNullObject() {
        OffsetTimeConversions.toMap(null, dummyConverter());
    }

    @Test(expected = ClassCastException.class)
    public void testToMapInvalidType() {
        // Passing an unrelated type should trigger a ClassCastException
        OffsetTimeConversions.toMap(Integer.valueOf(42), dummyConverter());
    }
}
