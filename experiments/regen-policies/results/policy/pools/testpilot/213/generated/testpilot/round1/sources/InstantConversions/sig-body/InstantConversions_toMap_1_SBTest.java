package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.InstantConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import org.mockito.Mockito;

import java.time.Instant;
import java.util.Map;

import static org.junit.Assert.*;

public class InstantConversions_toMap_1_SBTest {

    @Test
    public void testToMap() {
        // Arrange – a known Instant and a mock Converter (not used by the method)
        Instant instant = Instant.parse("2020-01-01T12:34:56Z");
        Converter mockConverter = Mockito.mock(Converter.class);

        // Act – convert the Instant to a Map
        Map result = InstantConversions.toMap(instant, mockConverter);

        // Assert – the map contains exactly one entry with the correct key and value
        assertNotNull("Resulting map should not be null", result);
        assertEquals("Map should contain exactly one entry", 1, result.size());
        assertTrue("Map should contain the INSTANT key",
                result.containsKey(InstantConversions.INSTANT));
        assertEquals("Value should be the ISO‑8601 string of the instant",
                instant.toString(),
                result.get(InstantConversions.INSTANT));

        // Additional check – passing a non‑Instant should throw a ClassCastException
        try {
            InstantConversions.toMap("not an instant", mockConverter);
            fail("Expected ClassCastException when converting a non‑Instant");
        } catch (ClassCastException expected) {
            // Expected path – nothing to do
        }
    }
}
