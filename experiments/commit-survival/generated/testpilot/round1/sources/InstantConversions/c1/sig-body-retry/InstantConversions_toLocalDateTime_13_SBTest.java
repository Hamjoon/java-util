package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.InstantConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import org.mockito.Mockito;

import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.ZonedDateTime;

import static org.junit.Assert.assertEquals;

public class InstantConversions_toLocalDateTime_13_SBTest {

    @Test
    public void testToLocalDateTime() {
        // Arrange – create a mock Converter that will return a known ZonedDateTime
        Converter converter = Mockito.mock(Converter.class);
        ZonedDateTime expectedZdt = ZonedDateTime.of(
                2023, 5, 10,               // year, month, day
                15, 30, 45, 0,             // hour, minute, second, nano
                ZoneId.of("UTC"));         // zone

        // The source value must be an Instant because InstantConversions expects it.
        Instant sourceInstant = Instant.now();

        // Mock the conversion from Instant to ZonedDateTime
        Mockito.when(converter.convert(sourceInstant, ZonedDateTime.class))
               .thenReturn(expectedZdt);

        // Act – invoke the method under test
        LocalDateTime result = InstantConversions.toLocalDateTime(sourceInstant, converter);

        // Assert – the result should be the LocalDateTime part of the ZonedDateTime we supplied
        assertEquals(expectedZdt.toLocalDateTime(), result);

        // Verify that the converter was called exactly once with the expected arguments
        Mockito.verify(converter).convert(sourceInstant, ZonedDateTime.class);
    }
}
