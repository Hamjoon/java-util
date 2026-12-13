package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.UUIDConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import java.math.BigInteger;
import java.util.UUID;
import static org.mockito.Mockito.*;

public class UUIDConversions_toBigInteger_2_STest {

    @Test
    public void testToBigInteger() {
        // Arrange – a known UUID and a mock Converter (not used by the method for UUID input)
        UUID uuid = UUID.fromString("123e4567-e89b-12d3-a456-426655440000");
        Converter mockConverter = mock(Converter.class);

        // Expected BigInteger: (unsigned msb << 64) | (unsigned lsb)
        BigInteger mask = new BigInteger("FFFFFFFFFFFFFFFF", 16);
        BigInteger msb = BigInteger.valueOf(uuid.getMostSignificantBits()).and(mask);
        BigInteger lsb = BigInteger.valueOf(uuid.getLeastSignificantBits()).and(mask);
        BigInteger expected = msb.shiftLeft(64).or(lsb);

        // Act – convert from a UUID instance
        BigInteger fromUuid = UUIDConversions.toBigInteger(uuid, mockConverter);
        // Act – convert from a String representation of the same UUID
        BigInteger fromString = UUIDConversions.toBigInteger(uuid.toString(), mockConverter);

        // Assert – both conversions must equal the expected value
        assertEquals("Conversion from UUID should match expected BigInteger", expected, fromUuid);
        assertEquals("Conversion from UUID string should match expected BigInteger", expected, fromString);
    }
}
