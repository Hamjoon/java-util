package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.BigIntegerConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.util.UUID;
import java.math.BigInteger;
import java.nio.ByteBuffer;

public class BigIntegerConversions_toUUID_2_STest {

    @Test
    public void testToUUID() {
        // A deterministic UUID for reproducible testing
        UUID expected = UUID.fromString("123e4567-e89b-12d3-a456-426655440000");

        // Convert the UUID into a 128‑bit positive BigInteger (most‑significant then least‑significant)
        ByteBuffer buffer = ByteBuffer.allocate(16);
        buffer.putLong(expected.getMostSignificantBits());
        buffer.putLong(expected.getLeastSignificantBits());
        BigInteger bigInt = new BigInteger(1, buffer.array());

        // The conversion routine does not need the Converter for a BigInteger source,
        // but we provide a mock to satisfy the method signature.
        Converter mockConverter = Mockito.mock(Converter.class);

        // Perform the conversion
        UUID actual = BigIntegerConversions.toUUID(bigInt, mockConverter);

        // Verify that the UUID produced matches the original UUID
        assertEquals("UUID conversion from BigInteger should match the original UUID", expected, actual);
    }
}
