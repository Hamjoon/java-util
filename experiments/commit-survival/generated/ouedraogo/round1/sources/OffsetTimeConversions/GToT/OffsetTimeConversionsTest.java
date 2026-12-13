package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.CompactLinkedMap;
import java.time.OffsetTime;
import java.time.ZoneOffset;
import java.util.Map;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class OffsetTimeConversionsTest {

    /** Helper to create a simple Converter – the class under test does not actually use it. */
    private Converter createConverter() {
        return new Converter(new ConverterOptions());
    }

    /* -------------------------------------------------------
     *  Tests for OffsetTimeConversions.toString(Object, Converter)
     * ------------------------------------------------------- */

    @Test
    public void testToStringBasic() {
        OffsetTime time = OffsetTime.of(12, 34, 56, 0, ZoneOffset.UTC);
        String result = OffsetTimeConversions.toString(time, createConverter());
        assertEquals("12:34:56Z", result);
    }

    @Test
    public void testToStringWithNanosecondsAndPositiveOffset() {
        OffsetTime time = OffsetTime.of(23, 59, 59, 123_456_789, ZoneOffset.ofHoursMinutes(5, 30));
        String result = OffsetTimeConversions.toString(time, createConverter());
        // ISO_OFFSET_TIME prints the offset as +05:30
        assertEquals("23:59:59.123456789+05:30", result);
    }

    @Test
    public void testToStringWithNegativeOffset() {
        OffsetTime time = OffsetTime.of(01, 02, 03, 0, ZoneOffset.ofHours(-4));
        String result = OffsetTimeConversions.toString(time, createConverter());
        assertEquals("01:02:03-04:00", result);
    }

    @Test(expected = NullPointerException.class)
    public void testToStringNullFrom() {
        // The method casts the argument to OffsetTime and then calls format(),
        // so a null argument should raise NPE.
        OffsetTimeConversions.toString(null, createConverter());
    }

    @Test(expected = ClassCastException.class)
    public void testToStringInvalidType() {
        // Passing an object that is not an OffsetTime must cause a ClassCastException.
        OffsetTimeConversions.toString("not an OffsetTime", createConverter());
    }

    /* -------------------------------------------------------
     *  Tests for OffsetTimeConversions.toMap(Object, Converter)
     * ------------------------------------------------------- */

    @Test
    public void testToMapBasic() {
        OffsetTime time = OffsetTime.of(9, 8, 7, 0, ZoneOffset.UTC);
        Map<String, Object> map = OffsetTimeConversions.toMap(time, createConverter());

        // Verify the concrete map type is CompactLinkedMap (or a subclass thereof)
        assertTrue(map instanceof CompactLinkedMap);

        // The map should contain exactly one entry whose value equals time.toString()
        assertEquals(1, map.size());
        Object value = map.values().iterator().next();
        assertEquals(time.toString(), value);
    }

    @Test
    public void testToMapWithNanosecondsAndOffset() {
        OffsetTime time = OffsetTime.of(15, 30, 45, 987_654_321, ZoneOffset.ofHoursMinutes(-2, -15));
        Map<String, Object> map = OffsetTimeConversions.toMap(time, createConverter());

        assertEquals(1, map.size());
        assertEquals(time.toString(), map.values().iterator().next());
    }

    @Test(expected = NullPointerException.class)
    public void testToMapNullFrom() {
        // Null argument leads to a NullPointerException when toString() is called on it.
        OffsetTimeConversions.toMap(null, createConverter());
    }

    @Test(expected = ClassCastException.class)
    public void testToMapInvalidType() {
        // Passing a non‑OffsetTime object should cause a ClassCastException.
        OffsetTimeConversions.toMap(12345, createConverter());
    }

    /* -------------------------------------------------------
     *  Additional sanity checks – ensuring that the unused
     *  Converter argument does not affect outcomes.
     * ------------------------------------------------------- */

    @Test
    public void testMethodsIgnoreConverterArgument() {
        OffsetTime time = OffsetTime.of(0, 0, 0, 0, ZoneOffset.UTC);
        Converter nullConverter = null; // allowed by the signature

        // toString should work even when the Converter argument is null
        String s = OffsetTimeConversions.toString(time, nullConverter);
        assertEquals(time.format(java.time.format.DateTimeFormatter.ISO_OFFSET_TIME), s);

        // toMap should also work with a null Converter
        Map<String, Object> m = OffsetTimeConversions.toMap(time, nullConverter);
        assertEquals(1, m.size());
        assertEquals(time.toString(), m.values().iterator().next());
    }
}
