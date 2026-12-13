package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.MapConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;

import java.util.concurrent.atomic.AtomicBoolean;

import static org.junit.Assert.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

public class MapConversions_toAtomicBoolean_17_STest {

    @Test
    public void testToAtomicBoolean() {
        // Arrange: create a mock Converter that always returns Boolean.TRUE for any input
        Converter mockConverter = mock(Converter.class);
        when(mockConverter.convert(any(), eq(Boolean.class))).thenReturn(Boolean.TRUE);

        // Act: invoke the method under test
        Object dummyInput = "any value";
        AtomicBoolean result = MapConversions.toAtomicBoolean(dummyInput, mockConverter);

        // Assert: the result should be a non‑null AtomicBoolean with value true
        assertNotNull("Resulting AtomicBoolean should not be null", result);
        assertTrue("AtomicBoolean should contain true", result.get());

        // Verify that the converter was called exactly once with the correct arguments
        verify(mockConverter, times(1)).convert(dummyInput, Boolean.class);
        verifyNoMoreInteractions(mockConverter);
    }
}
