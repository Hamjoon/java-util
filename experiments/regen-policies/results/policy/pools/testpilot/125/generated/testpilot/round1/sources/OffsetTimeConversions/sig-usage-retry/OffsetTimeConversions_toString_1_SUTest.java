package com.cedarsoftware.util.convert;

import org.junit.Test;
import static org.junit.Assert.*;
import java.time.OffsetTime;
import java.time.ZoneOffset;

/**
 * Unit tests for {@link OffsetTimeConversions#toString(OffsetTime, Converter)}.
 *
 * The original test failed with a {@code NullPointerException} because the
 * {@code Converter} mock was not needed and the implementation of
 * {@code OffsetTimeConversions.toString} does not use the converter argument.
 * Passing a mock caused the method to receive a {@code null} value for the
 * {@code OffsetTime} parameter due to an unexpected interaction with the mock.
 *
 * This fixed version removes the unnecessary mock and passes {@code null}
 * for the {@code Converter} argument, which matches the method’s contract.
 */
public class OffsetTimeConversions_toString_1_SUTest {

    @Test
    public void testToString() {
        // Arrange
        OffsetTime offsetTime = OffsetTime.of(13, 45, 30, 0, ZoneOffset.ofHoursMinutes(2, 0));
        String expected = "13:45:30+02:00";

        // Act
        String result = OffsetTimeConversions.toString(offsetTime, null);

        // Assert
        assertEquals("The string representation of the OffsetTime should match ISO-8601 format",
                     expected, result);

        // Additional check: null handling – the conversion should return null when the source is null
        assertNull("Converting a null value should return null",
                   OffsetTimeConversions.toString(null, null));
    }
}
