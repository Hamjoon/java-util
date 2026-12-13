package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.OffsetDateTimeConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.time.OffsetDateTime;
import java.time.OffsetTime;
import java.time.ZoneOffset;

public class OffsetDateTimeConversions_toOffsetTime_15_SBTest {

    @Test
    public void testToOffsetTime() {
        // Arrange: create a known OffsetDateTime instance
        OffsetDateTime source = OffsetDateTime.of(
                2023, 5, 10,               // year, month, day
                15, 30, 45, 123_456_789,   // hour, minute, second, nano
                ZoneOffset.ofHoursMinutes(2, 30) // +02:30 offset
        );

        // Mock the Converter – the method under test should not use it
        Converter mockConverter = Mockito.mock(Converter.class);

        // Act: invoke the static conversion method
        OffsetTime result = OffsetDateTimeConversions.toOffsetTime(source, mockConverter);

        // Assert: the result must equal the OffsetTime derived from the source
        OffsetTime expected = source.toOffsetTime();
        assertEquals("Converted OffsetTime does not match expected value", expected, result);

        // Verify that the converter was never interacted with
        Mockito.verifyZeroInteractions(mockConverter);
    }
}
