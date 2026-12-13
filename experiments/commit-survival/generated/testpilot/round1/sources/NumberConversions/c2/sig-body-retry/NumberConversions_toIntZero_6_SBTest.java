package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.NumberConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class NumberConversions_toIntZero_6_SBTest {

    @Test
    public void testToIntZero() {
        // Arrange: create a mock Converter – the method should never invoke it
        Converter mockConverter = Mockito.mock(Converter.class);

        // Various inputs to exercise the method; all should yield Integer zero
        Object[] inputs = {
                null,
                Integer.valueOf(42),
                Long.valueOf(123L),
                Double.valueOf(3.14),
                "987",
                new Object()
        };

        // Act & Assert: each call must return Integer zero
        for (Object input : inputs) {
            Integer result = NumberConversions.toIntZero(input, mockConverter);
            assertEquals("Result should be zero for input: " + input, Integer.valueOf(0), result);
        }

        // Verify that the mock Converter was never interacted with
        // Using verifyNoInteractions which is available in recent Mockito versions
        Mockito.verifyNoInteractions(mockConverter);
    }
}
