package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.OffsetDateTimeConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import java.util.concurrent.atomic.AtomicLong;
import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class OffsetDateTimeConversions_toAtomicLong_3_STest {

    @Test
    public void testToAtomicLong() {
        // Arrange: create a mock Converter that will return a known Long value
        Converter mockConverter = mock(Converter.class);
        String source = "2023-01-01T12:34:56+00:00"; // any object – the mock will ignore its content
        Long expectedLong = 1_641_234_896_000L; // example epoch‑millis value

        // The OffsetDateTimeConversions implementation is expected to ask the Converter
        // to convert the source object to a Long. We stub that interaction.
        when(mockConverter.convert(source, Long.class)).thenReturn(expectedLong);

        // Act: invoke the method under test
        AtomicLong result = OffsetDateTimeConversions.toAtomicLong(source, mockConverter);

        // Assert: the result must be a non‑null AtomicLong containing the expected value
        assertNotNull("Resulting AtomicLong should not be null", result);
        assertEquals("AtomicLong should contain the value supplied by the Converter",
                     expectedLong.longValue(), result.get());

        // Verify that the Converter was used exactly once with the correct arguments
        verify(mockConverter, times(1)).convert(source, Long.class);
        verifyNoMoreInteractions(mockConverter);
    }
}
