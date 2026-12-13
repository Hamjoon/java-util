package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.InstantConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import java.sql.Timestamp;
import java.time.Instant;
import org.mockito.Mockito;

public class InstantConversions_toTimestamp_7_SBTest {

    @Test
    public void testToTimestamp() {
        // Arrange: a valid Instant and a mock Converter (which is ignored by the method)
        Instant now = Instant.now();
        Converter mockConverter = Mockito.mock(Converter.class);

        // Act: convert the Instant to a Timestamp
        Timestamp result = InstantConversions.toTimestamp(now, mockConverter);

        // Assert: the result should be equal to Timestamp.from(now)
        Timestamp expected = Timestamp.from(now);
        assertEquals("Timestamp should be created from the given Instant", expected, result);
        assertEquals("Timestamp time (ms) should match the Instant epoch milli", now.toEpochMilli(), result.getTime());

        // Verify that the converter was never used (method should ignore it)
        Mockito.verifyZeroInteractions(mockConverter);

        // Additional negative test: passing a non‑Instant should cause a ClassCastException
        Object notAnInstant = "2023-01-01T00:00:00Z";
        try {
            InstantConversions.toTimestamp(notAnInstant, mockConverter);
            fail("Expected ClassCastException when passing a non‑Instant object");
        } catch (ClassCastException e) {
            // Expected exception
        }
    }
}
