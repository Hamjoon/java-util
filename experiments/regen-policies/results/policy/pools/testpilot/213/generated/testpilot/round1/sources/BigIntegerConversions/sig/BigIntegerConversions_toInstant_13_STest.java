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
        // Arrange – a normal positive epoch‑second value
        BigInteger epochSeconds = BigInteger.valueOf(1_600_000_000L);
        Converter mockConverter = Mockito.mock(Converter.class);

        // Act
        Instant instant = BigIntegerConversions.toInstant(epochSeconds, mockConverter);

        // Assert – the Instant should represent the same epoch‑second value
        assertEquals(Instant.ofEpochSecond(1_600_000_000L), instant);

        // Additional check – a negative epoch‑second value should also be handled correctly
        BigInteger negativeEpoch = BigInteger.valueOf(-42L);
        Instant negativeInstant = BigIntegerConversions.toInstant(negativeEpoch, mockConverter);
        assertEquals(Instant.ofEpochSecond(-42L), negativeInstant);
    }
}
