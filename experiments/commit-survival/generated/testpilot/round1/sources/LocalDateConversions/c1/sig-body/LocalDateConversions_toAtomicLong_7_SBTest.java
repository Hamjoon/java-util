package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.LocalDateConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.concurrent.atomic.AtomicLong;
import org.mockito.Mockito;

public class LocalDateConversions_toAtomicLong_7_SBTest {

    @Test
    public void testToAtomicLong() {
        // Arrange: create a dummy source object and a mock Converter
        Object source = new Object();
        Converter mockConverter = Mockito.mock(Converter.class);
        // Stub the converter to return a known long value when asked to convert to Long
        Mockito.when(mockConverter.convert(source, Long.class)).thenReturn(123L);

        // Act: invoke the method under test
        AtomicLong result = LocalDateConversions.toAtomicLong(source, mockConverter);

        // Assert: the result should not be null and must contain the expected value
        assertNotNull("Resulting AtomicLong should not be null", result);
        assertEquals("AtomicLong should contain the value returned by the Converter", 123L, result.get());

        // Verify: ensure the converter was called exactly once with the correct arguments
        Mockito.verify(mockConverter, Mockito.times(1)).convert(source, Long.class);
    }
}
