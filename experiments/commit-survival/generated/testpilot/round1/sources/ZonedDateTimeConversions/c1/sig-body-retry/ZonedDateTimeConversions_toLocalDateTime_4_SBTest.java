package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.ZonedDateTimeConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import org.mockito.Mockito;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.ZonedDateTime;

import static org.junit.Assert.assertEquals;

/**
 * Fixed test for {@link ZonedDateTimeConversions#toLocalDateTime(ZonedDateTime, Converter)}.
 *
 * The original test failed because it tried to import and mock a non‑existent {@code Options}
 * class.  The conversion method only needs the {@code ZoneId} that the {@code Converter}
 * supplies via {@code converter.getOptions().getZoneId()}.  By using a deep‑stubbed mock
 * for {@code Converter}, we can stub the {@code getZoneId()} call directly without any
 * reference to an {@code Options} type.
 */
public class ZonedDateTimeConversions_toLocalDateTime_4_SBTest {

    @Test
    public void testToLocalDateTime() {
        // Arrange: a ZonedDateTime in UTC
        ZonedDateTime source = ZonedDateTime.of(2023, 1, 1, 12, 0, 0, 0, ZoneId.of("UTC"));
        // Target zone for conversion
        ZoneId targetZone = ZoneId.of("America/New_York");

        // Mock the Converter and stub the deep‑call chain to return the target ZoneId
        Converter converter = Mockito.mock(Converter.class, Mockito.RETURNS_DEEP_STUBS);
        Mockito.when(converter.getOptions().getZoneId()).thenReturn(targetZone);

        // Act: invoke the conversion method
        LocalDateTime result = ZonedDateTimeConversions.toLocalDateTime(source, converter);

        // Assert: the instant should be the same, but expressed in the target zone's local date‑time
        LocalDateTime expected = LocalDateTime.of(2023, 1, 1, 7, 0); // 12:00 UTC -> 07:00 EST
        assertEquals(expected, result);
    }
}
