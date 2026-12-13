package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.TimeZoneConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.TimeZone;
import java.time.ZoneOffset;

/**
 * Tests for {@link TimeZoneConversions#toZoneOffset(Object, Converter)}.
 */
public class TimeZoneConversions_toZoneOffset_4_SBTest {

    @Test
    public void testToZoneOffset() {
        // Positive offset: GMT+02:00 -> +7200 seconds
        TimeZone tzPositive = TimeZone.getTimeZone("GMT+02:00");
        ZoneOffset offsetPositive = TimeZoneConversions.toZoneOffset(tzPositive, null);
        assertEquals("Positive offset should be +02:00", ZoneOffset.ofHours(2), offsetPositive);

        // Negative offset: GMT-05:00 -> -18000 seconds
        TimeZone tzNegative = TimeZone.getTimeZone("GMT-05:00");
        ZoneOffset offsetNegative = TimeZoneConversions.toZoneOffset(tzNegative, null);
        assertEquals("Negative offset should be -05:00", ZoneOffset.ofHours(-5), offsetNegative);

        // Zero offset: GMT -> 0 seconds
        TimeZone tzZero = TimeZone.getTimeZone("GMT");
        ZoneOffset offsetZero = TimeZoneConversions.toZoneOffset(tzZero, null);
        assertEquals("Zero offset should be Z", ZoneOffset.UTC, offsetZero);
    }
}
