package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.InstantConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import java.time.LocalDateTime;
import java.time.ZonedDateTime;
import java.time.ZoneId;
import org.mockito.Mockito;

/**
 * Tests the {@code InstantConversions.toLocalDateTime(Object, Converter)} method.
 * The test verifies that when a {@link ZonedDateTime} is supplied the method
 * returns the correct {@link LocalDateTime} and that the supplied {@code Converter}
 * is not consulted (the conversion is performed directly by {@code toZonedDateTime}).
 */
public class InstantConversions_toLocalDateTime_13_SBTest {

    @Test
    public void testToLocalDateTime() {
        // Arrange – a known ZonedDateTime and a mock Converter that should never be used.
        ZonedDateTime zoned = ZonedDateTime.of(2023, 5, 10, 15, 30, 45, 0, ZoneId.of("UTC"));
        Converter mockConverter = Mockito.mock(Converter.class);

        // Act – invoke the method under test.
        LocalDateTime result = InstantConversions.toLocalDateTime(zoned, mockConverter);

        // Assert – the LocalDateTime part matches the ZonedDateTime's local component.
        LocalDateTime expected = LocalDateTime.of(2023, 5, 10, 15, 30, 45, 0);
        assertEquals("The LocalDateTime extracted from the ZonedDateTime is incorrect.", expected, result);

        // Verify – the mock Converter was never called (conversion should be direct).
        Mockito.verifyNoInteractions(mockConverter);
    }
}
