package com.cedarsoftware.util.convert;

import org.junit.Test;
import static org.junit.Assert.*;

import java.time.ZoneId;
import java.time.ZoneOffset;

/**
 * Tests for {@link ZoneOffsetConversions#toZoneId(Object, Converter)}.
 *
 * The current implementation of {@code ZoneOffsetConversions.toZoneId} only
 * supports {@link ZoneId} and {@link ZoneOffset} inputs.  Passing a {@code String}
 * (or any other unsupported type) results in a {@link ClassCastException}.
 *
 * This test class reflects that behaviour.
 */
public class ZoneOffsetConversions_toZoneId_2_SBTest {

    @Test
    public void testToZoneId_WithZoneId() {
        // 1. Pass a ZoneId – should be returned unchanged.
        ZoneId utc = ZoneId.of("UTC");
        assertSame("ZoneId should be returned unchanged", utc,
                ZoneOffsetConversions.toZoneId(utc, null));
    }

    @Test
    public void testToZoneId_WithString_ShouldThrow() {
        // 2. Pass a String – current implementation does NOT support conversion,
        //    so a ClassCastException is expected.
        String nyString = "America/New_York";
        try {
            ZoneOffsetConversions.toZoneId(nyString, null);
            fail("Expected ClassCastException for String input");
        } catch (ClassCastException expected) {
            // Expected path – test passes.
        }
    }

    @Test
    public void testToZoneId_WithZoneOffset() {
        // 3. Pass a ZoneOffset – should be converted to a ZoneId with that offset.
        ZoneOffset offset = ZoneOffset.ofHours(-5);
        ZoneId offsetZone = ZoneOffsetConversions.toZoneId(offset, null);
        assertEquals("ZoneOffset should be converted to a ZoneId with the same offset",
                ZoneId.ofOffset("UTC", offset), offsetZone);
    }

    @Test
    public void testToZoneId_WithUnsupportedType_ShouldThrow() {
        // 4. Pass an unsupported type – should throw a ClassCastException.
        try {
            ZoneOffsetConversions.toZoneId(Integer.valueOf(42), null);
            fail("Expected ClassCastException for unsupported input type");
        } catch (ClassCastException expected) {
            // Expected path – test passes.
        }
    }
}
