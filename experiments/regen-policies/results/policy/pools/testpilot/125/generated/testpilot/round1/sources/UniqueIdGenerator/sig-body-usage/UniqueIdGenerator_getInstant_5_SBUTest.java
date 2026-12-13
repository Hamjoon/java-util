package com.cedarsoftware.util;

import com.cedarsoftware.util.UniqueIdGenerator;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;
import java.time.Instant;

public class UniqueIdGenerator_getInstant_5_SBUTest {

    @Test
    public void testGetInstant() {
        // ----- Valid ID scenario -----
        // Choose a known epoch milli (e.g., 2020-09-13T12:00:00Z)
        long expectedEpochMilli = 1_600_000_000_000L;
        // UniqueIdGenerator encodes the timestamp as uniqueId / 100_000
        long uniqueId = expectedEpochMilli * 100_000L; // remainder can be zero
        Instant result = UniqueIdGenerator.getInstant(uniqueId);
        assertEquals("Instant should match the epoch milli encoded in the ID",
                     Instant.ofEpochMilli(expectedEpochMilli), result);

        // ----- Invalid (negative) ID scenario -----
        try {
            UniqueIdGenerator.getInstant(-1L);
            fail("Expected IllegalArgumentException for negative uniqueId");
        } catch (IllegalArgumentException e) {
            // Expected exception – verify the message contains the expected text
            assertThat(e.getMessage(), Matchers.containsString("must be positive"));
        }
    }
}
