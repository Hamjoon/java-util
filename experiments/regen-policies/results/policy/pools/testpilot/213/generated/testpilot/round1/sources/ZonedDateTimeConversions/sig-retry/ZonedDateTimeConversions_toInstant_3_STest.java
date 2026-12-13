package com.cedarsoftware.util.convert;

import org.junit.Test;
import static org.junit.Assert.*;

import java.time.Instant;
import java.time.ZoneId;
import java.time.ZonedDateTime;

/**
 * Tests for {@link ZonedDateTimeConversions#toInstant(Object, Converter)}.
 *
 * The current implementation of {@code ZonedDateTimeConversions.toInstant(Object, Converter)}
 * only supports {@link ZonedDateTime} inputs.  Passing any other type results in a
 * {@code ClassCastException}.  This test therefore verifies the supported path and the
 * handling of a {@code null} value.
 */
public class ZonedDateTimeConversions_toInstant_3_STest {

    @Test
    public void testToInstantWithZonedDateTime() {
        // Arrange: a known ZonedDateTime in UTC
        ZonedDateTime zdt = ZonedDateTime.of(2020, 5, 4, 12, 30, 15, 0, ZoneId.of("UTC"));
        Instant expected = zdt.toInstant();

        // Act: convert using the method under test
        Instant result = ZonedDateTimeConversions.toInstant(zdt, (Converter) null);

        // Assert: the Instant matches the expected value
        assertEquals("ZonedDateTime should be converted to its Instant representation",
                     expected, result);
    }

    @Test
    public void testToInstantWithNull() {
        // Act: convert a null reference
        Instant result = ZonedDateTimeConversions.toInstant(null, (Converter) null);

        // Assert: the method should return null for a null input
        assertNull("Converting null should return null", result);
    }
}
