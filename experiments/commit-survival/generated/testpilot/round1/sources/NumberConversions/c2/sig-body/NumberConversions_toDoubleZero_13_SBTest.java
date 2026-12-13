package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.NumberConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

/**
 * Tests for {@link NumberConversions#toDoubleZero(Object, Converter)}.
 */
public class NumberConversions_toDoubleZero_13_SBTest {

    @Test
    public void testToDoubleZero() {
        // Arrange: a mock Converter – the method should never invoke it.
        Converter mockConverter = Mockito.mock(Converter.class);

        // Various inputs – the method is expected to ignore them and always return 0.0.
        Object[] inputs = {
                null,
                Integer.valueOf(42),
                "123.45",
                new Object()
        };

        // Act & Assert: each call returns Double zero and the converter stays untouched.
        for (Object input : inputs) {
            Double result = NumberConversions.toDoubleZero(input, mockConverter);
            assertEquals(Double.valueOf(0.0), result);
        }

        // Verify that the mock converter was never used.
        Mockito.verifyZeroInteractions(mockConverter);
    }
}
