package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.ZoneIdConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.time.Instant;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.time.ZoneRules;

/**
 * Tests for {@link ZoneIdConversions#toZoneOffset(Object, Converter)}.
 */
public class ZoneIdConversions_toZoneOffset_3_SBTest {

    @Test
    public void testToZoneOffset() {
        // Arrange – create a mock ZoneRules that always returns a fixed offset
        ZoneRules mockRules = Mockito.mock(ZoneRules.class);
        ZoneOffset expectedOffset = ZoneOffset.ofHours(5); // +05:00
        Mockito.when(mockRules.getOffset(Mockito.any(Instant.class))).thenReturn(expectedOffset);

        // Create a concrete ZoneId that delegates to the mocked rules
        ZoneId testZoneId = new ZoneId() {
            @Override
            public String getId() {
                return "Test/FixedOffset";
            }

            @Override
            public ZoneRules getRules() {
                return mockRules;
            }
        };

        // Act – invoke the method under test
        ZoneOffset actualOffset = ZoneIdConversions.toZoneOffset(testZoneId, null);

        // Assert – the returned offset should be the one supplied by the mock
        assertEquals("The ZoneOffset returned should match the mocked offset", expectedOffset, actualOffset);

        // Additional check – passing a non‑ZoneId should result in a ClassCastException
        try {
            ZoneIdConversions.toZoneOffset("not a ZoneId", null);
            fail("Expected ClassCastException when passing a non‑ZoneId object");
        } catch (ClassCastException expected) {
            // Expected path – nothing to do
        }
    }
}
