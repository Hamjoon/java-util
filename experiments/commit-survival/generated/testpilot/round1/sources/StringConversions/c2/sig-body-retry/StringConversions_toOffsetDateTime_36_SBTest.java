package com.cedarsoftware.util.convert;

import org.junit.Test;
import static org.junit.Assert.*;

import java.time.OffsetDateTime;
import java.time.ZonedDateTime;
import java.time.ZoneId;
import java.time.ZoneOffset;

/**
 * Fixed test for {@link StringConversions#toOffsetDateTime(Object, Converter)}.
 * The original test passed {@code null} as the {@link Converter} argument, which caused a
 * {@code NullPointerException} because the implementation accesses {@code converter.getOptions()}.
 * This version creates a real {@link Converter} instance and re‑uses it for all calls.
 */
public class StringConversions_toOffsetDateTime_36_SBTest {

    @Test
    public void testToOffsetDateTime() {
        // a real Converter instance – the library provides a no‑arg constructor
        Converter converter = new Converter();

        // 1. Convert an ISO‑8601 offset date‑time string
        String isoString = "2023-03-25T10:15:30+01:00";
        OffsetDateTime fromString = StringConversions.toOffsetDateTime(isoString, converter);
        assertNotNull("Conversion from ISO string should not be null", fromString);
        OffsetDateTime expectedFromString = OffsetDateTime.of(2023, 3, 25, 10, 15, 30, 0,
                                                             ZoneOffset.ofHours(1));
        assertEquals("OffsetDateTime parsed from string does not match expected value",
                     expectedFromString, fromString);

        // 2. Convert a ZonedDateTime (Europe/Paris on 2023‑03‑25 is UTC+01:00)
        ZonedDateTime zoned = ZonedDateTime.of(2023, 3, 25, 10, 15, 30, 0,
                                               ZoneId.of("Europe/Paris"));
        OffsetDateTime fromZoned = StringConversions.toOffsetDateTime(zoned, converter);
        assertNotNull("Conversion from ZonedDateTime should not be null", fromZoned);
        assertEquals("OffsetDateTime derived from ZonedDateTime does not match expected value",
                     zoned.toOffsetDateTime(), fromZoned);

        // 3. Null input should yield null result (still using a non‑null Converter)
        assertNull("Conversion of null should return null",
                   StringConversions.toOffsetDateTime(null, converter));
    }
}
