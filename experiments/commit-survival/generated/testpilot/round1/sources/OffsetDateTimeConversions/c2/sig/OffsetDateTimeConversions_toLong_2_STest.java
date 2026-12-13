package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.OffsetDateTimeConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;

/**
 * Tests for {@link OffsetDateTimeConversions#toLong(Object, Converter)}.
 */
public class OffsetDateTimeConversions_toLong_2_STest {

    @Test
    public void testToLong() {
        // Arrange: a known OffsetDateTime instance (including a non‑UTC offset)
        OffsetDateTime offsetDateTime = OffsetDateTime.of(
                2021, 5, 15,               // year, month, day
                12, 30, 45, 123_000_000,   // hour, minute, second, nanosecond
                ZoneOffset.ofHoursMinutes(2, 0) // +02:00 offset
        );

        // Expected epoch‑millisecond value derived from the same OffsetDateTime
        long expectedMillis = offsetDateTime.toInstant().toEpochMilli();

        // A mock Converter – the conversion logic should not need to call back into it
        Converter mockConverter = Mockito.mock(Converter.class);

        // Act: invoke the static conversion method
        long actualMillis = OffsetDateTimeConversions.toLong(offsetDateTime, mockConverter);

        // Assert: the returned value matches the expected epoch milliseconds
        assertEquals("Conversion of OffsetDateTime to long (epoch millis) failed",
                     expectedMillis, actualMillis);

        // Verify that the mock Converter was never interacted with
        Mockito.verifyZeroInteractions(mockConverter);
    }
}
