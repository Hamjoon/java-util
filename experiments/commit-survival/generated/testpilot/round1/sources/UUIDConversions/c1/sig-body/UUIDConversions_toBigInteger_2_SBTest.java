package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.UUIDConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import java.math.BigInteger;
import java.util.UUID;
import org.mockito.Mockito;

public class UUIDConversions_toBigInteger_2_SBTest {

    @Test
    public void testToBigInteger() {
        // Arrange: a known UUID and its expected BigInteger representation
        UUID uuid = UUID.fromString("123e4567-e89b-12d3-a456-426655440000");
        String hex = uuid.toString().replace("-", "");
        BigInteger expected = new BigInteger(hex, 16);

        // Act: call the method with a UUID object
        Converter mockConverter = Mockito.mock(Converter.class);
        BigInteger resultFromUuid = UUIDConversions.toBigInteger(uuid, mockConverter);

        // Assert: the result matches the expected value
        assertEquals("Conversion from UUID object failed", expected, resultFromUuid);

        // Act: call the method with a plain String representation of the same UUID
        BigInteger resultFromString = UUIDConversions.toBigInteger(uuid.toString(), mockConverter);

        // Assert: the result matches the expected value
        assertEquals("Conversion from UUID string failed", expected, resultFromString);
    }
}
