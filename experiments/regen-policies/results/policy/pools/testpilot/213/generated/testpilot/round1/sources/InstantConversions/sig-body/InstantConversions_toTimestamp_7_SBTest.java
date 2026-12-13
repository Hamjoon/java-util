package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.InstantConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import java.sql.Timestamp;
import java.time.Instant;
import org.mockito.Mockito;

/**
 * Tests for {@link InstantConversions#toTimestamp(Object, Converter)}.
 */
public class InstantConversions_toTimestamp_7_SBTest {

    @Test
    public void testToTimestamp() {
        // Arrange: a valid Instant and a mock Converter (not used by the method)
        Instant instant = Instant.now();
        Converter mockConverter = Mockito.mock(Converter.class);

        // Act: convert the Instant to a Timestamp
        Timestamp result = InstantConversions.toTimestamp(instant, mockConverter);

        // Assert: the Timestamp should represent the same instant
        assertEquals("Timestamp should be created from the given Instant",
                Timestamp.from(instant), result);

        // Additional check: passing a non‑Instant should cause a ClassCastException
        try {
            InstantConversions.toTimestamp("not an instant", mockConverter);
            fail("Expected ClassCastException when passing a non‑Instant object");
        } catch (ClassCastException expected) {
            // expected path – test passes
        }
    }
}
