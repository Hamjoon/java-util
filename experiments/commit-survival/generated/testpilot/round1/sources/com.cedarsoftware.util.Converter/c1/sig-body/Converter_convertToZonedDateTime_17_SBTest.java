package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import org.junit.Test;
import java.time.ZonedDateTime;
import java.time.ZoneId;
import static org.junit.Assert.*;

public class Converter_convertToZonedDateTime_17_SBTest {

    @Test
    public void testConvertToZonedDateTime() {
        // Test conversion from a full ISO‑8601 string that includes a zone ID.
        String isoString = "2023-03-25T10:15:30+02:00[Europe/Paris]";
        ZonedDateTime result = Converter.convertToZonedDateTime(isoString);

        assertNotNull("Conversion of a valid ISO‑8601 string should not be null", result);
        assertEquals(2023, result.getYear());
        assertEquals(3, result.getMonthValue());
        assertEquals(25, result.getDayOfMonth());
        assertEquals(10, result.getHour());
        assertEquals(15, result.getMinute());
        assertEquals(30, result.getSecond());
        assertEquals(ZoneId.of("Europe/Paris"), result.getZone());

        // Test that a null input yields a null result (the Converter follows the
        // common convention of returning null for null inputs).
        assertNull("Conversion of null should return null", Converter.convertToZonedDateTime(null));
    }
}
