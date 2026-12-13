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
        // Arrange – a mock Converter (the method under test should not depend on it for integer types)
        Converter mockConverter = Mockito.mock(Converter.class);

        // Various integer‑type inputs and their expected BigDecimal results
        Object[] inputs = {
                (byte) 5,
                (short) 10,
                15,                     // int
                20L,                    // long
                new BigInteger("25")   // BigInteger
        };

        BigDecimal[] expected = {
                BigDecimal.valueOf(5),
                BigDecimal.valueOf(10),
                BigDecimal.valueOf(15),
                BigDecimal.valueOf(20),
                new BigDecimal(new BigInteger("25"))
        };

        // Act & Assert – verify each conversion yields the correct BigDecimal
        for (int i = 0; i < inputs.length; i++) {
            BigDecimal actual = NumberConversions.integerTypeToBigDecimal(inputs[i], mockConverter);
            assertEquals("Conversion failed for input type " + inputs[i].getClass().getSimpleName(),
                         expected[i], actual);
        }

        // Verify that the mock Converter was never interacted with (the conversion should be pure)
        Mockito.verifyZeroInteractions(mockConverter);
    }
}
