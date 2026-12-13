package com.cedarsoftware.util.convert;

import org.junit.Test;

import java.time.Instant;
import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;

public class MapConversions_toInstant_34_SBTest {

    @Test
    public void testToInstantFromMap() {
        // Build a map that represents an Instant (epoch seconds + nanoseconds)
        Instant now = Instant.now();
        Map<String, Object> map = new HashMap<>();
        map.put("epochSecond", now.getEpochSecond());
        map.put("nano", now.getNano());

        // Convert the map back to an Instant
        Instant result = MapConversions.toInstant(map, null);
        assertEquals("Instant should be correctly constructed from map", now, result);
    }

    @Test
    public void testToInstantNullSource() {
        // Null source should yield null result
        assertNull("Null source must produce null Instant", MapConversions.toInstant(null, null));
    }
}
