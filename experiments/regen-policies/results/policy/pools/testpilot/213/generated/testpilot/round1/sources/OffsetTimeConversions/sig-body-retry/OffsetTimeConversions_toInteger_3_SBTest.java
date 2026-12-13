package com.cedarsoftware.util.convert;

import org.junit.Test;

import java.time.OffsetTime;
import java.time.ZoneOffset;

import static org.junit.Assert.*;

public class OffsetTimeConversions_toInteger_3_SBTest {

    @Test
    public void testToInteger_WithOffsetTime() {
        // An OffsetTime instance – the integer result should be the same as casting the long conversion
        OffsetTime offsetTime = OffsetTime.of(12, 34, 56, 0, ZoneOffset.UTC);
        int expected = (int) OffsetTimeConversions.toLong(offsetTime, null);
        assertEquals(expected, OffsetTimeConversions.toInteger(offsetTime, null));
    }

    @Test
    public void testToInteger_WithString() {
        // A String that can be parsed as an OffsetTime – conversion should succeed and match the OffsetTime result
        OffsetTime offsetTime = OffsetTime.of(08, 15, 30, 0, ZoneOffset.ofHoursMinutes(2, 0));
        String offsetTimeString = offsetTime.toString(); // e.g. "08:15:30+02:00"
        int expected = OffsetTimeConversions.toInteger(offsetTime, null);
        assertEquals(expected, OffsetTimeConversions.toInteger(offsetTimeString, null));
    }

    @Test
    public void testToInteger_UnsupportedType() {
        // An unsupported type should result in an IllegalArgumentException
        try {
            OffsetTimeConversions.toInteger(new Object(), null);
            fail("Expected IllegalArgumentException for unsupported type");
        } catch (IllegalArgumentException expected) {
            // expected exception
        }
    }
}
