package com.cedarsoftware.util.convert;

import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.time.Instant;

/**
 * Tests for {@link InstantConversions#toDouble(Object, Converter)}.
 *
 * The original test also tried to convert a {@link java.util.Date} directly,
 * but {@code InstantConversions.toDouble} only supports {@link Instant}
 * (it casts the argument to {@code Instant} without a type check).  Passing a
 * {@code Date} therefore caused a {@code ClassCastException}.  The test has
 * been corrected to verify only the supported {@code Instant} conversion and
 * to keep the verification that the supplied {@code Converter} is never
 * used.
 */
public class InstantConversions_toDouble_5_SDTest {

    @Test
    public void testToDouble() {
        // Arrange: a known instant with sub‑second precision
        Instant instant = Instant.ofEpochSecond(1_609_459_200L, 123_456_789); // 2021‑01‑01T00:00:00.123456789Z
        double expected = instant.getEpochSecond() + instant.getNano() / 1_000_000_000d;

        // A mock Converter – the method under test should not need to call it for Instant
        Converter mockConverter = Mockito.mock(Converter.class);

        // Act: convert the Instant
        double fromInstant = InstantConversions.toDouble(instant, mockConverter);

        // Assert: the result matches the expected double value (within a very small delta)
        assertEquals("Instant conversion to double is incorrect", expected, fromInstant, 1e-12);

        // Verify that the mock Converter was never interacted with
        Mockito.verifyNoInteractions(mockConverter);
    }
}
