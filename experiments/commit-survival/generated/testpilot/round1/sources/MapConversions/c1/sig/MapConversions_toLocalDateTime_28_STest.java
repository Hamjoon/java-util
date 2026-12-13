package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.MapConversions;
import org.junit.Test;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Date;

import static org.junit.Assert.*;

public class MapConversions_toLocalDateTime_28_STest {

    @Test
    public void testToLocalDateTime() {
        // 1. Pass a LocalDateTime – should be returned unchanged
        LocalDateTime expected = LocalDateTime.of(2022, 5, 4, 10, 20, 30);
        assertEquals("Direct LocalDateTime should be returned unchanged",
                expected,
                MapConversions.toLocalDateTime(expected, null));

        // 2. Pass an ISO‑8601 string – should be parsed to the same LocalDateTime
        String isoString = "2022-05-04T10:20:30";
        assertEquals("String should be parsed to the expected LocalDateTime",
                expected,
                MapConversions.toLocalDateTime(isoString, null));

        // 3. Pass a java.util.Date – should be converted to the same LocalDateTime
        Date date = Date.from(expected.atZone(ZoneId.systemDefault()).toInstant());
        assertEquals("Date should be converted to the expected LocalDateTime",
                expected,
                MapConversions.toLocalDateTime(date, null));
    }
}
