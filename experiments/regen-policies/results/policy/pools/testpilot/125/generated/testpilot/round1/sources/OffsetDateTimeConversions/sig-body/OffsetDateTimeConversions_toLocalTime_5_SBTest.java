package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.OffsetDateTimeConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import org.mockito.Mockito;

import java.time.LocalTime;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;

import static org.junit.Assert.assertEquals;

/**
 * Tests for {@link OffsetDateTimeConversions#toLocalTime(Object, Converter)}.
 */
public class OffsetDateTimeConversions_toLocalTime_5_SBTest {

    @Test
    public void testToLocalTime() {
        // Arrange: an OffsetDateTime with a known time component
        OffsetDateTime offsetDateTime = OffsetDateTime.of(
                2023, 5, 10,               // date
                15, 30, 45, 123_000_000,   // time (15:30:45.123)
                ZoneOffset.ofHours(2)      // offset +02:00
        );

        // A mock Converter – the conversion path for an OffsetDateTime should not need it
        Converter mockConverter = Mockito.mock(Converter.class);

        // Act: invoke the method under test
        LocalTime actual = OffsetDateTimeConversions.toLocalTime(offsetDateTime, mockConverter);

        // Assert: the returned LocalTime matches the time part of the OffsetDateTime
        LocalTime expected = LocalTime.of(15, 30, 45, 123_000_000);
        assertEquals("The LocalTime extracted from the OffsetDateTime is incorrect.", expected, actual);

        // Verify that the mock Converter was never interacted with
        Mockito.verifyZeroInteractions(mockConverter);
    }
}
