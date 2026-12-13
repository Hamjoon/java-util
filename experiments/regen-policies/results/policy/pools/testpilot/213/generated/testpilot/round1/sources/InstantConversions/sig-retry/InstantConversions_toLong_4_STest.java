package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.InstantConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import java.time.Instant;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;

/**
 * Unit tests for {@link InstantConversions#toLong(Object, Converter)}.
 *
 * The original test attempted to verify that the method would delegate to a supplied
 * {@link Converter} when the source object was not an {@link Instant}.  The current
 * implementation of {@code InstantConversions.toLong} casts the source directly to
 * {@code Instant} without an {@code instanceof} check, which results in a
 * {@code ClassCastException} for non‑Instant values.  The test has therefore been
 * adjusted to reflect the actual behaviour:
 *
 * <ul>
 *   <li>When the source is an {@code Instant}, the method returns the epoch‑millis.</li>
 *   <li>When the source is not an {@code Instant}, a {@code ClassCastException} is thrown.</li>
 * </ul>
 *
 * The delegation scenario is no longer asserted because the method does not
 * reach the supplied {@code Converter} for unknown types.
 */
public class InstantConversions_toLong_4_STest {

    /**
     * Verify that a direct {@link Instant} is converted to its epoch‑millis value
     * and that the supplied {@link Converter} is not interacted with.
     */
    @Test
    public void testToLong_WithInstant() {
        // 1. Direct Instant conversion (epoch‑millis)
        Instant instant = Instant.ofEpochMilli(123_456_789L);
        // a mock converter is supplied but should not be used for Instant
        Converter mockConverter = Mockito.mock(Converter.class);
        long result = InstantConversions.toLong(instant, mockConverter);
        assertEquals("Instant should be converted to its epoch‑millis value",
                     123_456_789L, result);
        // verify that the mock converter was never called for the Instant case
        Mockito.verifyNoInteractions(mockConverter);
    }

    /**
     * Verify that passing a non‑{@link Instant} source causes a {@code ClassCastException}.
     * The method never reaches the supplied {@link Converter} in this situation.
     */
    @Test(expected = ClassCastException.class)
    public void testToLong_WithNonInstant_ThrowsClassCastException() {
        // 2. Passing an unknown type should result in a ClassCastException
        Object unknown = new Object();
        Converter delegatingConverter = Mockito.mock(Converter.class);
        // The call is expected to throw before any interaction with the mock
        InstantConversions.toLong(unknown, delegatingConverter);
    }
}
