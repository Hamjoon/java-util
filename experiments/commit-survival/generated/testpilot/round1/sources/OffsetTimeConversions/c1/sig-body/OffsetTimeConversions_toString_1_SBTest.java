package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.OffsetTimeConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import java.time.OffsetTime;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import org.mockito.Mockito;

public class OffsetTimeConversions_toString_1_SBTest {

    @Test
    public void testToString() {
        // Arrange: create an OffsetTime instance with a non‑zero nanosecond part and a non‑UTC offset
        OffsetTime offsetTime = OffsetTime.of(13, 45, 30, 123_456_789,
                ZoneOffset.ofHoursMinutes(2, 30));

        // Expected string using the same formatter the production code uses
        String expected = offsetTime.format(DateTimeFormatter.ISO_OFFSET_TIME);

        // A mock Converter is supplied even though the method does not use it
        Converter mockConverter = Mockito.mock(Converter.class);

        // Act: invoke the static conversion method
        String actual = OffsetTimeConversions.toString(offsetTime, mockConverter);

        // Assert: the returned string matches the ISO‑8601 offset‑time representation
        assertEquals("The OffsetTime should be formatted according to ISO_OFFSET_TIME",
                expected, actual);
    }
}
