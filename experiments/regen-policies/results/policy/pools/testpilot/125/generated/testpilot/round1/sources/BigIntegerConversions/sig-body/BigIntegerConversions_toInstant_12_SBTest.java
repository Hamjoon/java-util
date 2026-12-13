package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.BigIntegerConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import org.mockito.Mockito;

import java.math.BigInteger;
import java.time.Instant;

import static org.junit.Assert.assertEquals;

public class BigIntegerConversions_toInstant_12_SBTest {

    @Test
    public void testToInstant() {
        // The Converter argument is not used by the method, but we provide a mock to satisfy the signature.
        Converter mockConverter = Mockito.mock(Converter.class);

        // 1. Zero nanoseconds → Instant.EPOCH
        BigInteger zero = BigInteger.ZERO;
        Instant expectedZero = Instant.EPOCH;
        assertEquals(expectedZero, BigIntegerConversions.toInstant(zero, mockConverter));

        // 2. Positive nanoseconds (1.5 seconds)
        BigInteger positive = BigInteger.valueOf(1_500_000_000L); // 1 500 000 000 ns
        Instant expectedPositive = Instant.ofEpochSecond(1, 500_000_000);
        assertEquals(expectedPositive, BigIntegerConversions.toInstant(positive, mockConverter));

        // 3. Negative nanoseconds (‑0.5 seconds)
        BigInteger negative = BigInteger.valueOf(-500_000_000L); // –500 000 000 ns
        // Instant normalises the negative nano‑adjustment to (‑1 second, +500 000 000 ns)
        Instant expectedNegative = Instant.ofEpochSecond(-1, 500_000_000);
        assertEquals(expectedNegative, BigIntegerConversions.toInstant(negative, mockConverter));

        // 4. Large value that still fits in a long seconds field (2 000 000 000 seconds)
        BigInteger large = BigInteger.valueOf(2_000_000_000L).multiply(BigInteger.valueOf(1_000_000_000L));
        Instant expectedLarge = Instant.ofEpochSecond(2_000_000_000L, 0);
        assertEquals(expectedLarge, BigIntegerConversions.toInstant(large, mockConverter));
    }
}
