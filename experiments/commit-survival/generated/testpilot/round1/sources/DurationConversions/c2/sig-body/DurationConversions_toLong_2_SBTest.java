package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.DurationConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import java.time.Duration;
import static org.mockito.Mockito.*;

public class DurationConversions_toLong_2_SBTest {

    @Test
    public void testToLong() {
        // Arrange: create a Duration of 5 seconds (5000 milliseconds)
        Duration duration = Duration.ofSeconds(5);
        // Create a mock Converter – it should not be used by toLong
        Converter mockConverter = mock(Converter.class);

        // Act: invoke the static method under test
        long result = DurationConversions.toLong(duration, mockConverter);

        // Assert: the result should be the duration expressed in milliseconds
        assertEquals(5_000L, result);

        // Verify that the converter was never interacted with
        verifyZeroInteractions(mockConverter);
    }
}
