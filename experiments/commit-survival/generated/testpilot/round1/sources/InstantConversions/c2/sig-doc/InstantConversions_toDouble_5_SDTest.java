package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.InstantConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.time.Instant;
import java.util.Date;

/**
 * Tests for {@link InstantConversions#toDouble(Object, Converter)}.
 */
public class InstantConversions_toDouble_5_SDTest {

    @Test
    public void testToDouble() {
        // Arrange: a known instant with sub‑second precision
        Instant instant = Instant.ofEpochSecond(1_609_459_200L, 123_456_789); // 2021‑01‑01T00:00:00.123456789Z
        double expected = instant.getEpochSecond() + instant.getNano() / 1_000_000_000d;

        // A mock Converter – the method under test should not need to call it for Instant/Date
        Converter mockConverter = Mockito.mock(Converter.class);

        // Act: convert both an Instant and a java.util.Date representing the same point in time
        double fromInstant = InstantConversions.toDouble(instant, mockConverter);
        double fromDate    = InstantConversions.toDouble(Date.from(instant), mockConverter);

        // Assert: both results match the expected double value (within a very small delta)
        assertEquals("Instant conversion to double is incorrect", expected, fromInstant, 1e-12);
        assertEquals("Date conversion to double is incorrect",   expected, fromDate,    1e-12);

        // Verify that the mock Converter was never interacted with
        Mockito.verifyNoInteractions(mockConverter);
    }
}
