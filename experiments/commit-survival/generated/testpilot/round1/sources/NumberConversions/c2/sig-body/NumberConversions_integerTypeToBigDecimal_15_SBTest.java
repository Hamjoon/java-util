package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.NumberConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import java.math.BigDecimal;
import org.mockito.Mockito;

/**
 * Tests for NumberConversions.integerTypeToBigDecimal(Object, Converter).
 */
public class NumberConversions_integerTypeToBigDecimal_15_SBTest {

    @Test
    public void testIntegerTypeToBigDecimal() {
        // Mock a Converter – the NumberConversions implementation calls
        // converter.convert(value, Long.class) to obtain a long representation.
        Converter converter = Mockito.mock(Converter.class);

        // A set of integer‑type inputs together with the expected long values.
        Object[] inputs = {
                Integer.valueOf(42),
                Long.valueOf(1_234_567_890_123L),
                Short.valueOf((short) 7),
                Byte.valueOf((byte) 3)
        };
        long[] expectedLongs = {42L, 1_234_567_890_123L, 7L, 3L};

        for (int i = 0; i < inputs.length; i++) {
            Object input = inputs[i];
            long expected = expectedLongs[i];

            // Stub the converter so that convert(input, Long.class) returns the expected long.
            Mockito.when(converter.convert(input, Long.class)).thenReturn(expected);

            // Call the method under test.
            BigDecimal result = NumberConversions.integerTypeToBigDecimal(input, converter);

            // Verify the result is exactly BigDecimal.valueOf(expected).
            assertEquals("Failed for input: " + input, BigDecimal.valueOf(expected), result);

            // Reset the mock for the next iteration.
            Mockito.reset(converter);
        }
    }
}
