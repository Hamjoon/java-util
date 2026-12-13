package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.NumberConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link NumberConversions#toShortZero(Object, Converter)}.
 */
public class NumberConversions_toShortZero_4_SBTest {

    @Test
    public void testToShortZero() {
        // Arrange: create a mock Converter – the method should never invoke it.
        Converter mockConverter = Mockito.mock(Converter.class);

        // Act & Assert: the method must always return Short zero, regardless of the input.
        Object[] testValues = {
                null,
                0,
                123,
                -456,
                "789",
                new Object()
        };

        for (Object value : testValues) {
            Short result = NumberConversions.toShortZero(value, mockConverter);
            assertEquals("Expected Short zero for input: " + value,
                    Short.valueOf((short) 0), result);
        }

        // Verify that the mock Converter was never used.
        Mockito.verifyZeroInteractions(mockConverter);
    }
}
