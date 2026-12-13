package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.UUIDConversions;
import org.junit.Test;
import static org.junit.Assert.*;

import java.math.BigDecimal;
import java.util.UUID;

/**
 * Tests for {@link UUIDConversions#toBigDecimal(Object, Converter)}.
 */
public class UUIDConversions_toBigDecimal_1_SBTest {

    @Test
    public void testToBigDecimal() {
        // Arrange: create a deterministic UUID so the expected value is reproducible
        UUID uuid = UUID.fromString("123e4567-e89b-12d3-a456-426655440000");

        // Act: invoke the method under test
        BigDecimal actual = UUIDConversions.toBigDecimal(uuid, null);

        // Compute the expected value using the companion toBigInteger method
        BigDecimal expected = new BigDecimal(UUIDConversions.toBigInteger(uuid, null));

        // Assert: the result must match the expected BigDecimal representation
        assertEquals("The BigDecimal conversion of the UUID is incorrect.", expected, actual);
    }
}
