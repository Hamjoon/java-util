package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.BigIntegerConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.math.BigInteger;
import java.nio.ByteBuffer;
import java.util.UUID;

/**
 * Tests for {@link BigIntegerConversions#toUUID(Object, Converter)}.
 */
public class BigIntegerConversions_toUUID_2_STest {

    @Test
    public void testToUUID() {
        // Create a known UUID
        UUID original = UUID.fromString("123e4567-e89b-12d3-a456-426655440000");

        // Convert the UUID into a positive 128‑bit BigInteger (most‑significant first)
        ByteBuffer buffer = ByteBuffer.allocate(16);
        buffer.putLong(original.getMostSignificantBits());
        buffer.putLong(original.getLeastSignificantBits());
        BigInteger bigInt = new BigInteger(1, buffer.array());

        // Call the method under test (converter argument is not used for this conversion)
        UUID result = BigIntegerConversions.toUUID(bigInt, null);

        // Verify that the UUID produced matches the original
        assertNotNull("Resulting UUID should not be null", result);
        assertEquals("Converted UUID should equal the original", original, result);
    }
}
