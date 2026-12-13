package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.LocalDateTimeConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.time.Instant;
import java.time.ZoneId;
import java.time.ZonedDateTime;

/**
 * Tests for {@link LocalDateTimeConversions#toInstant(Object, Converter)}.
 */
public class LocalDateTimeConversions_toInstant_3_SBTest {

    @Test
    public void testToInstant() {
        // Arrange – a known ZonedDateTime (UTC) and a mock Converter (not used for this path)
        ZonedDateTime zdt = ZonedDateTime.of(2023, 5, 10, 12, 30, 45, 0, ZoneId.of("UTC"));
        Object from = zdt;
        Converter converter = Mockito.mock(Converter.class);

        // Act – convert to Instant via the method under test
        Instant instant = LocalDateTimeConversions.toInstant(from, converter);

        // Assert – the Instant should be exactly the one represented by the ZonedDateTime
        assertEquals("Instant derived from ZonedDateTime does not match expected value",
                     zdt.toInstant(), instant);

        // Additional sanity checks: the same Instant should be equal to itself and have the expected epoch second
        assertEquals(zdt.toInstant().getEpochSecond(), instant.getEpochSecond());
        assertEquals(zdt.toInstant().getNano(), instant.getNano());
    }
}
