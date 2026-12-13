package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.LocalDateTimeConversions;
import org.junit.Test;
import java.util.concurrent.atomic.AtomicLong;
import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class LocalDateTimeConversions_toAtomicLong_9_SBTest {

    @Test
    public void testToAtomicLong() {
        // Arrange – create a mock Converter that will be used by the conversion routine.
        Converter mockConverter = mock(Converter.class);
        // The toAtomicLong method ultimately calls LocalDateTimeConversions.toLong(...).
        // For a String input we expect the converter to be asked to convert it to a Long.
        when(mockConverter.convert(Long.class, "12345")).thenReturn(12345L);

        // Act – invoke the static method under test.
        AtomicLong result = LocalDateTimeConversions.toAtomicLong("12345", mockConverter);

        // Assert – the returned AtomicLong must contain the value supplied by the mock.
        assertNotNull("Resulting AtomicLong should not be null", result);
        assertEquals("AtomicLong should contain the converted long value", 12345L, result.get());

        // Verify – ensure the converter was called exactly once with the expected arguments.
        verify(mockConverter, times(1)).convert(Long.class, "12345");
        verifyNoMoreInteractions(mockConverter);
    }
}
