package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.ZonedDateTimeConversions;
import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.Options;
import org.junit.Test;
import static org.junit.Assert.*;
import java.time.ZonedDateTime;
import java.time.LocalDateTime;
import java.time.ZoneId;
import static org.mockito.Mockito.*;

public class ZonedDateTimeConversions_toLocalDateTime_4_SBTest {

    @Test
    public void testToLocalDateTime() {
        // Arrange: source ZonedDateTime in New York time zone
        ZonedDateTime source = ZonedDateTime.of(2023, 3, 10, 15, 30, 0, 0, ZoneId.of("America/New_York"));
        // Target zone that the converter should use
        ZoneId targetZone = ZoneId.of("Europe/London");

        // Mock the Options object to return the target ZoneId
        Options mockOptions = mock(Options.class);
        when(mockOptions.getZoneId()).thenReturn(targetZone);

        // Mock the Converter to return the mocked Options
        Converter mockConverter = mock(Converter.class);
        when(mockConverter.getOptions()).thenReturn(mockOptions);

        // Act: invoke the conversion method
        LocalDateTime result = ZonedDateTimeConversions.toLocalDateTime(source, mockConverter);

        // Expected LocalDateTime after adjusting to the target zone
        LocalDateTime expected = source.withZoneSameInstant(targetZone).toLocalDateTime();

        // Assert: the result matches the expected value
        assertEquals("The converted LocalDateTime should reflect the target zone adjustment",
                     expected, result);
    }
}
