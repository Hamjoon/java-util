package com.cedarsoftware.util.convert;

import org.junit.Test;
import static org.junit.Assert.*;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import org.mockito.Mockito;

/**
 * Tests the {@code InstantConversions.toLocalDateTime(Object, Converter)} method.
 * The test verifies that when an {@link Instant} (derived from a known {@link ZonedDateTime})
 * is supplied the method returns the correct {@link LocalDateTime} and that the supplied
 * {@code Converter} is not consulted (the conversion is performed directly by the method).
 */
public class InstantConversions_toLocalDateTime_13_SBTest {

    @Test
    public void testToLocalDateTime() {
        // Arrange – a known ZonedDateTime, its Instant representation, and a mock Converter that should never be used.
        ZonedDateTime zoned = ZonedDateTime.of(2023, 5, 10, 15, 30, 45, 0, ZoneId.of("UTC"));
        Instant instant = zoned.toInstant();                     // the value that InstantConversions expects
        Converter mockConverter = Mockito.mock(Converter.class);

        // Act – invoke the method under test with the Instant.
        LocalDateTime result = InstantConversions.toLocalDateTime(instant, mockConverter);

        // Assert – the LocalDateTime corresponds to the original ZonedDateTime's local component in UTC.
        LocalDateTime expected = LocalDateTime.ofInstant(instant, ZoneId.of("UTC"));
        assertEquals("The LocalDateTime extracted from the Instant is incorrect.", expected, result);

        // Verify – the mock Converter was never called (conversion should be direct).
        Mockito.verifyNoInteractions(mockConverter);
    }
}
