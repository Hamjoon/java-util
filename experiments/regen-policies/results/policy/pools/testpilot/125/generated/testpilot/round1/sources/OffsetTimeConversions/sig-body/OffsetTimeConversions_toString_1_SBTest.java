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

        // Expected string using the same formatter the method uses
        String expected = offsetTime.format(DateTimeFormatter.ISO_OFFSET_TIME);

        // Create a mock Converter (the method does not use it, but the signature requires it)
        Converter mockConverter = Mockito.mock(Converter.class);

        // Act: invoke the method under test
        String actual = OffsetTimeConversions.toString(offsetTime, mockConverter);

        // Assert: the formatted string matches the expected ISO‑OFFSET‑TIME representation
        assertEquals("The formatted OffsetTime string should match ISO_OFFSET_TIME format", expected, actual);

        // Verify that the converter was not interacted with (method should ignore it)
        Mockito.verifyZeroInteractions(mockConverter);
    }
}
