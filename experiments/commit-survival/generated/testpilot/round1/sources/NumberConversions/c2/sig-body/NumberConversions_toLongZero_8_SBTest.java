package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.NumberConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;

/**
 * Tests for {@link NumberConversions#toLongZero(Object, Converter)}.
 * The method is expected to always return {@code CommonValues.LONG_ZERO}
 * (i.e., {@code 0L}) regardless of the input value or the provided {@link Converter}.
 */
public class NumberConversions_toLongZero_8_SBTest {

    @Test
    public void testToLongZero() {
        // Arrange: create a mock Converter – it should never be invoked.
        Converter mockConverter = Mockito.mock(Converter.class);

        // Act & Assert: invoke the method with a variety of inputs and verify the result.
        Object[] testInputs = {
                null,
                "12345",
                987,
                3.1415,
                new Object(),
                Long.valueOf(42L)
        };

        for (Object input : testInputs) {
            Long result = NumberConversions.toLongZero(input, mockConverter);
            // The method must always return the constant LONG_ZERO (0L).
            assertThat("Result for input " + input + " should be 0L", result, is(0L));
        }

        // Verify that the mock Converter was never used.
        Mockito.verifyNoInteractions(mockConverter);
    }
}
