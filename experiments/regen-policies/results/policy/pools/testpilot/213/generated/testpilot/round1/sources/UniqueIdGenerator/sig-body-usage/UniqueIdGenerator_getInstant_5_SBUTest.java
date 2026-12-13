package com.cedarsoftware.util;

import com.cedarsoftware.util.UniqueIdGenerator;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.time.Instant;

public class UniqueIdGenerator_getInstant_5_SBUTest {

    @Test
    public void testGetInstant() {
        // ----- valid ID -----
        // Choose a known epoch millisecond value.
        long epochMilli = 1_622_548_800_123L; // example timestamp
        // According to the implementation, the uniqueId encodes the timestamp in the
        // high-order digits, divided by 100_000 to retrieve the original epoch milli.
        long uniqueId = epochMilli * 100_000L; // minimal sequence/server part (0)
        Instant expected = Instant.ofEpochMilli(epochMilli);
        Instant actual = UniqueIdGenerator.getInstant(uniqueId);
        assertThat("Instant derived from valid uniqueId should match expected", actual, Matchers.equalTo(expected));

        // ----- invalid (negative) ID -----
        try {
            UniqueIdGenerator.getInstant(-1L);
            fail("Expected IllegalArgumentException for negative uniqueId");
        } catch (IllegalArgumentException e) {
            assertThat(e.getMessage(), Matchers.containsString("must be positive"));
        }
    }
}
