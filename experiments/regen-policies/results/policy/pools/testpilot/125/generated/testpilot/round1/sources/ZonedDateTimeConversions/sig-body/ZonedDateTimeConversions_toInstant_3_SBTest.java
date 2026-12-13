package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.ZonedDateTimeConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import java.time.ZonedDateTime;
import java.time.ZoneId;
import java.time.Instant;

public class ZonedDateTimeConversions_toInstant_3_SBTest {

    @Test
    public void testToInstant() {
        // Happy path – a proper ZonedDateTime should be converted to the correct Instant
        ZonedDateTime zdt = ZonedDateTime.of(2020, 5, 4, 12, 30, 15, 0, ZoneId.of("UTC"));
        Instant expected = zdt.toInstant();

        Instant actual = ZonedDateTimeConversions.toInstant(zdt, null);
        assertEquals("The Instant returned by toInstant should match the ZonedDateTime's instant", expected, actual);

        // Negative path – passing an object that is not a ZonedDateTime should result in a ClassCastException
        Object notZdt = "I am not a ZonedDateTime";
        try {
            ZonedDateTimeConversions.toInstant(notZdt, null);
            fail("Expected ClassCastException when converting a non‑ZonedDateTime object");
        } catch (ClassCastException e) {
            // Expected exception – test passes
        }
    }
}
