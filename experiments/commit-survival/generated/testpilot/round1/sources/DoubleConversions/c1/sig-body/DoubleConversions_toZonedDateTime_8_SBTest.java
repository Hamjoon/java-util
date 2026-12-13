package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.DoubleConversions;
import org.junit.Test;
import java.time.Instant;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;
import static org.mockito.Mockito.when;

/**
 * Tests for {@link DoubleConversions#toZonedDateTime(Object, Converter)}.
 */
public class DoubleConversions_toZonedDateTime_8_SBTest {

    @Test
    public void testToZonedDateTime() {
        // Arrange: a known instant and a specific zone
        Instant instant = Instant.parse("2023-01-01T12:34:56Z");
        ZoneId zone = ZoneId.of("America/New_York");

        // Mock a Converter that returns an Options object whose getZoneId() returns the zone above.
        // Use deep stubs so that getOptions().getZoneId() can be stubbed directly.
        Converter converter = Mockito.mock(Converter.class, Mockito.RETURNS_DEEP_STUBS);
        when(converter.getOptions().getZoneId()).thenReturn(zone);

        // Act: convert the instant to a ZonedDateTime via DoubleConversions
        ZonedDateTime result = DoubleConversions.toZonedDateTime(instant, converter);

        // Assert: the resulting ZonedDateTime has the same instant and the expected zone
        assertNotNull("Resulting ZonedDateTime should not be null", result);
        assertThat("Instant part should match the original instant",
                result.toInstant(), is(instant));
        assertThat("Zone should be the one supplied by the converter options",
                result.getZone(), is(zone));

        // Additional sanity check: the local date‑time reflects the zone conversion correctly
        ZonedDateTime expected = instant.atZone(zone);
        assertEquals("Full ZonedDateTime should equal the expected value", expected, result);
    }
}
