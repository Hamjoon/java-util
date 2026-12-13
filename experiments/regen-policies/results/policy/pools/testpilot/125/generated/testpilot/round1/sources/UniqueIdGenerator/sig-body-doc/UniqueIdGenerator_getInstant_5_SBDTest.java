package com.cedarsoftware.util;

import com.cedarsoftware.util.UniqueIdGenerator;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.time.Instant;

public class UniqueIdGenerator_getInstant_5_SBDTest {

    @Test
    public void testGetInstant() {
        // ----- Normal case -------------------------------------------------
        // Choose a positive uniqueId and compute the expected Instant manually.
        long uniqueId = 1_234_567_890L;               // arbitrary positive value
        Instant expected = Instant.ofEpochMilli(uniqueId / 100_000L);
        Instant actual = UniqueIdGenerator.getInstant(uniqueId);
        assertEquals("Instant derived from uniqueId does not match expected value", expected, actual);

        // ----- Edge case: negative uniqueId --------------------------------
        long negativeId = -42L;
        try {
            UniqueIdGenerator.getInstant(negativeId);
            fail("Expected IllegalArgumentException for negative uniqueId");
        } catch (IllegalArgumentException e) {
            // Verify that the exception message contains the expected hint.
            assertThat(e.getMessage(), Matchers.containsString("Invalid uniqueId"));
        }
    }
}
