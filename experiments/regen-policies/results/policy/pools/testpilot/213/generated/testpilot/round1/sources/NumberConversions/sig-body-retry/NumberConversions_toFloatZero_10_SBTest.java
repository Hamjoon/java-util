package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.NumberConversions;
import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.CommonValues;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;

/**
 * Tests for {@link NumberConversions#toFloatZero(Object, Converter)}.
 * The method is expected to always return {@link CommonValues#FLOAT_ZERO},
 * regardless of the supplied {@code from} value or {@code converter}.
 */
public class NumberConversions_toFloatZero_10_SBTest {

    @Test
    public void testToFloatZero() {
        // Arrange: a mock Converter – it should never be invoked.
        Converter mockConverter = Mockito.mock(Converter.class);

        // A variety of input objects – the method should ignore them all.
        Object[] inputs = {
                null,
                Integer.valueOf(42),
                "123.45",
                Double.valueOf(6.78),
                new Object()
        };

        // Act & Assert: each call must return the exact constant instance.
        for (Object input : inputs) {
            Float result = NumberConversions.toFloatZero(input, mockConverter);
            // The returned Float must be the shared constant.
            assertSame("Result should be the same instance as CommonValues.FLOAT_ZERO",
                    CommonValues.FLOAT_ZERO, result);
            // Its numeric value must be zero.
            assertEquals(0.0f, result.floatValue(), 0.0f);
        }

        // Verify that the mock Converter was never used.
        // In newer Mockito versions the method is called verifyNoInteractions.
        Mockito.verifyNoInteractions(mockConverter);
    }
}
