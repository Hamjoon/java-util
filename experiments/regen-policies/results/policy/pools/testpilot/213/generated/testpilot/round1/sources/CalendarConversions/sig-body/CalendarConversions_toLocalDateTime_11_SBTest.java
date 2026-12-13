package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.CalendarConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import org.mockito.Mockito;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.ZonedDateTime;

import static org.junit.Assert.assertEquals;

public class CalendarConversions_toLocalDateTime_11_SBTest {

    @Test
    public void testToLocalDateTime() {
        // Arrange: a known ZonedDateTime instance
        ZonedDateTime zonedDateTime = ZonedDateTime.of(
                2021, 12, 31, 23, 59, 59, 0,
                ZoneId.of("America/New_York")
        );

        // A mock Converter – CalendarConversions should not need to call it for a ZonedDateTime
        Converter mockConverter = Mockito.mock(Converter.class);

        // Act: invoke the method under test
        LocalDateTime actual = CalendarConversions.toLocalDateTime(zonedDateTime, mockConverter);

        // Assert: the returned LocalDateTime matches the one derived from the original ZonedDateTime
        assertEquals(zonedDateTime.toLocalDateTime(), actual);

        // Verify that the mock Converter was never interacted with
        Mockito.verifyZeroInteractions(mockConverter);
    }
}
