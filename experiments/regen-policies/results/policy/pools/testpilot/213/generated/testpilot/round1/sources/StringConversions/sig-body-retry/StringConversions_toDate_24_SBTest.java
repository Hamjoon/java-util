package com.cedarsoftware.util.convert;

import org.junit.Test;
import static org.junit.Assert.*;

import java.time.ZonedDateTime;
import java.time.ZoneId;
import java.util.Date;

/**
 * Fixed test for {@link StringConversions#toDate(Object, Converter)}.
 *
 * The original test passed {@code null} as the {@link Converter} argument,
 * which caused a {@link NullPointerException} inside the conversion logic.
 * This version creates a real {@link Converter} instance and re‑uses it for
 * all conversion calls.
 */
public class StringConversions_toDate_24_SBTest {

    // A single shared Converter instance used for all test cases.
    private static final Converter CONVERTER = new Converter();

    @Test
    public void testToDate() {
        // 1. Null input should return null
        assertNull("toDate(null) should return null",
                StringConversions.toDate(null, CONVERTER));

        // 2. ZonedDateTime input should be converted to an equivalent java.util.Date
        ZonedDateTime zdt = ZonedDateTime.of(2023, 5, 15, 10, 30, 45, 0, ZoneId.of("UTC"));
        Date expectedDate = Date.from(zdt.toInstant());
        Date actualDate = StringConversions.toDate(zdt, CONVERTER);
        assertNotNull("Conversion of ZonedDateTime should not be null", actualDate);
        assertEquals("Converted Date should match the instant of the ZonedDateTime",
                expectedDate.getTime(), actualDate.getTime());

        // 3. ISO‑8601 string input should be parsed to the same instant
        String isoString = "2021-12-31T23:59:59Z";
        ZonedDateTime parsedZdt = ZonedDateTime.parse(isoString);
        Date expectedFromString = Date.from(parsedZdt.toInstant());
        Date actualFromString = StringConversions.toDate(isoString, CONVERTER);
        assertNotNull("Conversion of ISO‑8601 string should not be null", actualFromString);
        assertEquals("Converted Date from string should match parsed instant",
                expectedFromString.getTime(), actualFromString.getTime());
    }
}
