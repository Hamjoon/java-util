package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.NumberConversions;
import com.cedarsoftware.util.convert.CommonValues;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link NumberConversions#toDoubleZero(Object, Converter)}.
 * The method is expected to always return {@link CommonValues#DOUBLE_ZERO}
 * regardless of the input value or the provided {@link Converter}.
 */
public class NumberConversions_toDoubleZero_13_SBTest {

    @Test
    public void testToDoubleZero() {
        // Arrange: create a mock Converter (its behavior is irrelevant for this method)
        Converter mockConverter = Mockito.mock(Converter.class);

        // Act & Assert: invoke the method with a variety of inputs and verify the same constant is returned
        Object[] testInputs = {
                null,
                "123.45",
                42,
                3.14f,
                new Object(),
                new java.math.BigDecimal("99.99")
        };

        for (Object input : testInputs) {
            Double result = NumberConversions.toDoubleZero(input, mockConverter);
            // The method should always return the shared constant instance
            assertSame("Expected the shared DOUBLE_ZERO instance for input: " + input,
                       CommonValues.DOUBLE_ZERO, result);
        }
    }
}
