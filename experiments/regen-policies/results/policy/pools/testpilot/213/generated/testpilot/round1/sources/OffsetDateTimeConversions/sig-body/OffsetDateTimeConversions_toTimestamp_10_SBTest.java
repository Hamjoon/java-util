package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.OffsetDateTimeConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import org.mockito.Mockito;

import java.sql.Timestamp;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;

import static org.junit.Assert.assertEquals;

public class OffsetDateTimeConversions_toTimestamp_10_SBTest {

    @Test
    public void testToTimestamp() {
        // Arrange: create a known OffsetDateTime instance
        OffsetDateTime odt = OffsetDateTime.of(
                2023,               // year
                1,                  // month
                1,                  // day
                12,                 // hour
                34,                 // minute
                56,                 // second
                789_000_000,        // nanosecond (0.789 seconds)
                ZoneOffset.ofHours(2) // +02:00 offset
        );

        // Mock a Converter – the method under test does not use it, but the signature requires it
        Converter mockConverter = Mockito.mock(Converter.class);

        // Act: invoke the static conversion method
        Timestamp actual = OffsetDateTimeConversions.toTimestamp(odt, mockConverter);

        // Assert: the result must equal Timestamp.from(odt.toInstant())
        Timestamp expected = Timestamp.from(odt.toInstant());
        assertEquals("Timestamp conversion should match the instant of the OffsetDateTime", expected, actual);

        // Verify that the mock Converter was not interacted with (ensuring the method truly ignores it)
        Mockito.verifyZeroInteractions(mockConverter);
    }
}
