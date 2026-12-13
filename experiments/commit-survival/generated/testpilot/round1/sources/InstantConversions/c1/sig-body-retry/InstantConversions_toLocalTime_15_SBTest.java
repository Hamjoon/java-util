package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.InstantConversions;
import org.junit.Test;
import java.time.Instant;
import java.time.LocalTime;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link InstantConversions#toLocalTime(Object, Converter)}.
 */
public class InstantConversions_toLocalTime_15_SBTest {

    @Test
    public void testToLocalTime() {
        // Arrange – create a mock Converter that will return a known ZonedDateTime
        Converter mockConverter = Mockito.mock(Converter.class);
        ZonedDateTime expectedZdt = ZonedDateTime.of(
                2023, 5, 10,               // year, month, day
                8, 15, 30, 0,              // hour, minute, second, nano
                ZoneId.of("UTC")           // zone
        );

        // The source must be an Instant because the current implementation casts the source to Instant.
        Instant sourceInstant = Instant.parse("2023-05-10T08:15:30Z");

        // Stub the converter to return the expected ZonedDateTime when asked to convert the Instant.
        Mockito.when(mockConverter.convert(Mockito.eq(sourceInstant), Mockito.eq(ZonedDateTime.class)))
               .thenReturn(expectedZdt);

        // Act – invoke the method under test
        LocalTime actual = InstantConversions.toLocalTime(sourceInstant, mockConverter);

        // Assert – the returned LocalTime must match the time component of the stubbed ZonedDateTime
        assertEquals(expectedZdt.toLocalTime(), actual);

        // Additional assertion: a null source should result in null (no conversion attempted)
        assertNull(InstantConversions.toLocalTime(null, mockConverter));
    }
}
