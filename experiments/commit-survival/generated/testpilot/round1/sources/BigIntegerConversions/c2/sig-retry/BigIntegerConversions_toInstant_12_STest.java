package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.BigIntegerConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.math.BigInteger;
import java.time.Instant;

public class BigIntegerConversions_toInstant_12_STest {

    @Test
    public void testToInstant() {
        // Arrange
        Converter mockConverter = Mockito.mock(Converter.class);
        // BigInteger is interpreted as epoch **seconds** by BigIntegerConversions.toInstant
        BigInteger epochSeconds = BigInteger.valueOf(1_600_000_000L); // 2020‑09‑13T12:26:40Z
        Instant expected = Instant.ofEpochSecond(1_600_000_000L);

        // Act
        Instant actual = BigIntegerConversions.toInstant(epochSeconds, mockConverter);

        // Assert – correct conversion from BigInteger (epoch seconds) to Instant
        assertEquals(expected, actual);

        // Assert – non‑BigInteger input should yield null (no conversion possible)
        assertNull(BigIntegerConversions.toInstant("12345", mockConverter));

        // Assert – null input should also yield null
        assertNull(BigIntegerConversions.toInstant(null, mockConverter));
    }
}
