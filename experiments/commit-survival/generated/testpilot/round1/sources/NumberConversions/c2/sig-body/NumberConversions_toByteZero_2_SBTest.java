package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.NumberConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

public class NumberConversions_toByteZero_2_SBTest {

    @Test
    public void testToByteZero() {
        // Arrange: create a mock Converter – it should never be used.
        Converter mockConverter = Mockito.mock(Converter.class);

        // Act & Assert: for a variety of inputs the method must always return Byte zero.
        Object[] inputs = {null, "123", 45, new Object(), Byte.valueOf((byte)7)};
        for (Object input : inputs) {
            Byte result = NumberConversions.toByteZero(input, mockConverter);
            assertEquals("Expected Byte zero for input: " + input, Byte.valueOf((byte) 0), result);
        }

        // Verify: the mock converter should have no interactions.
        Mockito.verifyZeroInteractions(mockConverter);
    }
}
