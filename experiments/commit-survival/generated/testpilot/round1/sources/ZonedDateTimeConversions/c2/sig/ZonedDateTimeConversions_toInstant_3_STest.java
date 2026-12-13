package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.ZonedDateTimeConversions;
import org.junit.Test;
import static org.junit.Assert.*;

import java.time.Instant;
import java.time.ZoneId;
import java.time.ZonedDateTime;

/**
 * Tests for {@link ZonedDateTimeConversions#toInstant(Object, Converter)}.
 */
public class ZonedDateTimeConversions_toInstant_3_STest {

    @Test
    public void testToInstant() {
        // Arrange: a known ZonedDateTime in UTC
        ZonedDateTime zdt = ZonedDateTime.of(
                2021,               // year
                3,                  // month
                14,                 // day
                2,                  // hour
                30,                 // minute
                0,                  // second
                0,                  // nano-of-second
                ZoneId.of("UTC")    // zone
        );

        // Expected Instant is the same moment in time
        Instant expected = zdt.toInstant();

        // Act: convert using the static method (converter not needed for this path)
        Instant actual = ZonedDateTimeConversions.toInstant(zdt, null);

        // Assert: the conversion yields the exact same Instant
        assertEquals("The Instant produced from ZonedDateTime should match the expected value",
                     expected, actual);
    }
}
