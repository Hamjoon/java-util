package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.DoubleConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;
import java.time.Duration;

/**
 * Tests for {@link DoubleConversions#toDuration(Object, Converter)}.
 */
public class DoubleConversions_toDuration_11_SBTest {

    @Test
    public void testToDuration() {
        // The Converter argument is not used by the implementation, but we provide a mock to satisfy the signature.
        Converter mockConverter = Mockito.mock(Converter.class);

        // Define a set of test cases: {input double, expected seconds, expected nanos}
        Object[][] cases = new Object[][]{
                {0.0, 0L, 0L},
                {1.0, 1L, 0L},
                {-1.0, -1L, 0L},
                {123.456, 123L, 456_000_000L},
                {-123.456, -123L, -456_000_000L},
                {0.000000001, 0L, 1L},
                {-0.000000001, 0L, -1L},
                {Long.MAX_VALUE + 0.75, Long.MAX_VALUE, 750_000_000L},
                {Long.MIN_VALUE - 0.25, Long.MIN_VALUE, -250_000_000L}
        };

        for (Object[] c : cases) {
            double input = (Double) c[0];
            long expectedSeconds = (Long) c[1];
            long expectedNanos = (Long) c[2];

            Duration result = DoubleConversions.toDuration(input, mockConverter);

            // Verify seconds component
            assertEquals("Seconds mismatch for input " + input, expectedSeconds, result.getSeconds());

            // Verify nanoseconds adjustment (the nano part of the Duration)
            assertEquals("Nanoseconds mismatch for input " + input, expectedNanos, result.getNano());

            // Additionally, verify that the whole Duration equals the one built manually
            Duration expected = Duration.ofSeconds(expectedSeconds, expectedNanos);
            assertThat("Full Duration mismatch for input " + input, result, Matchers.equalTo(expected));
        }
    }
}
