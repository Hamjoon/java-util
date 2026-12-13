package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.BigDecimalConversions;
import com.cedarsoftware.util.convert.BigIntegerConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.math.BigDecimal;
import java.util.UUID;

/**
 * Tests the {@code BigDecimalConversions.toUUID(Object, Converter)} method.
 * The method should delegate to {@code BigIntegerConversions.toUUID(BigInteger, Converter)}
 * after converting the supplied {@code BigDecimal} to a {@code BigInteger}.
 */
public class BigDecimalConversions_toUUID_14_SBTest {

    @Test
    public void testToUUID() {
        // Arrange: a deterministic BigDecimal value
        BigDecimal bd = new BigDecimal("12345678901234567890123456789012345678");
        // A mock Converter – the implementation under test does not use it directly,
        // but it is required by the method signature.
        Converter mockConverter = Mockito.mock(Converter.class);

        // Act: invoke the method under test
        UUID resultFromBigDecimal = BigDecimalConversions.toUUID(bd, mockConverter);

        // Expected: the same UUID that would be produced by delegating manually
        UUID expected = BigIntegerConversions.toUUID(bd.toBigInteger(), mockConverter);

        // Assert: both UUIDs must be equal, proving correct delegation and conversion
        assertEquals("UUID produced from BigDecimal should match the one produced from its BigInteger representation",
                     expected, resultFromBigDecimal);
    }
}
