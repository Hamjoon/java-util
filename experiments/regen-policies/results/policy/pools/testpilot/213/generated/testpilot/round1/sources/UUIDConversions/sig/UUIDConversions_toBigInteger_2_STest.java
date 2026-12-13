package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.UUIDConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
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
        // Arrange – a random UUID and the expected BigInteger representation
        UUID uuid = UUID.randomUUID();
        ByteBuffer buffer = ByteBuffer.allocate(16);
        buffer.putLong(uuid.getMostSignificantBits());
        buffer.putLong(uuid.getLeastSignificantBits());
        BigInteger expected = new BigInteger(1, buffer.array());

        // A mock Converter – the conversion logic inside UUIDConversions does not rely on it,
        // but we provide it to satisfy the method signature.
        Converter mockConverter = Mockito.mock(Converter.class);
        // Ensure any unexpected call returns null rather than throwing NPE.
        Mockito.when(mockConverter.convert(Mockito.any(), Mockito.any())).thenReturn(null);

        // Act – invoke the method under test
        BigInteger actual = UUIDConversions.toBigInteger(uuid, mockConverter);

        // Assert – the result must match the expected BigInteger
        assertEquals("BigInteger conversion of UUID is incorrect", expected, actual);

        // Verify that the mock Converter was not used (the method works directly with UUID)
        Mockito.verifyZeroInteractions(mockConverter);
    }
}
