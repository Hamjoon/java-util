package com.cedarsoftware.util.convert;

import org.junit.Test;
import static org.junit.Assert.*;
import java.util.concurrent.atomic.AtomicInteger;
import static org.mockito.Mockito.*;

public class NumberConversions_toAtomicInteger_18_SBTest {

    @Test
    public void testToAtomicInteger() {
        // Arrange – create a mock Converter that pretends to convert a String to an Integer
        Converter mockConverter = mock(Converter.class);
        // The NumberConversions implementation calls converter.convert(from, Integer.class)
        when(mockConverter.convert("123", Integer.class)).thenReturn(123);

        // Act – invoke the method under test
        AtomicInteger result = NumberConversions.toAtomicInteger("123", mockConverter);

        // Assert – the AtomicInteger should contain the int value supplied by the mock
        assertNotNull("Resulting AtomicInteger must not be null", result);
        assertEquals("AtomicInteger should contain the converted int value", 123, result.get());

        // Verify – ensure the converter was used exactly once with the expected arguments
        verify(mockConverter, times(1)).convert("123", Integer.class);
        verifyNoMoreInteractions(mockConverter);
    }
}
