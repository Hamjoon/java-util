package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.InstantConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import org.mockito.Mockito;

import java.math.BigInteger;
import java.time.Instant;

import static org.junit.Assert.assertEquals;

public class InstantConversions_toBigInteger_11_SBTest {

    @Test
    public void testToBigInteger() {
        // Arrange – create a mock Converter (the method does not use it, but the signature requires it)
        Converter mockConverter = Mockito.mock(Converter.class);

        // 1️⃣ Positive seconds + nanoseconds
        Instant instantPos = Instant.ofEpochSecond(1L, 500_000_000L); // 1.5 seconds
        BigInteger expectedPos = BigInteger.valueOf(1L)
                .multiply(BigInteger.valueOf(1_000_000_000L))
                .add(BigInteger.valueOf(500_000_000L));
        BigInteger actualPos = InstantConversions.toBigInteger(instantPos, mockConverter);
        assertEquals("Positive instant conversion failed", expectedPos, actualPos);

        // 2️⃣ Zero instant (epoch)
        Instant instantZero = Instant.EPOCH; // 0 seconds, 0 nanos
        BigInteger expectedZero = BigInteger.ZERO;
        BigInteger actualZero = InstantConversions.toBigInteger(instantZero, mockConverter);
        assertEquals("Zero instant conversion failed", expectedZero, actualZero);

        // 3️⃣ Negative seconds with positive nanoseconds
        Instant instantNeg = Instant.ofEpochSecond(-2L, 250_000_000L); // -2 seconds + 0.25 seconds = -1.75 seconds
        BigInteger expectedNeg = BigInteger.valueOf(-2L)
                .multiply(BigInteger.valueOf(1_000_000_000L))
                .add(BigInteger.valueOf(250_000_000L));
        BigInteger actualNeg = InstantConversions.toBigInteger(instantNeg, mockConverter);
        assertEquals("Negative instant conversion failed", expectedNeg, actualNeg);
    }
}
