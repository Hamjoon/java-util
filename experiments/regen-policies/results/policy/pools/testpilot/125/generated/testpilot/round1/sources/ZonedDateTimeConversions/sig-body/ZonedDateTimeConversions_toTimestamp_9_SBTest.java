package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.ZonedDateTimeConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.sql.Timestamp;
import java.time.ZoneId;
import java.time.ZonedDateTime;

public class ZonedDateTimeConversions_toTimestamp_9_SBTest {

    @Test
    public void testToTimestamp() {
        // Arrange: create a known ZonedDateTime in UTC with nanosecond precision
        ZonedDateTime zdt = ZonedDateTime.of(
                2023,               // year
                5,                  // month
                10,                 // day
                15,                 // hour
                30,                 // minute
                45,                 // second
                123_456_789,        // nanosecond
                ZoneId.of("UTC")    // zone
        );

        // Expected Timestamp derived directly from the ZonedDateTime's instant
        Timestamp expected = Timestamp.from(zdt.toInstant());

        // Mock a Converter – the method under test does not use it, but the signature requires it
        Converter mockConverter = Mockito.mock(Converter.class);

        // Act: invoke the static conversion method
        Timestamp actual = ZonedDateTimeConversions.toTimestamp(zdt, mockConverter);

        // Assert: the returned Timestamp must be equal to the expected one
        assertEquals("Timestamp objects should be equal", expected, actual);
        // Additionally verify that the millisecond and nanosecond fields match exactly
        assertEquals("Millisecond values should match", expected.getTime(), actual.getTime());
        assertEquals("Nanosecond values should match", expected.getNanos(), actual.getNanos());
    }
}
