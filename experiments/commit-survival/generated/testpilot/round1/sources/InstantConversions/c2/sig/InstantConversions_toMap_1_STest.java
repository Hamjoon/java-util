package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.CompactLinkedMap;
import org.junit.Test;
import org.mockito.Mockito;

import java.time.Instant;
import java.util.Map;

import static org.junit.Assert.*;

public class InstantConversions_toMap_1_STest {

    @Test
    public void testToMap() {
        // Arrange – create a known Instant and a mock Converter (not used by the method)
        Instant instant = Instant.ofEpochSecond(1_600_000_000L, 123_456_789);
        Converter mockConverter = Mockito.mock(Converter.class);

        // Act – invoke the method under test
        Map<?, ?> result = InstantConversions.toMap(instant, mockConverter);

        // Assert – the result must be a CompactLinkedMap containing the expected entries
        assertNotNull("Resulting map should not be null", result);
        assertTrue("Resulting map should be a CompactLinkedMap",
                result instanceof CompactLinkedMap);

        // The map should contain exactly two entries: epochSecond and nano
        assertEquals("Map should contain exactly two entries", 2, result.size());

        // Verify the values match the Instant's fields
        Object epochSecondObj = result.get("epochSecond");
        Object nanoObj = result.get("nano");

        assertNotNull("epochSecond entry should be present", epochSecondObj);
        assertNotNull("nano entry should be present", nanoObj);

        // The map stores numbers; compare using long/int values
        assertEquals("epochSecond value should match the Instant's epoch second",
                instant.getEpochSecond(), ((Number) epochSecondObj).longValue());

        assertEquals("nano value should match the Instant's nano adjustment",
                instant.getNano(), ((Number) nanoObj).intValue());

        // Ensure the mock converter was not interacted with (the conversion is self‑contained)
        Mockito.verifyNoInteractions(mockConverter);
    }
}
