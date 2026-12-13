package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.UUIDConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.util.UUID;
import org.mockito.Mockito;

/**
 * Tests for {@link UUIDConversions#toBigDecimal(Object, Converter)}.
 */
public class UUIDConversions_toBigDecimal_1_SBTest {

    @Test
    public void testToBigDecimal() {
        // Arrange – a known UUID value
        UUID uuid = UUID.fromString("123e4567-e89b-12d3-a456-426655440000");

        // The Converter is not used by the current implementation of toBigDecimal,
        // but we provide a mock to satisfy the method signature.
        Converter converter = Mockito.mock(Converter.class);

        // Act – invoke the method under test
        BigDecimal actual = UUIDConversions.toBigDecimal(uuid, converter);

        // Compute the expected value: the UUID interpreted as an unsigned 128‑bit integer
        // represented in base‑16 (hex) and then converted to a BigDecimal.
        BigInteger expectedBigInt = new BigInteger(uuid.toString().replace("-", ""), 16);
        BigDecimal expected = new BigDecimal(expectedBigInt);

        // Assert – the result must match the expected BigDecimal
        assertEquals("The BigDecimal conversion of the UUID is incorrect.", expected, actual);
    }
}
