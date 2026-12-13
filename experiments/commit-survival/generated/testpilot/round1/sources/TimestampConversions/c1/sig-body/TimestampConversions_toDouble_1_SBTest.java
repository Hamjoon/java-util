package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.TimestampConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.time.Duration;

/**
 * Tests for {@link TimestampConversions#toDouble(Object, Converter)}.
 */
public class TimestampConversions_toDouble_1_SBTest {

    @Test
    public void testToDouble() {
        // Arrange: a Duration of 2.5 seconds (2 seconds + 500,000,000 nanoseconds)
        Duration duration = Duration.ofSeconds(2, 500_000_000L);
        Converter mockConverter = Mockito.mock(Converter.class);

        // Act: convert the Duration to a double using the method under test
        double actual = TimestampConversions.toDouble(duration, mockConverter);

        // Assert: the result should be exactly 2.5 (within a tiny delta for floating‑point safety)
        assertEquals("The double conversion of a 2.5‑second Duration should be 2.5",
                     2.5, actual, 1e-12);
    }
}
