package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.NumberConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import org.cedarsoftware.util.convert.Converter; // adjust the import if the Converter interface is in a different package

public class NumberConversions_toDoubleZero_13_SBTest {

    @Test
    public void testToDoubleZero() {
        // Arrange: create a mock Converter – it should never be used by the method under test
        Converter mockConverter = Mockito.mock(Converter.class);

        // Various inputs, including null and objects of different types
        Object[] inputs = {
                null,
                "123",
                45,
                3.14,
                new Object()
        };

        // Act & Assert: the method must always return Double zero (0.0)
        for (Object input : inputs) {
            Double result = NumberConversions.toDoubleZero(input, mockConverter);
            assertEquals("Result should be Double zero for input: " + input,
                    Double.valueOf(0.0), result);
        }

        // Verify that the mock Converter was never interacted with
        Mockito.verifyNoInteractions(mockConverter);
    }
}
