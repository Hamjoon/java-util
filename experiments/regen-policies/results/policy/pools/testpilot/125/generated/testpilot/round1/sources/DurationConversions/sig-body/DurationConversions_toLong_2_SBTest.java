package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.DurationConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import java.time.Duration;
import org.mockito.Mockito;

public class DurationConversions_toLong_2_SBTest {

    @Test
    public void testToLong() {
        // Arrange
        Converter converter = Mockito.mock(Converter.class);
        Duration duration = Duration.ofSeconds(5).plusMillis(123); // 5123 ms
        long expectedMillis = duration.toMillis();

        // Act
        long actualMillis = DurationConversions.toLong(duration, converter);

        // Assert normal conversion
        assertEquals("Duration should be converted to its millisecond value", expectedMillis, actualMillis);

        // Act & Assert for invalid input (non‑Duration)
        Object notADuration = "I am not a Duration";
        try {
            DurationConversions.toLong(notADuration, converter);
            fail("Expected ClassCastException when converting a non‑Duration object");
        } catch (ClassCastException e) {
            // Expected exception – test passes
        }
    }
}
