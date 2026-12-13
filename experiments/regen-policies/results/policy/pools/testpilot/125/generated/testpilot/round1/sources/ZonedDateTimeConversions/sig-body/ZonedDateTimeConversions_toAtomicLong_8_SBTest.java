package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.ZonedDateTimeConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;

import java.util.concurrent.atomic.AtomicLong;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class ZonedDateTimeConversions_toAtomicLong_8_SBTest {

    @Test
    public void testToAtomicLong() {
        // Arrange: create a mock Converter that will return a known Long value
        Converter mockConverter = mock(Converter.class);
        Object dummyInput = new Object();               // the actual value is irrelevant
        Long expectedLong = 9876543210L;

        // The toLong method inside ZonedDateTimeConversions ultimately calls
        // converter.convert(from, Long.class). We stub that call.
        when(mockConverter.convert(dummyInput, Long.class)).thenReturn(expectedLong);

        // Act: invoke the method under test
        AtomicLong result = ZonedDateTimeConversions.toAtomicLong(dummyInput, mockConverter);

        // Assert: the AtomicLong contains the expected value
        assertNotNull("Resulting AtomicLong should not be null", result);
        assertEquals("AtomicLong should contain the value returned by the Converter",
                     expectedLong.longValue(), result.get());

        // Verify that the converter was used exactly once with the correct arguments
        verify(mockConverter, times(1)).convert(dummyInput, Long.class);
        verifyNoMoreInteractions(mockConverter);
    }
}
