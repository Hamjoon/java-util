package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.AtomicLongConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import java.time.LocalTime;
import java.util.concurrent.atomic.AtomicLong;
import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class AtomicLongConversions_toLocalTime_2_STest {

    @Test
    public void testToLocalTime() {
        // Arrange: an AtomicLong holding a known value
        long epochMillis = 1_620_000_000_000L; // arbitrary epoch‑millis value
        AtomicLong atomicLong = new AtomicLong(epochMillis);

        // Mock a Converter that will be asked to convert the long value to LocalTime
        Converter mockConverter = mock(Converter.class);
        LocalTime expectedTime = LocalTime.of(12, 34, 56);
        // The conversion method is expected to be called with the primitive long value
        when(mockConverter.convert(epochMillis, LocalTime.class)).thenReturn(expectedTime);

        // Act: invoke the method under test
        LocalTime actual = AtomicLongConversions.toLocalTime(atomicLong, mockConverter);

        // Assert: the result should be the value supplied by the mock
        assertEquals("The returned LocalTime should match the mock's response", expectedTime, actual);
        // Verify that the converter was called exactly once with the correct arguments
        verify(mockConverter, times(1)).convert(epochMillis, LocalTime.class);
        verifyNoMoreInteractions(mockConverter);
    }
}
