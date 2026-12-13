package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.BigIntegerConversions;
import org.junit.Test;
import org.mockito.Mockito;

import java.math.BigInteger;
import java.time.Instant;

import static org.junit.Assert.*;

public class BigIntegerConversions_toInstant_12_SBTest {

    @Test
    public void testToInstant() {
        // Arrange – a mock Converter (the method does not use it, but the signature requires it)
        Converter mockConverter = Mockito.mock(Converter.class);

        // 1. Zero nanoseconds → Instant.EPOCH
        Instant resultZero = BigIntegerConversions.toInstant(BigInteger.ZERO, mockConverter);
        assertEquals(Instant.EPOCH, resultZero);

        // 2. Positive nanoseconds that span whole seconds and a fraction
        //    1,500,000,000 ns = 1 second + 500,000,000 ns
        BigInteger posNanos = new BigInteger("1500000000");
        Instant expectedPos = Instant.ofEpochSecond(1, 500_000_000L);
        Instant resultPos = BigIntegerConversions.toInstant(posNanos, mockConverter);
        assertEquals(expectedPos, resultPos);

        // 3. Large positive value (more than 2^31 seconds)
        //    9,223,372,036,854,775,807 ns = 9,223,372,036 seconds + 854,775,807 ns
        BigInteger largePosNanos = new BigInteger("9223372036854775807");
        Instant expectedLargePos = Instant.ofEpochSecond(9_223_372_036L, 854_775_807L);
        Instant resultLargePos = BigIntegerConversions.toInstant(largePosNanos, mockConverter);
        assertEquals(expectedLargePos, resultLargePos);

        // 4. Negative nanoseconds – ensure proper handling of sign and normalization
        //    -500,000,000 ns should become Instant.ofEpochSecond(-1, 500_000_000)
        BigInteger negNanos = new BigInteger("-500000000");
        Instant expectedNeg = Instant.ofEpochSecond(-1, 500_000_000L);
        Instant resultNeg = BigIntegerConversions.toInstant(negNanos, mockConverter);
        assertEquals(expectedNeg, resultNeg);
    }
}
