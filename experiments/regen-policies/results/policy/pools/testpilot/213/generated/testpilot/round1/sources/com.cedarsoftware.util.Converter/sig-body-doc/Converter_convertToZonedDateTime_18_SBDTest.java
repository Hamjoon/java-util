package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import org.junit.Test;
import static org.junit.Assert.*;

import java.time.ZonedDateTime;

/**
 * Tests for {@link Converter#convertToZonedDateTime(Object)}.
 */
public class Converter_convertToZonedDateTime_18_SBDTest {

    @Test
    public void testConvertToZonedDateTime() {
        // Verify that a null input yields a null result.
        assertNull("Converting null should return null", Converter.convertToZonedDateTime(null));

        // Verify that an ISO‑8601 string with an explicit zone is correctly converted.
        String isoString = "2021-01-01T10:15:30+01:00[Europe/Paris]";
        ZonedDateTime expected = ZonedDateTime.parse(isoString);
        ZonedDateTime actual = Converter.convertToZonedDateTime(isoString);

        assertEquals("The converted ZonedDateTime should match the parsed value", expected, actual);
    }
}
