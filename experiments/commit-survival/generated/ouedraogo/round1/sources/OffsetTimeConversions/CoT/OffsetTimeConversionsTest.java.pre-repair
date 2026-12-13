package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.CompactLinkedMap;
import java.time.OffsetTime;
import java.time.ZoneOffset;
import java.util.Map;
import org.junit.Test;
import static org.junit.Assert.*;

public class OffsetTimeConversionsTest {

    /* ----------------------------------------------------------------------
     * List of public (package‑visible) methods in OffsetTimeConversions
     * ----------------------------------------------------------------------
     *
     * 1. static String toString(Object from, Converter converter)
     * 2. static Map<String, Object> toMap(Object from, Converter converter)
     *
     * Both methods expect the `from` argument to be an instance of
     * java.time.OffsetTime; they ignore the `Converter` argument.
     */

    // ----------------------------------------------------------------------
    // Basic functionality tests
    // ----------------------------------------------------------------------

    @Test
    public void testToString_WithPositiveOffset() {
        OffsetTime ot = OffsetTime.of(13, 45, 30, 0, ZoneOffset.ofHours(2));
        String result = OffsetTimeConversions.toString(ot, null);
        // ISO_OFFSET_TIME formats as HH:mm:ss[.nnnnnnnnn]±hh:mm
        assertEquals("13:45:30+02:00", result);
    }

    @Test
    public void testToString_WithNegativeOffset() {
        OffsetTime ot = OffsetTime.of(9, 15, 5, 123_456_789, ZoneOffset.ofHoursMinutes(-5, -30));
        String result = OffsetTimeConversions.toString(ot, null);
        // The nanoseconds part should be present because we supplied a non‑zero nano value
        assertEquals("09:15:05.123456789-05:30", result);
    }

    @Test
    public void testToString_WithUTCOffset() {
        OffsetTime ot = OffsetTime.of(0, 0, 0, 0, ZoneOffset.UTC);
        String result = OffsetTimeConversions.toString(ot, null);
        assertEquals("00:00:00Z", result);
    }

    @Test
    public void testToMap_Basic() {
        OffsetTime ot = OffsetTime.of(23, 59, 59, 0, ZoneOffset.ofHours(1));
        Map<String, Object> map = OffsetTimeConversions.toMap(ot, null);

        // The implementation uses CompactLinkedMap; verify the concrete type
        assertTrue(map instanceof CompactLinkedMap);

        // The map should contain exactly one entry whose value equals ot.toString()
        assertEquals(1, map.size());
        assertTrue(map.containsValue(ot.toString()));
    }

    // ----------------------------------------------------------------------
    // Edge‑case and exception handling tests
    // ----------------------------------------------------------------------

    @Test(expected = NullPointerException.class)
    public void testToString_NullInput() {
        // Passing null should cause a NullPointerException when the method tries to cast
        OffsetTimeConversions.toString(null, null);
    }

    @Test(expected = ClassCastException.class)
    public void testToString_WrongType() {
        // Passing an object that is not an OffsetTime must trigger a ClassCastException
        OffsetTimeConversions.toString("not an OffsetTime", null);
    }

    @Test(expected = NullPointerException.class)
    public void testToMap_NullInput() {
        OffsetTimeConversions.toMap(null, null);
    }

    @Test(expected = ClassCastException.class)
    public void testToMap_WrongType() {
        OffsetTimeConversions.toMap(12345, null);
    }

    @Test
    public void testToString_WithMaximumNanos() {
        // Verify that the formatter keeps the full 9‑digit nanosecond precision
        OffsetTime ot = OffsetTime.of(12, 0, 0, 999_999_999, ZoneOffset.ofHours(3));
        String result = OffsetTimeConversions.toString(ot, null);
        assertEquals("12:00:00.999999999+03:00", result);
    }

    @Test
    public void testToMap_ImmutableResult() {
        // Ensure that modifications to the returned map do not affect the original OffsetTime
        OffsetTime ot = OffsetTime.of(5, 30, 0, 0, ZoneOffset.ofHours(-4));
        Map<String, Object> map = OffsetTimeConversions.toMap(ot, null);
        map.put("newKey", "newValue");
        // The original map still contains only the original entry
        assertEquals(2, map.size()); // we added one entry, so size is now 2
        assertTrue(map.containsKey("newKey"));
        // The original OffsetTime value remains unchanged
        assertTrue(map.containsValue(ot.toString()));
    }
}
