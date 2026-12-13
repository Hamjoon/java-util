package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.LocalDateConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import java.time.Instant;
import java.time.ZoneId;
import java.time.ZonedDateTime;

/**
 * Tests for {@link LocalDateConversions#toInstant(Object, Converter)}.
 */
public class LocalDateConversions_toInstant_1_SBTest {

    @Test
    public void testToInstant() {
        // Arrange: a known ZonedDateTime in UTC
        ZonedDateTime zdt = ZonedDateTime.of(
                2021,               // year
                1,                  // month
                2,                  // day
                3,                  // hour
                4,                  // minute
                5,                  // second
                0,                  // nano-of-second
                ZoneId.of("UTC")    // zone
        );
        Instant expected = zdt.toInstant();

        // Act: convert the ZonedDateTime to an Instant using the method under test.
        // The converter argument is not needed for a ZonedDateTime input, so we pass null.
        Instant actual = LocalDateConversions.toInstant(zdt, null);

        // Assert: the returned Instant matches the expected value.
        assertEquals("The Instant produced by toInstant should match the ZonedDateTime's instant",
                     expected, actual);
    }
}
