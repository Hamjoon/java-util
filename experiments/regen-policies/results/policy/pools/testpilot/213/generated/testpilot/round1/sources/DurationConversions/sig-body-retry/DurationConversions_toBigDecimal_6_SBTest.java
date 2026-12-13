package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.DurationConversions;
import org.junit.Test;
import java.time.Duration;
import java.math.BigDecimal;
import static org.junit.Assert.*;

public class DurationConversions_toBigDecimal_6_SBTest {

    @Test
    public void testToBigDecimal() {
        // Arrange: a Duration of 2 seconds and 250,000,000 nanoseconds (i.e., 2.25 seconds)
        Duration duration = Duration.ofSeconds(2, 250_000_000L);
        BigDecimal expected = new BigDecimal("2.25");

        // Act: invoke the method under test
        BigDecimal actual = DurationConversions.toBigDecimal(duration, null);

        // The implementation returns a BigDecimal with nanosecond precision (scale 9),
        // e.g., 2.250000000. Strip trailing zeros before comparison so that the logical
        // value (2.25) is verified regardless of scale.
        actual = actual.stripTrailingZeros();

        // Assert: the returned BigDecimal must match the expected value
        assertEquals("The conversion from Duration to BigDecimal is incorrect.", expected, actual);
    }
}
