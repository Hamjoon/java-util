package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.DurationConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.time.Duration;
import com.cedarsoftware.util.convert.Converter;

public class DurationConversions_toLong_2_SBTest {

    @Test
    public void testToLong() {
        // Arrange: a known Duration and a mock Converter (which should not be used)
        Duration duration = Duration.ofMinutes(2).plusSeconds(30); // 150 seconds
        long expectedMillis = duration.toMillis();

        Converter mockConverter = Mockito.mock(Converter.class);

        // Act: convert the Duration to long milliseconds
        long actualMillis = DurationConversions.toLong(duration, mockConverter);

        // Assert: the conversion result matches the expected milliseconds
        assertEquals("Duration should be converted to its millisecond value", expectedMillis, actualMillis);

        // Verify that the Converter was never interacted with (method should ignore it)
        Mockito.verifyNoInteractions(mockConverter);

        // Additional check: passing a non‑Duration should result in a ClassCastException
        Object notADuration = "I am not a Duration";
        try {
            DurationConversions.toLong(notADuration, mockConverter);
            fail("Expected ClassCastException when passing a non‑Duration object");
        } catch (ClassCastException e) {
            // Expected path – test passes
        }
    }
}
