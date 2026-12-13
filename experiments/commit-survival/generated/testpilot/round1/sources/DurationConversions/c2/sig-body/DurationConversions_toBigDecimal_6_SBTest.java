package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.DurationConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import org.mockito.Mockito;

import java.math.BigDecimal;
import java.time.Duration;

import static org.junit.Assert.*;

public class DurationConversions_toBigDecimal_6_SBTest {

    @Test
    public void testToBigDecimal() {
        // Arrange: a Duration of 3 seconds and 250,000,000 nanoseconds = 3.25 seconds
        Duration duration = Duration.ofSeconds(3, 250_000_000L);
        Converter mockConverter = Mockito.mock(Converter.class); // not used by the method

        // Act: convert the Duration to a BigDecimal
        BigDecimal actual = DurationConversions.toBigDecimal(duration, mockConverter);

        // Assert: the conversion yields the expected decimal value
        BigDecimal expected = new BigDecimal("3.25");
        // Use compareTo to ignore possible differences in scale (e.g., 3.250 vs 3.25)
        assertTrue("Converted value should be 3.25", actual.compareTo(expected) == 0);
    }
}
