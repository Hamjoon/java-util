package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.DateConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.time.Instant;
import java.util.Date;

/**
 * Tests for {@link DateConversions#toInstant(Object, Converter)}.
 *
 * The current implementation of {@code DateConversions.toInstant(Object, Converter)} casts the
 * supplied value to {@link java.util.Date} without checking its type.  Therefore, passing a
 * non‑{@code Date} (e.g. a {@code String}) results in a {@link ClassCastException}.  The test
 * suite reflects this behaviour: the first test verifies the successful conversion of a
 * {@code Date}, while the second test asserts that a {@code ClassCastException} is thrown
 * for unsupported types.
 */
public class DateConversions_toInstant_9_STest {

    /**
     * Verify that a {@link java.util.Date} is converted to an {@link java.time.Instant}
     * directly, without delegating to the supplied {@link Converter}.
     */
    @Test
    public void testToInstant_WithDate() {
        // Arrange
        Converter mockConverter = Mockito.mock(Converter.class);
        Date now = new Date();                     // current moment
        Instant expected = now.toInstant();        // what we expect

        // Act
        Instant result = DateConversions.toInstant(now, mockConverter);

        // Assert
        assertEquals("Instant derived from java.util.Date must match Date.toInstant()",
                     expected, result);
        // The converter must not be used for a java.util.Date
        Mockito.verifyNoInteractions(mockConverter);
    }

    /**
     * Verify that passing a value that is not a {@code Date} (e.g. a {@code String})
     * results in a {@link ClassCastException}.  This matches the current behaviour of
     * {@code DateConversions.toInstant}.
     */
    @Test(expected = ClassCastException.class)
    public void testToInstant_WithUnsupportedType() {
        // Arrange
        Converter mockConverter = Mockito.mock(Converter.class);
        String isoString = "2023-01-01T12:34:56Z";

        // Act – this call is expected to throw ClassCastException
        DateConversions.toInstant(isoString, mockConverter);

        // No further assertions are required; the expected exception rule handles verification.
    }
}
