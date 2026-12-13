package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.DurationConversions;
import org.junit.Test;
import java.math.BigDecimal;
import java.time.Duration;
import static org.junit.Assert.*;

public class DurationConversions_toBigDecimal_6_SBTest {

    @Test
    public void testToBigDecimal() {
        // Arrange: create a Duration with seconds and nanoseconds
        Duration duration = Duration.ofSeconds(5, 250_000_000); // 5.25 seconds

        // Expected BigDecimal: seconds + nanos / 1_000_000_000
        BigDecimal expected = BigDecimal.valueOf(duration.getSeconds())
                .add(BigDecimal.valueOf(duration.getNano(), 9));

        // Act: invoke the method under test (converter argument is not used)
        BigDecimal actual = DurationConversions.toBigDecimal(duration, null);

        // Assert: the result matches the expected value
        assertEquals("BigDecimal conversion of Duration is incorrect", expected, actual);
    }
}
