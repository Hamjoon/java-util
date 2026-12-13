package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.OffsetTimeConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.time.OffsetTime;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;

public class OffsetTimeConversions_toString_1_SBTest {

    @Test
    public void testToString() {
        // Arrange: create a specific OffsetTime instance
        OffsetTime offsetTime = OffsetTime.of(13, 45, 30, 123_456_789,
                ZoneOffset.ofHoursMinutes(2, 30));

        // Create a mock Converter – the method under test should not use it
        Converter mockConverter = Mockito.mock(Converter.class);

        // Act: invoke the static toString method
        String result = OffsetTimeConversions.toString(offsetTime, mockConverter);

        // Assert: the result matches the ISO_OFFSET_TIME format
        String expected = offsetTime.format(DateTimeFormatter.ISO_OFFSET_TIME);
        assertEquals("Formatted string does not match ISO_OFFSET_TIME", expected, result);

        // Verify that the converter was never interacted with
        Mockito.verifyZeroInteractions(mockConverter);
    }
}
