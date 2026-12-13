package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.OffsetDateTimeConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;

import java.time.OffsetDateTime;
import java.util.concurrent.atomic.AtomicLong;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class OffsetDateTimeConversions_toAtomicLong_6_SBTest {

    @Test
    public void testToAtomicLong() {
        // Arrange: create a mock Converter that returns a known long value
        Converter mockConverter = mock(Converter.class);
        OffsetDateTime source = OffsetDateTime.now();

        // The conversion we expect: source -> Long
        when(mockConverter.convert(eq(source), eq(Long.class))).thenReturn(123L);

        // Act: invoke the method under test
        AtomicLong result = OffsetDateTimeConversions.toAtomicLong(source, mockConverter);

        // Assert: verify the AtomicLong contains the expected value
        assertNotNull("Resulting AtomicLong should not be null", result);
        assertEquals("AtomicLong should contain the value supplied by the mock converter",
                     123L, result.get());

        // Verify that the converter was called exactly once with the original object and Long.class
        verify(mockConverter, times(1)).convert(source, Long.class);
    }
}
