package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.BigDecimalConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.util.UUID;
import static org.mockito.Mockito.*;

public class BigDecimalConversions_toUUID_15_STest {

    @Test
    public void testToUUID() {
        // Arrange – a known UUID and its 128‑bit unsigned integer representation
        UUID expected = UUID.fromString("123e4567-e89b-12d3-a456-426655440000");
        long most = expected.getMostSignificantBits();
        long least = expected.getLeastSignificantBits();

        // Convert signed longs to unsigned BigIntegers
        BigInteger mostUnsigned = BigInteger.valueOf(most);
        if (mostUnsigned.signum() < 0) {
            mostUnsigned = mostUnsigned.add(BigInteger.ONE.shiftLeft(64));
        }
        BigInteger leastUnsigned = BigInteger.valueOf(least);
        if (leastUnsigned.signum() < 0) {
            leastUnsigned = leastUnsigned.add(BigInteger.ONE.shiftLeft(64));
        }

        // Combine into a single 128‑bit integer and then a BigDecimal
        BigInteger combined = mostUnsigned.shiftLeft(64).add(leastUnsigned);
        BigDecimal source = new BigDecimal(combined);

        // Mock a Converter – the method under test does not use it, but the signature requires it
        Converter mockConverter = mock(Converter.class);

        // Act – perform the conversion
        UUID actual = BigDecimalConversions.toUUID(source, mockConverter);

        // Assert – the UUID produced must match the original
        assertEquals("The UUID produced from the BigDecimal does not match the expected value", expected, actual);
    }
}
