package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.BigIntegerConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import org.mockito.Mockito;

import java.math.BigInteger;
import java.time.Instant;

import static org.junit.Assert.assertEquals;

public class BigIntegerConversions_toInstant_13_STest {

    @Test
    public void testToInstant() {
        // Arrange – a normal positive epoch‑millisecond value (the implementation treats the
        // BigInteger as milliseconds, not seconds)
        BigInteger epochMillis = BigInteger.valueOf(1_600_000_000L);
        Converter mockConverter = Mockito.mock(Converter.class);

        // Act
        Instant instant = BigIntegerConversions.toInstant(epochMillis, mockConverter);

        // Assert – the Instant should represent the same epoch‑millisecond value
        assertEquals(Instant.ofEpochMilli(1_600_000_000L), instant);

        // Additional check – a negative epoch‑millisecond value should also be handled correctly
        BigInteger negativeEpoch = BigInteger.valueOf(-42L);
        Instant negativeInstant = BigIntegerConversions.toInstant(negativeEpoch, mockConverter);
        assertEquals(Instant.ofEpochMilli(-42L), negativeInstant);
    }
}
