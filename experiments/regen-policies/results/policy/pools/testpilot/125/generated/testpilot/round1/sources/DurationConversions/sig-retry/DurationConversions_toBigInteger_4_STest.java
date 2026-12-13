package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.DurationConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import java.math.BigInteger;
import java.time.Duration;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import org.mockito.Mockito;

/**
 * Tests for {@link DurationConversions#toBigInteger(Object, Converter)}.
 *
 * The {@code toBigInteger} method is defined to handle {@link Duration} instances.
 * For non‑{@code Duration} inputs the implementation casts the argument to
 * {@code Duration} directly, which results in a {@code ClassCastException}.
 * Therefore this test only exercises the supported {@code Duration} inputs.
 */
public class DurationConversions_toBigInteger_4_STest {

    @Test
    public void testToBigInteger_WithDurations() {
        // Arrange – a mock Converter (not used for Duration inputs)
        Converter mockConverter = Mockito.mock(Converter.class);

        // 1️⃣ Convert a simple Duration (seconds only)
        Duration d1 = Duration.ofSeconds(5); // 5 seconds = 5_000_000_000 nanoseconds
        BigInteger expected1 = BigInteger.valueOf(5L).multiply(BigInteger.valueOf(1_000_000_000L));
        BigInteger actual1 = DurationConversions.toBigInteger(d1, mockConverter);
        assertThat("Duration of 5 seconds should become 5_000_000_000 nanoseconds as BigInteger",
                actual1, is(expected1));

        // 2️⃣ Convert a Duration with both seconds and nanos part
        Duration d2 = Duration.ofSeconds(2, 123_456_789); // 2 seconds + 123,456,789 ns
        BigInteger expected2 = BigInteger.valueOf(2L).multiply(BigInteger.valueOf(1_000_000_000L))
                .add(BigInteger.valueOf(123_456_789L));
        BigInteger actual2 = DurationConversions.toBigInteger(d2, mockConverter);
        assertThat("Duration of 2 seconds and 123,456,789 ns should be correctly summed",
                actual2, is(expected2));

        // 3️⃣ Convert a negative Duration
        Duration d3 = Duration.ofSeconds(-3, -250_000_000); // -3.250 seconds (normalised)
        long totalNanos = d3.getSeconds() * 1_000_000_000L + d3.getNano();
        BigInteger expected3 = BigInteger.valueOf(totalNanos);
        BigInteger actual3 = DurationConversions.toBigInteger(d3, mockConverter);
        assertThat("Negative Duration should preserve sign in the resulting BigInteger",
                actual3, is(expected3));

        // Verify that the mock Converter was never invoked for Duration inputs
        Mockito.verifyNoInteractions(mockConverter);
    }
}
