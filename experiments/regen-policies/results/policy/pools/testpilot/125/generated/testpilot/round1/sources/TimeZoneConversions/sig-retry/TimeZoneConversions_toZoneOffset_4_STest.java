package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.TimeZoneConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import java.time.ZoneOffset;
import java.time.ZoneId;
import java.util.TimeZone;

/**
 * Tests for {@link TimeZoneConversions#toZoneOffset(Object, Converter)}.
 * The test covers the most common input types that the conversion routine
 * is expected to handle: a String representation, a {@link ZoneId},
 * and a {@link TimeZone}.  The {@code Converter} argument is required for
 * the String case, so a real {@link Converter} instance is supplied.
 */
public class TimeZoneConversions_toZoneOffset_4_STest {

    @Test
    public void testToZoneOffset() {
        // a real Converter is needed for the String conversion path
        Converter converter = new Converter();

        // 1. String in ISO‑8601 format
        Object stringInput = "+02:30";
        ZoneOffset expectedFromString = ZoneOffset.of("+02:30");
        ZoneOffset actualFromString = TimeZoneConversions.toZoneOffset(stringInput, converter);
        assertEquals("String '+02:30' should be converted to the correct ZoneOffset",
                     expectedFromString, actualFromString);

        // 2. java.time.ZoneId instance
        Object zoneIdInput = ZoneId.of("UTC+05:45");
        ZoneOffset expectedFromZoneId = ZoneOffset.ofHoursMinutes(5, 45);
        ZoneOffset actualFromZoneId = TimeZoneConversions.toZoneOffset(zoneIdInput, converter);
        assertEquals("ZoneId 'UTC+05:45' should be converted to the correct ZoneOffset",
                     expectedFromZoneId, actualFromZoneId);

        // 3. java.util.TimeZone instance
        Object timeZoneInput = TimeZone.getTimeZone("GMT-04:00");
        ZoneOffset expectedFromTimeZone = ZoneOffset.of("-04:00");
        ZoneOffset actualFromTimeZone = TimeZoneConversions.toZoneOffset(timeZoneInput, converter);
        assertEquals("TimeZone 'GMT-04:00' should be converted to the correct ZoneOffset",
                     expectedFromTimeZone, actualFromTimeZone);
    }
}
