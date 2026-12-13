package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.BigIntegerConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.math.BigInteger;
import java.time.Instant;
import java.time.ZoneId;
import java.time.ZonedDateTime;

/**
 * Tests for {@link BigIntegerConversions#toZonedDateTime(Object, Converter)}.
 */
public class BigIntegerConversions_toZonedDateTime_7_SBTest {

    @Test
    public void testToZonedDateTime() {
        // Arrange ------------------------------------------------------------
        // Use a known epoch second (0) which corresponds to 1970‑01‑01T00:00:00Z
        BigInteger epochSeconds = BigInteger.valueOf(0L);

        // Mock the Converter and its Options so that a specific ZoneId is returned
        Converter converter = Mockito.mock(Converter.class);
        Options options = Mockito.mock(Options.class);
        ZoneId zoneId = ZoneId.of("America/New_York"); // UTC‑5 (standard time)

        Mockito.when(options.getZoneId()).thenReturn(zoneId);
        Mockito.when(converter.getOptions()).thenReturn(options);

        // Act ----------------------------------------------------------------
        ZonedDateTime actual = BigIntegerConversions.toZonedDateTime(epochSeconds, converter);

        // Assert -------------------------------------------------------------
        ZonedDateTime expected = ZonedDateTime.ofInstant(Instant.ofEpochSecond(0L), zoneId);
        assertEquals("The ZonedDateTime should be calculated from the Instant and the Converter's ZoneId",
                     expected, actual);
    }
}
