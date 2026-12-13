package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.LocalDateTimeConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.ZonedDateTime;

/**
 * Tests for {@link LocalDateTimeConversions#toZonedDateTime(Object, Converter)}.
 */
public class LocalDateTimeConversions_toZonedDateTime_1_SBTest {

    @Test
    public void testToZonedDateTime() {
        // Arrange: a known LocalDateTime and a mock Converter that supplies a specific ZoneId
        LocalDateTime ldt = LocalDateTime.of(2023, 5, 10, 15, 30, 45);
        ZoneId zoneId = ZoneId.of("Europe/Paris");

        // Mock the Converter and its Options
        Converter converter = Mockito.mock(Converter.class);
        ConverterOptions options = Mockito.mock(ConverterOptions.class);
        Mockito.when(converter.getOptions()).thenReturn(options);
        Mockito.when(options.getZoneId()).thenReturn(zoneId);

        // Act: invoke the conversion method
        ZonedDateTime result = LocalDateTimeConversions.toZonedDateTime(ldt, converter);

        // Assert: the result must be a ZonedDateTime with the same LocalDateTime and the mocked ZoneId
        ZonedDateTime expected = ZonedDateTime.of(ldt, zoneId);
        assertEquals("The ZonedDateTime should be created with the supplied ZoneId", expected, result);

        // Verify interactions
        Mockito.verify(converter).getOptions();
        Mockito.verify(options).getZoneId();
    }
}
