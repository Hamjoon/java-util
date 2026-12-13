package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.UUIDConversions;
import com.cedarsoftware.util.CompactLinkedMap;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.math.BigInteger;
import java.nio.ByteBuffer;
import java.util.UUID;

/**
 * Tests for {@link UUIDConversions#toBigInteger(Object, Converter)}.
 */
public class UUIDConversions_toBigInteger_2_STest {

    @Test
    public void testToBigInteger() {
        // Arrange – a known UUID whose 128‑bit value we can calculate manually
        UUID uuid = UUID.fromString("123e4567-e89b-12d3-a456-426655440000");
        // Mock a Converter – the implementation of toBigInteger does not use it for a UUID,
        // but the signature requires a non‑null argument in some code paths.
        Converter mockConverter = Mockito.mock(Converter.class);

        // Act – invoke the method under test
        BigInteger actual = UUIDConversions.toBigInteger(uuid, mockConverter);

        // Build the expected BigInteger by concatenating the most‑ and least‑significant bits
        ByteBuffer buffer = ByteBuffer.allocate(16);
        buffer.putLong(uuid.getMostSignificantBits());
        buffer.putLong(uuid.getLeastSignificantBits());
        BigInteger expected = new BigInteger(1, buffer.array());

        // Assert – the conversion must match the manually built value
        assertEquals("The BigInteger representation of the UUID is incorrect", expected, actual);

        // Additional sanity checks for edge cases within the same test method
        // 1. UUID with all zeros should yield BigInteger.ZERO
        UUID zeroUuid = new UUID(0L, 0L);
        assertEquals(BigInteger.ZERO, UUIDConversions.toBigInteger(zeroUuid, mockConverter));

        // 2. UUID with only the least‑significant bit set should yield BigInteger.ONE
        UUID oneUuid = new UUID(0L, 1L);
        assertEquals(BigInteger.ONE, UUIDConversions.toBigInteger(oneUuid, mockConverter));
    }
}
