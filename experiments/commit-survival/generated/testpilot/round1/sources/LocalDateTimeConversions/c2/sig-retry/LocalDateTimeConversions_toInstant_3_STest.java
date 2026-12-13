package com.cedarsoftware.util.convert;

import org.junit.Test;
import static org.junit.Assert.*;

import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneOffset;

public class LocalDateTimeConversions_toInstant_3_STest {

    @Test
    public void testToInstant() {
        // Arrange: create a known LocalDateTime and the corresponding Instant (UTC)
        LocalDateTime source = LocalDateTime.of(2023, 1, 15, 12, 34, 56, 789_000_000);
        Instant expected = source.toInstant(ZoneOffset.UTC);

        // Act: invoke the static conversion method with the LocalDateTime instance
        Instant actual = LocalDateTimeConversions.toInstant(source, null);

        // Assert: the method should return an Instant equal to the expected value
        assertEquals("The conversion of a LocalDateTime should produce the correct Instant",
                     expected, actual);
    }
}
