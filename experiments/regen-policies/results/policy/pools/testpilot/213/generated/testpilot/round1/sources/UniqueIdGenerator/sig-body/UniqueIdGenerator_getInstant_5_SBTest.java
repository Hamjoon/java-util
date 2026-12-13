package com.cedarsoftware.util;

import com.cedarsoftware.util.UniqueIdGenerator;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.time.Instant;

public class UniqueIdGenerator_getInstant_5_SBTest {

    @Test
    public void testGetInstant() {
        // Positive uniqueId should return the correct Instant
        long uniqueId = 123_456_789L;               // arbitrary positive value
        Instant expected = Instant.ofEpochMilli(uniqueId / 100_000);
        Instant actual = UniqueIdGenerator.getInstant(uniqueId);
        assertEquals("Instant derived from positive uniqueId is incorrect", expected, actual);

        // Negative uniqueId must cause IllegalArgumentException
        try {
            UniqueIdGenerator.getInstant(-1L);
            fail("Expected IllegalArgumentException for negative uniqueId");
        } catch (IllegalArgumentException e) {
            assertThat(e.getMessage(), Matchers.containsString("Invalid uniqueId"));
        }
    }
}
