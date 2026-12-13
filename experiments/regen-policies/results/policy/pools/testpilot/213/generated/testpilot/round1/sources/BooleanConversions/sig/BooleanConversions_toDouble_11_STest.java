package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.BooleanConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

public class BooleanConversions_toDouble_11_STest {

    @Test
    public void testToDouble() {
        // Arrange: create a mock Converter – it should not be used for Boolean inputs
        Converter mockConverter = Mockito.mock(Converter.class);

        // Act: convert true and false Boolean values to Double
        Double resultTrue = BooleanConversions.toDouble(Boolean.TRUE, mockConverter);
        Double resultFalse = BooleanConversions.toDouble(Boolean.FALSE, mockConverter);

        // Assert: true maps to 1.0, false maps to 0.0
        assertEquals(Double.valueOf(1.0), resultTrue);
        assertEquals(Double.valueOf(0.0), resultFalse);

        // Verify that the Converter was never invoked for these Boolean conversions
        Mockito.verifyNoInteractions(mockConverter);
    }
}
