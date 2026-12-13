package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.LocalDateConversions;
import org.junit.Test;
import java.time.Instant;
import java.time.ZoneId;
import java.time.ZonedDateTime;

import static org.junit.Assert.*;

public class LocalDateConversions_toInstant_1_SBTest {

    @Test
    public void testToInstant() {
        // Arrange: a known ZonedDateTime in UTC
        ZonedDateTime zdt = ZonedDateTime.of(
                2023, 5, 10,          // year, month, day
                12, 34, 56, 0,        // hour, minute, second, nano
                ZoneId.of("UTC"));    // zone

        Instant expected = zdt.toInstant();

        // Act: invoke the method under test (converter is not needed for ZonedDateTime)
        Instant actual = LocalDateConversions.toInstant(zdt, null);

        // Assert: the returned Instant must match the expected one
        assertEquals("Instant derived from ZonedDateTime should be equal to ZonedDateTime.toInstant()", 
                     expected, actual);
    }
}
