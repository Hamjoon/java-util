package com.cedarsoftware.util;

import com.cedarsoftware.util.UniqueIdGenerator;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.time.Instant;

public class UniqueIdGenerator_getInstant19_6_SBUTest {

    @Test
    public void testGetInstant19() {
        // Positive ID – should return the correct Instant
        long timestampMs = 1622547801234L;               // example epoch‑millis
        long id = timestampMs * 1_000_000L;              // sequence & server bits set to 0
        Instant expected = Instant.ofEpochMilli(timestampMs);
        Instant actual = UniqueIdGenerator.getInstant19(id);
        assertEquals("Instant derived from positive uniqueId19 is incorrect", expected, actual);

        // Negative ID – should throw IllegalArgumentException
        try {
            UniqueIdGenerator.getInstant19(-1L);
            fail("Expected IllegalArgumentException for negative uniqueId19");
        } catch (IllegalArgumentException e) {
            assertThat(e.getMessage(), Matchers.containsString("Invalid uniqueId19"));
        }
    }
}
