package com.cedarsoftware.util;

import com.cedarsoftware.util.UniqueIdGenerator;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.time.Instant;

public class UniqueIdGenerator_getInstant19_6_SBTest {

    @Test
    public void testGetInstant19() {
        // Positive value – should return the correct Instant
        long uniqueId19 = 1_234_567_890_123L; // arbitrary positive value
        long expectedEpochMilli = uniqueId19 / 1_000_000L;
        Instant expectedInstant = Instant.ofEpochMilli(expectedEpochMilli);

        Instant actualInstant = UniqueIdGenerator.getInstant19(uniqueId19);
        assertEquals("Instant derived from positive uniqueId19 is incorrect", expectedInstant, actualInstant);

        // Negative value – should throw IllegalArgumentException
        long negativeId = -42L;
        try {
            UniqueIdGenerator.getInstant19(negativeId);
            fail("Expected IllegalArgumentException for negative uniqueId19");
        } catch (IllegalArgumentException e) {
            assertThat(e.getMessage(), Matchers.containsString("Invalid uniqueId19"));
        }
    }
}
