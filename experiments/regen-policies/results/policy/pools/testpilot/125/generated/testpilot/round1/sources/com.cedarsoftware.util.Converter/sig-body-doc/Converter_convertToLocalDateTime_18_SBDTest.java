package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class Converter_convertToLocalDateTime_18_SBDTest {

    @Test
    public void testConvertToLocalDateTime() {
        // 1. Passing a LocalDateTime instance should return the same instance (value‑wise)
        LocalDateTime now = LocalDateTime.now();
        assertEquals("Conversion of a LocalDateTime should return an equal value", now,
                     Converter.convertToLocalDateTime(now));

        // 2. Passing an ISO‑8601 string should be parsed into the correct LocalDateTime
        String isoString = "2023-08-15T12:34:56";
        LocalDateTime expected = LocalDateTime.parse(isoString, DateTimeFormatter.ISO_LOCAL_DATE_TIME);
        assertEquals("Conversion of an ISO‑8601 string should produce the expected LocalDateTime",
                     expected, Converter.convertToLocalDateTime(isoString));

        // 3. Passing null should yield null
        assertNull("Conversion of null should return null", Converter.convertToLocalDateTime(null));
    }
}
