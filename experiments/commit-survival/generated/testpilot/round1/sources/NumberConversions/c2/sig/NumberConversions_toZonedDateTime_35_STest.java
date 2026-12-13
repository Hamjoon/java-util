package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.NumberConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.time.Instant;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.util.TimeZone;

/**
 * Tests for {@link NumberConversions#toZonedDateTime(Object, Converter)}.
 */
public class NumberConversions_toZonedDateTime_35_STest {

    @Test
    public void testToZonedDateTime() {
        // Preserve the original default time‑zone and force UTC for deterministic results
        TimeZone original = TimeZone.getDefault();
        try {
            TimeZone.setDefault(TimeZone.getTimeZone("UTC"));

            // -----------------------------------------------------------------
            // 1️⃣  When the source object is already a ZonedDateTime it should be
            //     returned unchanged (identity semantics).
            // -----------------------------------------------------------------
            ZonedDateTime now = ZonedDateTime.now(ZoneId.of("UTC"));
            Converter mockConverter = Mockito.mock(Converter.class);
            ZonedDateTime fromZdt = NumberConversions.toZonedDateTime(now, mockConverter);
            assertSame("ZonedDateTime should be returned as‑is", now, fromZdt);

            // -----------------------------------------------------------------
            // 2️⃣  When the source object is a Long representing epoch‑millis it
            //     should be converted to a ZonedDateTime in the system default
            //     zone (which we have forced to UTC above).
            // -----------------------------------------------------------------
            long epochMillis = 1672576496000L; // 2023‑01‑01T12:34:56Z
            ZonedDateTime expected = ZonedDateTime.ofInstant(Instant.ofEpochMilli(epochMillis), ZoneId.of("UTC"));
            ZonedDateTime fromLong = NumberConversions.toZonedDateTime(Long.valueOf(epochMillis), mockConverter);
            assertEquals("Long epoch millis should be converted to the correct ZonedDateTime", expected, fromLong);
        } finally {
            // Restore the original default time‑zone to avoid side‑effects on other tests
            TimeZone.setDefault(original);
        }
    }
}
