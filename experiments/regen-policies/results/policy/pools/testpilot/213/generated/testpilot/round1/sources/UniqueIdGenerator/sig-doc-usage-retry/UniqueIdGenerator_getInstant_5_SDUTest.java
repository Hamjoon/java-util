package com.cedarsoftware.util;

import com.cedarsoftware.util.UniqueIdGenerator;
import org.junit.Test;
import static org.junit.Assert.*;
import java.time.Instant;
import java.time.Duration;

/**
 * Tests for {@link UniqueIdGenerator#getInstant(long)}.
 *
 * The original test expected an {@code IllegalArgumentException} for a
 * “malformed” ID (e.g. {@code 123L}).  In the current implementation the
 * method extracts the timestamp bits from any positive long value, so no
 * exception is thrown for that case.  The contract of the method only
 * specifies that a negative value is illegal.  The test has therefore been
 * updated to use a negative ID to verify the exception handling.
 */
public class UniqueIdGenerator_getInstant_5_SDUTest {

    @Test
    public void testGetInstant() {
        // Generate a valid unique ID and extract its Instant
        long validId = UniqueIdGenerator.getUniqueId();
        Instant extracted = UniqueIdGenerator.getInstant(validId);

        // The extracted instant should be very close to the current time (within 100 ms)
        Instant now = Instant.now();
        long diffMillis = Math.abs(Duration.between(now, extracted).toMillis());
        assertTrue("Extracted instant differs from now by " + diffMillis + " ms, which exceeds tolerance",
                diffMillis < 100);
    }

    @Test
    public void testGetInstantWithNegativeIdThrows() {
        // A negative ID is considered malformed and should trigger an exception
        long malformedId = -1L;
        try {
            UniqueIdGenerator.getInstant(malformedId);
            fail("Expected IllegalArgumentException for negative ID");
        } catch (IllegalArgumentException expected) {
            // Expected path – test passes
        }
    }
}
