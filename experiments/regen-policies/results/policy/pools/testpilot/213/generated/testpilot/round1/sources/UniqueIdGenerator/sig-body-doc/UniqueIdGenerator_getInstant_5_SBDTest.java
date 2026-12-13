package com.cedarsoftware.util;

import com.cedarsoftware.util.UniqueIdGenerator;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;
import java.time.Instant;

public class UniqueIdGenerator_getInstant_5_SBDTest {

    @Test
    public void testGetInstant() {
        // Verify correct conversion from uniqueId to Instant
        long epochMilli = 1_600_000_000_000L;               // a known epoch‑millisecond value
        long uniqueId   = epochMilli * 100_000L;           // how getInstant expects the id to be encoded
        Instant expected = Instant.ofEpochMilli(epochMilli);
        Instant actual   = UniqueIdGenerator.getInstant(uniqueId);
        assertEquals("Instant derived from uniqueId should match expected value", expected, actual);

        // Verify that a negative uniqueId triggers IllegalArgumentException
        try {
            UniqueIdGenerator.getInstant(-1L);
            fail("Expected IllegalArgumentException for negative uniqueId");
        } catch (IllegalArgumentException e) {
            assertThat(e.getMessage(), Matchers.containsString("Invalid uniqueId"));
        }
    }
}
