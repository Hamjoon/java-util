package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.InstantConversions;
import com.cedarsoftware.util.convert.BigIntegerConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import java.math.BigInteger;
import java.time.Instant;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import org.mockito.Mockito;

public class InstantConversions_toBigInteger_11_SBTest {

    @Test
    public void testToBigInteger() {
        // Arrange – a known Instant (seconds + nanos)
        long epochSeconds = 12_345L;
        int nanos = 6_789;
        Instant instant = Instant.ofEpochSecond(epochSeconds, nanos);
        Converter mockConverter = Mockito.mock(Converter.class);

        // Expected BigInteger = seconds * 1_000_000_000 + nanos
        BigInteger expected = BigInteger.valueOf(epochSeconds)
                .multiply(BigIntegerConversions.BILLION)
                .add(BigInteger.valueOf(nanos));

        // Act – successful conversion
        BigInteger result = InstantConversions.toBigInteger(instant, mockConverter);

        // Assert – result matches expected value
        assertThat("Converted BigInteger does not match expected value", result, is(expected));

        // Act & Assert – passing a non‑Instant should throw ClassCastException
        Object notAnInstant = "2023-01-01T00:00:00Z";
        try {
            InstantConversions.toBigInteger(notAnInstant, mockConverter);
            fail("Expected ClassCastException when converting a non‑Instant object");
        } catch (ClassCastException e) {
            // expected path – optionally verify message contains the class name
            assertThat(e.getMessage(), containsString("java.time.Instant"));
        }
    }
}
