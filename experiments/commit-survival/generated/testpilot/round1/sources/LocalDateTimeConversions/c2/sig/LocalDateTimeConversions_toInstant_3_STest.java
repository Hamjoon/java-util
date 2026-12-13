package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.LocalDateTimeConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import java.time.Instant;

public class LocalDateTimeConversions_toInstant_3_STest {

    @Test
    public void testToInstant() {
        // Arrange: create a known Instant instance
        Instant expected = Instant.parse("2023-01-15T12:34:56.789Z");

        // Act: invoke the static conversion method with the Instant itself
        Instant actual = LocalDateTimeConversions.toInstant(expected, null);

        // Assert: the method should return the same Instant instance (value‑wise)
        assertEquals("The conversion of an Instant should return the identical Instant value",
                     expected, actual);
    }
}
