package com.cedarsoftware.util.convert;

import org.junit.Test;
import static org.junit.Assert.*;
import java.util.concurrent.atomic.AtomicInteger;
import static org.mockito.Mockito.*;

public class NumberConversions_toAtomicInteger_18_SBTest {

    @Test
    public void testToAtomicInteger_WithNumberInput() {
        // Arrange – create a mock Converter (it will not be used because the input is a Number)
        Converter mockConverter = mock(Converter.class);

        // Act – invoke the method under test with a Number (Integer) value
        AtomicInteger result = NumberConversions.toAtomicInteger(123, mockConverter);

        // Assert – the AtomicInteger should contain the int value supplied
        assertNotNull("Resulting AtomicInteger must not be null", result);
        assertEquals("AtomicInteger should contain the converted int value", 123, result.get());

        // Verify – the converter should not be invoked for a Number input
        verifyNoInteractions(mockConverter);
    }
}
