package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.UUIDConversions;
import com.cedarsoftware.util.CompactMap;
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
        // Arrange – a known UUID and a mock Converter (not used by the method for UUID inputs)
        UUID uuid = UUID.fromString("123e4567-e89b-12d3-a456-426655440000");
        Converter mockConverter = Mockito.mock(Converter.class);

        // Expected BigInteger: unsigned 128‑bit value composed of the UUID's most/least bits
        byte[] bytes = new byte[16];
        ByteBuffer.wrap(bytes)
                  .putLong(uuid.getMostSignificantBits())
                  .putLong(uuid.getLeastSignificantBits());
        BigInteger expected = new BigInteger(1, bytes); // 1 = positive signum

        // Act – pass the UUID instance directly
        BigInteger fromUuid = UUIDConversions.toBigInteger(uuid, mockConverter);
        // Act – pass the UUID as its canonical string representation
        BigInteger fromString = UUIDConversions.toBigInteger(uuid.toString(), mockConverter);

        // Assert – both conversions must yield the same unsigned 128‑bit integer
        assertEquals("Conversion from UUID object failed", expected, fromUuid);
        assertEquals("Conversion from UUID string failed", expected, fromString);
    }
}
