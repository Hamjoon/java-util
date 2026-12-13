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
        // ----- Normal positive value -----
        long uniqueId = 123_456_789L;               // arbitrary positive id
        Instant expected = Instant.ofEpochMilli(uniqueId / 100_000);
        Instant actual = UniqueIdGenerator.getInstant(uniqueId);
        assertEquals("Instant should be calculated from uniqueId / 100_000", expected, actual);

        // ----- Edge case: zero -----
        assertEquals("Zero uniqueId should map to epoch start",
                Instant.ofEpochMilli(0),
                UniqueIdGenerator.getInstant(0L));

        // ----- Negative value should throw IllegalArgumentException -----
        try {
            UniqueIdGenerator.getInstant(-1L);
            fail("Expected IllegalArgumentException for negative uniqueId");
        } catch (IllegalArgumentException e) {
            assertThat("Exception message should mention invalid uniqueId",
                    e.getMessage(), Matchers.containsString("Invalid uniqueId"));
        }
    }
}
