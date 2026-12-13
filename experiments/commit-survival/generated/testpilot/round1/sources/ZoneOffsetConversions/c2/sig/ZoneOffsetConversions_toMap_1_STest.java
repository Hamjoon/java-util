package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.CompactLinkedMap;
import com.cedarsoftware.util.convert.ZoneOffsetConversions;
import org.junit.Test;
import java.time.ZoneOffset;
import java.util.Map;
import static org.junit.Assert.*;

public class ZoneOffsetConversions_toMap_1_STest {

    @Test
    public void testToMap() {
        // Arrange: create a ZoneOffset instance with a non‑trivial value
        ZoneOffset offset = ZoneOffset.ofHoursMinutesSeconds(5, 30, 0); // +05:30

        // Act: invoke the static conversion method (converter argument is not needed for this conversion)
        Map<String, Object> result = ZoneOffsetConversions.toMap(offset, null);

        // Assert: basic contract checks
        assertNotNull("Resulting map must not be null", result);
        assertTrue("Resulting map should be a CompactLinkedMap", result instanceof CompactLinkedMap);
        assertEquals("Map should contain exactly two entries", 2, result.size());

        // Verify expected keys and values
        assertEquals("totalSeconds key must match ZoneOffset total seconds",
                offset.getTotalSeconds(), result.get("totalSeconds"));
        assertEquals("id key must match ZoneOffset id string",
                offset.getId(), result.get("id"));
    }
}
