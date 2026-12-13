package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import org.mockito.Mockito;

import java.time.Instant;
import java.util.Map;
import java.util.Map.Entry;

import static org.junit.Assert.*;

public class InstantConversions_toMap_1_SBTest {

    @Test
    public void testToMap() {
        // Arrange – a known Instant and a mock Converter (not used by the method)
        Instant instant = Instant.parse("2020-01-01T12:34:56Z");
        Converter mockConverter = Mockito.mock(Converter.class);

        // Act – convert the Instant to a Map
        Map<String, Object> result = InstantConversions.toMap(instant, mockConverter);

        // Assert – the map contains exactly one entry with the correct value
        assertNotNull("Resulting map should not be null", result);
        assertEquals("Map should contain exactly one entry", 1, result.size());

        Entry<String, Object> entry = result.entrySet().iterator().next();
        assertEquals("Value should be the ISO‑8601 string of the instant",
                instant.toString(),
                entry.getValue());

        // (Optional) verify the key is the expected literal – this depends on the library implementation
        // If the library defines a constant, replace the literal with that constant.
        assertEquals("Key should be the literal \"instant\"",
                "instant",
                entry.getKey());

        // Additional check – passing a non‑Instant should throw a ClassCastException
        try {
            InstantConversions.toMap("not an instant", mockConverter);
            fail("Expected ClassCastException when converting a non‑Instant");
        } catch (ClassCastException expected) {
            // Expected path – nothing to do
        }
    }
}
