package com.cedarsoftware.util.convert;

import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.time.Instant;
import java.time.ZoneId;
import java.time.ZoneOffset;

/**
 * Tests for {@link ZoneIdConversions#toZoneOffset(Object, Converter)}.
 */
public class ZoneIdConversions_toZoneOffset_3_SBTest {

    @Test
    public void testToZoneOffset() {
        // Arrange – use a concrete ZoneId (ZoneOffset) that has a fixed offset of +05:00
        ZoneOffset expectedOffset = ZoneOffset.ofHours(5); // +05:00
        ZoneId testZoneId = expectedOffset; // ZoneOffset is a concrete subclass of ZoneId

        // Act – invoke the method under test
        ZoneOffset actualOffset = ZoneIdConversions.toZoneOffset(testZoneId, null);

        // Assert – the returned offset should be the one supplied by the test ZoneId
        assertEquals("The ZoneOffset returned should match the expected offset", expectedOffset, actualOffset);

        // Additional check – passing a non‑ZoneId should result in a ClassCastException
        try {
            ZoneIdConversions.toZoneOffset("not a ZoneId", null);
            fail("Expected ClassCastException when passing a non‑ZoneId object");
        } catch (ClassCastException expected) {
            // Expected path – nothing to do
        }
    }
}
