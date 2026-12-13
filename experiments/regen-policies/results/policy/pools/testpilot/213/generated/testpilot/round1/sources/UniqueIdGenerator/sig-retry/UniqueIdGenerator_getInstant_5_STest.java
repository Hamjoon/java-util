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
        // Arrange: construct a uniqueId whose high 48 bits represent a known epoch‑seconds value.
        // The original implementation of UniqueIdGenerator stores the timestamp in **seconds**
        // (not milliseconds) shifted left by 16 bits, with the low 16 bits used for a counter.
        long epochMillis = 1_642_548_800_123L;               // 2022‑01‑18T23:33:20.123Z
        long epochSeconds = epochMillis / 1_000L;           // 1_642_548_800 seconds (truncates millis)
        long counter = 0xABCDL;                             // arbitrary low‑order bits
        long uniqueId = (epochSeconds << 16) | counter;    // mimic the internal encoding

        // Act: extract the Instant from the uniqueId.
        Instant result = UniqueIdGenerator.getInstant(uniqueId);

        // Assert: the Instant should correspond exactly to the epoch‑seconds we encoded
        // (the millisecond component is lost because the generator stores seconds only).
        assertEquals("Instant epoch second should match the encoded high bits",
                     Instant.ofEpochSecond(epochSeconds), result);
    }
}
