package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.DurationConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import java.math.BigInteger;
import java.time.Duration;
import static org.junit.Assert.*;

public class DurationConversions_toBigInteger_4_STest {

    @Test
    public void testToBigInteger() {
        // Arrange – create a Duration of 5 seconds and 123 nanoseconds
        Duration duration = Duration.ofSeconds(5, 123);
        // Expected BigInteger is the total nanoseconds represented by the Duration
        BigInteger expected = BigInteger.valueOf(duration.toNanos());

        // A Converter is required by the method signature, but DurationConversions does not use it
        // for a Duration input, so we can safely pass a mock or null. Here we use a simple mock.
        Converter mockConverter = org.mockito.Mockito.mock(Converter.class);

        // Act – invoke the static conversion method
        BigInteger actual = DurationConversions.toBigInteger(duration, mockConverter);

        // Assert – the conversion should match the expected nanosecond count
        assertEquals("Duration should be converted to its total nanoseconds as BigInteger",
                     expected, actual);
    }
}
