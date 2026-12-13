package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.NumberConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;

/**
 * Tests for {@link NumberConversions#toDoubleZero(Object, Converter)}.
 * The method is expected to always return {@code Double.valueOf(0.0)} regardless of the
 * supplied arguments and must not invoke any method on the provided {@link Converter}.
 */
public class NumberConversions_toDoubleZero_13_SBTest {

    @Test
    public void testToDoubleZero() {
        // Arrange: create a mock Converter – it should never be called.
        Converter mockConverter = Mockito.mock(Converter.class);

        // Act & Assert: invoke the method with a variety of inputs and verify the result.
        Object[] testInputs = {
                null,
                Integer.valueOf(42),
                Long.valueOf(123L),
                Double.valueOf(3.14),
                "123.45",
                new Object()
        };

        for (Object input : testInputs) {
            Double result = NumberConversions.toDoubleZero(input, mockConverter);
            // The method must always return Double zero.
            assertThat("Result for input " + input + " should be 0.0", result, is(0.0));
            // The returned instance should be the canonical Double zero from CommonValues.
            // (We cannot reference CommonValues directly, but we can check identity with Double.valueOf(0.0).)
            assertSame("Result should be the shared Double zero instance", Double.valueOf(0.0), result);
        }

        // Verify that the mock Converter was never interacted with.
        Mockito.verifyZeroInteractions(mockConverter);
    }
}
