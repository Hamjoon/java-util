package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.OffsetDateTimeConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import java.time.OffsetDateTime;
import java.time.ZoneId;
import java.time.Year;
import org.mockito.Mockito;

/**
 * Tests for {@link OffsetDateTimeConversions#toYear(Object, Converter)}.
 */
public class OffsetDateTimeConversions_toYear_16_SBTest {

    @Test
    public void testToYear() {
        // Arrange: an OffsetDateTime and a Converter whose options return a specific ZoneId
        ZoneId zone = ZoneId.of("America/New_York");
        OffsetDateTime offsetDateTime = OffsetDateTime.parse("2023-05-15T12:34:56+02:00");

        // Use a deep‑stubbed mock so we can stub getOptions().getZoneId() without a concrete Options class
        Converter converter = Mockito.mock(Converter.class, Mockito.RETURNS_DEEP_STUBS);
        Mockito.when(converter.getOptions().getZoneId()).thenReturn(zone);

        // Act: invoke the conversion method
        Year actual = OffsetDateTimeConversions.toYear(offsetDateTime, converter);

        // Expected Year derived by the same logic the method uses
        Year expected = Year.from(offsetDateTime.atZoneSameInstant(zone).toLocalDate());

        // Assert: the conversion yields the correct Year
        assertEquals("The Year produced by toYear should match the expected value", expected, actual);
    }
}
