package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.UUIDConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import org.mockito.Mockito;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.util.UUID;

import static org.junit.Assert.assertEquals;

public class UUIDConversions_toBigDecimal_1_STest {

    @Test
    public void testToBigDecimal() {
        // Arrange – a known UUID and its expected BigDecimal representation
        UUID uuid = UUID.fromString("123e4567-e89b-12d3-a456-426655440000");
        String hex = uuid.toString().replace("-", "");
        BigDecimal expected = new BigDecimal(new BigInteger(hex, 16));

        // Act – convert from a UUID instance
        BigDecimal fromUuid = UUIDConversions.toBigDecimal(uuid, null);

        // Assert – the conversion matches the expected value
        assertEquals("Conversion from UUID should produce the correct BigDecimal",
                expected, fromUuid);

        // Act – convert from a String representation of the same UUID
        Converter mockConverter = Mockito.mock(Converter.class);
        BigDecimal fromString = UUIDConversions.toBigDecimal(uuid.toString(), mockConverter);

        // Assert – the conversion from String also matches and the converter is not used
        assertEquals("Conversion from String should produce the same BigDecimal",
                expected, fromString);
        // verify that the mock converter was never interacted with
        Mockito.verifyNoInteractions(mockConverter);
    }
}
