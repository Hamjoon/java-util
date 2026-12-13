package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.ZonedDateTimeConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.time.ZonedDateTime;
import java.time.LocalDateTime;
import java.time.ZoneId;

/**
 * Tests for {@link ZonedDateTimeConversions#toLocalDateTime(Object, Converter)}.
 */
public class ZonedDateTimeConversions_toLocalDateTime_4_SBTest {

    @Test
    public void testToLocalDateTime() {
        // ----- Arrange -------------------------------------------------------
        ZoneId sourceZone = ZoneId.of("UTC");
        ZoneId targetZone = ZoneId.of("America/New_York");

        // a known instant in UTC
        ZonedDateTime sourceZdt = ZonedDateTime.of(2023, 5, 10, 15, 30, 0, 0, sourceZone);

        // mock the Converter hierarchy so that getOptions().getZoneId() returns targetZone
        // and so that a conversion request for ZonedDateTime returns the sourceZdt we created.
        Converter converter = Mockito.mock(Converter.class);
        ConverterOptions options = Mockito.mock(ConverterOptions.class);
        Mockito.when(converter.getOptions()).thenReturn(options);
        Mockito.when(options.getZoneId()).thenReturn(targetZone);
        // the conversion method used inside ZonedDateTimeConversions (convert(Object, Class))
        Mockito.when(converter.convert(Mockito.any(), Mockito.eq(ZonedDateTime.class)))
               .thenReturn(sourceZdt);

        // ----- Act -----------------------------------------------------------
        LocalDateTime actual = ZonedDateTimeConversions.toLocalDateTime(sourceZdt, converter);

        // ----- Assert --------------------------------------------------------
        // Expected LocalDateTime after the zone‑adjustment
        LocalDateTime expected = sourceZdt.withZoneSameInstant(targetZone).toLocalDateTime();
        assertEquals("The converted LocalDateTime should reflect the target zone adjustment",
                     expected, actual);

        // Verify that a null source yields null (the method guards against NPE)
        assertNull("Null input should produce null output",
                   ZonedDateTimeConversions.toLocalDateTime(null, converter));
    }
}
