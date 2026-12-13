package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.InstantConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import java.time.Instant;
import java.math.BigInteger;
import org.mockito.Mockito;

public class InstantConversions_toBigInteger_11_SBTest {

    @Test
    public void testToBigInteger() {
        // Create a mock Converter – the method under test does not use it,
        // but the signature requires a non‑null argument.
        Converter mockConverter = Mockito.mock(Converter.class);

        // 1. Positive instant: 1 second + 500,000,000 nanoseconds = 1.5 seconds
        Instant instantPos = Instant.ofEpochSecond(1, 500_000_000);
        BigInteger expectedPos = BigInteger.valueOf(1_500_000_000L);
        BigInteger actualPos = InstantConversions.toBigInteger(instantPos, mockConverter);
        assertEquals("Positive instant conversion failed", expectedPos, actualPos);

        // 2. Zero instant: epoch start
        Instant instantZero = Instant.ofEpochSecond(0, 0);
        BigInteger expectedZero = BigInteger.ZERO;
        BigInteger actualZero = InstantConversions.toBigInteger(instantZero, mockConverter);
        assertEquals("Zero instant conversion failed", expectedZero, actualZero);

        // 3. Negative instant: -2 seconds + 250,000,000 nanoseconds = -1.75 seconds
        Instant instantNeg = Instant.ofEpochSecond(-2, 250_000_000);
        BigInteger expectedNeg = BigInteger.valueOf(-1_750_000_000L);
        BigInteger actualNeg = InstantConversions.toBigInteger(instantNeg, mockConverter);
        assertEquals("Negative instant conversion failed", expectedNeg, actualNeg);
    }
}
