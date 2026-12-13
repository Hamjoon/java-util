package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.NumberConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import java.math.BigDecimal;
import java.math.BigInteger;
import org.mockito.Mockito;

/**
 * Tests for {@link NumberConversions#integerTypeToBigDecimal(Object, Converter)}.
 */
public class NumberConversions_integerTypeToBigDecimal_15_STest {

    @Test
    public void testIntegerTypeToBigDecimal() {
        // Arrange – a mock Converter (the method under test should not invoke it)
        Converter mockConverter = Mockito.mock(Converter.class);

        // Various integer‑type inputs and their expected BigDecimal results
        Object[] inputs = {
                (byte) 5,
                (short) 7,
                10,                                 // Integer
                1234567890123L,                     // Long
                new BigInteger("98765432109876543210") // BigInteger
        };

        BigDecimal[] expected = {
                new BigDecimal(5),
                new BigDecimal(7),
                new BigDecimal(10),
                new BigDecimal("1234567890123"),
                new BigDecimal(new BigInteger("98765432109876543210"))
        };

        // Act & Assert – convert each input and verify the result
        for (int i = 0; i < inputs.length; i++) {
            BigDecimal actual = NumberConversions.integerTypeToBigDecimal(inputs[i], mockConverter);
            assertEquals("Conversion failed for input: " + inputs[i], expected[i], actual);
        }

        // Verify that the mock Converter was never used
        Mockito.verifyZeroInteractions(mockConverter);
    }
}
