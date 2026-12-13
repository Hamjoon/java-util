package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.NumberConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

public class NumberConversions_toLongZero_8_SBTest {

    @Test
    public void testToLongZero() {
        // Arrange: create a mock Converter – it should never be used.
        Converter mockConverter = Mockito.mock(Converter.class);

        // Act & Assert: invoke toLongZero with a variety of inputs and verify the result.
        Object[] testInputs = {null, "123", 456, new Object(), Long.MAX_VALUE, Double.NaN};

        for (Object input : testInputs) {
            Long result = NumberConversions.toLongZero(input, mockConverter);
            assertEquals("toLongZero should always return Long zero", Long.valueOf(0L), result);
        }

        // Verify that the mock Converter was never interacted with.
        Mockito.verifyNoInteractions(mockConverter);
    }
}
