package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.InstantConversions;
import org.junit.Test;

import java.time.Instant;
import java.util.concurrent.atomic.AtomicLong;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class InstantConversions_toAtomicLong_6_SBTest {

    @Test
    public void testToAtomicLong() {
        // Arrange: create a mock Converter that will convert an Instant to a Long value
        Converter mockConverter = mock(Converter.class);
        Instant source = Instant.parse("2023-01-01T12:34:56Z");
        Long expectedLong = 12345L;

        // Define the behavior of the mock: when asked to convert the source to Long, return expectedLong
        when(mockConverter.convert(source, Long.class)).thenReturn(expectedLong);

        // Act: invoke the method under test
        AtomicLong result = InstantConversions.toAtomicLong(source, mockConverter);

        // Assert: the AtomicLong should contain the value returned by the mock converter
        assertNotNull("Resulting AtomicLong should not be null", result);
        assertEquals("AtomicLong should contain the converted long value",
                expectedLong.longValue(), result.get());

        // Verify: the mock converter was called exactly once with the correct arguments
        verify(mockConverter, times(1)).convert(source, Long.class);
        verifyNoMoreInteractions(mockConverter);
    }
}
