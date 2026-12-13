package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.LocalDateTimeConversions;
import org.junit.Test;
import java.time.Instant;
import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class LocalDateTimeConversions_toLong_4_SBTest {

    @Test
    public void testToLong() {
        // Arrange: a known instant and its epoch‑millis value
        Instant knownInstant = Instant.parse("2023-01-01T12:34:56.789Z");
        long expectedMillis = knownInstant.toEpochMilli();

        // Mock a Converter that will return the known instant for any input
        Converter mockConverter = mock(Converter.class);
        when(mockConverter.convert(any(), eq(Instant.class))).thenReturn(knownInstant);

        // Act: call the static toLong method with a dummy source object
        Object dummySource = new Object(); // the actual value is irrelevant because of the mock
        long actualMillis = LocalDateTimeConversions.toLong(dummySource, mockConverter);

        // Assert: the returned value matches the epoch‑millis of the known instant
        assertEquals("toLong should return the epoch milli of the Instant supplied by the Converter",
                     expectedMillis, actualMillis);

        // Verify that the converter was asked to convert the source to an Instant exactly once
        verify(mockConverter, times(1)).convert(eq(dummySource), eq(Instant.class));
    }
}
