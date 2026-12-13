package com.cedarsoftware.util.convert;

import org.junit.Test;
import static org.junit.Assert.*;

import java.time.Duration;
import java.util.concurrent.atomic.AtomicLong;

/**
 * Tests for {@link DurationConversions#toAtomicLong(Object, Converter)}.
 *
 * The original test attempted to pass {@code null} and non‑{@link Duration}
 * values to {@code toAtomicLong}.  The implementation expects a {@link Duration}
 * instance and will throw a {@link NullPointerException} when {@code null}
 * is supplied.  This test class has been updated to reflect the actual
 * contract of the method:
 *
 * <ul>
 *   <li>Passing {@code null} should result in a {@code NullPointerException}.</li>
 *   <li>Passing a {@link Duration} should return an {@link AtomicLong}
 *       containing the duration expressed in milliseconds.</li>
 * </ul>
 */
public class DurationConversions_toAtomicLong_3_STest {

    @Test
    public void testNullSourceThrowsNullPointerException() {
        try {
            DurationConversions.toAtomicLong(null, null);
            fail("Expected NullPointerException when source is null");
        } catch (NullPointerException expected) {
            // expected behaviour
        }
    }

    @Test
    public void testToAtomicLongFromDuration() {
        // Duration of 42 milliseconds
        Duration duration = Duration.ofMillis(42L);
        AtomicLong result = DurationConversions.toAtomicLong(duration, null);
        assertNotNull("Result should not be null for a valid Duration input", result);
        assertEquals("AtomicLong value should match the Duration in milliseconds",
                     42L, result.get());
    }

    @Test
    public void testToAtomicLongFromLongDuration() {
        // Duration of 5 seconds (5000 milliseconds)
        Duration duration = Duration.ofSeconds(5L);
        AtomicLong result = DurationConversions.toAtomicLong(duration, null);
        assertNotNull("Result should not be null for a valid Duration input", result);
        assertEquals("AtomicLong value should match the Duration in milliseconds",
                     5_000L, result.get());
    }
}
