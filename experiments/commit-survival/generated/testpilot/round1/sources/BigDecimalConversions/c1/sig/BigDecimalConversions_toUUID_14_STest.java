package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.BigDecimalConversions;
import org.junit.Test;
import org.mockito.Mockito;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.nio.ByteBuffer;
import java.util.UUID;

import static org.junit.Assert.assertEquals;

public class BigDecimalConversions_toUUID_14_STest {

    @Test
    public void testToUUID() {
        // Arrange – a known UUID and its 128‑bit unsigned integer representation as a BigDecimal
        UUID original = UUID.fromString("123e4567-e89b-12d3-a456-426655440000");
        ByteBuffer buffer = ByteBuffer.allocate(16);
        buffer.putLong(original.getMostSignificantBits());
        buffer.putLong(original.getLeastSignificantBits());
        byte[] uuidBytes = buffer.array();

        // Use a positive BigInteger (signum = 1) to avoid two's‑complement sign issues
        BigInteger unsignedBigInt = new BigInteger(1, uuidBytes);
        BigDecimal bigDecimal = new BigDecimal(unsignedBigInt);

        // A mock Converter – the method under test does not depend on its behaviour for this path
        Converter mockConverter = Mockito.mock(Converter.class);

        // Act – convert the BigDecimal to a UUID
        UUID result = BigDecimalConversions.toUUID(bigDecimal, mockConverter);

        // Assert – the resulting UUID must equal the original one
        assertEquals("The UUID produced from the BigDecimal should match the original UUID",
                     original, result);
    }
}
