package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.ZonedDateTimeConversions;
import org.junit.Test;
import static org.junit.Assert.*;

import java.time.Instant;
import java.time.ZoneId;
import java.time.ZonedDateTime;

/**
 * Tests for {@link ZonedDateTimeConversions#toInstant(Object, Converter)}.
 */
public class ZonedDateTimeConversions_toInstant_3_SBTest {

    @Test
    public void testToInstant() {
        // ----- happy path: valid ZonedDateTime -----
        ZonedDateTime zdt = ZonedDateTime.of(
                2020, 5, 4,               // year, month, day
                12, 30, 15, 0,            // hour, minute, second, nano
                ZoneId.of("UTC"));        // zone

        Instant expected = Instant.parse("2020-05-04T12:30:15Z");

        // The method does not use the Converter argument, so we can safely pass null.
        Instant actual = ZonedDateTimeConversions.toInstant(zdt, null);

        assertEquals("The instant returned should match the ZonedDateTime's instant", expected, actual);

        // ----- error path: object not a ZonedDateTime -----
        try {
            ZonedDateTimeConversions.toInstant("not a ZonedDateTime", null);
            fail("Expected a ClassCastException when passing a non‑ZonedDateTime object");
        } catch (ClassCastException e) {
            // Expected exception – test passes.
            assertTrue("Exception message should mention ZonedDateTime",
                    e.getMessage().contains("ZonedDateTime"));
        }
    }
}
