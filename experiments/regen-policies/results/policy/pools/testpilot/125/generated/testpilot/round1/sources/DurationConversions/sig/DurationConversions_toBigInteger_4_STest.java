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
 */
public class DurationConversions_toBigInteger_4_STest {

    @Test
    public void testToBigInteger() {
        // Arrange – a mock Converter (not used by the implementation for Duration inputs)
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
        Duration d3 = Duration.ofSeconds(-3, -250_000_000); // -3.250 seconds
        // Duration normalises the negative nanos, so we compute using the API
        long totalNanos = d3.getSeconds() * 1_000_000_000L + d3.getNano();
        BigInteger expected3 = BigInteger.valueOf(totalNanos);
        BigInteger actual3 = DurationConversions.toBigInteger(d3, mockConverter);
        assertThat("Negative Duration should preserve sign in the resulting BigInteger",
                actual3, is(expected3));

        // 4️⃣ Convert a plain Number (Long) – the method should delegate to the Converter.
        // We configure the mock to return a known BigInteger when asked to convert a Long.
        Long number = 42L;
        BigInteger numberResult = BigInteger.valueOf(42L);
        Mockito.when(mockConverter.convert(number, BigInteger.class)).thenReturn(numberResult);

        BigInteger actualNumber = DurationConversions.toBigInteger(number, mockConverter);
        assertThat("When a non‑Duration object is supplied, the Converter should be used",
                actualNumber, is(numberResult));

        // Verify that the mock was called exactly once for the Number case
        Mockito.verify(mockConverter, Mockito.times(1)).convert(number, BigInteger.class);
    }
}
