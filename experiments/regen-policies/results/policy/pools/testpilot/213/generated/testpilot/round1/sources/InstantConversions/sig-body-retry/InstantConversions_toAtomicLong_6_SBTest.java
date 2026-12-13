package com.cedarsoftware.util.convert;

import org.junit.Test;
import static org.junit.Assert.*;
import java.time.Instant;
import java.util.concurrent.atomic.AtomicLong;

/**
 * Tests for {@link InstantConversions#toAtomicLong(Object, Converter)}.
 *
 * The original test passed a {@code String} which caused a {@code ClassCastException}
 * because {@code InstantConversions.toAtomicLong} expects an {@code Instant}
 * (or a {@code Number}) and does not attempt to convert a {@code String}
 * via the supplied {@code Converter}.  The fixed tests provide valid input
 * types and verify the expected behaviour.
 */
public class InstantConversions_toAtomicLong_6_SBTest {

    @Test
    public void testToAtomicLongFromInstant() {
        // Arrange – an Instant representing the epoch milliseconds we expect
        long epochMillis = 456L;
        Instant source = Instant.ofEpochMilli(epochMillis);

        // Act – invoke the method under test (the Converter argument is not used for Instant)
        AtomicLong result = InstantConversions.toAtomicLong(source, null);

        // Assert – the returned AtomicLong should contain the expected epoch milliseconds
        assertNotNull("Resulting AtomicLong must not be null", result);
        assertEquals("AtomicLong should contain the epoch milliseconds of the Instant",
                     epochMillis, result.get());
    }

    @Test
    public void testToAtomicLongFromNumber() {
        // Arrange – a Number source should be converted directly to AtomicLong
        Long source = 789L;

        // Act
        AtomicLong result = InstantConversions.toAtomicLong(source, null);

        // Assert
        assertNotNull("Resulting AtomicLong must not be null", result);
        assertEquals("AtomicLong should contain the long value of the Number source",
                     789L, result.get());
    }
}
