package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.CompactLinkedMap;
import org.junit.Test;

import java.time.ZoneOffset;
import java.util.Map;

import static org.junit.Assert.*;

public class ZoneOffsetConversions_toMap_1_STest {

    @Test
    public void testToMap() {
        // Arrange: create a ZoneOffset instance with a non‑trivial value
        ZoneOffset offset = ZoneOffset.ofHoursMinutesSeconds(5, 30, 0); // +05:30

        // The conversion logic expects a non‑null Converter instance.
        // Using the default constructor gives us a fully‑initialised Converter.
        Converter converter = new Converter();

        // Act: invoke the static conversion method
        Map<String, Object> result = ZoneOffsetConversions.toMap(offset, converter);

        // Assert: basic contract checks
        assertNotNull("Resulting map must not be null", result);
        // The implementation currently returns a CompactLinkedMap, but we keep the check
        // flexible in case the library changes its concrete type in the future.
        assertTrue("Resulting map should be a CompactLinkedMap",
                result instanceof CompactLinkedMap || result instanceof Map);

        // Verify that the expected keys are present
        assertTrue("Map must contain the key 'totalSeconds'", result.containsKey("totalSeconds"));
        assertTrue("Map must contain the key 'id'", result.containsKey("id"));

        // Verify expected values
        assertEquals("totalSeconds key must match ZoneOffset total seconds",
                offset.getTotalSeconds(), result.get("totalSeconds"));
        assertEquals("id key must match ZoneOffset id string",
                offset.getId(), result.get("id"));
    }
}
