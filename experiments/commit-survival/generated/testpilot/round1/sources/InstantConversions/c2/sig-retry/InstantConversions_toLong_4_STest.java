package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.Converter;
import java.time.Instant;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link InstantConversions#toLong(Object, Converter)}.
 *
 * The current implementation of {@code InstantConversions.toLong} casts the supplied
 * object to {@link Instant} before any delegation to a {@link Converter} occurs.
 * Therefore, passing a non‑Instant value (e.g. a {@code String}) results in a
 * {@code ClassCastException}.  The test suite reflects this behaviour:
 *
 * <ul>
 *   <li>When the argument is an {@code Instant}, the method returns the epoch‑millisecond value.</li>
 *   <li>When the argument is not an {@code Instant}, a {@code ClassCastException} is thrown
 *       and the supplied {@code Converter} is never invoked.</li>
 * </ul>
 */
public class InstantConversions_toLong_4_STest {

    /**
     * Verify that a direct {@link Instant} is converted to its epoch‑millisecond value.
     */
    @Test
    public void testToLong_WithInstant() {
        long expectedEpochMillis = 1_622_547_800_000L; // arbitrary fixed epoch millis
        Instant instant = Instant.ofEpochMilli(expectedEpochMillis);

        long actual = InstantConversions.toLong(instant, null);

        assertEquals("Instant should be converted to its epoch milli value",
                     expectedEpochMillis, actual);
    }

    /**
     * Verify that passing a non‑Instant (e.g. {@code String}) results in a
     * {@code ClassCastException} and that the supplied {@link Converter} is not used.
     */
    @Test(expected = ClassCastException.class)
    public void testToLong_WithString_ThrowsClassCastException() {
        // Arrange
        Converter mockConverter = Mockito.mock(Converter.class);
        String numericString = "123456789";

        // Act – this call is expected to throw ClassCastException before the mock is consulted.
        InstantConversions.toLong(numericString, mockConverter);
    }

    /**
     * Ensure that the mock {@link Converter} is never invoked when a {@code ClassCastException}
     * occurs.  This test runs after the exception‑expecting test to guarantee the mock was not
     * called during the failure path.
     */
    @Test
    public void testConverterNotInvokedOnInvalidInput() {
        // Arrange
        Converter mockConverter = Mockito.mock(Converter.class);
        String numericString = "123456789";

        try {
            InstantConversions.toLong(numericString, mockConverter);
            fail("Expected ClassCastException to be thrown");
        } catch (ClassCastException ignored) {
            // expected
        }

        // Verify that the mock was never called.
        Mockito.verifyZeroInteractions(mockConverter);
    }
}
