package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.InstantConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.time.Instant;
import java.math.BigInteger;

public class InstantConversions_toBigInteger_11_SBTest {

    @Test
    public void testToBigInteger() {
        // The Converter argument is not used by the method, but we provide a mock to satisfy the signature.
        Converter converter = Mockito.mock(Converter.class);

        // Simple positive instant: 1 second and 500 nanoseconds
        Instant instantPos = Instant.ofEpochSecond(1, 500);
        BigInteger expectedPos = new BigInteger("1000000500"); // 1_000_000_000 + 500
        BigInteger actualPos = InstantConversions.toBigInteger(instantPos, converter);
        assertEquals(expectedPos, actualPos);

        // Negative second with max nanoseconds: -1 second + 999,999,999 nanoseconds = -1 nanosecond total
        Instant instantNeg = Instant.ofEpochSecond(-1, 999_999_999);
        BigInteger expectedNeg = BigInteger.valueOf(-1);
        BigInteger actualNeg = InstantConversions.toBigInteger(instantNeg, converter);
        assertEquals(expectedNeg, actualNeg);

        // Zero instant
        Instant instantZero = Instant.ofEpochSecond(0, 0);
        BigInteger expectedZero = BigInteger.ZERO;
        BigInteger actualZero = InstantConversions.toBigInteger(instantZero, converter);
        assertEquals(expectedZero, actualZero);
    }
}
