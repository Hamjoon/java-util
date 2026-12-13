package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.ZoneIdConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.time.ZoneId;
import java.time.ZoneOffset;
import java.time.Instant;
import java.time.zone.ZoneRules;

/**
 * Tests for {@link ZoneIdConversions#toZoneOffset(Object, Converter)}.
 */
public class ZoneIdConversions_toZoneOffset_3_SBTest {

    @Test
    public void testToZoneOffset() {
        // ----- Scenario 1: a mocked ZoneId returns a known offset -----
        // Mock the ZoneRules to return a fixed offset (+05:00) for any instant.
        ZoneRules mockRules = Mockito.mock(ZoneRules.class);
        ZoneOffset expectedOffset = ZoneOffset.ofHours(5);
        Mockito.when(mockRules.getOffset(Mockito.any(Instant.class))).thenReturn(expectedOffset);

        // Mock the ZoneId to return the mocked rules.
        ZoneId mockZoneId = Mockito.mock(ZoneId.class);
        Mockito.when(mockZoneId.getRules()).thenReturn(mockRules);

        // Call the method under test.
        ZoneOffset actualOffset = ZoneIdConversions.toZoneOffset(mockZoneId, null);

        // Verify that the returned offset matches the one we configured.
        assertEquals("The offset returned should match the mocked ZoneRules offset", expectedOffset, actualOffset);

        // ----- Scenario 2: passing a non‑ZoneId object should result in a ClassCastException -----
        Object notAZoneId = "I am not a ZoneId";
        try {
            ZoneIdConversions.toZoneOffset(notAZoneId, null);
            fail("Expected a ClassCastException when passing a non‑ZoneId object");
        } catch (ClassCastException e) {
            // Expected exception – test passes.
            assertThat(e.getMessage(), Matchers.containsString("java.time.ZoneId"));
        }
    }
}
