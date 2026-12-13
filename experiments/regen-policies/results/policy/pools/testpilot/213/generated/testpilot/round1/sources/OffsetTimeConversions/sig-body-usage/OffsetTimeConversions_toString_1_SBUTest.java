package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.OffsetTimeConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import java.time.OffsetTime;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import org.mockito.Mockito;

public class OffsetTimeConversions_toString_1_SBUTest {

    @Test
    public void testToString() {
        // Arrange: create a specific OffsetTime instance
        OffsetTime offsetTime = OffsetTime.of(13, 45, 30, 123_456_789, ZoneOffset.ofHoursMinutes(2, 30));
        // Expected string according to ISO_OFFSET_TIME format
        String expected = offsetTime.format(DateTimeFormatter.ISO_OFFSET_TIME);

        // Create a mock Converter (not used by the method but required by signature)
        Converter mockConverter = Mockito.mock(Converter.class);

        // Act: invoke the static toString method
        String actual = OffsetTimeConversions.toString(offsetTime, mockConverter);

        // Assert: the returned string matches the expected ISO format
        assertEquals("The formatted OffsetTime string should match ISO_OFFSET_TIME", expected, actual);
    }
}
