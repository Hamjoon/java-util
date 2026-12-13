package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.OffsetTimeConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import java.util.concurrent.atomic.AtomicLong;
import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class OffsetTimeConversions_toAtomicLong_9_SBTest {

    @Test
    public void testToAtomicLong() {
        // Arrange: create a mock Converter that pretends to convert any input to a known Long value
        @SuppressWarnings("unchecked")
        Converter<Long> mockConverter = mock(Converter.class);
        Object dummyInput = new Object();               // the value we will pass to the method
        Long expectedLong = 123456789L;                 // the value the mock will return

        // Configure the mock: when convert is called with dummyInput and Long.class, return expectedLong
        when(mockConverter.convert(eq(dummyInput), eq(Long.class))).thenReturn(expectedLong);

        // Act: invoke the method under test
        AtomicLong result = OffsetTimeConversions.toAtomicLong(dummyInput, mockConverter);

        // Assert: the AtomicLong should contain the value supplied by the mock converter
        assertNotNull("Resulting AtomicLong must not be null", result);
        assertEquals("AtomicLong should contain the converted long value", expectedLong.longValue(), result.get());

        // Verify that the converter was used exactly once with the expected arguments
        verify(mockConverter, times(1)).convert(eq(dummyInput), eq(Long.class));
        verifyNoMoreInteractions(mockConverter);
    }
}
