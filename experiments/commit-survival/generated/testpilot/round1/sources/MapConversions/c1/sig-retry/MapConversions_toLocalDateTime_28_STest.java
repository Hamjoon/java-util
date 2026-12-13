package com.cedarsoftware.util.convert;

import org.junit.Test;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;

public class MapConversions_toLocalDateTime_28_STest {

    @Test
    public void testToLocalDateTime() {
        // 1. Pass a LocalDateTime – should be returned unchanged
        LocalDateTime expected = LocalDateTime.of(2022, 5, 4, 10, 20, 30);
        Map<String, Object> map1 = new HashMap<>();
        map1.put("value", expected);
        assertEquals("Direct LocalDateTime should be returned unchanged",
                expected,
                MapConversions.toLocalDateTime(map1, "value"));

        // 2. Pass an ISO‑8601 string – should be parsed to the same LocalDateTime
        String isoString = "2022-05-04T10:20:30";
        Map<String, Object> map2 = new HashMap<>();
        map2.put("value", isoString);
        assertEquals("String should be parsed to the expected LocalDateTime",
                expected,
                MapConversions.toLocalDateTime(map2, "value"));

        // 3. Pass a java.util.Date – should be converted to the same LocalDateTime
        Date date = Date.from(expected.atZone(ZoneId.systemDefault()).toInstant());
        Map<String, Object> map3 = new HashMap<>();
        map3.put("value", date);
        assertEquals("Date should be converted to the expected LocalDateTime",
                expected,
                MapConversions.toLocalDateTime(map3, "value"));
    }
}
