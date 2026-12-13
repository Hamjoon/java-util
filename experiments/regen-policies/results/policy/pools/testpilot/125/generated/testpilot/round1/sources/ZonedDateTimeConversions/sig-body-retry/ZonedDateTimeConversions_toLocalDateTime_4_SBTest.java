package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.ZonedDateTimeConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import java.time.ZonedDateTime;
import java.time.LocalDateTime;
import java.time.ZoneId;
import static org.mockito.Mockito.*;
import org.mockito.Answers;

public class ZonedDateTimeConversions_toLocalDateTime_4_SBTest {

    @Test
    public void testToLocalDateTime() {
        // Arrange: source ZonedDateTime in New York time zone
        ZonedDateTime source = ZonedDateTime.of(2023, 3, 10, 15, 30, 0, 0,
                                                ZoneId.of("America/New_York"));
        // Target zone that the converter should use
        ZoneId targetZone = ZoneId.of("Europe/London");

        // Mock the Converter with deep stubs so that getOptions().getZoneId() returns the target zone
        Converter mockConverter = mock(Converter.class, Answers.RETURNS_DEEP_STUBS);
        when(mockConverter.getOptions().getZoneId()).thenReturn(targetZone);

        // Act: invoke the conversion method
        LocalDateTime result = ZonedDateTimeConversions.toLocalDateTime(source, mockConverter);

        // Expected LocalDateTime after adjusting to the target zone
        LocalDateTime expected = source.withZoneSameInstant(targetZone).toLocalDateTime();

        // Assert: the result matches the expected value
        assertEquals("The converted LocalDateTime should reflect the target zone adjustment",
                     expected, result);
    }
}
