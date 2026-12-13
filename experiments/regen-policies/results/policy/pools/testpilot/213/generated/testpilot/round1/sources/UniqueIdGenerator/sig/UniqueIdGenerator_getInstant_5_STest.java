package com.cedarsoftware.util;

import com.cedarsoftware.util.UniqueIdGenerator;
import org.junit.Test;
import static org.junit.Assert.*;
import java.time.Instant;

/**
 * Tests for {@link UniqueIdGenerator#getInstant(long)}.
 */
public class UniqueIdGenerator_getInstant_5_STest {

    @Test
    public void testGetInstant() {
        // Arrange: construct a uniqueId whose high 48 bits represent a known epoch‑millis value.
        long epochMillis = 1_642_548_800_123L;               // 2022‑01‑01T00:00:00.123Z
        long counter = 0xABCDL;                             // arbitrary low‑order bits
        long uniqueId = (epochMillis << 16) | counter;      // mimic the internal encoding

        // Act: extract the Instant from the uniqueId.
        Instant result = UniqueIdGenerator.getInstant(uniqueId);

        // Assert: the Instant should correspond exactly to the epoch‑millis we encoded.
        assertEquals("Instant epoch milli should match the encoded high bits",
                     Instant.ofEpochMilli(epochMillis), result);
    }
}
