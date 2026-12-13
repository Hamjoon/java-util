package com.cedarsoftware.util.convert;

import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;
import java.time.Duration;

/**
 * Tests for {@link DoubleConversions#toDuration(Object, Converter)}.
 *
 * The expected {@link Duration} is calculated using the same algorithm that the
 * {@code DoubleConversions.toDuration} method uses internally:
 *
 * <pre>
 * long seconds = (long) Math.floor(value);
 * double fraction = value - seconds;
 * long nanos = Math.round(fraction * 1_000_000_000L);
 * Duration expected = Duration.ofSeconds(seconds, nanos);
 * </pre>
 *
 * This approach avoids hard‑coding values that are sensitive to the sign of the
 * input (especially negative values where the seconds component is floored
 * toward negative infinity and the nanosecond part is always non‑negative).
 */
public class DoubleConversions_toDuration_11_SBTest {

    @Test
    public void testToDuration() {
        // The Converter argument is not used by the implementation, but we provide a mock to satisfy the signature.
        Converter mockConverter = Mockito.mock(Converter.class);

        // Define a set of test inputs covering positive, negative, zero, and extreme values.
        double[] inputs = new double[]{
                0.0,
                1.0,
                -1.0,
                123.456,
                -123.456,
                0.000000001,
                -0.000000001,
                Long.MAX_VALUE + 0.75,
                Long.MIN_VALUE - 0.25
        };

        for (double input : inputs) {
            // Compute the expected Duration using the algorithm described above.
            long expectedSeconds = (long) Math.floor(input);
            double fraction = input - expectedSeconds;
            long expectedNanos = Math.round(fraction * 1_000_000_000L);
            Duration expected = Duration.ofSeconds(expectedSeconds, expectedNanos);

            // Call the method under test.
            Duration result = DoubleConversions.toDuration(input, mockConverter);

            // Verify the seconds component.
            assertEquals("Seconds mismatch for input " + input,
                    expected.getSeconds(), result.getSeconds());

            // Verify the nanoseconds component.
            assertEquals("Nanoseconds mismatch for input " + input,
                    expected.getNano(), result.getNano());

            // Verify the whole Duration object.
            assertThat("Full Duration mismatch for input " + input,
                    result, Matchers.equalTo(expected));
        }
    }
}
