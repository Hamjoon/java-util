package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.CharacterConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import java.math.BigInteger;
import org.mockito.Mockito;

/**
 * Tests for {@link CharacterConversions#toBigInteger(Object, Converter)}.
 */
public class CharacterConversions_toBigInteger_12_STest {

    @Test
    public void testToBigInteger() {
        // Arrange – a mock Converter that should never be used for the simple cases we test
        Converter converter = Mockito.mock(Converter.class);

        // Act & Assert – Character input (the method returns the character's code point)
        assertEquals(BigInteger.valueOf(55),   // '7' has Unicode code point 55
                CharacterConversions.toBigInteger('7', converter));

        // Act & Assert – String input (large number)
        assertEquals(new BigInteger("12345678901234567890"),
                CharacterConversions.toBigInteger("12345678901234567890", converter));

        // Act & Assert – Integer input
        assertEquals(BigInteger.valueOf(42),
                CharacterConversions.toBigInteger(Integer.valueOf(42), converter));

        // Act & Assert – Null input should return null
        assertNull(CharacterConversions.toBigInteger(null, converter));

        // Verify that the mock Converter was never invoked for the above conversions
        Mockito.verifyNoInteractions(converter);
    }
}
