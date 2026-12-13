package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.NumberConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link NumberConversions#toIntZero(Object, Converter)}.
 */
public class NumberConversions_toIntZero_6_SBTest {

    @Test
    public void testToIntZero() {
        // Arrange: create a mock Converter – the method should never invoke it.
        Converter mockConverter = Mockito.mock(Converter.class);

        // Act & Assert: the method must always return Integer zero, regardless of the input.
        Object[] testValues = {
                null,
                "123",
                45,
                3.14,
                new Object(),
                Integer.valueOf(7),
                Long.valueOf(99L)
        };

        for (Object value : testValues) {
            Integer result = NumberConversions.toIntZero(value, mockConverter);
            assertEquals("Expected zero for input: " + value, Integer.valueOf(0), result);
        }

        // Verify that the mock Converter was never used.
        Mockito.verifyNoInteractions(mockConverter);
    }
}
