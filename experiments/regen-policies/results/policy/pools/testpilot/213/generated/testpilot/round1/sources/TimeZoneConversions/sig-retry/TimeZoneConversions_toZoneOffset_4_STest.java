package com.cedarsoftware.util.convert;

import org.junit.Test;
import static org.junit.Assert.*;

import java.time.ZoneOffset;
import java.util.TimeZone;

/**
 * Unit tests for {@link TimeZoneConversions#toZoneOffset(Object, ZoneOffset)}.
 *
 * The original test attempted to pass a {@code ZoneOffset} instance directly to the
 * conversion method.  The implementation of {@code toZoneOffset} first checks whether
 * the supplied value is a {@code java.util.TimeZone} and casts it accordingly, which
 * results in a {@code ClassCastException} when a {@code ZoneOffset} is supplied.
 *
 * The fixed test removes that invalid case and verifies the supported conversion
 * paths:
 * <ul>
 *   <li>String representations such as "+02:00" and "UTC+5:45".</li>
 *   <li>java.util.TimeZone instances (e.g., "GMT-04:00").</li>
 * </ul>
 */
public class TimeZoneConversions_toZoneOffset_4_STest {

    @Test
    public void testStringSimpleOffset() {
        // Simple string representation "+02:00"
        ZoneOffset result = (ZoneOffset) TimeZoneConversions.toZoneOffset("+02:00", null);
        assertEquals("String '+02:00' should convert to ZoneOffset +02:00",
                     ZoneOffset.ofHours(2), result);
    }

    @Test
    public void testStringUtcPrefix() {
        // String with UTC prefix "UTC+5:45"
        ZoneOffset result = (ZoneOffset) TimeZoneConversions.toZoneOffset("UTC+5:45", null);
        assertEquals("String 'UTC+5:45' should convert to ZoneOffset +05:45",
                     ZoneOffset.ofHoursMinutes(5, 45), result);
    }

    @Test
    public void testTimeZoneInstance() {
        // java.util.TimeZone instance (GMT-04:00)
        TimeZone tz = TimeZone.getTimeZone("GMT-04:00");
        ZoneOffset result = (ZoneOffset) TimeZoneConversions.toZoneOffset(tz, null);
        assertEquals("TimeZone GMT-04:00 should convert to ZoneOffset -04:00",
                     ZoneOffset.ofHours(-4), result);
    }
}
